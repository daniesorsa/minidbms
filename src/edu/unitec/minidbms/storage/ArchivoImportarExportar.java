package edu.unitec.minidbms.storage;

import edu.unitec.minidbms.modelo.Campo;
import edu.unitec.minidbms.modelo.LlaveForanea;
import edu.unitec.minidbms.modelo.MetaData;
import edu.unitec.minidbms.modelo.Registro;
import edu.unitec.minidbms.modelo.TipoDato;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.xml.sax.SAXException;

/**
 * Gestiona la exportación e importación en flujo (streaming, sin cargar nunca todo el archivo
 * en memoria) de registros hacia y desde formatos externos (.json y .csv).
 *
 * Incluye validación estricta de esquema antes de importar para impedir mezclar archivos distintos:
 * - La cantidad de campos de cada objeto JSON / encabezado CSV debe coincidir exactamente con el archivo .dat abierto.
 * - El nombre de cada campo debe coincidir con los campos definidos en MetaData.
 */
public class ArchivoImportarExportar {

    /**
     * Resumen consolidado de una importación masiva desde CSV o JSON.
     */
    public static class ResumenImportacion {
        public final int insertados;
        public final int rechazadosLlaveDuplicada;
        public final int rechazadosValidacionTipo;

        public ResumenImportacion(int insertados, int rechazadosLlaveDuplicada, int rechazadosValidacionTipo) {
            this.insertados = insertados;
            this.rechazadosLlaveDuplicada = rechazadosLlaveDuplicada;
            this.rechazadosValidacionTipo = rechazadosValidacionTipo;
        }

        public int totalRechazados() {
            return rechazadosLlaveDuplicada + rechazadosValidacionTipo;
        }

        public String formatearMensaje(String formatoOrigen) {
            StringBuilder sb = new StringBuilder();
            sb.append("Importación desde ").append(formatoOrigen).append(" finalizada.\n\n");
            sb.append("Registros insertados con éxito: ").append(insertados).append("\n");
            sb.append("Registros omitidos / rechazados: ").append(totalRechazados()).append("\n");
            if (totalRechazados() > 0) {
                sb.append("\nDesglose general de rechazos:\n");
                if (rechazadosLlaveDuplicada > 0) {
                    sb.append(" - Llaves primarias o únicas ya existentes: ").append(rechazadosLlaveDuplicada).append("\n");
                }
                if (rechazadosValidacionTipo > 0) {
                    sb.append(" - Datos fuera de formato, tipo, longitud o delimitador '|': ").append(rechazadosValidacionTipo).append("\n");
                }
            }
            return sb.toString();
        }
    }

    private final IOEncabezado ioEncabezado;
    private final IORegistros ioRegistros;

    public ArchivoImportarExportar(IOEncabezado ioEncabezado, IORegistros ioRegistros) {
        this.ioEncabezado = ioEncabezado;
        this.ioRegistros = ioRegistros;
    }

    public void exportarXML(File archivoXML) throws Exception{
        File archivoDatos = ioEncabezado.getArchivoActual();
        MetaData md = ioEncabezado.getMetadataActual();
        if (md == null || archivoDatos == null) {
            throw new Exception("No hay ningún archivo abierto para exportar.");
        }
        ArrayList<Campo> campos = md.getCampos();
        
        File xml = archivoXML.getAbsoluteFile();
        //El nombre del archivo reemplazando el .xml con .xsd
        String nombreXSD = xml.getName().substring(0,xml.getName().lastIndexOf('.')) + ".xsd";
        File xsd = new File(xml.getParentFile(),nombreXSD);
        generarXSD(xsd,campos);
        
        String raiz = nombreXml(md.getArchivo());
        String[] nombres = new String[campos.size()];
        TipoDato[] tipos = new TipoDato[campos.size()];
        for (int i = 0; i < campos.size(); i++) {
            nombres[i] = nombreXml(campos.get(i).getNombre());
            tipos[i] = campos.get(i).getTipoDato();
        }
        try (BufferedWriter bf = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(xml), StandardCharsets.UTF_8));
                RandomAccessFile raf = new RandomAccessFile(archivoDatos, "r")) {
            bf.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            bf.write("<" + raiz + " xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\""
                    + " xsi:noNamespaceSchemaLocation=\"" + (xsd.getName()) + "\">\n");

            long offset = IOEncabezado.TAM_ENCABEZADO;
            long longitudArchivo = raf.length();

            while (offset < longitudArchivo) {
                Registro registroActual = IORegistros.leerRegistroEnOffset(raf, offset, campos);
                if (registroActual.getTamanoBytes() <= 0) {
                    throw new IOException("Archivo dañado: tamaño de bloque inválido en la posición " + offset + ".");
                }
                if (registroActual.isActivo() && registroActual.getValores() != null) {
                    ArrayList<Object> valores = registroActual.getValores();
                    bf.write("  <Registro>\n");
                    for (int i = 0; i < nombres.length; i++) {
                        Object valor = valores.get(i);
                        if (valor == null) {
                            continue;
                        }
                        bf.write("    <" + nombres[i] + ">"
                                + valor
                                + "</" + nombres[i] + ">\n");
                    }
                    bf.write("  </Registro>\n");
                }
                offset += registroActual.getTamanoBytes();
            }

            bf.write("</" + raiz + ">\n");
        }
        validarXml(xml,xsd);
    }

    public void validarXml(File archivoXml, File archivoXsd) throws Exception {
        Schema esquema;
        try {
            esquema = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(archivoXsd);
            Validator validador = esquema.newValidator();
            validador.validate(new StreamSource(archivoXml));
        } catch (SAXException ex) {
            throw new Exception("El archivo XSD no es válido: " + ex.getMessage());
        }
    }
    
    public void generarXSD(File archivoXSD, ArrayList<Campo> campos) throws Exception{
        MetaData md = ioEncabezado.getMetadataActual();
        
        try(BufferedWriter bf = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoXSD), StandardCharsets.UTF_8))){
            bf.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            bf.write("<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n");
            bf.write("  <xs:element name=\"" + nombreXml(md.getArchivo()) + "\">\n");

            bf.write("    <xs:complexType>\n");
            bf.write("      <xs:sequence>\n");
            bf.write("        <xs:element name=\"Registro\" minOccurs=\"0\" maxOccurs=\"unbounded\">\n");
            bf.write("          <xs:complexType>\n");
            bf.write("            <xs:sequence>\n");
            for (Campo c : campos) {
                escribirElementoXsd(bf, c);
            }
            bf.write("            </xs:sequence>\n");
            bf.write("          </xs:complexType>\n");
            bf.write("        </xs:element>\n");
            bf.write("      </xs:sequence>\n");
            bf.write("    </xs:complexType>\n");

            if (md.isLlaveEstablecida()) {
                String pk = nombreXml(campos.get(0).getNombre());
                bf.write("    <xs:key name=\"pk_" + pk + "\">\n");
                bf.write("      <xs:selector xpath=\"" + "Registro" + "\"/>\n");
                bf.write("      <xs:field xpath=\"" + pk + "\"/>\n");
                bf.write("    </xs:key>\n");
            }

            bf.write("  </xs:element>\n");
            bf.write("</xs:schema>\n");
        }
    }
    
    private void escribirElementoXsd(BufferedWriter bf, Campo c) throws IOException {
        String pad = "              ";
        String nombre = nombreXml(c.getNombre());
        boolean obligatorio = c.isObligatorio() || c.getEsLlave();   // xs:key exige que la llave esté presente
        String minOccurs = obligatorio ? "1" : "0";
        String tipoXsd = tipoXsd(c.getTipoDato());

        if (tipoXsd != null) {
            bf.write(pad + "<xs:element name=\"" + nombre + "\" type=\"" + tipoXsd
                    + "\" minOccurs=\"" + minOccurs + "\"/>\n");
        } else {
            bf.write(pad + "<xs:element name=\"" + nombre + "\" minOccurs=\"" + minOccurs + "\">\n");
            bf.write(pad + "  <xs:simpleType>\n");
            bf.write(pad + "    <xs:restriction base=\"xs:string\">\n");
            if (obligatorio) {
                bf.write(pad + "      <xs:minLength value=\"1\"/>\n");
            }
            bf.write(pad + "      <xs:maxLength value=\"" + c.getLongitudMax() + "\"/>\n");
            bf.write(pad + "    </xs:restriction>\n");
            bf.write(pad + "  </xs:simpleType>\n");
            bf.write(pad + "</xs:element>\n");
        }
    }
    
    private String tipoXsd(TipoDato tipo) {
        switch (tipo) {
            case ENTERO:
                return "xs:int";        
            case DECIMAL:
                return "xs:decimal";
            case BOOLEANO:
                return "xs:boolean";
            case FECHA:
                return "xs:date";
            default:
                return null;
        }
    }
    
    public static String nombreXml(String nombre){
        if (nombre.isEmpty()) {
            return "_";
        }
        
        StringBuilder sb = new StringBuilder(nombre.length()+1);
        
        for (int i = 0; i < nombre.length(); i++) {
            char c = nombre.charAt(i);
            sb.append((c != ' ') ? c : '_');
        }
        
        if (!Character.isLetter(nombre.charAt(0)) && nombre.charAt(0) != '_') {
            sb.insert(0, '_');
        }
        return sb.toString();
    }
    
    /**
     * Exporta en flujo todos los registros activos del archivo abierto hacia un documento JSON válido,
     * escapando adecuadamente comillas, barras invertidas y saltos de línea en campos de texto.
     */
    public void exportarJson(File archivoDestino) throws Exception {
        File archivoDatos = ioEncabezado.getArchivoActual();
        MetaData md = ioEncabezado.getMetadataActual();
        if (md == null || archivoDatos == null) {
            throw new Exception("No hay ningún archivo abierto para exportar.");
        }
        ArrayList<Campo> campos = md.getCampos();

        try (BufferedWriter bf = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoDestino), StandardCharsets.UTF_8));
             RandomAccessFile raf = new RandomAccessFile(archivoDatos, "r")) {

            bf.write("{\n");
            String nombrePk = (!campos.isEmpty() && md.isLlaveEstablecida()) ? campos.get(0).getNombre() : "";
            bf.write("  \"llavePrimaria\": \"" + escaparTextoJson(nombrePk) + "\",\n");

            ArrayList<LlaveForanea> foraneas = md.getLlavesForaneas();
            if (foraneas.isEmpty()) {
                bf.write("  \"llavesForaneas\": [],\n");
            } else {
                bf.write("  \"llavesForaneas\": [\n");
                for (int i = 0; i < foraneas.size(); i++) {
                    LlaveForanea llaveForanea = foraneas.get(i);
                    bf.write("    {\n");
                    bf.write("      \"campoLocal\": \"" + escaparTextoJson(llaveForanea.getCampoLocal()) + "\",\n");
                    bf.write("      \"archivoReferencia\": \"" + escaparTextoJson(llaveForanea.getArchivoDeReferencia()) + "\",\n");
                    bf.write("      \"campoReferencia\": \"" + escaparTextoJson(llaveForanea.getCampoDeReferencia()) + "\"\n");
                    bf.write("    }" + (i < foraneas.size() - 1 ? "," : "") + "\n");
                }
                bf.write("  ],\n");
            }

            bf.write("  \"registros\": [");

            long offset = IOEncabezado.TAM_ENCABEZADO;
            long longitudArchivo = raf.length();
            boolean primero = true;

            while (offset < longitudArchivo) {
                Registro registroActual = IORegistros.leerRegistroEnOffset(raf, offset, campos);
                if (registroActual.isActivo() && registroActual.getValores() != null) {
                    if (!primero) {
                        bf.write(",");
                    }
                    bf.write("\n    {\n");
                    ArrayList<Object> valores = registroActual.getValores();
                    for (int i = 0; i < campos.size(); i++) {
                        Campo campo = campos.get(i);
                        bf.write("      \"" + escaparTextoJson(campo.getNombre()) + "\": " + formatoJson(campo.getTipoDato(), valores.get(i)));
                        if (i < campos.size() - 1) {
                            bf.write(",");
                        }
                        bf.write("\n");
                    }
                    bf.write("    }");
                    primero = false;
                }
                if (registroActual.getTamanoBytes() <= 0) {
                    break;
                }
                offset += registroActual.getTamanoBytes();
            }

            bf.write(!primero ? "\n  ]\n}\n" : "]\n}\n");
        }
    }

    /**
     * Importa registros en flujo desde un archivo CSV validando obligatoriamente la fila de encabezados:
     * - Si la cantidad de columnas del CSV no es idéntica a la cantidad de campos del archivo abierto, aborta con error claro.
     * - Si algún nombre de columna del CSV no coincide con el nombre del campo en la misma posición, aborta sin mezclar archivos.
     */
    public ResumenImportacion importarCsv(File archivoCsv) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        if (md == null || !md.isLlaveEstablecida()) {
            throw new Exception("Debe abrir un archivo con llave primaria antes de importar registros.");
        }
        ArrayList<Campo> campos = md.getCampos();

        int insertados = 0;
        int dupLlave = 0;
        int errValidacion = 0;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(archivoCsv), StandardCharsets.UTF_8))) {
            String lineaEncabezado = null;
            while ((lineaEncabezado = br.readLine()) != null) {
                // Limpiamos posible BOM UTF-8 al inicio del archivo
                if (!lineaEncabezado.isEmpty() && lineaEncabezado.charAt(0) == '\uFEFF') {
                    lineaEncabezado = lineaEncabezado.substring(1);
                }
                if (!lineaEncabezado.trim().isEmpty()) {
                    break;
                }
            }
            if (lineaEncabezado == null) {
                throw new Exception("El archivo CSV seleccionado está vacío.");
            }

            ArrayList<String> encabezadosCsv = parsearLineaCsv(lineaEncabezado);
            validarEsquemaColumnas(encabezadosCsv, campos, "CSV");

            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }
                ArrayList<String> valoresFila = parsearLineaCsv(linea);
                if (valoresFila.size() != campos.size()) {
                    errValidacion++;
                    continue;
                }
                if (!filaSinDelimitador(valoresFila)) {
                    errValidacion++;
                    continue;
                }
                try {
                    ioRegistros.insertarRegistro(valoresFila);
                    insertados++;
                } catch (Exception exFila) {
                    String msg = (exFila.getMessage() != null) ? exFila.getMessage().toLowerCase() : "";
                    if (msg.contains("ya existe") || msg.contains("duplicad")) {
                        dupLlave++;
                    } else {
                        errValidacion++;
                    }
                }
            }
        }
        return new ResumenImportacion(insertados, dupLlave, errValidacion);
    }

    /**
     * Importa registros en flujo (carácter por carácter desde BufferedReader, sin cargar el archivo JSON
     * completo en memoria). Soporta tanto el formato exportado por Mini DBMS (`{ "llavePrimaria": ..., "registros": [ {...}, ... ] }`)
     * como un arreglo JSON directo de objetos (`[ {...}, {...} ]`).
     *
     * Valida estrictamente que cada objeto JSON tenga exactamente la misma cantidad de campos y los mismos
     * nombres de campo que el archivo .dat abierto para impedir mezclar archivos distintos.
     */
    public ResumenImportacion importarJson(File archivoJson) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        if (md == null || !md.isLlaveEstablecida()) {
            throw new Exception("Debe abrir un archivo con llave primaria antes de importar desde JSON.");
        }
        ArrayList<Campo> campos = md.getCampos();

        int insertados = 0;
        int dupLlave = 0;
        int errValidacion = 0;
        boolean esquemaVerificado = false;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(archivoJson), StandardCharsets.UTF_8))) {
            LectorJsonFlujo lector = new LectorJsonFlujo(br);
            char inicial = lector.siguienteNoBlanco();

            if (inicial == '{') {
                // Formato envolvente de Mini DBMS: avanzamos hasta localizar la propiedad "registros": [
                boolean encontroArregloRegistros = false;
                while (true) {
                    char c = lector.siguienteNoBlanco();
                    if (c == '}') {
                        break;
                    }
                    if (c == ',') {
                        c = lector.siguienteNoBlanco();
                    }
                    if (c != '"') {
                        throw new Exception("Formato JSON inválido: se esperaba nombre de propiedad.");
                    }
                    String prop = lector.leerCadenaEntreComillas();
                    if (lector.siguienteNoBlanco() != ':') {
                        throw new Exception("Formato JSON inválido: falta ':' después de '" + prop + "'.");
                    }
                    if ("registros".equalsIgnoreCase(prop)) {
                        if (lector.siguienteNoBlanco() != '[') {
                            throw new Exception("La propiedad 'registros' en el JSON debe ser un arreglo '['.");
                        }
                        encontroArregloRegistros = true;
                        break;
                    } else {
                        lector.saltarValorJson();
                    }
                }
                if (!encontroArregloRegistros) {
                    throw new Exception("El archivo JSON no contiene el arreglo '\"registros\": [...]'.");
                }
            } else if (inicial != '[') {
                throw new Exception("El archivo JSON debe iniciar con '{' o '['.");
            }

            // En este punto el cursor está justo después del '[' del arreglo de registros:
            // leemos objeto por objeto { ... } en flujo sin retener los anteriores en RAM.
            while (true) {
                char sig = lector.siguienteNoBlanco();
                if (sig == ']') {
                    break;
                }
                if (sig == ',') {
                    sig = lector.siguienteNoBlanco();
                    if (sig == ']') {
                        break;
                    }
                }
                if (sig != '{') {
                    throw new Exception("Formato JSON inválido dentro del arreglo de registros: se esperaba '{'.");
                }

                LinkedHashMap<String, String> mapaObjeto = lector.leerObjetoPlano();

                // Validamos obligatoriamente cantidad y nombres exactos de campos contra MetaData.
                // Si el primer objeto corresponde a otra tabla/archivo, abortamos de inmediato con mensaje claro.
                if (!esquemaVerificado) {
                    validarEsquemaObjetoJson(mapaObjeto, campos);
                    esquemaVerificado = true;
                } else if (!coincideEsquemaObjetoJson(mapaObjeto, campos)) {
                    throw new Exception("El archivo JSON contiene objetos cuyos campos no coinciden con el archivo abierto.");
                }

                ArrayList<String> entradasOrdenadas = new ArrayList<>(campos.size());
                for (Campo c : campos) {
                    String val = obtenerValorIgnorandoMayusculas(mapaObjeto, c.getNombre());
                    entradasOrdenadas.add(val != null ? val : "");
                }

                if (!filaSinDelimitador(entradasOrdenadas)) {
                    errValidacion++;
                    continue;
                }

                try {
                    ioRegistros.insertarRegistro(entradasOrdenadas);
                    insertados++;
                } catch (Exception exObj) {
                    String msg = (exObj.getMessage() != null) ? exObj.getMessage().toLowerCase() : "";
                    if (msg.contains("ya existe") || msg.contains("duplicad")) {
                        dupLlave++;
                    } else {
                        errValidacion++;
                    }
                }
            }
        }
        return new ResumenImportacion(insertados, dupLlave, errValidacion);
    }

    private void validarEsquemaColumnas(ArrayList<String> columnasArchivo, ArrayList<Campo> camposTabla, String formato) throws Exception {
        if (columnasArchivo.size() != camposTabla.size()) {
            throw new Exception("El archivo " + formato + " no coincide con el archivo abierto:\n"
                    + "Tiene " + columnasArchivo.size() + " campo(s), pero '" + ioEncabezado.getMetadataActual().getArchivo()
                    + "' requiere exactamente " + camposTabla.size() + " campo(s).");
        }
        for (int i = 0; i < camposTabla.size(); i++) {
            String esperado = camposTabla.get(i).getNombre().trim();
            String recibido = columnasArchivo.get(i).trim();
            if (!esperado.equalsIgnoreCase(recibido)) {
                throw new Exception("El archivo " + formato + " pertenece a otra estructura y no se puede combinar:\n"
                        + "En la columna #" + (i + 1) + " se esperaba el campo '" + esperado
                        + "' pero el archivo trae '" + recibido + "'.");
            }
        }
    }

    private void validarEsquemaObjetoJson(LinkedHashMap<String, String> objeto, ArrayList<Campo> camposTabla) throws Exception {
        if (objeto.size() != camposTabla.size()) {
            throw new Exception("El archivo JSON no coincide con el archivo abierto:\n"
                    + "Cada registro JSON tiene " + objeto.size() + " campo(s), pero '" + ioEncabezado.getMetadataActual().getArchivo()
                    + "' tiene " + camposTabla.size() + " campo(s).");
        }
        for (Campo c : camposTabla) {
            if (!contieneClaveIgnorandoMayusculas(objeto, c.getNombre())) {
                throw new Exception("El archivo JSON pertenece a otra estructura y no se puede combinar:\n"
                        + "Falta el campo '" + c.getNombre() + "' requerido por '" + ioEncabezado.getMetadataActual().getArchivo() + "'.");
            }
        }
    }

    private boolean coincideEsquemaObjetoJson(LinkedHashMap<String, String> objeto, ArrayList<Campo> camposTabla) {
        if (objeto.size() != camposTabla.size()) {
            return false;
        }
        for (Campo c : camposTabla) {
            if (!contieneClaveIgnorandoMayusculas(objeto, c.getNombre())) {
                return false;
            }
        }
        return true;
    }

    private boolean contieneClaveIgnorandoMayusculas(LinkedHashMap<String, String> mapa, String clave) {
        for (String k : mapa.keySet()) {
            if (k.equalsIgnoreCase(clave)) {
                return true;
            }
        }
        return false;
    }

    private String obtenerValorIgnorandoMayusculas(LinkedHashMap<String, String> mapa, String clave) {
        for (var entry : mapa.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(clave)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private boolean filaSinDelimitador(ArrayList<String> valores) {
        for (String v : valores) {
            if (v != null && v.contains("|")) {
                return false;
            }
        }
        return true;
    }

    public static ArrayList<String> parsearLineaCsv(String linea) {
        ArrayList<String> camposLinea = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean enComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                if (enComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    actual.append('"');
                    i++;
                } else {
                    enComillas = !enComillas;
                }
            } else if (c == ',' && !enComillas) {
                camposLinea.add(actual.toString().trim());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        camposLinea.add(actual.toString().trim());
        return camposLinea;
    }

    private String formatoJson(TipoDato tipo, Object valor) {
        if (valor == null) {
            return "null";
        }
        if (tipo == TipoDato.ENTERO || tipo == TipoDato.DECIMAL || tipo == TipoDato.BOOLEANO) {
            return valor.toString();
        }
        return "\"" + escaparTextoJson(valor.toString()) + "\"";
    }

    public static String escaparTextoJson(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    sb.append(c);
                    break;
            }
        }
        return sb.toString();
    }

    /**
     * Analizador léxico ligero en flujo (carácter a carácter sobre BufferedReader) para leer
     * archivos JSON de miles de registros sin cargar el documento completo en memoria.
     */
    private static class LectorJsonFlujo {
        private final BufferedReader reader;
        private int lookahead = -2; // -2 significa sin carácter preleído

        LectorJsonFlujo(BufferedReader reader) {
            this.reader = reader;
        }

        int leerChar() throws Exception {
            if (lookahead != -2) {
                int c = lookahead;
                lookahead = -2;
                return c;
            }
            return reader.read();
        }

        void devolverChar(int c) {
            this.lookahead = c;
        }

        char siguienteNoBlanco() throws Exception {
            int c;
            while ((c = leerChar()) != -1) {
                if (c == '\uFEFF' || Character.isWhitespace((char) c)) {
                    continue;
                }
                return (char) c;
            }
            throw new Exception("Fin inesperado del archivo JSON.");
        }

        String leerCadenaEntreComillas() throws Exception {
            StringBuilder sb = new StringBuilder();
            int c;
            while ((c = leerChar()) != -1) {
                char ch = (char) c;
                if (ch == '"') {
                    return sb.toString();
                }
                if (ch == '\\') {
                    int esc = leerChar();
                    if (esc == -1) {
                        throw new Exception("Escape incompleto en cadena JSON.");
                    }
                    switch ((char) esc) {
                        case '"':
                            sb.append('"');
                            break;
                        case '\\':
                            sb.append('\\');
                            break;
                        case '/':
                            sb.append('/');
                            break;
                        case 'n':
                            sb.append('\n');
                            break;
                        case 'r':
                            sb.append('\r');
                            break;
                        case 't':
                            sb.append('\t');
                            break;
                        case 'u':
                            char[] hex = new char[4];
                            for (int i = 0; i < 4; i++) {
                                hex[i] = (char) leerChar();
                            }
                            sb.append((char) Integer.parseInt(new String(hex), 16));
                            break;
                        default:
                            sb.append((char) esc);
                            break;
                    }
                } else {
                    sb.append(ch);
                }
            }
            throw new Exception("Cadena JSON sin comilla de cierre.");
        }

        String leerLiteralPrimitivo(char primero) throws Exception {
            StringBuilder sb = new StringBuilder();
            sb.append(primero);
            int c;
            while ((c = leerChar()) != -1) {
                char ch = (char) c;
                if (ch == ',' || ch == '}' || ch == ']' || Character.isWhitespace(ch)) {
                    devolverChar(c);
                    break;
                }
                sb.append(ch);
            }
            String token = sb.toString().trim();
            return "null".equals(token) ? "" : token;
        }

        void saltarValorJson() throws Exception {
            char c = siguienteNoBlanco();
            if (c == '"') {
                leerCadenaEntreComillas();
            } else if (c == '[' || c == '{') {
                char cierre = (c == '[') ? ']' : '}';
                int prof = 1;
                while (prof > 0) {
                    int x = leerChar();
                    if (x == -1) {
                        throw new Exception("Bloque JSON sin cerrar.");
                    }
                    if (x == '"') {
                        leerCadenaEntreComillas();
                    } else if (x == c) {
                        prof++;
                    } else if (x == cierre) {
                        prof--;
                    }
                }
            } else {
                leerLiteralPrimitivo(c);
            }
        }

        LinkedHashMap<String, String> leerObjetoPlano() throws Exception {
            LinkedHashMap<String, String> campos = new LinkedHashMap<>();
            while (true) {
                char c = siguienteNoBlanco();
                if (c == '}') {
                    return campos;
                }
                if (c == ',') {
                    c = siguienteNoBlanco();
                }
                if (c != '"') {
                    throw new Exception("Se esperaba nombre de campo entre comillas en objeto JSON.");
                }
                String clave = leerCadenaEntreComillas();
                if (siguienteNoBlanco() != ':') {
                    throw new Exception("Se esperaba ':' después del campo '" + clave + "'.");
                }
                char inicioVal = siguienteNoBlanco();
                String valor;
                if (inicioVal == '"') {
                    valor = leerCadenaEntreComillas();
                } else {
                    valor = leerLiteralPrimitivo(inicioVal);
                }
                campos.put(clave, valor);
            }
        }
    }
}
