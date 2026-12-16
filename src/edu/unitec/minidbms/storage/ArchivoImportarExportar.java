package edu.unitec.minidbms.storage;

import edu.unitec.minidbms.modelo.Campo;
import edu.unitec.minidbms.modelo.MetaData;
import edu.unitec.minidbms.modelo.Registro;
import edu.unitec.minidbms.modelo.TipoDato;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

public class ArchivoImportarExportar {

    private IOEncabezado ioEncabezado;
    private IORegistros ioRegistros;

    public ArchivoImportarExportar(IOEncabezado ioEncabezado, IORegistros ioRegistros) {
        this.ioEncabezado = ioEncabezado;
        this.ioRegistros = ioRegistros;
    }

    // exporta el resultado de un cruce leyendo cada par por sus offsets en disco hacia .json
    public void exportarCruceJson(IOEncabezado enc1, IOEncabezado enc2, ArrayList<long[]> paresOffsets, File archivoDestino) throws Exception {
        if (enc1 == null || enc2 == null || paresOffsets == null) {
            throw new Exception("No hay resultado de cruce para exportar");
        }
        MetaData md1 = enc1.getMetadataActual();
        MetaData md2 = enc2.getMetadataActual();
        ArrayList<Campo> campos1 = md1.getCampos();
        ArrayList<Campo> campos2 = md2.getCampos();

        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoDestino), "UTF-8"));
        RandomAccessFile raf1 = new RandomAccessFile(enc1.getArchivoActual(), "r");
        RandomAccessFile raf2 = new RandomAccessFile(enc2.getArchivoActual(), "r");
        try {
            bw.write("{\n");
            bw.write("  \"archivo1\": \"" + md1.getArchivo() + "\",\n");
            bw.write("  \"archivo2\": \"" + md2.getArchivo() + "\",\n");
            bw.write("  \"totalRegistros\": " + paresOffsets.size() + ",\n");
            bw.write("  \"registros\": [");

            boolean primero = true;
            for (int i = 0; i < paresOffsets.size(); i++) {
                long[] par = paresOffsets.get(i);
                Registro r1 = IORegistros.leerRegistroEnOffset(raf1, par[0], campos1);
                if (!r1.isActivo() || r1.getValores() == null) {
                    continue;
                }

                Registro r2 = null;
                if (par[1] != -1L) {
                    r2 = IORegistros.leerRegistroEnOffset(raf2, par[1], campos2);
                }

                if (!primero) {
                    bw.write(",");
                }
                bw.write("\n    {\n");

                // campos del primer archivo
                for (int j = 0; j < campos1.size(); j++) {
                    Campo c = campos1.get(j);
                    String clave = md1.getArchivo() + "_" + c.getNombre();
                    Object v = r1.getValores().get(j);
                    bw.write("      \"" + clave + "\": " + valorAJson(c.getTipoDato(), v));
                    if (j < campos1.size() - 1 || !campos2.isEmpty()) {
                        bw.write(",");
                    }
                    bw.write("\n");
                }

                // campos del segundo archivo (null si no hubo coincidencia)
                for (int j = 0; j < campos2.size(); j++) {
                    Campo c = campos2.get(j);
                    String clave = md2.getArchivo() + "_" + c.getNombre();
                    Object v = (r2 != null && r2.isActivo() && r2.getValores() != null) ? r2.getValores().get(j) : null;
                    bw.write("      \"" + clave + "\": " + valorAJson(c.getTipoDato(), v));
                    if (j < campos2.size() - 1) {
                        bw.write(",");
                    }
                    bw.write("\n");
                }

                bw.write("    }");
                primero = false;
            }
            bw.write(primero ? "]\n}\n" : "\n  ]\n}\n");
        } finally {
            bw.close();
            raf1.close();
            raf2.close();
        }
    }

    // exporta el resultado de un cruce hacia .xml y genera su esquema .xsd validado
    public void exportarCruceXML(IOEncabezado enc1, IOEncabezado enc2, ArrayList<long[]> paresOffsets, File archivoXML) throws Exception {
        if (enc1 == null || enc2 == null || paresOffsets == null) {
            throw new Exception("No hay resultado de cruce para exportar");
        }
        MetaData md1 = enc1.getMetadataActual();
        MetaData md2 = enc2.getMetadataActual();
        ArrayList<Campo> campos1 = md1.getCampos();
        ArrayList<Campo> campos2 = md2.getCampos();

        File xml = archivoXML.getAbsoluteFile();
        int punto = xml.getName().lastIndexOf('.');
        String base = (punto > 0) ? xml.getName().substring(0, punto) : xml.getName();
        File xsd = new File(xml.getParentFile(), base + ".xsd");
        generarXSDCruce(xsd, md1, md2);

        String raiz = limpiarNombreXml("Cruce_" + md1.getArchivo() + "_" + md2.getArchivo());
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(xml), "UTF-8"));
        RandomAccessFile raf1 = new RandomAccessFile(enc1.getArchivoActual(), "r");
        RandomAccessFile raf2 = new RandomAccessFile(enc2.getArchivoActual(), "r");
        try {
            bw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            bw.write("<" + raiz + " xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:noNamespaceSchemaLocation=\"" + xsd.getName() + "\">\n");

            for (int i = 0; i < paresOffsets.size(); i++) {
                long[] par = paresOffsets.get(i);
                Registro r1 = IORegistros.leerRegistroEnOffset(raf1, par[0], campos1);
                if (!r1.isActivo() || r1.getValores() == null) {
                    continue;
                }

                Registro r2 = null;
                if (par[1] != -1L) {
                    r2 = IORegistros.leerRegistroEnOffset(raf2, par[1], campos2);
                }

                bw.write("  <Registro>\n");

                for (int j = 0; j < campos1.size(); j++) {
                    Object val = r1.getValores().get(j);
                    if (val != null) {
                        String tag = limpiarNombreXml(md1.getArchivo() + "_" + campos1.get(j).getNombre());
                        bw.write("    <" + tag + ">" + escaparXml(val.toString()) + "</" + tag + ">\n");
                    }
                }

                if (r2 != null && r2.isActivo() && r2.getValores() != null) {
                    for (int j = 0; j < campos2.size(); j++) {
                        Object val = r2.getValores().get(j);
                        if (val != null) {
                            String tag = limpiarNombreXml(md2.getArchivo() + "_" + campos2.get(j).getNombre());
                            bw.write("    <" + tag + ">" + escaparXml(val.toString()) + "</" + tag + ">\n");
                        }
                    }
                }

                bw.write("  </Registro>\n");
            }
            bw.write("</" + raiz + ">\n");
        } finally {
            bw.close();
            raf1.close();
            raf2.close();
        }
        validarXml(xml, xsd);
    }

    // genera el .xsd combinado para el cruce (los campos del archivo 2 van con minOccurs=0 por si hay filas sin coincidencia)
    private void generarXSDCruce(File archivoXSD, MetaData md1, MetaData md2) throws Exception {
        String raiz = limpiarNombreXml("Cruce_" + md1.getArchivo() + "_" + md2.getArchivo());
        ArrayList<Campo> campos1 = md1.getCampos();
        ArrayList<Campo> campos2 = md2.getCampos();

        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoXSD), "UTF-8"));
        try {
            bw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            bw.write("<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n");
            bw.write("  <xs:element name=\"" + raiz + "\">\n");
            bw.write("    <xs:complexType>\n");
            bw.write("      <xs:sequence>\n");
            bw.write("        <xs:element name=\"Registro\" minOccurs=\"0\" maxOccurs=\"unbounded\">\n");
            bw.write("          <xs:complexType>\n");
            bw.write("            <xs:sequence>\n");

            for (int i = 0; i < campos1.size(); i++) {
                Campo c = campos1.get(i);
                String nom = limpiarNombreXml(md1.getArchivo() + "_" + c.getNombre());
                String min = (c.isObligatorio() || c.getEsLlave()) ? "1" : "0";
                String tipo = obtenerTipoXsd(c.getTipoDato());
                bw.write("              <xs:element name=\"" + nom + "\" type=\"" + (tipo != null ? tipo : "xs:string") + "\" minOccurs=\"" + min + "\"/>\n");
            }

            for (int i = 0; i < campos2.size(); i++) {
                Campo c = campos2.get(i);
                String nom = limpiarNombreXml(md2.getArchivo() + "_" + c.getNombre());
                String tipo = obtenerTipoXsd(c.getTipoDato());
                bw.write("              <xs:element name=\"" + nom + "\" type=\"" + (tipo != null ? tipo : "xs:string") + "\" minOccurs=\"0\"/>\n");
            }

            bw.write("            </xs:sequence>\n");
            bw.write("          </xs:complexType>\n");
            bw.write("        </xs:element>\n");
            bw.write("      </xs:sequence>\n");
            bw.write("    </xs:complexType>\n");
            bw.write("  </xs:element>\n");
            bw.write("</xs:schema>\n");
        } finally {
            bw.close();
        }
    }

    private String escaparXml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
    
    public void exportarXML(File archivoXML) throws Exception {
        File archivoDatos = ioEncabezado.getArchivoActual();
        MetaData metadata = ioEncabezado.getMetadataActual();
        ArrayList<Campo> campos = metadata.getCampos();

        File xml = archivoXML.getAbsoluteFile();
        String nombreXSD = xml.getName().substring(0, xml.getName().lastIndexOf('.')) + ".xsd";
        File xsd = new File(xml.getParentFile(), nombreXSD);
        generarXSD(xsd, campos);

        String raiz = limpiarNombreXml(metadata.getArchivo());
        BufferedWriter escritor = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(xml), "UTF-8"));
        RandomAccessFile raf = new RandomAccessFile(archivoDatos, "r");
        try {
            escritor.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            escritor.write("<" + raiz + " xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:noNamespaceSchemaLocation=\"" + xsd.getName() + "\">\n");

            long offset = IOEncabezado.TAM_ENCABEZADO;
            long fin = raf.length();

            while (offset < fin) {
                Registro registro = IORegistros.leerRegistroEnOffset(raf, offset, campos);
                if (registro.isActivo() && registro.getValores() != null) {
                    escritor.write("  <Registro>\n");
                    for (int i = 0; i < campos.size(); i++) {
                        Object valor = registro.getValores().get(i);
                        if (valor != null) {
                            String etiqueta = limpiarNombreXml(campos.get(i).getNombre());
                            escritor.write("    <" + etiqueta + ">" + valor + "</" + etiqueta + ">\n");
                        }
                    }
                    escritor.write("  </Registro>\n");
                }
                if (registro.getTamanoBytes() <= 0) {
                    break;
                }
                offset += registro.getTamanoBytes();
            }
            escritor.write("</" + raiz + ">\n");
        } finally {
            escritor.close();
            raf.close();
        }
        validarXml(xml, xsd); // se valida que el xml cumpla el xsd
    }

    public void validarXml(File archivoXml, File archivoXsd) throws Exception {
        Schema esquema = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(archivoXsd);
        Validator validador = esquema.newValidator();
        validador.validate(new StreamSource(archivoXml));
    }

    public void generarXSD(File archivoXSD, ArrayList<Campo> campos) throws Exception {
        MetaData metadata = ioEncabezado.getMetadataActual();
        BufferedWriter escritor = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoXSD), "UTF-8"));
        try {
            escritor.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            escritor.write("<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n");
            escritor.write("  <xs:element name=\"" + limpiarNombreXml(metadata.getArchivo()) + "\">\n");
            escritor.write("    <xs:complexType>\n");
            escritor.write("      <xs:sequence>\n");
            escritor.write("        <xs:element name=\"Registro\" minOccurs=\"0\" maxOccurs=\"unbounded\">\n");
            escritor.write("          <xs:complexType>\n");
            escritor.write("            <xs:sequence>\n");

            for (int i = 0; i < campos.size(); i++) {
                Campo campo = campos.get(i);
                String nombre = limpiarNombreXml(campo.getNombre());
                String minimo = (campo.isObligatorio() || campo.getEsLlave()) ? "1" : "0";
                String tipo = obtenerTipoXsd(campo.getTipoDato());
                if (tipo != null) {
                    escritor.write("              <xs:element name=\"" + nombre + "\" type=\"" + tipo + "\" minOccurs=\"" + minimo + "\"/>\n");
                } else {
                    escritor.write("              <xs:element name=\"" + nombre + "\" type=\"xs:string\" minOccurs=\"" + minimo + "\"/>\n");
                }
            }

            escritor.write("            </xs:sequence>\n");
            escritor.write("          </xs:complexType>\n");
            escritor.write("        </xs:element>\n");
            escritor.write("      </xs:sequence>\n");
            escritor.write("    </xs:complexType>\n");

            if (metadata.isLlaveEstablecida()) {
                String llavePrimaria = limpiarNombreXml(campos.get(0).getNombre());
                escritor.write("    <xs:key name=\"pk_" + llavePrimaria + "\">\n");
                escritor.write("      <xs:selector xpath=\"Registro\"/>\n");
                escritor.write("      <xs:field xpath=\"" + llavePrimaria + "\"/>\n");
                escritor.write("    </xs:key>\n");
            }

            escritor.write("  </xs:element>\n");
            escritor.write("</xs:schema>\n");
        } finally {
            escritor.close();
        }
    }

    private String obtenerTipoXsd(TipoDato tipo) {
        if (tipo == TipoDato.ENTERO) {
            return "xs:int";
        } else if (tipo == TipoDato.DECIMAL) {
            return "xs:decimal";
        } else if (tipo == TipoDato.BOOLEANO) {
            return "xs:boolean";
        } else if (tipo == TipoDato.FECHA) {
            return "xs:date";
        }
        return null;
    }

    private String limpiarNombreXml(String nombre) {
        if (nombre == null || nombre.equals("")) {
            return "_";
        }
        String limpio = nombre.replace(" ", "_");
        if (!Character.isLetter(limpio.charAt(0)) && limpio.charAt(0) != '_') {
            limpio = "_" + limpio;
        }
        return limpio;
    }

    public void exportarJson(File archivoDestino) throws Exception {
        File archivoDatos = ioEncabezado.getArchivoActual();
        MetaData metadata = ioEncabezado.getMetadataActual();
        ArrayList<Campo> campos = metadata.getCampos();

        BufferedWriter escritor = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoDestino), "UTF-8"));
        RandomAccessFile raf = new RandomAccessFile(archivoDatos, "r");
        try {
            escritor.write("{\n");
            String llavePrimaria = metadata.isLlaveEstablecida() ? campos.get(0).getNombre() : "";
            escritor.write("  \"llavePrimaria\": \"" + llavePrimaria + "\",\n");
            escritor.write("  \"llavesForaneas\": [],\n");
            escritor.write("  \"registros\": [");

            long offset = IOEncabezado.TAM_ENCABEZADO;
            long fin = raf.length();
            boolean primero = true;

            while (offset < fin) {
                Registro registro = IORegistros.leerRegistroEnOffset(raf, offset, campos);
                if (registro.isActivo() && registro.getValores() != null) {
                    if (!primero) {
                        escritor.write(",");
                    }
                    escritor.write("\n    {\n");
                    for (int i = 0; i < campos.size(); i++) {
                        Campo campo = campos.get(i);
                        Object valor = registro.getValores().get(i);
                        escritor.write("      \"" + campo.getNombre() + "\": " + valorAJson(campo.getTipoDato(), valor));
                        if (i < campos.size() - 1) {
                            escritor.write(",");
                        }
                        escritor.write("\n");
                    }
                    escritor.write("    }");
                    primero = false;
                }
                if (registro.getTamanoBytes() <= 0) {
                    break;
                }
                offset += registro.getTamanoBytes();
            }
            escritor.write(primero ? "]\n}\n" : "\n  ]\n}\n");
        } finally {
            escritor.close();
            raf.close();
        }
    }

    private String valorAJson(TipoDato tipo, Object valor) {
        if (valor == null) {
            return "null";
        }
        if (tipo == TipoDato.ENTERO || tipo == TipoDato.DECIMAL || tipo == TipoDato.BOOLEANO) {
            return valor.toString();
        }
        String texto = valor.toString().replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + texto + "\"";
    }

    public String importarJson(File archivoJson) throws Exception {
        MetaData metadata = ioEncabezado.getMetadataActual();
        int insertados = 0;
        int errores = 0;
        String llavePrimariaJson = "";

        BufferedReader lector = new BufferedReader(new InputStreamReader(new FileInputStream(archivoJson), "UTF-8"));
        RandomAccessFile raf = null;
        try {
            boolean enRegistros = false;
            boolean enObjeto = false;
            boolean esquemaListo = false;
            ArrayList<String> nombresObjeto = new ArrayList<>();
            ArrayList<String> valoresObjeto = new ArrayList<>();
            ArrayList<Boolean> comillasObjeto = new ArrayList<>();

            String linea;
            while ((linea = lector.readLine()) != null) {
                String lineaLimpia = linea.trim();
                if (!enRegistros) {
                    if (lineaLimpia.contains("\"llavePrimaria\"") && lineaLimpia.contains(":")) {
                        int posicionDosPuntos = lineaLimpia.indexOf(":");
                        String textoLlave = lineaLimpia.substring(posicionDosPuntos + 1).trim();
                        if (textoLlave.endsWith(",")) {
                            textoLlave = textoLlave.substring(0, textoLlave.length() - 1).trim();
                        }
                        llavePrimariaJson = textoLlave.replace("\"", "").trim();
                    }
                    if (lineaLimpia.contains("\"registros\"") || lineaLimpia.equals("[")) {
                        enRegistros = true;
                    }
                    continue;
                }
                if (lineaLimpia.startsWith("]")) {
                    break;
                }
                if (lineaLimpia.equals("{")) {
                    nombresObjeto.clear();
                    valoresObjeto.clear();
                    comillasObjeto.clear();
                    enObjeto = true;
                    continue;
                }
                if (lineaLimpia.startsWith("}") && enObjeto) {
                    enObjeto = false;
                    // si esta vacio crea los campos, y si ya tiene campos revisa que coincidan
                    if (!esquemaListo) {
                        if (metadata.getCampos().isEmpty()) {
                            int posicionPrimaria = buscarPosicionNombre(nombresObjeto, llavePrimariaJson);
                            if (posicionPrimaria == -1 && !nombresObjeto.isEmpty()) {
                                posicionPrimaria = 0;
                            }
                            for (int i = 0; i < nombresObjeto.size(); i++) {
                                String nombreCampo = nombresObjeto.get(i);
                                TipoDato tipo = deducirTipoJson(valoresObjeto.get(i), comillasObjeto.get(i));
                                int longitudTexto = (tipo == TipoDato.TEXTO) ? 250 : 0;
                                boolean esLlave = (i == posicionPrimaria);
                                ioEncabezado.crearCampo(nombreCampo, tipo, longitudTexto, esLlave, "", esLlave, null);
                            }
                        } else if (!coincidenCampos(metadata, nombresObjeto, llavePrimariaJson)) {
                            throw new Exception("El archivo ya tiene campos, importe JSON a un archivo vacio");
                        }
                        raf = new RandomAccessFile(ioEncabezado.getArchivoActual(), "rw");
                        esquemaListo = true;
                    }

                    ArrayList<Campo> campos = metadata.getCampos();
                    ArrayList<String> fila = new ArrayList<>();
                    boolean tieneBarra = false;
                    for (int i = 0; i < campos.size(); i++) {
                        int posicion = buscarPosicionNombre(nombresObjeto, campos.get(i).getNombre());
                        String valor = (posicion >= 0) ? valoresObjeto.get(posicion) : "";
                        if (valor.contains("|")) {
                            tieneBarra = true;
                        }
                        fila.add(valor);
                    }
                    if (tieneBarra || nombresObjeto.size() != campos.size()) {
                        errores++;
                        continue;
                    }
                    try {
                        ioRegistros.insertarRegistroEnArchivo(fila, raf);
                        insertados++;
                    } catch (Exception ex) {
                        errores++;
                    }
                    continue;
                }

                if (enObjeto && lineaLimpia.contains(":")) {
                    int posicion = lineaLimpia.indexOf(":");
                    String nombre = lineaLimpia.substring(0, posicion).replace("\"", "").trim();
                    String valor = lineaLimpia.substring(posicion + 1).trim();
                    if (valor.endsWith(",")) {
                        valor = valor.substring(0, valor.length() - 1).trim();
                    }
                    boolean tieneComillas = false;
                    if (valor.equals("null")) {
                        valor = "";
                    } else if (valor.startsWith("\"") && valor.endsWith("\"") && valor.length() >= 2) {
                        tieneComillas = true;
                        valor = valor.substring(1, valor.length() - 1).replace("\\\"", "\"").replace("\\\\", "\\");
                    }
                    nombresObjeto.add(nombre);
                    valoresObjeto.add(valor);
                    comillasObjeto.add(tieneComillas);
                }
            }
        } finally {
            if (raf != null) {
                raf.close();
            }
            lector.close();
        }
        return "Registros cargados: " + insertados + "\nCon error o repetidos: " + errores;
    }

    private boolean coincidenCampos(MetaData metadata, ArrayList<String> nombresJson, String llavePrimariaJson) {
        ArrayList<Campo> campos = metadata.getCampos();
        if (nombresJson.size() != campos.size()) {
            return false;
        }
        if (!llavePrimariaJson.equals("") && metadata.isLlaveEstablecida()) {
            if (!campos.get(0).getNombre().equalsIgnoreCase(llavePrimariaJson)) {
                return false;
            }
        }
        for (int i = 0; i < campos.size(); i++) {
            if (buscarPosicionNombre(nombresJson, campos.get(i).getNombre()) == -1) {
                return false;
            }
        }
        return true;
    }

    private TipoDato deducirTipoJson(String valor, boolean tieneComillas) {
        if (!tieneComillas) {
            if (valor.equalsIgnoreCase("true") || valor.equalsIgnoreCase("false")) {
                return TipoDato.BOOLEANO;
            }
            if (!valor.contains(".")) {
                try {
                    Integer.parseInt(valor);
                    return TipoDato.ENTERO;
                } catch (NumberFormatException ex) {
                }
            }
            try {
                Double.parseDouble(valor);
                return TipoDato.DECIMAL;
            } catch (NumberFormatException ex) {
            }
            return TipoDato.TEXTO;
        }
        if (esFechaSimple(valor)) {
            return TipoDato.FECHA;
        }
        return TipoDato.TEXTO;
    }

    private boolean esFechaSimple(String texto) {
        if (texto == null || texto.length() != 10 || texto.charAt(4) != '-' || texto.charAt(7) != '-') {
            return false;
        }
        for (int i = 0; i < 10; i++) {
            if (i != 4 && i != 7 && !Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private int buscarPosicionNombre(ArrayList<String> lista, String buscado) {
        if (buscado == null || buscado.equals("")) {
            return -1;
        }
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).equalsIgnoreCase(buscado)) {
                return i;
            }
        }
        return -1;
    }
}
