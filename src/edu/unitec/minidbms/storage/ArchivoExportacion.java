package edu.unitec.minidbms.storage;

import edu.unitec.minidbms.modelo.Campo;
import edu.unitec.minidbms.modelo.LlaveForanea;
import edu.unitec.minidbms.modelo.MetaData;
import edu.unitec.minidbms.modelo.Registro;
import edu.unitec.minidbms.modelo.TipoDato;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class ArchivoExportacion {

    private IOEncabezado ioEncabezado;

    public ArchivoExportacion(IOEncabezado ioEncabezado) {
        this.ioEncabezado = ioEncabezado;
    }

    public void exportarJson(File archivoDestino) throws Exception {
        File archivoDatos = ioEncabezado.getArchivoActual();
        MetaData md = ioEncabezado.getMetadataActual();
        ArrayList<Campo> campos = md.getCampos();

        try (BufferedWriter bf = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoDestino), StandardCharsets.UTF_8));
             RandomAccessFile raf = new RandomAccessFile(archivoDatos, "r")) {

            bf.write("{\n");
            bf.write("  \"llavePrimaria\": \"" + campos.get(0).getNombre() + "\",\n");

            ArrayList<LlaveForanea> foraneas = md.getLlavesForaneas();
            if (foraneas.isEmpty()) {
                bf.write("  \"llavesForaneas\": [],\n");
            } else {
                bf.write("  \"llavesForaneas\": [\n");
                for (int i = 0; i < foraneas.size(); i++) {
                    LlaveForanea llaveForanea = foraneas.get(i);
                    bf.write("    {\n");
                    bf.write("      \"campoLocal\": \"" + llaveForanea.getCampoLocal() + "\",\n");
                    bf.write("      \"archivoReferencia\": \"" + llaveForanea.getArchivoDeReferencia() + "\",\n");
                    bf.write("      \"campoReferencia\": \"" + llaveForanea.getCampoDeReferencia() + "\"\n");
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
                if (registroActual.isActivo()) {
                    if (!primero) {
                        bf.write(",");
                    }
                    bf.write("\n    {\n");
                    ArrayList<Object> valores = registroActual.getValores();
                    for (int i = 0; i < campos.size(); i++) {
                        Campo campo = campos.get(i);
                        bf.write("      \"" + campo.getNombre() + "\": " + formatoJson(campo.getTipoDato(), valores.get(i)));
                        if (i < campos.size() - 1) {
                            bf.write(",");
                        }
                        bf.write("\n");
                    }
                    bf.write("    }");
                    primero = false;
                }
                offset += registroActual.getTamanoBytes();
            }

            bf.write(!primero ? "\n  ]\n}\n" : "]\n}\n");
        }
    }

    private String formatoJson(TipoDato tipo, Object valor) {
        if (valor == null) {
            return "null";
        }
        if (tipo == TipoDato.ENTERO || tipo == TipoDato.DECIMAL || tipo == TipoDato.BOOLEANO) {
            return valor.toString();
        }
        return "\"" + valor.toString()+ "\""; // si el texto tiene comas o '\' falla el json
    }
}
