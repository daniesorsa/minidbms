package edu.unitec.minidbms.storage;

import edu.unitec.minidbms.btree.ArbolB;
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

/**
 * Gestiona el ciclo de vida del archivo de datos (.dat), su encabezado fijo de 102,400 bytes,
 * la copia temporal de trabajo (_temp.dat) y los Árboles B en memoria sincronizados con sus
 * respectivos archivos de índice (.idx).
 */
public class IOEncabezado {

    public static final int NUMERO = 1;
    public static final int VERSION = 2;
    public static final int TAM_ENCABEZADO = 102400;

    private MetaData md;
    private File archivoOriginal;
    private File archivoActual;
    private boolean modificado;

    /**
     * Lista paralela a md.getIndices(): el elemento i en arbolesIndices corresponde
     * exactamente al Árbol B cargado en memoria para md.getIndices().get(i).
     */
    @SuppressWarnings("rawtypes")
    private ArrayList<ArbolB> arbolesIndices;

    public IOEncabezado() {
        this.md = null;
        this.archivoOriginal = null;
        this.archivoActual = null;
        this.modificado = false;
        this.arbolesIndices = new ArrayList<>();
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
        this.arbolesIndices = new ArrayList<>();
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

            // Si el archivo tenía llave primaria definida pero aún no tenía entrada en md.getIndices(), la garantizamos
            if (nuevaMd.isLlaveEstablecida() && !nuevaMd.getCampos().isEmpty() && nuevaMd.getIndices().isEmpty()) {
                String nombrePk = nuevaMd.getCampos().get(0).getNombre();
                nuevaMd.getIndices().add(new IndiceDefinido(nombrePk, 6, true, nuevaMd.getArchivo() + "_" + nombrePk + ".idx"));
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

            // Cargamos cada Árbol B desde su archivo .idx en disco (o lo reconstruimos si el .idx aún no existía o quedó desfasado)
            cargarOReconstruirIndicesAlAbrir();
            this.modificado = false;
        } catch (Exception e) {
            throw new Exception("El archivo está dañado o tiene un formato inválido: " + e.getMessage());
        }
    }

    /**
     * Al abrir un archivo .dat, intenta cargar en memoria cada Árbol B desde su archivo .idx.
     * Si el archivo .idx todavía no existe (por ejemplo, archivos de prueba creados antes de persistir índices)
     * o si no pasa la verificación de integridad contra el .dat, reconstruye el Árbol B en flujo desde el .dat.
     */
    @SuppressWarnings("rawtypes")
    private void cargarOReconstruirIndicesAlAbrir() throws Exception {
        this.arbolesIndices = new ArrayList<>();
        for (IndiceDefinido def : md.getIndices()) {
            int posCampo = IOIndices.obtenerPosicionCampo(md, def.getCampo());
            if (posCampo < 0) {
                this.arbolesIndices.add(new ArbolB(def.getOrden(), def.isUnico()));
                continue;
            }
            TipoDato tipoCampo = md.getCampos().get(posCampo).getTipoDato();
            File archivoIdx = IOIndices.resolverArchivoIndice(archivoOriginal, def);

            ArbolB arbolCargado = null;
            if (archivoIdx.exists()) {
                try {
                    ArbolB candidato = IOIndices.cargarIndiceDesdeDisco(archivoIdx, tipoCampo);
                    if (candidato.getGrado() == def.getOrden()
                            && IOIndices.verificarIntegridadIndice(archivoActual, md, def, candidato)) {
                        arbolCargado = candidato;
                    }
                } catch (Exception ignorado) {
                    // Si el .idx estaba corrupto o desactualizado, lo reconstruimos limpiamente abajo
                }
            }

            if (arbolCargado == null) {
                arbolCargado = IOIndices.reconstruirArbolDesdeDatos(archivoActual, md, def);
                IOIndices.guardarIndiceEnDisco(archivoIdx, arbolCargado, tipoCampo);
            }
            this.arbolesIndices.add(arbolCargado);
        }
    }

    /**
     * Persiste tanto el archivo de datos (.dat con encabezado de 102,400B + registros)
     * como todos los archivos de índice (.idx) de los Árboles B en memoria.
     */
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

        // Guardamos todos los Árboles B activos en sus respectivos archivos compañeros .idx
        guardarTodosLosIndicesEnDisco();
        this.modificado = false;
    }

    @SuppressWarnings("rawtypes")
    private void guardarTodosLosIndicesEnDisco() throws Exception {
        sincronizarListaArboles();
        for (int i = 0; i < md.getIndices().size(); i++) {
            IndiceDefinido def = md.getIndices().get(i);
            int posCampo = IOIndices.obtenerPosicionCampo(md, def.getCampo());
            if (posCampo >= 0) {
                TipoDato tipoCampo = md.getCampos().get(posCampo).getTipoDato();
                File archivoIdx = IOIndices.resolverArchivoIndice(archivoOriginal, def);
                IOIndices.guardarIndiceEnDisco(archivoIdx, arbolesIndices.get(i), tipoCampo);
            }
        }
    }

    /**
     * Garantiza que arbolesIndices tenga un ArbolB instanciado por cada IndiceDefinido en MetaData.
     */
    @SuppressWarnings("rawtypes")
    public void sincronizarListaArboles() throws Exception {
        if (md == null) {
            return;
        }
        while (arbolesIndices.size() < md.getIndices().size()) {
            IndiceDefinido def = md.getIndices().get(arbolesIndices.size());
            ArbolB nuevo = IOIndices.reconstruirArbolDesdeDatos(archivoActual, md, def);
            arbolesIndices.add(nuevo);
        }
    }

    /**
     * Reconstruye desde cero todos los Árboles B definidos en MetaData a partir de los registros
     * activos actualmente escritos en archivoActual (_temp.dat).
     */
    @SuppressWarnings("rawtypes")
    public void reconstruirTodosLosIndices() throws Exception {
        if (md == null || archivoActual == null) {
            throw new Exception("No hay ningún archivo abierto para reconstruir sus índices.");
        }
        this.arbolesIndices.clear();
        for (IndiceDefinido def : md.getIndices()) {
            ArbolB reconstruido = IOIndices.reconstruirArbolDesdeDatos(archivoActual, md, def);
            this.arbolesIndices.add(reconstruido);
        }
        this.modificado = true;
    }

    /**
     * Verifica que todos los Árboles B en memoria apunten únicamente a registros activos válidos
     * con las mismas llaves en el archivo de datos actual.
     */
    public boolean verificarIntegridadTodosLosIndices() throws Exception {
        if (md == null || archivoActual == null) {
            throw new Exception("No hay ningún archivo abierto.");
        }
        sincronizarListaArboles();
        for (int i = 0; i < md.getIndices().size(); i++) {
            if (!IOIndices.verificarIntegridadIndice(archivoActual, md, md.getIndices().get(i), arbolesIndices.get(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Retorna el Árbol B asociado al nombre de un campo si dicho campo está indexado, o null si no tiene índice.
     */
    @SuppressWarnings("rawtypes")
    public ArbolB obtenerArbolDeCampo(String nombreCampo) throws Exception {
        if (md == null || nombreCampo == null) {
            return null;
        }
        sincronizarListaArboles();
        for (int i = 0; i < md.getIndices().size(); i++) {
            if (md.getIndices().get(i).getCampo().equalsIgnoreCase(nombreCampo)) {
                return arbolesIndices.get(i);
            }
        }
        return null;
    }

    /**
     * Retorna el Árbol B del índice primario obligatorio (primer campo / llave primaria), o null si aún no hay llave.
     */
    @SuppressWarnings("rawtypes")
    public ArbolB obtenerArbolPrimario() throws Exception {
        if (md == null || !md.isLlaveEstablecida() || md.getCampos().isEmpty()) {
            return null;
        }
        return obtenerArbolDeCampo(md.getCampos().get(0).getNombre());
    }

    @SuppressWarnings("rawtypes")
    public ArrayList<ArbolB> getArbolesIndices() throws Exception {
        sincronizarListaArboles();
        return arbolesIndices;
    }

    /**
     * Crea un índice secundario (único o no único, orden configurable) sobre un campo existente
     * y lo construye inmediatamente en flujo a partir del archivo de datos.
     */
    @SuppressWarnings("rawtypes")
    public void crearIndiceSecundario(String nombreCampo, int orden, boolean unico) throws Exception {
        if (md == null) {
            throw new Exception("No hay archivos abiertos");
        }
        if (orden < 3) {
            throw new Exception("El orden del Árbol B debe ser de al menos 3 vías.");
        }
        int pos = buscarIndiceCampo(nombreCampo);
        for (IndiceDefinido existente : md.getIndices()) {
            if (existente.getCampo().equalsIgnoreCase(nombreCampo)) {
                throw new Exception("El campo '" + nombreCampo + "' ya tiene un índice definido.");
            }
        }
        Campo campo = md.getCampos().get(pos);
        String nombreIdx = md.getArchivo() + "_" + campo.getNombre() + ".idx";
        IndiceDefinido nuevoDef = new IndiceDefinido(campo.getNombre(), orden, unico, nombreIdx);
        ArbolB arbolConstruido = IOIndices.reconstruirArbolDesdeDatos(archivoActual, md, nuevoDef);

        md.getIndices().add(nuevoDef);
        sincronizarListaArboles();
        if (arbolesIndices.size() == md.getIndices().size()) {
            arbolesIndices.set(md.getIndices().size() - 1, arbolConstruido);
        } else {
            arbolesIndices.add(arbolConstruido);
        }
        this.modificado = true;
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
        this.arbolesIndices.clear();
        this.modificado = false;
    }

    public void crearCampo(String nombre, TipoDato tipo, int longitudMax, boolean obligatorio, String valorPred, boolean esLlavePrimaria, ArrayList<String> valoresEnum) throws Exception {
        if (md == null) {
            throw new Exception("Debe crear o abrir un archivo primero");
        }
        if (md.getRegistrosActivos() > 0) {
            throw new Exception("No se puede crear, eliminar ni modificar campos con registros activos!");
        }
        int longitud = (tipo == TipoDato.TEXTO) ? longitudMax : 0;
        int indicesAntes = md.getIndices().size();
        md.agregarCampo(nombre, tipo, longitud, obligatorio, valorPred, esLlavePrimaria, valoresEnum);
        // Si se acaba de crear la llave primaria, instanciamos su Árbol B primario en memoria
        if (md.getIndices().size() > indicesAntes) {
            sincronizarListaArboles();
        }
        this.modificado = true;
    }

    public void modificarCampo(String nombreAntiguo, String nuevoNombre, TipoDato nuevoTipo, int nuevaLongitud, ArrayList<String> valoresEnum) throws Exception {
        if (md == null) {
            throw new Exception("No hay archivos abiertos");
        }
        if (md.getRegistrosActivos() > 0) {
            throw new Exception("No se puede crear, eliminar ni modificar campos con registros activos!");
        }
        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            throw new Exception("El nuevo nombre no puede estar en blanco");
        }
        int indice = buscarIndiceCampo(nombreAntiguo);
        Campo campoActual = md.getCampos().get(indice);
        TipoDato tipoAnterior = campoActual.getTipoDato();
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
                    ind.setArchivoDeIndice(md.getArchivo() + "_" + nuevoNombre + ".idx");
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
        // Si cambió el tipo de un campo indexado, reconstruimos los índices para que las llaves tengan el nuevo tipo Comparable
        if (tipoAnterior != nuevoTipo) {
            reconstruirTodosLosIndices();
        }
        this.modificado = true;
    }

    public int buscarIndiceCampo(String nombreCampo) throws Exception {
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
        if (md.getRegistrosActivos() > 0) {
            throw new Exception("No se puede crear, eliminar ni modificar campos con registros activos!");
        }
        for (int i = 0; i < md.getCampos().size(); i++) {
            if (md.getCampos().get(i).getNombre().equalsIgnoreCase(nombreCampo)) {
                md.borrarCampo(i);
                // Si el campo borrado tenía un índice secundario definido, lo eliminamos también de memoria y metadata
                sincronizarListaArboles();
                for (int idx = md.getIndices().size() - 1; idx >= 0; idx--) {
                    if (md.getIndices().get(idx).getCampo().equalsIgnoreCase(nombreCampo)) {
                        File archIdx = IOIndices.resolverArchivoIndice(archivoOriginal, md.getIndices().get(idx));
                        Files.deleteIfExists(archIdx.toPath());
                        md.getIndices().remove(idx);
                        if (idx < arbolesIndices.size()) {
                            arbolesIndices.remove(idx);
                        }
                    }
                }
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
