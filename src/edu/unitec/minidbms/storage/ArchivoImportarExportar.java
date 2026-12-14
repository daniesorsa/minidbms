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

    // exporta los registros activos a un archivo .xml y crea tambien su .xsd
    public void exportarXML(File archivoXML) throws Exception {
        File archivoDatos = ioEncabezado.getArchivoActual();
        MetaData md = ioEncabezado.getMetadataActual();
        ArrayList<Campo> campos = md.getCampos();

        File xml = archivoXML.getAbsoluteFile();
        // cambiamos .xml por .xsd para el esquema
        String nombreXSD = xml.getName().substring(0, xml.getName().lastIndexOf('.')) + ".xsd";
        File xsd = new File(xml.getParentFile(), nombreXSD);
        generarXSD(xsd, campos);

        String raiz = limpiarNombreXml(md.getArchivo());
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(xml), "UTF-8"));
        RandomAccessFile raf = new RandomAccessFile(archivoDatos, "r");
        try {
            bw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            bw.write("<" + raiz + " xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:noNamespaceSchemaLocation=\"" + xsd.getName() + "\">\n");

            long offset = IOEncabezado.TAM_ENCABEZADO;
            long fin = raf.length();

            while (offset < fin) {
                Registro reg = IORegistros.leerRegistroEnOffset(raf, offset, campos);
                if (reg.isActivo() && reg.getValores() != null) {
                    bw.write("  <Registro>\n");
                    for (int i = 0; i < campos.size(); i++) {
                        Object val = reg.getValores().get(i);
                        if (val != null) {
                            String tag = limpiarNombreXml(campos.get(i).getNombre());
                            bw.write("    <" + tag + ">" + val + "</" + tag + ">\n");
                        }
                    }
                    bw.write("  </Registro>\n");
                }
                if (reg.getTamanoBytes() <= 0) {
                    break;
                }
                offset += reg.getTamanoBytes();
            }
            bw.write("</" + raiz + ">\n");
        } finally {
            bw.close();
            raf.close();
        }
        validarXml(xml, xsd); // revisamos que el xml cumpla el xsd
    }

    public void validarXml(File archivoXml, File archivoXsd) throws Exception {
        Schema esquema = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(archivoXsd);
        Validator validador = esquema.newValidator();
        validador.validate(new StreamSource(archivoXml));
    }

    // escribe el archivo .xsd segun los campos de la metadata
    public void generarXSD(File archivoXSD, ArrayList<Campo> campos) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoXSD), "UTF-8"));
        try {
            bw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            bw.write("<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n");
            bw.write("  <xs:element name=\"" + limpiarNombreXml(md.getArchivo()) + "\">\n");
            bw.write("    <xs:complexType>\n");
            bw.write("      <xs:sequence>\n");
            bw.write("        <xs:element name=\"Registro\" minOccurs=\"0\" maxOccurs=\"unbounded\">\n");
            bw.write("          <xs:complexType>\n");
            bw.write("            <xs:sequence>\n");

            for (int i = 0; i < campos.size(); i++) {
                Campo c = campos.get(i);
                String nom = limpiarNombreXml(c.getNombre());
                String min = (c.isObligatorio() || c.getEsLlave()) ? "1" : "0";
                String tipo = obtenerTipoXsd(c.getTipoDato());
                if (tipo != null) {
                    bw.write("              <xs:element name=\"" + nom + "\" type=\"" + tipo + "\" minOccurs=\"" + min + "\"/>\n");
                } else {
                    bw.write("              <xs:element name=\"" + nom + "\" type=\"xs:string\" minOccurs=\"" + min + "\"/>\n");
                }
            }

            bw.write("            </xs:sequence>\n");
            bw.write("          </xs:complexType>\n");
            bw.write("        </xs:element>\n");
            bw.write("      </xs:sequence>\n");
            bw.write("    </xs:complexType>\n");

            if (md.isLlaveEstablecida()) {
                String pk = limpiarNombreXml(campos.get(0).getNombre());
                bw.write("    <xs:key name=\"pk_" + pk + "\">\n");
                bw.write("      <xs:selector xpath=\"Registro\"/>\n");
                bw.write("      <xs:field xpath=\"" + pk + "\"/>\n");
                bw.write("    </xs:key>\n");
            }

            bw.write("  </xs:element>\n");
            bw.write("</xs:schema>\n");
        } finally {
            bw.close();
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

    // exporta los registros activos leyendo uno por uno del archivo .dat hacia el .json
    public void exportarJson(File archivoDestino) throws Exception {
        File archivoDatos = ioEncabezado.getArchivoActual();
        MetaData md = ioEncabezado.getMetadataActual();
        ArrayList<Campo> campos = md.getCampos();

        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoDestino), "UTF-8"));
        RandomAccessFile raf = new RandomAccessFile(archivoDatos, "r");
        try {
            bw.write("{\n");
            String pk = md.isLlaveEstablecida() ? campos.get(0).getNombre() : "";
            bw.write("  \"llavePrimaria\": \"" + pk + "\",\n");
            bw.write("  \"llavesForaneas\": [],\n");
            bw.write("  \"registros\": [");

            long offset = IOEncabezado.TAM_ENCABEZADO;
            long fin = raf.length();
            boolean primero = true;

            while (offset < fin) {
                Registro reg = IORegistros.leerRegistroEnOffset(raf, offset, campos);
                if (reg.isActivo() && reg.getValores() != null) {
                    if (!primero) {
                        bw.write(",");
                    }
                    bw.write("\n    {\n");
                    for (int i = 0; i < campos.size(); i++) {
                        Campo c = campos.get(i);
                        Object v = reg.getValores().get(i);
                        bw.write("      \"" + c.getNombre() + "\": " + valorAJson(c.getTipoDato(), v));
                        if (i < campos.size() - 1) {
                            bw.write(",");
                        }
                        bw.write("\n");
                    }
                    bw.write("    }");
                    primero = false;
                }
                if (reg.getTamanoBytes() <= 0) {
                    break;
                }
                offset += reg.getTamanoBytes();
            }
            bw.write(primero ? "]\n}\n" : "\n  ]\n}\n");
        } finally {
            bw.close();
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
        String txt = valor.toString().replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + txt + "\"";
    }

    // carga registros leyendo linea por linea un archivo .csv
    public String importarCsv(File archivoCsv) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        ArrayList<Campo> campos = md.getCampos();
        int insertados = 0;
        int errores = 0;

        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(archivoCsv), "UTF-8"));
        try {
            String encabezado = br.readLine();
            if (encabezado == null) {
                throw new Exception("El CSV esta vacio");
            }
            String[] cols = encabezado.replace("\uFEFF", "").split(",", -1);
            if (cols.length != campos.size()) {
                throw new Exception("La cantidad de columnas del CSV no coincide con el archivo");
            }
            for (int i = 0; i < campos.size(); i++) {
                if (!cols[i].replace("\"", "").trim().equalsIgnoreCase(campos.get(i).getNombre())) {
                    throw new Exception("Los nombres de columnas del CSV no coinciden");
                }
            }

            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().equals("")) {
                    continue;
                }
                String[] partes = linea.split(",", -1);
                if (partes.length != campos.size() || linea.contains("|")) {
                    errores++;
                    continue;
                }
                ArrayList<String> fila = new ArrayList<>();
                for (int i = 0; i < partes.length; i++) {
                    fila.add(partes[i].replace("\"", "").trim());
                }
                try {
                    ioRegistros.insertarRegistro(fila);
                    insertados++;
                } catch (Exception ex) {
                    errores++;
                }
            }
        } finally {
            br.close();
        }
        return "Registros cargados: " + insertados + "\nCon error o repetidos: " + errores;
    }

    // lee un archivo .json linea por linea y mete cada objeto como registro
    public String importarJson(File archivoJson) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        ArrayList<Campo> campos = md.getCampos();
        int insertados = 0;
        int errores = 0;

        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(archivoJson), "UTF-8"));
        try {
            boolean enRegistros = false;
            boolean enObjeto = false;
            boolean revisado = false;
            ArrayList<String> nombresObj = new ArrayList<>();
            ArrayList<String> valoresObj = new ArrayList<>();

            String linea;
            while ((linea = br.readLine()) != null) {
                String lin = linea.trim();
                if (!enRegistros) {
                    if (lin.contains("\"registros\"") || lin.equals("[")) {
                        enRegistros = true; // empezamos a leer el arreglo de registros
                    }
                    continue;
                }
                if (lin.startsWith("]")) {
                    break;
                }
                if (lin.equals("{")) {
                    nombresObj.clear();
                    valoresObj.clear();
                    enObjeto = true;
                    continue;
                }
                if (lin.startsWith("}") && enObjeto) {
                    enObjeto = false;
                    // verificamos que el json tenga los mismos campos de nuestra tabla
                    if (!revisado) {
                        if (nombresObj.size() != campos.size()) {
                            throw new Exception("La cantidad de campos del JSON no coincide");
                        }
                        for (int i = 0; i < campos.size(); i++) {
                            if (buscarPosNombre(nombresObj, campos.get(i).getNombre()) == -1) {
                                throw new Exception("Falta el campo " + campos.get(i).getNombre() + " en el JSON");
                            }
                        }
                        revisado = true;
                    }

                    ArrayList<String> fila = new ArrayList<>();
                    boolean tieneBarra = false;
                    for (int i = 0; i < campos.size(); i++) {
                        int p = buscarPosNombre(nombresObj, campos.get(i).getNombre());
                        String v = (p >= 0) ? valoresObj.get(p) : "";
                        if (v.contains("|")) {
                            tieneBarra = true;
                        }
                        fila.add(v);
                    }
                    if (tieneBarra || nombresObj.size() != campos.size()) {
                        errores++;
                        continue;
                    }
                    try {
                        ioRegistros.insertarRegistro(fila);
                        insertados++;
                    } catch (Exception ex) {
                        errores++;
                    }
                    continue;
                }

                // sacamos el nombre del campo y su valor separados por :
                if (enObjeto && lin.contains(":")) {
                    int pos = lin.indexOf(":");
                    String nom = lin.substring(0, pos).replace("\"", "").trim();
                    String val = lin.substring(pos + 1).trim();
                    if (val.endsWith(",")) {
                        val = val.substring(0, val.length() - 1).trim();
                    }
                    if (val.equals("null")) {
                        val = "";
                    } else if (val.startsWith("\"") && val.endsWith("\"") && val.length() >= 2) {
                        val = val.substring(1, val.length() - 1).replace("\\\"", "\"").replace("\\\\", "\\");
                    }
                    nombresObj.add(nom);
                    valoresObj.add(val);
                }
            }
        } finally {
            br.close();
        }
        return "Registros cargados: " + insertados + "\nCon error o repetidos: " + errores;
    }

    private int buscarPosNombre(ArrayList<String> lista, String buscado) {
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).equalsIgnoreCase(buscado)) {
                return i;
            }
        }
        return -1;
    }
}
