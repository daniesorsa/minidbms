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
    public static final int TAM_ENCABEZADO = 102400; // primeros 102400 bytes reservados para metadata
    public static final int MAGICO_IDX = 0x49445832; // identificador del archivo .idx

    private MetaData md;
    private File archivoOriginal;
    private File archivoActual; // archivo _temp.dat donde se trabaja antes de guardar
    private boolean modificado;

    public IOEncabezado() {
        this.md = null;
        this.archivoOriginal = null;
        this.archivoActual = null;
        this.modificado = false;
    }

    // copia los bytes de un archivo a otro
    public static void copiarArchivo(File origen, File destino) throws Exception {
        FileInputStream entrada = new FileInputStream(origen);
        FileOutputStream salida = new FileOutputStream(destino);
        byte[] buffer = new byte[8192];
        int cant;
        while ((cant = entrada.read(buffer)) != -1) {
            salida.write(buffer, 0, cant);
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

    // convierte el texto escrito por el usuario al tipo de dato del campo
    public static Object serializarCampoDeRegistro(Campo campo, String textoCrudo) throws Exception {
        if (textoCrudo == null || textoCrudo.trim().equals("")) {
            if (campo.getEsLlave()) {
                throw new Exception("La llave primaria no puede ir vacia");
            } else if (campo.getValorPred() != null && !campo.getValorPred().trim().equals("")) {
                textoCrudo = campo.getValorPred(); // usa el predeterminado si tiene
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
                // validacion sencilla de fecha AAAA-MM-DD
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
                    String op = campo.getValoresEnum().get(i);
                    if (op.equalsIgnoreCase(salida)) {
                        return op;
                    }
                }
                throw new Exception("Valor no valido para el ENUM " + campo.getNombre());
            default:
                return salida;
        }
    }

    public static boolean sonLlavesIguales(TipoDato tipo, Object a, Object b) {
        if (a == null || b == null) {
            return a == b;
        }
        if (tipo == TipoDato.DECIMAL && a instanceof Number && b instanceof Number) {
            return ((Number) a).doubleValue() == ((Number) b).doubleValue();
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
        temp.deleteOnExit(); // se borra solo al cerrar el programa
        return temp;
    }

    // crea un archivo .dat nuevo con su encabezado vacio
    public void crearArchivo(File archivo, String nombreTabla, PoliticaDeReutilizacion politica) throws Exception {
        this.md = new MetaData(nombreTabla, politica);
        this.archivoOriginal = archivo;
        this.archivoActual = crearRutaTemporal(archivo);
        RandomAccessFile raf = new RandomAccessFile(this.archivoActual, "rw");
        raf.setLength(TAM_ENCABEZADO); // reserva los 102400 bytes del encabezado
        raf.close();
        guardarArchivo();
    }

    // abre un archivo .dat, lee su metadata y carga sus arboles B
    public void abrirArchivo(File archivo) throws Exception {
        if (!archivo.exists() || archivo.length() < TAM_ENCABEZADO) {
            throw new Exception("Archivo no existe o esta incompleto");
        }
        DataInputStream dis = new DataInputStream(new FileInputStream(archivo));
        try {
            int num = dis.readInt();
            int ver = dis.readInt();
            int tamEnc = dis.readInt();

            if (num != NUMERO || ver != VERSION || tamEnc != TAM_ENCABEZADO) {
                throw new Exception("Formato de archivo no compatible");
            }

            String nombreTabla = dis.readUTF();
            boolean llaveEst = dis.readBoolean();
            long cabeza = dis.readLong();
            PoliticaDeReutilizacion politica = PoliticaDeReutilizacion.values()[dis.readInt()];
            int tamMinHueco = dis.readInt();
            long regActivos = dis.readLong();
            long regEliminados = dis.readLong();
            long bytesLibres = dis.readLong();

            MetaData nuevaMd = new MetaData(nombreTabla, politica);
            nuevaMd.setLlaveEstablecida(llaveEst);
            nuevaMd.setCabeza(cabeza);
            nuevaMd.setTamMinimoHueco(tamMinHueco);
            nuevaMd.setRegistrosActivos(regActivos);
            nuevaMd.setRegistrosEliminados(regEliminados);
            nuevaMd.setBytesLibres(bytesLibres);

            // leemos todos los campos guardados
            int cantCampos = dis.readInt();
            for (int i = 0; i < cantCampos; i++) {
                String nomCampo = dis.readUTF();
                TipoDato tipo = TipoDato.values()[dis.readInt()];
                int longMax = dis.readInt();
                boolean oblig = dis.readBoolean();
                String valPred = dis.readUTF();
                boolean esLlave = dis.readBoolean();
                ArrayList<String> enums = new ArrayList<>();
                if (tipo == TipoDato.ENUM) {
                    int cantVal = dis.readInt();
                    for (int j = 0; j < cantVal; j++) {
                        enums.add(dis.readUTF());
                    }
                }
                nuevaMd.getCampos().add(new Campo(nomCampo, tipo, longMax, oblig, valPred, esLlave, enums));
            }

            // leemos la info de los indices definidos
            int cantIndices = dis.readInt();
            for (int i = 0; i < cantIndices; i++) {
                String campoIdx = dis.readUTF();
                int orden = dis.readInt();
                boolean unico = dis.readBoolean();
                String archIdx = dis.readUTF();
                nuevaMd.getIndices().add(new ArbolB(campoIdx, orden, unico, archIdx));
            }

            if (nuevaMd.isLlaveEstablecida() && !nuevaMd.getCampos().isEmpty() && nuevaMd.getIndices().isEmpty()) {
                String nomPk = nuevaMd.getCampos().get(0).getNombre();
                nuevaMd.getIndices().add(new ArbolB(nomPk, 6, true, nuevaMd.getArchivo() + "_" + nomPk + ".idx"));
            }

            // saltamos la parte de llaves foraneas del encabezado
            int cantForaneas = dis.readInt();
            for (int i = 0; i < cantForaneas; i++) {
                dis.readUTF();
                dis.readUTF();
                dis.readUTF();
            }

            this.md = nuevaMd;
            this.archivoOriginal = archivo;
            this.archivoActual = crearRutaTemporal(archivo);
            copiarArchivo(this.archivoOriginal, this.archivoActual);

            // cargamos cada arbol desde su archivo .idx o lo armamos si no existe el .idx
            for (int i = 0; i < md.getIndices().size(); i++) {
                ArbolB arb = md.getIndices().get(i);
                int pos = obtenerPosicionCampo(arb.getCampo());
                if (pos >= 0) {
                    TipoDato tipo = md.getCampos().get(pos).getTipoDato();
                    File archIdx = resolverArchivoIndice(arb);
                    boolean cargado = false;
                    if (archIdx.exists()) {
                        try {
                            cargarIndiceDesdeDisco(archIdx, arb, tipo);
                            cargado = true;
                        } catch (Exception ex) {
                            cargado = false;
                        }
                    }
                    if (!cargado) {
                        reconstruirArbolDesdeDatos(arb);
                        guardarIndiceEnDisco(archIdx, arb, tipo);
                    }
                }
            }
            this.modificado = false;
        } finally {
            dis.close();
        }
    }

    // escribe el encabezado en el archivo temporal, lo pasa al original y guarda los .idx
    public void guardarArchivo() throws Exception {
        if (this.archivoActual == null || this.archivoOriginal == null || this.md == null) {
            throw new Exception("No hay archivo abierto");
        }
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(buffer);

        dos.writeInt(NUMERO);
        dos.writeInt(VERSION);
        dos.writeInt(TAM_ENCABEZADO);

        dos.writeUTF(md.getArchivo());
        dos.writeBoolean(md.isLlaveEstablecida());
        dos.writeLong(md.getCabeza());
        dos.writeInt(md.getEstrategia().ordinal());
        dos.writeInt(md.getTamMinimoHueco());
        dos.writeLong(md.getRegistrosActivos());
        dos.writeLong(md.getRegistrosEliminados());
        dos.writeLong(md.getBytesLibres());

        dos.writeInt(md.getCampos().size());
        for (int i = 0; i < md.getCampos().size(); i++) {
            Campo c = md.getCampos().get(i);
            dos.writeUTF(c.getNombre());
            dos.writeInt(c.getTipoDato().ordinal());
            dos.writeInt(c.getLongitudMax());
            dos.writeBoolean(c.isObligatorio());
            dos.writeUTF(c.getValorPred() != null ? c.getValorPred() : "");
            dos.writeBoolean(c.getEsLlave());
            if (c.getTipoDato() == TipoDato.ENUM) {
                dos.writeInt(c.getValoresEnum().size());
                for (int j = 0; j < c.getValoresEnum().size(); j++) {
                    dos.writeUTF(c.getValoresEnum().get(j));
                }
            }
        }

        dos.writeInt(md.getIndices().size());
        for (int i = 0; i < md.getIndices().size(); i++) {
            ArbolB arb = md.getIndices().get(i);
            dos.writeUTF(arb.getCampo());
            dos.writeInt(arb.getGrado());
            dos.writeBoolean(arb.isEsUnico());
            dos.writeUTF(arb.getArchivoDeIndice());
        }

        dos.writeInt(0); // 0 llaves foraneas
        dos.flush();

        byte[] bytesMd = buffer.toByteArray();
        byte[] bloqueFijo = new byte[TAM_ENCABEZADO];
        System.arraycopy(bytesMd, 0, bloqueFijo, 0, bytesMd.length);

        RandomAccessFile raf = new RandomAccessFile(this.archivoActual, "rw");
        raf.seek(0);
        raf.write(bloqueFijo); // sobreescribe solo los primeros 102400 bytes sin tocar los registros
        raf.close();

        copiarArchivo(this.archivoActual, this.archivoOriginal);

        // guardamos cada arbol B en su archivo .idx
        for (int i = 0; i < md.getIndices().size(); i++) {
            ArbolB arb = md.getIndices().get(i);
            int pos = obtenerPosicionCampo(arb.getCampo());
            if (pos >= 0) {
                TipoDato tipo = md.getCampos().get(pos).getTipoDato();
                guardarIndiceEnDisco(resolverArchivoIndice(arb), arb, tipo);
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

    // guarda el arbol B en binario dentro de su archivo .idx
    public void guardarIndiceEnDisco(File archivoIdx, ArbolB arbol, TipoDato tipoCampo) throws Exception {
        DataOutputStream dos = new DataOutputStream(new FileOutputStream(archivoIdx));
        dos.writeInt(MAGICO_IDX);
        dos.writeInt(arbol.getGrado());
        dos.writeBoolean(arbol.isEsUnico());
        dos.writeInt(tipoCampo.ordinal());
        dos.writeInt(arbol.getCantidadEntradas());
        escribirNodoRecursivo(dos, arbol.getRaiz(), tipoCampo); // guarda los nodos en preorden
        dos.flush();
        dos.close();
    }

    private void escribirNodoRecursivo(DataOutputStream dos, NodoB nodo, TipoDato tipo) throws Exception {
        dos.writeBoolean(nodo.isEsHoja());
        int cant = nodo.getCantidadLlaves();
        dos.writeInt(cant);

        for (int i = 0; i < cant; i++) {
            Object llave = nodo.getLlaves()[i].getLlave();
            if (tipo == TipoDato.ENTERO) {
                dos.writeInt(((Number) llave).intValue());
            } else if (tipo == TipoDato.DECIMAL) {
                dos.writeDouble(((Number) llave).doubleValue());
            } else if (tipo == TipoDato.BOOLEANO) {
                dos.writeBoolean((Boolean) llave);
            } else {
                dos.writeUTF(llave.toString());
            }
            dos.writeLong(nodo.getLlaves()[i].getOffset());
        }

        if (!nodo.isEsHoja()) {
            for (int h = 0; h <= cant; h++) {
                escribirNodoRecursivo(dos, nodo.getHijos()[h], tipo);
            }
        }
    }

    // lee un archivo .idx y arma los nodos del arbol B en memoria
    public void cargarIndiceDesdeDisco(File archivoIdx, ArbolB destino, TipoDato tipoEsperado) throws Exception {
        DataInputStream dis = new DataInputStream(new FileInputStream(archivoIdx));
        try {
            int magico = dis.readInt();
            int orden = dis.readInt();
            boolean unico = dis.readBoolean();
            TipoDato tipoGuardado = TipoDato.values()[dis.readInt()];
            int total = dis.readInt();

            if (magico != MAGICO_IDX || tipoGuardado != tipoEsperado || orden != destino.getGrado()) {
                throw new Exception("Indice desactualizado");
            }
            destino.setEsUnico(unico);
            destino.setRaiz(leerNodoRecursivo(dis, orden, unico, tipoGuardado));
            destino.setCantidadEntradas(total);
        } finally {
            dis.close();
        }
    }

    private NodoB leerNodoRecursivo(DataInputStream dis, int orden, boolean unico, TipoDato tipo) throws Exception {
        boolean esHoja = dis.readBoolean();
        int cant = dis.readInt();
        NodoB nodo = new NodoB(orden, esHoja);
        nodo.setCantidadLlaves(cant);

        for (int i = 0; i < cant; i++) {
            Comparable llave;
            if (tipo == TipoDato.ENTERO) {
                llave = dis.readInt();
            } else if (tipo == TipoDato.DECIMAL) {
                llave = dis.readDouble();
            } else if (tipo == TipoDato.BOOLEANO) {
                llave = dis.readBoolean();
            } else {
                llave = dis.readUTF();
            }
            long offset = dis.readLong();
            nodo.getLlaves()[i] = new Indice(llave, offset, unico);
        }

        if (!esHoja) {
            for (int h = 0; h <= cant; h++) {
                nodo.setUnHijo(h, leerNodoRecursivo(dis, orden, unico, tipo));
            }
        }
        return nodo;
    }

    // recorre el archivo .dat leyendo registro por registro para volver a llenar un arbol B
    public void reconstruirArbolDesdeDatos(ArbolB arbol) throws Exception {
        arbol.limpiar();
        int posCampo = obtenerPosicionCampo(arbol.getCampo());
        if (posCampo < 0 || archivoActual == null || !archivoActual.exists() || archivoActual.length() <= TAM_ENCABEZADO) {
            return;
        }
        RandomAccessFile raf = new RandomAccessFile(archivoActual, "r");
        long offset = TAM_ENCABEZADO;
        long fin = raf.length();

        while (offset < fin) {
            Registro reg = IORegistros.leerRegistroEnOffset(raf, offset, md.getCampos());
            if (reg.isActivo() && reg.getValores() != null && posCampo < reg.getValores().size()) {
                Object val = reg.getValores().get(posCampo);
                if (val != null) {
                    arbol.insertar(aComparable(val), offset);
                }
            }
            if (reg.getTamanoBytes() <= 0) {
                break;
            }
            offset += reg.getTamanoBytes();
        }
        raf.close();
    }

    public void reconstruirTodosLosIndices() throws Exception {
        if (md == null) {
            return;
        }
        for (int i = 0; i < md.getIndices().size(); i++) {
            reconstruirArbolDesdeDatos(md.getIndices().get(i));
        }
        this.modificado = true;
    }

    public int obtenerPosicionCampo(String nombreCampo) {
        if (md == null || nombreCampo == null) {
            return -1;
        }
        for (int i = 0; i < md.getCampos().size(); i++) {
            if (md.getCampos().get(i).getNombre().equalsIgnoreCase(nombreCampo)) {
                return i;
            }
        }
        return -1;
    }

    public ArbolB obtenerArbolDeCampo(String nombreCampo) {
        if (md == null || nombreCampo == null) {
            return null;
        }
        for (int i = 0; i < md.getIndices().size(); i++) {
            if (md.getIndices().get(i).getCampo().equalsIgnoreCase(nombreCampo)) {
                return md.getIndices().get(i);
            }
        }
        return null;
    }

    public ArbolB obtenerArbolPrimario() {
        if (md == null || !md.isLlaveEstablecida() || md.getCampos().isEmpty()) {
            return null;
        }
        return obtenerArbolDeCampo(md.getCampos().get(0).getNombre());
    }

    // crea un arbol B nuevo para un campo secundario y lo llena con los registros actuales
    public void crearIndiceSecundario(String nombreCampo, int orden, boolean unico) throws Exception {
        if (orden < 3) {
            throw new Exception("El orden minimo es 3");
        }
        if (obtenerArbolDeCampo(nombreCampo) != null) {
            throw new Exception("Ese campo ya tiene indice");
        }
        int pos = obtenerPosicionCampo(nombreCampo);
        if (pos < 0) {
            throw new Exception("No existe el campo");
        }
        Campo c = md.getCampos().get(pos);
        ArbolB nuevo = new ArbolB(c.getNombre(), orden, unico, md.getArchivo() + "_" + c.getNombre() + ".idx");
        reconstruirArbolDesdeDatos(nuevo);
        md.getIndices().add(nuevo);
        this.modificado = true;
    }

    public void cerrarArchivo() throws Exception {
        if (md == null) {
            return;
        }
        if (this.modificado) {
            guardarArchivo();
        }
        if (this.archivoActual != null && this.archivoActual.exists()) {
            this.archivoActual.delete(); // borramos el archivo _temp.dat
        }
        this.md = null;
        this.archivoOriginal = null;
        this.archivoActual = null;
        this.modificado = false;
    }

    public void crearCampo(String nombre, TipoDato tipo, int longitudMax, boolean obligatorio, String valorPred, boolean esLlave, ArrayList<String> valoresEnum) throws Exception {
        if (md.getRegistrosActivos() > 0) {
            throw new Exception("No se pueden cambiar campos si ya hay registros");
        }
        md.agregarCampo(nombre, tipo, longitudMax, obligatorio, valorPred, esLlave, valoresEnum);
        this.modificado = true;
    }

    public void modificarCampo(String nombreAntiguo, String nuevoNombre, TipoDato nuevoTipo, int nuevaLongitud, ArrayList<String> valoresEnum) throws Exception {
        if (md.getRegistrosActivos() > 0) {
            throw new Exception("No se pueden cambiar campos si ya hay registros");
        }
        if (nuevoNombre == null || nuevoNombre.trim().equals("")) {
            throw new Exception("El nombre no puede estar vacio");
        }
        int pos = obtenerPosicionCampo(nombreAntiguo);
        if (pos < 0) {
            throw new Exception("No se encontro el campo");
        }
        if (nuevoTipo == TipoDato.TEXTO && nuevaLongitud < 1) {
            throw new Exception("Longitud invalida");
        }
        if (nuevoTipo == TipoDato.ENUM && (valoresEnum == null || valoresEnum.isEmpty())) {
            throw new Exception("Ingrese opciones para el ENUM");
        }

        Campo actual = md.getCampos().get(pos);
        if (!nombreAntiguo.equalsIgnoreCase(nuevoNombre.trim())) {
            if (obtenerPosicionCampo(nuevoNombre.trim()) != -1) {
                throw new Exception("Ya existe un campo con ese nombre");
            }
            ArbolB arb = obtenerArbolDeCampo(nombreAntiguo);
            if (arb != null) {
                arb.setCampo(nuevoNombre.trim());
                arb.setArchivoDeIndice(md.getArchivo() + "_" + nuevoNombre.trim() + ".idx");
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
        if (md.getRegistrosActivos() > 0) {
            throw new Exception("No se pueden cambiar campos si ya hay registros");
        }
        int pos = obtenerPosicionCampo(nombreCampo);
        if (pos < 0) {
            throw new Exception("No existe el campo");
        }
        md.borrarCampo(pos);
        for (int i = md.getIndices().size() - 1; i >= 0; i--) {
            if (md.getIndices().get(i).getCampo().equalsIgnoreCase(nombreCampo)) {
                File fIdx = resolverArchivoIndice(md.getIndices().get(i));
                if (fIdx.exists()) {
                    fIdx.delete();
                }
                md.getIndices().remove(i);
            }
        }
        this.modificado = true;
    }

    public ArrayList<Campo> listarCampos() {
        return md.getCampos();
    }

    public MetaData getMetadataActual() {
        return md;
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
