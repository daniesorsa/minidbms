package edu.unitec.minidbms.storage;

import edu.unitec.minidbms.btree.ArbolB;
import edu.unitec.minidbms.btree.Indice;
import edu.unitec.minidbms.btree.NodoB;
import edu.unitec.minidbms.modelo.Campo;
import edu.unitec.minidbms.modelo.IndiceDefinido;
import edu.unitec.minidbms.modelo.MetaData;
import edu.unitec.minidbms.modelo.Registro;
import edu.unitec.minidbms.modelo.TipoDato;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.util.ArrayList;

/**
 * Gestiona la persistencia en disco (.idx), carga en memoria, reconstrucción y
 * verificación de integridad de los Árboles B asociados a un archivo de datos (.dat).
 *
 * Formato binario propio del archivo de índice (.idx) — sin ObjectOutputStream:
 * [Encabezado del archivo .idx]
 * - MAGICO_IDX (4B int = 0x49445832 -> "IDX2")
 * - orden      (4B int: vías m del Árbol B, ej. 6)
 * - esUnico    (1B boolean)
 * - tipoDato   (4B int: ordinal de TipoDato del campo indexado)
 * - entradas   (4B int: total de pares llave+offset almacenados)
 *
 * [Nodos del Árbol B escritos recursivamente en preorden]
 * Por cada nodo:
 * - esHoja         (1B boolean)
 * - cantidadLlaves (4B int)
 * - Por cada llave i = 0 .. cantidadLlaves - 1:
 *     - valor de la llave según TipoDato (int 4B / double 8B / boolean 1B / UTF-8 String)
 *     - offset del registro en el .dat (8B long)
 * - Si !esHoja: se escriben recursivamente los `cantidadLlaves + 1` nodos hijos.
 */
public class IOIndices {

    public static final int MAGICO_IDX = 0x49445832; // "IDX2"

    /**
     * Convierte un valor de campo deserializado a su representación Comparable para el Árbol B.
     * Todos los tipos soportados por Mini DBMS (Integer, Double, Boolean, String) implementan Comparable.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Comparable aComparable(Object valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof Comparable) {
            return (Comparable) valor;
        }
        return valor.toString();
    }

    /**
     * Resuelve el archivo físico .idx en la misma carpeta donde vive el archivo .dat original.
     */
    public static File resolverArchivoIndice(File archivoOriginalDat, IndiceDefinido definicion) {
        File carpeta = (archivoOriginalDat != null) ? archivoOriginalDat.getParentFile() : null;
        return (carpeta != null)
                ? new File(carpeta, definicion.getArchivoDeIndice())
                : new File(definicion.getArchivoDeIndice());
    }

    /**
     * Localiza la posición (columna 0..N-1) de un campo por su nombre dentro de MetaData.
     */
    public static int obtenerPosicionCampo(MetaData md, String nombreCampo) {
        ArrayList<Campo> campos = md.getCampos();
        for (int i = 0; i < campos.size(); i++) {
            if (campos.get(i).getNombre().equalsIgnoreCase(nombreCampo)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Guarda un Árbol B completo en su archivo binario .idx correspondiente.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void guardarIndiceEnDisco(File archivoIdx, ArbolB arbol, TipoDato tipoCampo) throws Exception {
        if (archivoIdx.getParentFile() != null && !archivoIdx.getParentFile().exists()) {
            archivoIdx.getParentFile().mkdirs();
        }
        try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(archivoIdx)))) {
            // 1. Encabezado del archivo de índice (orden y número total de llaves, según PDF pág. 2)
            dos.writeInt(MAGICO_IDX);
            dos.writeInt(arbol.getGrado());
            dos.writeBoolean(arbol.isEsUnico());
            dos.writeInt(tipoCampo.ordinal());
            dos.writeInt(arbol.getCantidadEntradas());

            // 2. Nodos del árbol en preorden preservando exactamente su estructura de divisiones/fusiones
            escribirNodoRecursivo(dos, arbol.getRaiz(), tipoCampo);
            dos.flush();
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void escribirNodoRecursivo(DataOutputStream dos, NodoB nodo, TipoDato tipoCampo) throws Exception {
        dos.writeBoolean(nodo.isEsHoja());
        int cant = nodo.getCantidadLlaves();
        dos.writeInt(cant);

        Indice[] llaves = nodo.getLlaves();
        for (int i = 0; i < cant; i++) {
            escribirValorLlave(dos, llaves[i].getLlave(), tipoCampo);
            dos.writeLong(llaves[i].getOffset());
        }

        if (!nodo.isEsHoja()) {
            NodoB[] hijos = nodo.getHijos();
            for (int h = 0; h <= cant; h++) {
                escribirNodoRecursivo(dos, hijos[h], tipoCampo);
            }
        }
    }

    private static void escribirValorLlave(DataOutputStream dos, Object llave, TipoDato tipo) throws Exception {
        switch (tipo) {
            case ENTERO:
                dos.writeInt(((Number) llave).intValue());
                break;
            case DECIMAL:
                dos.writeDouble(((Number) llave).doubleValue());
                break;
            case BOOLEANO:
                dos.writeBoolean((Boolean) llave);
                break;
            default: // TEXTO, FECHA, ENUM se persisten en UTF-8
                dos.writeUTF(llave.toString());
                break;
        }
    }

    /**
     * Carga un Árbol B completo a memoria desde su archivo .idx en disco.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ArbolB cargarIndiceDesdeDisco(File archivoIdx, TipoDato tipoEsperado) throws Exception {
        try (DataInputStream dis = new DataInputStream(new BufferedInputStream(new FileInputStream(archivoIdx)))) {
            int magico = dis.readInt();
            if (magico != MAGICO_IDX) {
                throw new Exception("Formato de archivo de índice inválido: " + archivoIdx.getName());
            }
            int orden = dis.readInt();
            boolean esUnico = dis.readBoolean();
            int ordinalTipo = dis.readInt();
            TipoDato tipoGuardado = TipoDato.values()[ordinalTipo];
            if (tipoGuardado != tipoEsperado) {
                throw new Exception("El tipo del índice (" + tipoGuardado + ") no coincide con el campo (" + tipoEsperado + ")");
            }
            int totalEntradas = dis.readInt();

            ArbolB arbol = new ArbolB(orden, esUnico);
            NodoB raiz = leerNodoRecursivo(dis, orden, esUnico, tipoGuardado);
            arbol.setRaiz(raiz);
            arbol.setCantidadEntradas(totalEntradas);
            return arbol;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static NodoB leerNodoRecursivo(DataInputStream dis, int orden, boolean esUnico, TipoDato tipo) throws Exception {
        boolean esHoja = dis.readBoolean();
        int cant = dis.readInt();

        NodoB nodo = new NodoB(orden, esHoja);
        nodo.setCantidadLlaves(cant);

        for (int i = 0; i < cant; i++) {
            Comparable llave = leerValorLlave(dis, tipo);
            long offset = dis.readLong();
            nodo.getLlaves()[i] = new Indice(llave, offset, esUnico);
        }

        if (!esHoja) {
            for (int h = 0; h <= cant; h++) {
                nodo.setUnHijo(h, leerNodoRecursivo(dis, orden, esUnico, tipo));
            }
        }
        return nodo;
    }

    @SuppressWarnings("rawtypes")
    private static Comparable leerValorLlave(DataInputStream dis, TipoDato tipo) throws Exception {
        switch (tipo) {
            case ENTERO:
                return Integer.valueOf(dis.readInt());
            case DECIMAL:
                return Double.valueOf(dis.readDouble());
            case BOOLEANO:
                return Boolean.valueOf(dis.readBoolean());
            default:
                return dis.readUTF();
        }
    }

    /**
     * Reconstruye desde cero un Árbol B recorriendo secuencialmente el archivo de datos (.dat)
     * registro por registro en flujo (sin cargar nunca todos los registros a memoria).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ArbolB reconstruirArbolDesdeDatos(File archivoDatos, MetaData md, IndiceDefinido definicion) throws Exception {
        int posCampo = obtenerPosicionCampo(md, definicion.getCampo());
        if (posCampo < 0) {
            throw new Exception("No existe el campo '" + definicion.getCampo() + "' para construir el índice.");
        }

        ArbolB arbol = new ArbolB(definicion.getOrden(), definicion.isUnico());
        if (archivoDatos == null || !archivoDatos.exists() || archivoDatos.length() <= IOEncabezado.TAM_ENCABEZADO) {
            return arbol;
        }

        try (RandomAccessFile raf = new RandomAccessFile(archivoDatos, "r")) {
            long offset = IOEncabezado.TAM_ENCABEZADO;
            long fin = raf.length();

            while (offset < fin) {
                Registro reg = IORegistros.leerRegistroEnOffset(raf, offset, md.getCampos());
                if (reg.isActivo() && reg.getValores() != null && posCampo < reg.getValores().size()) {
                    Object valor = reg.getValores().get(posCampo);
                    // Solo indexamos valores no nulos (la llave primaria nunca es nula)
                    if (valor != null) {
                        arbol.insertar(aComparable(valor), offset);
                    }
                }
                if (reg.getTamanoBytes() <= 0) {
                    break;
                }
                offset += reg.getTamanoBytes();
            }
        }
        return arbol;
    }

    /**
     * Verifica la integridad entre un Árbol B en memoria y el archivo de datos (.dat):
     * comprueba que cada offset almacenado en el árbol apunte a un bloque activo dentro del .dat
     * y que el valor guardado en ese registro coincida exactamente con la llave del índice.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean verificarIntegridadIndice(File archivoDatos, MetaData md, IndiceDefinido definicion, ArbolB arbol) {
        try {
            int posCampo = obtenerPosicionCampo(md, definicion.getCampo());
            if (posCampo < 0 || archivoDatos == null || !archivoDatos.exists()) {
                return false;
            }
            // Si es el índice primario obligatorio, el total de entradas debe coincidir con registrosActivos
            if (posCampo == 0 && md.isLlaveEstablecida() && arbol.getCantidadEntradas() != md.getRegistrosActivos()) {
                return false;
            }

            ArrayList<Indice> entradas = arbol.obtenerEntradasEnOrden();
            if (entradas.size() != arbol.getCantidadEntradas()) {
                return false;
            }

            Campo campo = md.getCampos().get(posCampo);
            try (RandomAccessFile raf = new RandomAccessFile(archivoDatos, "r")) {
                long fin = raf.length();
                for (Indice entrada : entradas) {
                    long off = entrada.getOffset();
                    if (off < IOEncabezado.TAM_ENCABEZADO || off >= fin) {
                        return false;
                    }
                    Registro reg = IORegistros.leerRegistroEnOffset(raf, off, md.getCampos());
                    if (!reg.isActivo() || reg.getValores() == null) {
                        return false;
                    }
                    Object valDisco = reg.getValores().get(posCampo);
                    if (!IOEncabezado.sonLlavesIguales(campo.getTipoDato(), entrada.getLlave(), valDisco)) {
                        return false;
                    }
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
