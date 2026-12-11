package edu.unitec.minidbms.storage;

import edu.unitec.minidbms.availlist.AvailList;
import edu.unitec.minidbms.availlist.HuecoAvailList;
import edu.unitec.minidbms.modelo.Campo;
import edu.unitec.minidbms.modelo.MetaData;
import edu.unitec.minidbms.modelo.Registro;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class IORegistros {

    // Estructura de cada registro: 
    //           4B para tamTotal ; 1B si activo ; 4B para tamTexto ; bytes para campos ; relleno ; 4B para tamTotal (para poder moverse hacia atrás para fusionar huecos)
    public static final char DELIMITADOR = '|';
    public static final int BYTES_TAM_TOTAL = 4;
    public static final int BYTES_ACTIVO = 1;
    public static final int BYTES_TAM_TEXTO = 4;
    public static final int BYTES_FINALES_TAM_TOTAL = 4;
    public static final int BYTES_ESTRUCTURA_RESGISTRO = BYTES_TAM_TOTAL + BYTES_ACTIVO + BYTES_TAM_TEXTO + BYTES_FINALES_TAM_TOTAL;

    private IOEncabezado ioEncabezado;
    private AvailList gestorAvailList;

    public IORegistros(IOEncabezado ioEncabezado) {
        this.ioEncabezado = ioEncabezado;
        this.gestorAvailList = new AvailList();
    }

    // recibe del boton, serializa las entradas y las guarda. valida que la llave primaria no se repita y guarda en disco.
    public Registro insertarRegistro(ArrayList<String> entradas) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();
        ArrayList<Campo> campos = md.getCampos();

        ArrayList<Object> valores = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            valores.add(IOEncabezado.serializarCampoDeRegistro(campos.get(i), entradas.get(i)));
        }

        Registro insertado; // se inicializa vacio por el offset:
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            if (md.isLlaveEstablecida() && md.getRegistrosActivos() > 0) {
                validarLlavePrimariaUnica(raf, campos, valores.get(0));
            }

            byte[] bytesContenido = serializarDatos(campos, valores);
            int tamNatural = BYTES_ESTRUCTURA_RESGISTRO + bytesContenido.length;
            HuecoAvailList espacio = gestorAvailList.reservarEspacio(raf, md, tamNatural);
            byte[] bloqueActivo = bloqueDatosEnBytes(bytesContenido, espacio.getTamano());

            raf.seek(espacio.getOffset());
            raf.write(bloqueActivo);

            md.setRegistrosActivos(md.getRegistrosActivos() + 1);
            insertado = new Registro(espacio.getOffset(), espacio.getTamano(), true, valores);
        }

        ioEncabezado.setModificado(true);
        return insertado;
    }

    public Registro borrarRegistro(long offset) throws Exception{
        MetaData md = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            raf.seek(offset);
            int longitud = raf.readInt();
            boolean activo = raf.readBoolean();
            if(activo){
                Registro eliminado = leerRegistroEnOffset(raf,offset,md.getCampos());
                
                gestorAvailList.liberarEspacio(raf, md, offset, longitud);
                md.setRegistrosActivos(md.getRegistrosActivos() - 1);
                
                ioEncabezado.setModificado(true);
                
                eliminado.setActivo(false);
                
                return eliminado;
                
            }
            else{
                throw new Exception("El registro ya esta eliminado");
            }
        }
    }
    
    public Registro modificarRegistro(long offset, ArrayList<String> nuevas){
        return null;
    }
    
    public static byte[] serializarDatos(ArrayList<Campo> campos, ArrayList<Object> valores) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.size(); i++) {
            if (i > 0) {
                sb.append(DELIMITADOR);
            }
            Object valor = valores.get(i);
            if (valor != null) {
                sb.append(valor.toString());
            }
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public static byte[] bloqueDatosEnBytes(byte[] bytesContenido, int tamanoBloqueFinal) {
        ByteBuffer buffer = ByteBuffer.allocate(tamanoBloqueFinal);
        buffer.putInt(tamanoBloqueFinal);
        buffer.put((byte) 1);
        buffer.putInt(bytesContenido.length);
        buffer.put(bytesContenido);
        buffer.position(tamanoBloqueFinal - BYTES_FINALES_TAM_TOTAL);
        buffer.putInt(tamanoBloqueFinal);
        return buffer.array();
    }

    public static Registro leerRegistroEnOffset(RandomAccessFile raf, long offset, ArrayList<Campo> campos) throws Exception {
        raf.seek(offset);
        // por la esctructura de registros..
        int longitudTotal = raf.readInt();
        boolean activo = raf.readBoolean();

        if (!activo) {
            return new Registro(offset, longitudTotal, false, null);
        }

        int longitudContenido = raf.readInt();
        byte[] contenidoEnBytes = new byte[longitudContenido];
        raf.readFully(contenidoEnBytes); // != de readbyte, evita validaciones

        ArrayList<Object> valores = deserializarCampos(contenidoEnBytes, campos);
        return new Registro(offset, longitudTotal, true, valores);
    }

    public static ArrayList<Object> deserializarCampos(byte[] contenidoEnBytes, ArrayList<Campo> campos) {
        String linea = new String(contenidoEnBytes, StandardCharsets.UTF_8); // byte[] a str de una vez
        String[] partes = linea.split("\\|", -1);

        ArrayList<Object> valores = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            String valorActual = (i < partes.length) ? partes[i] : "";
            if (valorActual.isEmpty()) {
                valores.add(null);
                continue;
            }
            switch (campos.get(i).getTipoDato()) {
                case ENTERO:
                    valores.add(Integer.valueOf(valorActual));
                    break;
                case DECIMAL:
                    valores.add(Double.valueOf(valorActual));
                    break;
                case BOOLEANO:
                    valores.add(Boolean.valueOf(valorActual));
                    break;
                default: // fecha, texto y enum se guardan como str.
                    valores.add(valorActual);
                    break;
            }
        }
        return valores;
    }

    public AvailList getGestorAvailList() {
        return gestorAvailList;
    }

    private void validarLlavePrimariaUnica(RandomAccessFile raf, ArrayList<Campo> campos, Object nuevaLlave) throws Exception {
        Campo campoLlavePrimaria = campos.get(0);
        long offset = IOEncabezado.TAM_ENCABEZADO;
        long longitudArchivo = raf.length();

        while (offset < longitudArchivo) {
            Registro actual = leerRegistroEnOffset(raf, offset, campos);
            if (actual.isActivo() && actual.getValores() != null) {
                if (IOEncabezado.sonLlavesIguales(campoLlavePrimaria.getTipoDato(), nuevaLlave, actual.getValores().get(0))) {
                    throw new Exception("La llave primaria ya existe");
                }
            }
            offset += actual.getTamanoBytes();
        }
    }
}
