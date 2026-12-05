package edu.unitec.minidbms.storage;

import edu.unitec.minidbms.modelo.*;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class IOEncabezado {

    public static final int NUMERO = 1;
    public static final int VERSION = 2;
    public static final int TAM_ENCABEZADO = 102400;

    private MetaData md;
    private File archivoOriginal;
    private File archivoActual;
    private boolean modificado;

    public IOEncabezado() {
        this.md = null;
        this.archivoOriginal = null;
        this.archivoActual = null;
        this.modificado = false;
    }

    public static int diasEnMes(int mes, int anio) {
        if (mes == 2) {
            return (anio % 4 == 0) ? 29 : 28;
        }
        if (mes == 4 || mes == 6 || mes == 9 || mes == 11) {
            return 30;
        }
        return 31;
    }

    // serializar (convertir de data primitiva a objetos) de texto a objeto
    public static Object serializarCampoDeRegistro(Campo campo, String textoCrudo) throws Exception {
        boolean vacio = (textoCrudo == null || textoCrudo.trim().isEmpty());
        if (vacio) {
            if (campo.getEsLlave()) {
                throw new Exception("La llave primaria '" + campo.getNombre() + "' no puede estar vacía.");
            } else if (campo.getValorPred() != null && !campo.getValorPred().trim().isEmpty()) {
                textoCrudo = campo.getValorPred();
            } else if (campo.isObligatorio()) {
                throw new Exception("El campo '" + campo.getNombre() + "' es obligatorio.");
            } else {
                return null;
            }
        }

        String salida = textoCrudo.trim();
        
        switch (campo.getTipoDato()) {
            case ENTERO:
                return Integer.valueOf(salida);
            case DECIMAL:
                return Double.valueOf(salida);
            case BOOLEANO:
                return Boolean.valueOf(salida);
            case FECHA:
                return salida;
            case TEXTO:
                if (textoCrudo.length() > campo.getLongitudMax()) {
                    throw new Exception("El campo '" + campo.getNombre() + "' excede el máximo de " + campo.getLongitudMax() + " caracteres.");
                }
                return textoCrudo;
            case ENUM:
                for (String enumActual : campo.getValoresEnum()) {
                    if (enumActual.equalsIgnoreCase(salida)) {
                        return enumActual;
                    }
                }
                throw new Exception("El valor de '" + campo.getNombre() + "' debe estar en: " + campo.getValoresEnum());
            default:
                return salida;
        }
    }

    public static boolean sonLlavesIguales(TipoDato tipo, Object a, Object b) {
        if (a == null || b == null) {
            return a == b;
        }
        if (tipo == TipoDato.DECIMAL && a instanceof Number && b instanceof Number) {
            return Double.compare(((Number) a).doubleValue(), ((Number) b).doubleValue()) == 0;
        }
        if (tipo == TipoDato.ENTERO && a instanceof Number && b instanceof Number) {
            return ((Number) a).intValue() == ((Number) b).intValue();
        }
        return a.toString().equals(b.toString());
    }

    private File crearRutaTemporal(File original) {
        String nombre = original.getName();
        if (nombre.toLowerCase().endsWith(".dat")) {
            nombre = nombre.substring(0, nombre.length() - 4) + "_temp.dat";
        } else {
            nombre = nombre + "_temp.dat";
        }
        File temp = new File(original.getParentFile(), nombre);
        temp.deleteOnExit();
        return temp;
    }

    public void crearArchivo(File archivo, String nombreTabla, PoliticaDeReutilizacion politica) throws Exception {
        this.md = new MetaData(nombreTabla, politica);
        this.archivoOriginal = archivo;
        this.archivoActual = crearRutaTemporal(archivo);
        try (RandomAccessFile raf = new RandomAccessFile(this.archivoActual, "rw")) {
            raf.setLength(TAM_ENCABEZADO);
        }
        guardarArchivo();
    }

    public void abrirArchivo(File archivo) throws Exception {
        if (!archivo.exists() || archivo.length() < TAM_ENCABEZADO) {
            throw new Exception("El archivo seleccionado no existe, está vacío o está incompleto.");
        }
        try (DataInputStream dis = new DataInputStream(new FileInputStream(archivo))) {
            int numeroLeido = dis.readInt();
            int versionLeida = dis.readInt();
            int tamEncabezadoLeido = dis.readInt();

            if (numeroLeido != NUMERO || versionLeida != VERSION || tamEncabezadoLeido != TAM_ENCABEZADO) {
                throw new Exception("Formato o versión de archivo incompatible.");
            }

            String nombreTabla = dis.readUTF();
            boolean llaveEst = dis.readBoolean();
            long cabeza = dis.readLong();
            PoliticaDeReutilizacion politica = PoliticaDeReutilizacion.values()[dis.readInt()];
            int tamMinimoHueco = dis.readInt();
            long regActivos = dis.readLong();
            long regEliminados = dis.readLong();
            long bytesLibres = dis.readLong();

            MetaData nuevaMd = new MetaData(nombreTabla, politica);
            nuevaMd.setLlaveEstablecida(llaveEst);
            nuevaMd.setCabeza(cabeza);
            nuevaMd.setTamMinimoHueco(tamMinimoHueco);
            nuevaMd.setRegistrosActivos(regActivos);
            nuevaMd.setRegistrosEliminados(regEliminados);
            nuevaMd.setBytesLibres(bytesLibres);

            int cantCampos = dis.readInt();
            for (int i = 0; i < cantCampos; i++) {
                String nombreCampo = dis.readUTF();
                TipoDato tipo = TipoDato.values()[dis.readInt()];
                int longMax = dis.readInt();
                boolean oblig = dis.readBoolean();
                String valPred = dis.readUTF();
                boolean esLlave = dis.readBoolean();
                ArrayList<String> valoresEnum = new ArrayList<>();
                if (tipo == TipoDato.ENUM) {
                    int cantValores = dis.readInt();
                    for (int j = 0; j < cantValores; j++) {
                        valoresEnum.add(dis.readUTF());
                    }
                }

                nuevaMd.getCampos().add(new Campo(nombreCampo, tipo, longMax, oblig, valPred, esLlave, valoresEnum));
            }

            int cantIndices = dis.readInt();
            for (int i = 0; i < cantIndices; i++) {
                String campoIdx = dis.readUTF();
                int orden = dis.readInt();
                boolean unico = dis.readBoolean();
                String archIdx = dis.readUTF();

                nuevaMd.getIndices().add(new IndiceDefinido(campoIdx, orden, unico, archIdx));
            }

            int cantForaneas = dis.readInt();
            for (int i = 0; i < cantForaneas; i++) {
                String campoLocal = dis.readUTF();
                String archRef = dis.readUTF();
                String campoRef = dis.readUTF();

                nuevaMd.getLlavesForaneas().add(new LlaveForanea(campoLocal, archRef, campoRef));
            }

            this.md = nuevaMd;
            this.archivoOriginal = archivo;
            this.archivoActual = crearRutaTemporal(archivo);
            Files.copy(this.archivoOriginal.toPath(), this.archivoActual.toPath(), StandardCopyOption.REPLACE_EXISTING);
            this.modificado = false;
        } catch (Exception e) {
            throw new Exception("El archivo está dañado o tiene un formato inválido: " + e.getMessage());
        }
    }

    public void guardarArchivo() throws Exception {
        if (this.archivoActual == null || this.archivoOriginal == null || this.md == null) {
            throw new Exception("No hay archivos abiertos");
        }
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(buffer);

        dos.writeInt(NUMERO);
        dos.writeInt(VERSION);
        dos.writeInt(TAM_ENCABEZADO);

        dos.writeUTF(md.getArchivo()); // utf guarda 2 bytes
        dos.writeBoolean(md.isLlaveEstablecida());
        dos.writeLong(md.getCabeza());
        dos.writeInt(md.getEstrategia().ordinal());
        dos.writeInt(md.getTamMinimoHueco());
        dos.writeLong(md.getRegistrosActivos());
        dos.writeLong(md.getRegistrosEliminados());
        dos.writeLong(md.getBytesLibres());

        dos.writeInt(md.getCampos().size());
        for (Campo c : md.getCampos()) {
            dos.writeUTF(c.getNombre());
            dos.writeInt(c.getTipoDato().ordinal());
            dos.writeInt(c.getLongitudMax());
            dos.writeBoolean(c.isObligatorio());
            dos.writeUTF(c.getValorPred() != null ? c.getValorPred() : "");
            dos.writeBoolean(c.getEsLlave());
            if (c.getTipoDato() == TipoDato.ENUM) {
                dos.writeInt(c.getValoresEnum().size());
                for (String val : c.getValoresEnum()) {
                    dos.writeUTF(val);
                }
            }
        }

        dos.writeInt(md.getIndices().size());
        for (IndiceDefinido ind : md.getIndices()) {
            dos.writeUTF(ind.getCampo());
            dos.writeInt(ind.getOrden());
            dos.writeBoolean(ind.isUnico());
            dos.writeUTF(ind.getArchivoDeIndice());
        }

        dos.writeInt(md.getLlavesForaneas().size());
        for (LlaveForanea lf : md.getLlavesForaneas()) {
            dos.writeUTF(lf.getCampoLocal());
            dos.writeUTF(lf.getArchivoDeReferencia());
            dos.writeUTF(lf.getCampoDeReferencia());
        }
        dos.flush();

        byte[] bytesMetadata = buffer.toByteArray();
        if (bytesMetadata.length > TAM_ENCABEZADO) {
            throw new Exception("La metadata excede el tamaño máximo del encabezado");
        }

        byte[] bloqueFijo = new byte[TAM_ENCABEZADO];
        System.arraycopy(bytesMetadata, 0, bloqueFijo, 0, bytesMetadata.length);

        try (RandomAccessFile raf = new RandomAccessFile(this.archivoActual, "rw")) {
            raf.seek(0);
            raf.write(bloqueFijo);
        }
        Files.copy(this.archivoActual.toPath(), this.archivoOriginal.toPath(), StandardCopyOption.REPLACE_EXISTING);
        this.modificado = false;
    }

    public void cerrarArchivo() throws Exception {
        if (md == null) {
            throw new Exception("Ningun archivo abierto o creado");
        }
        if (this.modificado) {
            guardarArchivo();
        }
        if (this.archivoActual != null) {
            Files.deleteIfExists(this.archivoActual.toPath());
        }
        this.md = null;
        this.archivoOriginal = null;
        this.archivoActual = null;
        this.modificado = false;
    }

    public void crearCampo(String nombre, TipoDato tipo, int longitudMax, boolean obligatorio, String valorPred, boolean esLlavePrimaria, ArrayList<String> valoresEnum) throws Exception {
        if (md == null) {
            throw new Exception("Debe crear o abrir un archivo primero");
        }
        int longitud = (tipo == TipoDato.TEXTO) ? longitudMax : 0;
        md.agregarCampo(nombre, tipo, longitud, obligatorio, valorPred, esLlavePrimaria, valoresEnum);
        this.modificado = true;
    }

    public void modificarCampo(String nombreAntiguo, String nuevoNombre, TipoDato nuevoTipo, int nuevaLongitud, ArrayList<String> valoresEnum) throws Exception {
        if (md == null) {
            throw new Exception("No hay archivos abiertos");
        }
        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            throw new Exception("El nuevo nombre no puede estar en blanco");
        }
        int indice = buscarIndiceCampo(nombreAntiguo);
        Campo campoActual = md.getCampos().get(indice);
        if (campoActual.getEsLlave() && (nuevoTipo == TipoDato.ENUM || nuevoTipo == TipoDato.BOOLEANO)) {
            throw new Exception("La llave primaria no puede ser de tipo " + nuevoTipo);
        }
        ArrayList<String> enumsLimpios = md.validarEnums(nuevoTipo, valoresEnum, "");
        if (nuevoTipo == TipoDato.TEXTO && nuevaLongitud < 1) {
            throw new Exception("La nueva longitud debe ser de al menos 1");
        }
        if (!nombreAntiguo.equalsIgnoreCase(nuevoNombre)) {
            for (Campo c : md.getCampos()) {
                if (c.getNombre().equalsIgnoreCase(nuevoNombre)) {
                    throw new Exception("Ya existe un campo con ese nuevo nombre");
                }
            }
            for (IndiceDefinido ind : md.getIndices()) {
                if (ind.getCampo().equalsIgnoreCase(nombreAntiguo)) {
                    ind.setCampo(nuevoNombre);
                }
            }
            campoActual.setNombre(nuevoNombre);
        }
        md.cambiarTipo(indice, nuevoTipo);
        if (nuevoTipo == TipoDato.ENUM) {
            campoActual.setValoresEnum(enumsLimpios);
        }
        md.redcirLongitudMax(nuevaLongitud, indice);
        // Si no devuelve un error, se pudo cambiar de tipo de dato, si devuelve solo se pone en predeterminado por ahora
        if (campoActual.getValorPred() != null && !campoActual.getValorPred().isEmpty()) {
            try {
                serializarCampoDeRegistro(campoActual, campoActual.getValorPred());
            } catch (Exception e) {
                campoActual.setValorPred("");
            }
        }
        this.modificado = true;
    }

    private int buscarIndiceCampo(String nombreCampo) throws Exception {
        for (int i = 0; i < md.getCampos().size(); i++) {
            if (md.getCampos().get(i).getNombre().equalsIgnoreCase(nombreCampo)) {
                return i;
            }
        }
        throw new Exception("No existe el campo");
    }

    public void borrarCampo(String nombreCampo) throws Exception {
        if (md == null) {
            throw new Exception("No hay archivos abiertos");
        }
        for (int i = 0; i < md.getCampos().size(); i++) {
            if (md.getCampos().get(i).getNombre().equalsIgnoreCase(nombreCampo)) {
                md.borrarCampo(i);
                this.modificado = true;
                return;
            }
        }
        throw new Exception("No existe el campo: " + nombreCampo);
    }

    public ArrayList<Campo> listarCampos() throws Exception {
        if (md == null) {
            throw new Exception("No hay archivos abiertos");
        }
        return md.getCampos();
    }

    public MetaData getMetadataActual() {
        return md;
    }

    public File getArchivoActual() {
        return archivoActual;
    }

    public boolean getModificado() {
        return modificado;
    }

    public void setModificado(boolean modificado) {
        this.modificado = modificado;
    }
}
