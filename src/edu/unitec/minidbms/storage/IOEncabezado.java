package edu.unitec.minidbms.storage;

import edu.unitec.minidbms.btree.ArbolB;
import edu.unitec.minidbms.btree.Indice;
import edu.unitec.minidbms.btree.NodoB;
import edu.unitec.minidbms.modelo.*;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.util.ArrayList;

public class IOEncabezado {

    public static final int NUMERO = 1;
    public static final int VERSION = 2;
    public static final int TAM_ENCABEZADO = 102400; // bytes fijos reservados al inicio para metadata
    public static final int MAGICO_IDX = 0x49445832; // identificador del archivo .idx

    private MetaData metadata;
    private File archivoOriginal;
    private File archivoActual; // archivo _temp.dat donde se trabaja antes de guardar
    private boolean modificado;

    public IOEncabezado() {
        this.metadata = null;
        this.archivoOriginal = null;
        this.archivoActual = null;
        this.modificado = false;
    }

    public static void copiarArchivo(File origen, File destino) throws Exception {
        FileInputStream entrada = new FileInputStream(origen);
        FileOutputStream salida = new FileOutputStream(destino);
        byte[] buffer = new byte[8192];
        int cantidad;
        while ((cantidad = entrada.read(buffer)) != -1) {
            salida.write(buffer, 0, cantidad);
        }
        entrada.close();
        salida.close();
    }

    public static Comparable aComparable(Object valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof Comparable) {
            return (Comparable) valor;
        }
        return valor.toString();
    }

    // convierte el texto ingresado al tipo de dato del campo
    public static Object serializarCampoDeRegistro(Campo campo, String textoCrudo) throws Exception {
        if (textoCrudo == null || textoCrudo.trim().equals("")) {
            if (campo.getEsLlave()) {
                throw new Exception("La llave primaria no puede ir vacia");
            } else if (campo.getValorPred() != null && !campo.getValorPred().trim().equals("")) {
                textoCrudo = campo.getValorPred(); // se usa el valor predeterminado
            } else if (campo.isObligatorio()) {
                throw new Exception("El campo " + campo.getNombre() + " es obligatorio");
            } else {
                return null;
            }
        }

        String salida = textoCrudo.trim();

        switch (campo.getTipoDato()) {
            case ENTERO:
                return Integer.parseInt(salida);
            case DECIMAL:
                return Double.parseDouble(salida);
            case BOOLEANO:
                return Boolean.parseBoolean(salida);
            case FECHA:
                if (salida.length() != 10 || salida.charAt(4) != '-' || salida.charAt(7) != '-') {
                    throw new Exception("Fecha invalida en " + campo.getNombre() + " (use AAAA-MM-DD)");
                }
                return salida;
            case TEXTO:
                if (textoCrudo.length() > campo.getLongitudMax()) {
                    throw new Exception("El texto en " + campo.getNombre() + " se pasa del tamano maximo");
                }
                return textoCrudo;
            case ENUM:
                for (int i = 0; i < campo.getValoresEnum().size(); i++) {
                    String opcion = campo.getValoresEnum().get(i);
                    if (opcion.equalsIgnoreCase(salida)) {
                        return opcion;
                    }
                }
                throw new Exception("Valor no valido para el ENUM " + campo.getNombre());
            default:
                return salida;
        }
    }

    public static boolean sonLlavesIguales(TipoDato tipo, Object primero, Object segundo) {
        if (primero == null || segundo == null) {
            return primero == segundo;
        }
        if (tipo == TipoDato.DECIMAL && primero instanceof Number && segundo instanceof Number) {
            return ((Number) primero).doubleValue() == ((Number) segundo).doubleValue();
        }
        if (tipo == TipoDato.ENTERO && primero instanceof Number && segundo instanceof Number) {
            return ((Number) primero).intValue() == ((Number) segundo).intValue();
        }
        return primero.toString().equals(segundo.toString());
    }

    private File crearRutaTemporal(File original) {
        String nombre = original.getName();
        if (nombre.toLowerCase().endsWith(".dat")) {
            nombre = nombre.substring(0, nombre.length() - 4) + "_temp.dat";
        } else {
            nombre = nombre + "_temp.dat";
        }
        File temporal = new File(original.getParentFile(), nombre);
        temporal.deleteOnExit(); // se borra al salir del programa
        return temporal;
    }

    public void crearArchivo(File archivo, String nombreTabla, PoliticaDeReutilizacion politica) throws Exception {
        this.metadata = new MetaData(nombreTabla, politica);
        this.archivoOriginal = archivo;
        this.archivoActual = crearRutaTemporal(archivo);
        RandomAccessFile raf = new RandomAccessFile(this.archivoActual, "rw");
        raf.setLength(TAM_ENCABEZADO); // reserva los 102400 bytes del encabezado
        raf.close();
        guardarArchivo();
    }

    public void abrirArchivo(File archivo) throws Exception {
        if (!archivo.exists() || archivo.length() < TAM_ENCABEZADO) {
            throw new Exception("Archivo no existe o esta incompleto");
        }
        DataInputStream entrada = new DataInputStream(new FileInputStream(archivo));
        try {
            int numero = entrada.readInt();
            int version = entrada.readInt();
            int tamanoEncabezado = entrada.readInt();

            if (numero != NUMERO || version != VERSION || tamanoEncabezado != TAM_ENCABEZADO) {
                throw new Exception("Formato de archivo no compatible");
            }

            String nombreTabla = entrada.readUTF();
            boolean llaveEstablecida = entrada.readBoolean();
            long cabeza = entrada.readLong();
            PoliticaDeReutilizacion politica = PoliticaDeReutilizacion.values()[entrada.readInt()];
            int tamanoMinimoHueco = entrada.readInt();
            long registrosActivos = entrada.readLong();
            long registrosEliminados = entrada.readLong();
            long bytesLibres = entrada.readLong();

            MetaData nuevaMetadata = new MetaData(nombreTabla, politica);
            nuevaMetadata.setLlaveEstablecida(llaveEstablecida);
            nuevaMetadata.setCabeza(cabeza);
            nuevaMetadata.setTamMinimoHueco(tamanoMinimoHueco);
            nuevaMetadata.setRegistrosActivos(registrosActivos);
            nuevaMetadata.setRegistrosEliminados(registrosEliminados);
            nuevaMetadata.setBytesLibres(bytesLibres);

            int cantidadCampos = entrada.readInt();
            for (int i = 0; i < cantidadCampos; i++) {
                String nombreCampo = entrada.readUTF();
                TipoDato tipo = TipoDato.values()[entrada.readInt()];
                int longitudMaxima = entrada.readInt();
                boolean obligatorio = entrada.readBoolean();
                String valorPredeterminado = entrada.readUTF();
                boolean esLlave = entrada.readBoolean();
                ArrayList<String> opcionesEnum = new ArrayList<>();
                if (tipo == TipoDato.ENUM) {
                    int cantidadValores = entrada.readInt();
                    for (int j = 0; j < cantidadValores; j++) {
                        opcionesEnum.add(entrada.readUTF());
                    }
                }
                nuevaMetadata.getCampos().add(new Campo(nombreCampo, tipo, longitudMaxima, obligatorio, valorPredeterminado, esLlave, opcionesEnum));
            }

            int cantidadIndices = entrada.readInt();
            for (int i = 0; i < cantidadIndices; i++) {
                String campoIndice = entrada.readUTF();
                int orden = entrada.readInt();
                boolean unico = entrada.readBoolean();
                String archivoIndice = entrada.readUTF();
                nuevaMetadata.getIndices().add(new ArbolB(campoIndice, orden, unico, archivoIndice));
            }

            if (nuevaMetadata.isLlaveEstablecida() && !nuevaMetadata.getCampos().isEmpty() && nuevaMetadata.getIndices().isEmpty()) {
                String nombrePrimaria = nuevaMetadata.getCampos().get(0).getNombre();
                nuevaMetadata.getIndices().add(new ArbolB(nombrePrimaria, 6, true, nuevaMetadata.getArchivo() + "_" + nombrePrimaria + ".idx"));
            }

            // se salta la seccion de llaves foraneas del encabezado
            int cantidadForaneas = entrada.readInt();
            for (int i = 0; i < cantidadForaneas; i++) {
                entrada.readUTF();
                entrada.readUTF();
                entrada.readUTF();
            }

            this.metadata = nuevaMetadata;
            this.archivoOriginal = archivo;
            this.archivoActual = crearRutaTemporal(archivo);
            copiarArchivo(this.archivoOriginal, this.archivoActual);

            // se carga cada arbol desde su .idx o se reconstruye si no existe
            for (int i = 0; i < metadata.getIndices().size(); i++) {
                ArbolB arbol = metadata.getIndices().get(i);
                int posicion = obtenerPosicionCampo(arbol.getCampo());
                if (posicion >= 0) {
                    TipoDato tipo = metadata.getCampos().get(posicion).getTipoDato();
                    File archivoIndice = resolverArchivoIndice(arbol);
                    boolean cargado = false;
                    if (archivoIndice.exists()) {
                        try {
                            cargarIndiceDesdeDisco(archivoIndice, arbol, tipo);
                            cargado = true;
                        } catch (Exception ex) {
                            cargado = false;
                        }
                    }
                    if (!cargado) {
                        reconstruirArbolDesdeDatos(arbol);
                        guardarIndiceEnDisco(archivoIndice, arbol, tipo);
                    }
                }
            }
            this.modificado = false;
        } finally {
            entrada.close();
        }
    }

    public void guardarArchivo() throws Exception {
        if (this.archivoActual == null || this.archivoOriginal == null || this.metadata == null) {
            throw new Exception("No hay archivo abierto");
        }
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        DataOutputStream salida = new DataOutputStream(buffer);

        salida.writeInt(NUMERO);
        salida.writeInt(VERSION);
        salida.writeInt(TAM_ENCABEZADO);

        salida.writeUTF(metadata.getArchivo());
        salida.writeBoolean(metadata.isLlaveEstablecida());
        salida.writeLong(metadata.getCabeza());
        salida.writeInt(metadata.getEstrategia().ordinal());
        salida.writeInt(metadata.getTamMinimoHueco());
        salida.writeLong(metadata.getRegistrosActivos());
        salida.writeLong(metadata.getRegistrosEliminados());
        salida.writeLong(metadata.getBytesLibres());

        salida.writeInt(metadata.getCampos().size());
        for (int i = 0; i < metadata.getCampos().size(); i++) {
            Campo campo = metadata.getCampos().get(i);
            salida.writeUTF(campo.getNombre());
            salida.writeInt(campo.getTipoDato().ordinal());
            salida.writeInt(campo.getLongitudMax());
            salida.writeBoolean(campo.isObligatorio());
            salida.writeUTF(campo.getValorPred() != null ? campo.getValorPred() : "");
            salida.writeBoolean(campo.getEsLlave());
            if (campo.getTipoDato() == TipoDato.ENUM) {
                salida.writeInt(campo.getValoresEnum().size());
                for (int j = 0; j < campo.getValoresEnum().size(); j++) {
                    salida.writeUTF(campo.getValoresEnum().get(j));
                }
            }
        }

        salida.writeInt(metadata.getIndices().size());
        for (int i = 0; i < metadata.getIndices().size(); i++) {
            ArbolB arbol = metadata.getIndices().get(i);
            salida.writeUTF(arbol.getCampo());
            salida.writeInt(arbol.getGrado());
            salida.writeBoolean(arbol.isEsUnico());
            salida.writeUTF(arbol.getArchivoDeIndice());
        }

        salida.writeInt(0); // 0 llaves foraneas
        salida.flush();

        byte[] bytesMetadata = buffer.toByteArray();
        byte[] bloqueFijo = new byte[TAM_ENCABEZADO];
        System.arraycopy(bytesMetadata, 0, bloqueFijo, 0, bytesMetadata.length);

        RandomAccessFile raf = new RandomAccessFile(this.archivoActual, "rw");
        raf.seek(0);
        raf.write(bloqueFijo); // sobreescribe solo el encabezado en _temp.dat
        raf.close();

        copiarArchivo(this.archivoActual, this.archivoOriginal);

        for (int i = 0; i < metadata.getIndices().size(); i++) {
            ArbolB arbol = metadata.getIndices().get(i);
            int posicion = obtenerPosicionCampo(arbol.getCampo());
            if (posicion >= 0) {
                TipoDato tipo = metadata.getCampos().get(posicion).getTipoDato();
                guardarIndiceEnDisco(resolverArchivoIndice(arbol), arbol, tipo);
            }
        }
        this.modificado = false;
    }

    public File resolverArchivoIndice(ArbolB arbol) {
        if (archivoOriginal != null && archivoOriginal.getParentFile() != null) {
            return new File(archivoOriginal.getParentFile(), arbol.getArchivoDeIndice());
        }
        return new File(arbol.getArchivoDeIndice());
    }

    public void guardarIndiceEnDisco(File archivoIndice, ArbolB arbol, TipoDato tipoCampo) throws Exception {
        DataOutputStream salida = new DataOutputStream(new FileOutputStream(archivoIndice));
        salida.writeInt(MAGICO_IDX);
        salida.writeInt(arbol.getGrado());
        salida.writeBoolean(arbol.isEsUnico());
        salida.writeInt(tipoCampo.ordinal());
        salida.writeInt(arbol.getCantidadEntradas());
        escribirNodoRecursivo(salida, arbol.getRaiz(), tipoCampo); // nodos en preorden
        salida.flush();
        salida.close();
    }

    private void escribirNodoRecursivo(DataOutputStream salida, NodoB nodo, TipoDato tipo) throws Exception {
        salida.writeBoolean(nodo.isEsHoja());
        int cantidad = nodo.getCantidadLlaves();
        salida.writeInt(cantidad);

        for (int i = 0; i < cantidad; i++) {
            Object llave = nodo.getLlaves()[i].getLlave();
            if (tipo == TipoDato.ENTERO) {
                salida.writeInt(((Number) llave).intValue());
            } else if (tipo == TipoDato.DECIMAL) {
                salida.writeDouble(((Number) llave).doubleValue());
            } else if (tipo == TipoDato.BOOLEANO) {
                salida.writeBoolean((Boolean) llave);
            } else {
                salida.writeUTF(llave.toString());
            }
            salida.writeLong(nodo.getLlaves()[i].getOffset());
        }

        if (!nodo.isEsHoja()) {
            for (int h = 0; h <= cantidad; h++) {
                escribirNodoRecursivo(salida, nodo.getHijos()[h], tipo);
            }
        }
    }

    public void cargarIndiceDesdeDisco(File archivoIndice, ArbolB destino, TipoDato tipoEsperado) throws Exception {
        DataInputStream entrada = new DataInputStream(new FileInputStream(archivoIndice));
        try {
            int magico = entrada.readInt();
            int orden = entrada.readInt();
            boolean unico = entrada.readBoolean();
            TipoDato tipoGuardado = TipoDato.values()[entrada.readInt()];
            int total = entrada.readInt();

            if (magico != MAGICO_IDX || tipoGuardado != tipoEsperado || orden != destino.getGrado()) {
                throw new Exception("Indice desactualizado");
            }
            destino.setEsUnico(unico);
            destino.setRaiz(leerNodoRecursivo(entrada, orden, unico, tipoGuardado));
            destino.setCantidadEntradas(total);
        } finally {
            entrada.close();
        }
    }

    private NodoB leerNodoRecursivo(DataInputStream entrada, int orden, boolean unico, TipoDato tipo) throws Exception {
        boolean esHoja = entrada.readBoolean();
        int cantidad = entrada.readInt();
        NodoB nodo = new NodoB(orden, esHoja);
        nodo.setCantidadLlaves(cantidad);

        for (int i = 0; i < cantidad; i++) {
            Comparable llave;
            if (tipo == TipoDato.ENTERO) {
                llave = entrada.readInt();
            } else if (tipo == TipoDato.DECIMAL) {
                llave = entrada.readDouble();
            } else if (tipo == TipoDato.BOOLEANO) {
                llave = entrada.readBoolean();
            } else {
                llave = entrada.readUTF();
            }
            long offset = entrada.readLong();
            nodo.getLlaves()[i] = new Indice(llave, offset, unico);
        }

        if (!esHoja) {
            for (int h = 0; h <= cantidad; h++) {
                nodo.setUnHijo(h, leerNodoRecursivo(entrada, orden, unico, tipo));
            }
        }
        return nodo;
    }

    public void reconstruirArbolDesdeDatos(ArbolB arbol) throws Exception {
        arbol.limpiar();
        int posicionCampo = obtenerPosicionCampo(arbol.getCampo());
        if (posicionCampo < 0 || archivoActual == null || !archivoActual.exists() || archivoActual.length() <= TAM_ENCABEZADO) {
            return;
        }
        RandomAccessFile raf = new RandomAccessFile(archivoActual, "r");
        long offset = TAM_ENCABEZADO;
        long fin = raf.length();

        while (offset < fin) {
            Registro registro = IORegistros.leerRegistroEnOffset(raf, offset, metadata.getCampos());
            if (registro.isActivo() && registro.getValores() != null && posicionCampo < registro.getValores().size()) {
                Object valor = registro.getValores().get(posicionCampo);
                if (valor != null) {
                    arbol.insertar(aComparable(valor), offset);
                }
            }
            if (registro.getTamanoBytes() <= 0) {
                break;
            }
            offset += registro.getTamanoBytes();
        }
        raf.close();
    }

    public void reconstruirTodosLosIndices() throws Exception {
        if (metadata == null) {
            return;
        }
        for (int i = 0; i < metadata.getIndices().size(); i++) {
            reconstruirArbolDesdeDatos(metadata.getIndices().get(i));
        }
        this.modificado = true;
    }

    public int obtenerPosicionCampo(String nombreCampo) {
        if (metadata == null || nombreCampo == null) {
            return -1;
        }
        for (int i = 0; i < metadata.getCampos().size(); i++) {
            if (metadata.getCampos().get(i).getNombre().equalsIgnoreCase(nombreCampo)) {
                return i;
            }
        }
        return -1;
    }

    public ArbolB obtenerArbolDeCampo(String nombreCampo) {
        if (metadata == null || nombreCampo == null) {
            return null;
        }
        for (int i = 0; i < metadata.getIndices().size(); i++) {
            if (metadata.getIndices().get(i).getCampo().equalsIgnoreCase(nombreCampo)) {
                return metadata.getIndices().get(i);
            }
        }
        return null;
    }

    public ArbolB obtenerArbolPrimario() {
        if (metadata == null || !metadata.isLlaveEstablecida() || metadata.getCampos().isEmpty()) {
            return null;
        }
        return obtenerArbolDeCampo(metadata.getCampos().get(0).getNombre());
    }

    public void crearIndiceSecundario(String nombreCampo, int orden, boolean unico) throws Exception {
        if (orden < 3) {
            throw new Exception("El orden minimo es 3");
        }
        if (obtenerArbolDeCampo(nombreCampo) != null) {
            throw new Exception("Ese campo ya tiene indice");
        }
        int posicion = obtenerPosicionCampo(nombreCampo);
        if (posicion < 0) {
            throw new Exception("No existe el campo");
        }
        Campo campo = metadata.getCampos().get(posicion);
        ArbolB nuevo = new ArbolB(campo.getNombre(), orden, unico, metadata.getArchivo() + "_" + campo.getNombre() + ".idx");
        reconstruirArbolDesdeDatos(nuevo);
        metadata.getIndices().add(nuevo);
        this.modificado = true;
    }

    public void cerrarArchivo() throws Exception {
        if (metadata == null) {
            return;
        }
        if (this.modificado) {
            guardarArchivo();
        }
        if (this.archivoActual != null && this.archivoActual.exists()) {
            this.archivoActual.delete(); // se borra el archivo _temp.dat
        }
        this.metadata = null;
        this.archivoOriginal = null;
        this.archivoActual = null;
        this.modificado = false;
    }

    public void crearCampo(String nombre, TipoDato tipo, int longitudMax, boolean obligatorio, String valorPred, boolean esLlave, ArrayList<String> valoresEnum) throws Exception {
        if (metadata.getRegistrosActivos() > 0) {
            throw new Exception("No se pueden cambiar campos si ya hay registros");
        }
        metadata.agregarCampo(nombre, tipo, longitudMax, obligatorio, valorPred, esLlave, valoresEnum);
        this.modificado = true;
    }

    public void modificarCampo(String nombreAntiguo, String nuevoNombre, TipoDato nuevoTipo, int nuevaLongitud, ArrayList<String> valoresEnum) throws Exception {
        if (metadata.getRegistrosActivos() > 0) {
            throw new Exception("No se pueden cambiar campos si ya hay registros");
        }
        if (nuevoNombre == null || nuevoNombre.trim().equals("")) {
            throw new Exception("El nombre no puede estar vacio");
        }
        int posicion = obtenerPosicionCampo(nombreAntiguo);
        if (posicion < 0) {
            throw new Exception("No se encontro el campo");
        }
        if (nuevoTipo == TipoDato.TEXTO && nuevaLongitud < 1) {
            throw new Exception("Longitud invalida");
        }
        if (nuevoTipo == TipoDato.ENUM && (valoresEnum == null || valoresEnum.isEmpty())) {
            throw new Exception("Ingrese opciones para el ENUM");
        }

        Campo actual = metadata.getCampos().get(posicion);
        if (!nombreAntiguo.equalsIgnoreCase(nuevoNombre.trim())) {
            if (obtenerPosicionCampo(nuevoNombre.trim()) != -1) {
                throw new Exception("Ya existe un campo con ese nombre");
            }
            ArbolB arbol = obtenerArbolDeCampo(nombreAntiguo);
            if (arbol != null) {
                arbol.setCampo(nuevoNombre.trim());
                arbol.setArchivoDeIndice(metadata.getArchivo() + "_" + nuevoNombre.trim() + ".idx");
            }
            actual.setNombre(nuevoNombre.trim());
        }
        actual.setTipoDato(nuevoTipo);
        actual.setLongitudMax(nuevaLongitud);
        if (nuevoTipo == TipoDato.ENUM) {
            actual.setValoresEnum(valoresEnum);
        }
        this.modificado = true;
    }

    public void borrarCampo(String nombreCampo) throws Exception {
        if (metadata.getRegistrosActivos() > 0) {
            throw new Exception("No se pueden cambiar campos si ya hay registros");
        }
        int posicion = obtenerPosicionCampo(nombreCampo);
        if (posicion < 0) {
            throw new Exception("No existe el campo");
        }
        metadata.borrarCampo(posicion);
        for (int i = metadata.getIndices().size() - 1; i >= 0; i--) {
            if (metadata.getIndices().get(i).getCampo().equalsIgnoreCase(nombreCampo)) {
                File archivoIndice = resolverArchivoIndice(metadata.getIndices().get(i));
                if (archivoIndice.exists()) {
                    archivoIndice.delete();
                }
                metadata.getIndices().remove(i);
            }
        }
        this.modificado = true;
    }

    public ArrayList<Campo> listarCampos() {
        return metadata.getCampos();
    }

    public MetaData getMetadataActual() {
        return metadata;
    }

    public File getArchivoActual() {
        return archivoActual;
    }

    public File getArchivoOriginal() {
        return archivoOriginal;
    }

    public boolean getModificado() {
        return modificado;
    }

    public void setModificado(boolean modificado) {
        this.modificado = modificado;
    }
}
