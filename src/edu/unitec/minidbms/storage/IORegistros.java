package edu.unitec.minidbms.storage;

import edu.unitec.minidbms.availlist.AvailList;
import edu.unitec.minidbms.availlist.HuecoAvailList;
import edu.unitec.minidbms.btree.ArbolB;
import edu.unitec.minidbms.btree.Indice;
import edu.unitec.minidbms.modelo.Campo;
import edu.unitec.minidbms.modelo.IndiceDefinido;
import edu.unitec.minidbms.modelo.MetaData;
import edu.unitec.minidbms.modelo.Registro;
import edu.unitec.minidbms.modelo.TipoDato;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

/**
 * Núcleo de almacenamiento de registros de longitud variable en disco (.dat).
 * Coordina de manera atómica:
 * 1. El archivo físico de registros (.dat sobre la copia temporal _temp.dat).
 * 2. La lista doblemente enlazada de espacio libre en disco (AvailList).
 * 3. Todos los índices en memoria (ArbolB primario y secundarios) sincronizados por offset.
 */
public class IORegistros {

    // Estructura de cada registro activo en disco:
    // [4B tamTotal] + [1B activo=1] + [4B tamTextoUTF8] + [bytes campos separados por '|'] + [relleno opcional] + [4B tamTotal final (boundary tag)]
    public static final char DELIMITADOR = '|';
    public static final int BYTES_TAM_TOTAL = 4;
    public static final int BYTES_ACTIVO = 1;
    public static final int BYTES_TAM_TEXTO = 4;
    public static final int BYTES_FINALES_TAM_TOTAL = 4;
    public static final int BYTES_ESTRUCTURA_RESGISTRO = BYTES_TAM_TOTAL + BYTES_ACTIVO + BYTES_TAM_TEXTO + BYTES_FINALES_TAM_TOTAL;

    /**
     * Resultado de una operación de búsqueda (exacta o por rango, con índice o secuencial),
     * incluyendo las métricas exigidas por el PDF (pág. 7).
     */
    public static class ResultadoBusqueda {
        public final ArrayList<Registro> registros;
        public final int registrosLeidosDisco;
        public final int nodosVisitadosArbol;
        public final double tiempoMs;
        public final boolean usoIndice;

        public ResultadoBusqueda(ArrayList<Registro> registros, int registrosLeidosDisco, int nodosVisitadosArbol, double tiempoMs, boolean usoIndice) {
            this.registros = registros;
            this.registrosLeidosDisco = registrosLeidosDisco;
            this.nodosVisitadosArbol = nodosVisitadosArbol;
            this.tiempoMs = tiempoMs;
            this.usoIndice = usoIndice;
        }
    }

    private IOEncabezado ioEncabezado;
    private AvailList gestorAvailList;

    public IORegistros(IOEncabezado ioEncabezado) {
        this.ioEncabezado = ioEncabezado;
        this.gestorAvailList = new AvailList();
    }

    /**
     * Inserta un nuevo registro de longitud variable conectando:
     * 1. Conversión y validación de tipos/obligatoriedad/longitud de cada campo.
     * 2. Validación en O(log n) contra TODOS los Árboles B únicos (llave primaria e índices secundarios únicos).
     * 3. Reserva de espacio en la AvailList (First-Fit / Best-Fit / Worst-Fit con división de hueco) o al final del archivo.
     * 4. Escritura del bloque con boundary tag en disco.
     * 5. Inserción del par (llave, offsetAsignado) en todos los Árboles B definidos en MetaData.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Registro insertarRegistro(ArrayList<String> entradas) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();
        ArrayList<Campo> campos = md.getCampos();

        // 1. Convertimos y validamos todas las cadenas crudas según su Campo
        ArrayList<Object> valores = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            valores.add(IOEncabezado.serializarCampoDeRegistro(campos.get(i), entradas.get(i)));
        }

        // 2. Validamos unicidad usando los Árboles B en memoria (sin escanear todo el archivo secuencialmente)
        ioEncabezado.sincronizarListaArboles();
        ArrayList<IndiceDefinido> definiciones = md.getIndices();
        ArrayList<ArbolB> arboles = ioEncabezado.getArbolesIndices();

        for (int idx = 0; idx < definiciones.size(); idx++) {
            IndiceDefinido def = definiciones.get(idx);
            if (def.isUnico()) {
                int posCampo = IOIndices.obtenerPosicionCampo(md, def.getCampo());
                if (posCampo >= 0 && valores.get(posCampo) != null) {
                    Comparable llaveCandidata = IOIndices.aComparable(valores.get(posCampo));
                    if (arboles.get(idx).buscar(llaveCandidata) != -1L) {
                        if (posCampo == 0 && md.isLlaveEstablecida()) {
                            throw new Exception("La llave primaria '" + llaveCandidata + "' ya existe.");
                        }
                        throw new Exception("El valor '" + llaveCandidata + "' ya existe en el índice único del campo '" + def.getCampo() + "'.");
                    }
                }
            }
        }

        // 3. Reservamos hueco en la AvailList (o al final del .dat) y escribimos el bloque activo
        Registro insertado;
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            byte[] bytesContenido = serializarDatos(campos, valores);
            int tamNatural = BYTES_ESTRUCTURA_RESGISTRO + bytesContenido.length;
            HuecoAvailList espacio = gestorAvailList.reservarEspacio(raf, md, tamNatural);
            byte[] bloqueActivo = bloqueDatosEnBytes(bytesContenido, espacio.getTamano());

            raf.seek(espacio.getOffset());
            raf.write(bloqueActivo);

            md.setRegistrosActivos(md.getRegistrosActivos() + 1);
            insertado = new Registro(espacio.getOffset(), espacio.getTamano(), true, valores);
        }

        // 4. Insertamos el nuevo (valor, offset) en cada Árbol B definido en el archivo
        for (int idx = 0; idx < definiciones.size(); idx++) {
            IndiceDefinido def = definiciones.get(idx);
            int posCampo = IOIndices.obtenerPosicionCampo(md, def.getCampo());
            if (posCampo >= 0 && valores.get(posCampo) != null) {
                arboles.get(idx).insertar(IOIndices.aComparable(valores.get(posCampo)), insertado.getOffset());
            }
        }

        ioEncabezado.setModificado(true);
        return insertado;
    }

    /**
     * Elimina lógicamente el registro ubicado en `offset`:
     * 1. Lee el registro actual para conocer sus valores indexados y su longitud física.
     * 2. Libera su bloque en la AvailList (fusionando huecos vecinos izquierdo y derecho si existen).
     * 3. Elimina sus entradas (llave, offset) de TODOS los Árboles B definidos en el archivo.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Registro borrarRegistro(long offset) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();
        ioEncabezado.sincronizarListaArboles();

        Registro eliminado;
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            raf.seek(offset);
            int longitud = raf.readInt();
            boolean activo = raf.readBoolean();
            if (!activo) {
                throw new Exception("El registro en el offset " + offset + " ya está eliminado (es un hueco).");
            }

            eliminado = leerRegistroEnOffset(raf, offset, md.getCampos());

            // Liberamos el bloque físico hacia la AvailList (con fusión automática de huecos contiguos)
            gestorAvailList.liberarEspacio(raf, md, offset, longitud);
            md.setRegistrosActivos(Math.max(0L, md.getRegistrosActivos() - 1));
            eliminado.setActivo(false);
        }

        // Eliminamos la llave asociada a este offset en cada Árbol B del archivo
        ArrayList<IndiceDefinido> definiciones = md.getIndices();
        ArrayList<ArbolB> arboles = ioEncabezado.getArbolesIndices();
        for (int idx = 0; idx < definiciones.size(); idx++) {
            IndiceDefinido def = definiciones.get(idx);
            int posCampo = IOIndices.obtenerPosicionCampo(md, def.getCampo());
            if (posCampo >= 0 && eliminado.getValores() != null && eliminado.getValores().get(posCampo) != null) {
                Comparable llaveVieja = IOIndices.aComparable(eliminado.getValores().get(posCampo));
                arboles.get(idx).eliminar(llaveVieja, offset);
            }
        }

        ioEncabezado.setModificado(true);
        return eliminado;
    }

    /**
     * Modifica un registro de longitud variable cumpliendo todas las reglas del PDF (pág. 4):
     *
     * 1. Si cambia un campo con índice único (incluida la llave primaria), valida en el Árbol B
     *    que el nuevo valor no pertenezca ya a otro registro distinto.
     * 2. Si el nuevo contenido CABE en el bloque actual (`tamRequerido <= tamActual`):
     *    - Se escribe en el mismo `offsetViejo`.
     *    - Si el sobrante (`tamActual - tamRequerido`) >= `md.getTamMinimoHueco()`, el registro se encoge
     *      a `tamRequerido` y el sobrante se envía a la `AvailList` (fusionándose si tiene un hueco a la derecha).
     *    - Si el sobrante es menor que `tamMinimoHueco`, queda absorbido como relleno interno del registro.
     * 3. Si el nuevo contenido NO CABE (`tamRequerido > tamActual`):
     *    - Primero se libera el bloque anterior en `offsetViejo` hacia la `AvailList` (así incluso puede
     *      fusionarse con un hueco vecino y ser reutilizado inmediatamente si ya alcanza el tamaño).
     *    - Luego se reserva un nuevo espacio mediante `AvailList.reservarEspacio(...)` (en un hueco disponible o al final).
     *    - Se escribe el registro en `offsetNuevo`.
     * 4. Sincronización de TODOS los Árboles B:
     *    - Si el valor del campo indexado cambió: se elimina `(llaveVieja, offsetViejo)` y se inserta `(llaveNueva, offsetNuevo)`.
     *    - Si el valor del campo indexado NO cambió pero el registro se movió (`offsetNuevo != offsetViejo`):
     *      se invoca `arbol.actualizarOffset(llave, offsetViejo, offsetNuevo)`.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Registro modificarRegistro(long offsetViejo, ArrayList<String> nuevasEntradas) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();
        ArrayList<Campo> campos = md.getCampos();
        ioEncabezado.sincronizarListaArboles();

        // 1. Validar que ninguna entrada de texto contenga el delimitador '|' y convertir a objetos tipados
        ArrayList<Object> valoresNuevos = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            String crudo = (i < nuevasEntradas.size()) ? nuevasEntradas.get(i) : "";
            if (campos.get(i).getTipoDato() == TipoDato.TEXTO && crudo != null && crudo.contains(String.valueOf(DELIMITADOR))) {
                throw new Exception("El campo '" + campos.get(i).getNombre() + "' no puede contener el delimitador '|'.");
            }
            valoresNuevos.add(IOEncabezado.serializarCampoDeRegistro(campos.get(i), crudo));
        }

        ArrayList<IndiceDefinido> definiciones = md.getIndices();
        ArrayList<ArbolB> arboles = ioEncabezado.getArbolesIndices();

        Registro registroViejo;
        long offsetNuevo;
        int tamBloqueFinal;

        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            registroViejo = leerRegistroEnOffset(raf, offsetViejo, campos);
            if (!registroViejo.isActivo() || registroViejo.getValores() == null) {
                throw new Exception("No se puede modificar un bloque eliminado (hueco).");
            }
            ArrayList<Object> valoresViejos = registroViejo.getValores();

            // Si el usuario presionó 'Modificar' sin haber cambiado ningún valor en ninguna celda,
            // retornamos el registro tal cual sin tocar el disco ni marcar falsamente el archivo como modificado.
            boolean huboCambioReal = false;
            for (int i = 0; i < campos.size(); i++) {
                if (!IOEncabezado.sonLlavesIguales(campos.get(i).getTipoDato(), valoresViejos.get(i), valoresNuevos.get(i))) {
                    huboCambioReal = true;
                    break;
                }
            }
            if (!huboCambioReal) {
                return registroViejo;
            }

            // 2. Validar unicidad en cada índice único cuyo valor haya cambiado respecto al registro original
            for (int idx = 0; idx < definiciones.size(); idx++) {
                IndiceDefinido def = definiciones.get(idx);
                if (def.isUnico()) {
                    int posCampo = IOIndices.obtenerPosicionCampo(md, def.getCampo());
                    if (posCampo >= 0) {
                        Object valViejo = valoresViejos.get(posCampo);
                        Object valNuevo = valoresNuevos.get(posCampo);
                        TipoDato tipo = campos.get(posCampo).getTipoDato();

                        if (!IOEncabezado.sonLlavesIguales(tipo, valViejo, valNuevo) && valNuevo != null) {
                            long existente = arboles.get(idx).buscar(IOIndices.aComparable(valNuevo));
                            if (existente != -1L && existente != offsetViejo) {
                                if (posCampo == 0 && md.isLlaveEstablecida()) {
                                    throw new Exception("La nueva llave primaria '" + valNuevo + "' ya existe en otro registro.");
                                }
                                throw new Exception("El valor '" + valNuevo + "' ya existe en el índice único '" + def.getCampo() + "'.");
                            }
                        }
                    }
                }
            }

            // 3. Calcular tamaño requerido del nuevo registro serializado
            byte[] bytesNuevos = serializarDatos(campos, valoresNuevos);
            int tamNaturalNuevo = BYTES_ESTRUCTURA_RESGISTRO + bytesNuevos.length;
            int tamRequerido = Math.max(tamNaturalNuevo, md.getTamMinimoHueco());
            int tamActual = registroViejo.getTamanoBytes();

            if (tamRequerido <= tamActual) {
                // CASO A: El registro modificado CABE en su espacio actual (se queda en offsetViejo)
                offsetNuevo = offsetViejo;
                int sobrante = tamActual - tamRequerido;

                if (sobrante >= md.getTamMinimoHueco()) {
                    // El sobrante alcanza para ser un hueco válido: escribimos el registro encogido primero
                    // (con su nuevo boundary tag) y luego liberamos la cola sobrante a la AvailList
                    tamBloqueFinal = tamRequerido;
                    byte[] bloqueEncogido = bloqueDatosEnBytes(bytesNuevos, tamBloqueFinal);
                    raf.seek(offsetNuevo);
                    raf.write(bloqueEncogido);

                    long offsetSobrante = offsetNuevo + tamBloqueFinal;
                    gestorAvailList.liberarEspacio(raf, md, offsetSobrante, sobrante);
                } else {
                    // El sobrante es menor que tamMinimoHueco: queda como relleno interno del mismo bloque
                    tamBloqueFinal = tamActual;
                    byte[] bloqueMismoTam = bloqueDatosEnBytes(bytesNuevos, tamBloqueFinal);
                    raf.seek(offsetNuevo);
                    raf.write(bloqueMismoTam);
                }
            } else {
                // CASO B: El registro creció y NO CABE -> se mueve a un hueco disponible o al final del archivo
                // Liberamos primero el espacio viejo a la AvailList (nota: registrosActivos se conserva igual,
                // porque el registro no se borra del archivo, solo muda de dirección física).
                gestorAvailList.liberarEspacio(raf, md, offsetViejo, tamActual);

                HuecoAvailList nuevoEspacio = gestorAvailList.reservarEspacio(raf, md, tamNaturalNuevo);
                offsetNuevo = nuevoEspacio.getOffset();
                tamBloqueFinal = nuevoEspacio.getTamano();

                byte[] bloqueMovido = bloqueDatosEnBytes(bytesNuevos, tamBloqueFinal);
                raf.seek(offsetNuevo);
                raf.write(bloqueMovido);
            }

            // 4. Actualizar todos los índices (cambio de llave y/o actualización de offset por movimiento)
            for (int idx = 0; idx < definiciones.size(); idx++) {
                IndiceDefinido def = definiciones.get(idx);
                int posCampo = IOIndices.obtenerPosicionCampo(md, def.getCampo());
                if (posCampo < 0) {
                    continue;
                }
                Object valViejo = valoresViejos.get(posCampo);
                Object valNuevo = valoresNuevos.get(posCampo);
                TipoDato tipo = campos.get(posCampo).getTipoDato();
                ArbolB arbol = arboles.get(idx);

                boolean mismaLlave = IOEncabezado.sonLlavesIguales(tipo, valViejo, valNuevo);
                if (!mismaLlave) {
                    if (valViejo != null) {
                        arbol.eliminar(IOIndices.aComparable(valViejo), offsetViejo);
                    }
                    if (valNuevo != null) {
                        arbol.insertar(IOIndices.aComparable(valNuevo), offsetNuevo);
                    }
                } else if (offsetNuevo != offsetViejo && valNuevo != null) {
                    arbol.actualizarOffset(IOIndices.aComparable(valNuevo), offsetViejo, offsetNuevo);
                }
            }
        }

        ioEncabezado.setModificado(true);
        return new Registro(offsetNuevo, tamBloqueFinal, true, valoresNuevos);
    }

    /**
     * Compacta el archivo de datos eliminando físicamente todos los huecos de la AvailList (PDF pág. 5):
     * reescribe registro activo por registro activo en flujo hacia un archivo temporal auxiliar,
     * reinicia la AvailList vacía y reconstruye todos los Árboles B con los nuevos offsets compactados.
     * Retorna un resumen con el tamaño, huecos y bytes desperdiciados antes y después.
     */
    public String compactarArchivo() throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        File archivoTrabajo = ioEncabezado.getArchivoActual();
        if (md == null || archivoTrabajo == null) {
            throw new Exception("No hay ningún archivo abierto para compactar.");
        }

        long tamAntes = archivoTrabajo.length();
        long huecosAntes = md.getRegistrosEliminados();
        long bytesLibresAntes = md.getBytesLibres();

        File archivoCompacto = new File(archivoTrabajo.getParentFile(), archivoTrabajo.getName() + ".compact");
        long activosContados = 0;

        try {
            try (RandomAccessFile rafOrigen = new RandomAccessFile(archivoTrabajo, "r");
                 RandomAccessFile rafDestino = new RandomAccessFile(archivoCompacto, "rw")) {

                // Copiamos inicialmente los 102,400 bytes del encabezado
                byte[] encabezado = new byte[IOEncabezado.TAM_ENCABEZADO];
                rafOrigen.seek(0);
                rafOrigen.readFully(encabezado);
                rafDestino.setLength(0);
                rafDestino.write(encabezado);

                long offsetLectura = IOEncabezado.TAM_ENCABEZADO;
                long offsetEscritura = IOEncabezado.TAM_ENCABEZADO;
                long finOrigen = rafOrigen.length();

                while (offsetLectura < finOrigen) {
                    Registro reg = leerRegistroEnOffset(rafOrigen, offsetLectura, md.getCampos());
                    if (reg.isActivo() && reg.getValores() != null) {
                        // Al compactar quitamos también cualquier relleno interno dejando su tamaño natural mínimo válido
                        byte[] bytesContenido = serializarDatos(md.getCampos(), reg.getValores());
                        int tamNatural = Math.max(BYTES_ESTRUCTURA_RESGISTRO + bytesContenido.length, md.getTamMinimoHueco());
                        byte[] bloqueLimpio = bloqueDatosEnBytes(bytesContenido, tamNatural);

                        rafDestino.seek(offsetEscritura);
                        rafDestino.write(bloqueLimpio);
                        offsetEscritura += tamNatural;
                        activosContados++;
                    }
                    if (reg.getTamanoBytes() <= 0) {
                        break;
                    }
                    offsetLectura += reg.getTamanoBytes();
                }
            }

            // Reemplazamos la copia de trabajo por el archivo compactado y actualizamos contadores/índices
            Files.move(archivoCompacto.toPath(), archivoTrabajo.toPath(), StandardCopyOption.REPLACE_EXISTING);
            md.setCabeza(-1L);
            md.setRegistrosEliminados(0L);
            md.setBytesLibres(0L);
            md.setRegistrosActivos(activosContados);

            ioEncabezado.reconstruirTodosLosIndices();
            ioEncabezado.setModificado(true);

            long tamDespues = archivoTrabajo.length();
            return "Compactación completada con éxito:\n\n"
                    + "ANTES:\n"
                    + " - Tamaño del archivo: " + tamAntes + " bytes\n"
                    + " - Huecos en Avail List: " + huecosAntes + "\n"
                    + " - Bytes libres en huecos: " + bytesLibresAntes + " bytes\n\n"
                    + "DESPUÉS:\n"
                    + " - Tamaño del archivo: " + tamDespues + " bytes\n"
                    + " - Huecos en Avail List: 0\n"
                    + " - Bytes ahorrados (incluyendo rellenos internos): " + (tamAntes - tamDespues) + " bytes\n"
                    + " - Índices Árbol B reconstruidos: " + md.getIndices().size();
        } finally {
            Files.deleteIfExists(archivoCompacto.toPath());
        }
    }

    /**
     * Lee una página de registros ACTIVOS ordenados por el Árbol B primario (si existe)
     * o en orden físico en flujo si aún no hay índice primario.
     * Nunca carga más de `registrosPorPagina` registros completos de disco a memoria.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public ArrayList<Registro> leerPaginaActivos(int numeroPagina, int registrosPorPagina) throws Exception {
        ArrayList<Registro> pagina = new ArrayList<>();
        MetaData md = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();
        if (md == null || archivo == null || !archivo.exists()) {
            return pagina;
        }

        int saltar = Math.max(0, (numeroPagina - 1) * registrosPorPagina);
        ArbolB arbolPrimario = ioEncabezado.obtenerArbolPrimario();

        try (RandomAccessFile raf = new RandomAccessFile(archivo, "r")) {
            if (arbolPrimario != null && arbolPrimario.getCantidadEntradas() > 0) {
                // El Árbol B primario ya vive en memoria: tomamos solo la rebanada [saltar, saltar + registrosPorPagina)
                // y leemos de disco ÚNICAMENTE los registros de esta página por su offset directo.
                ArrayList<Indice> entradasOrdenadas = arbolPrimario.obtenerEntradasEnOrden();
                int limite = Math.min(entradasOrdenadas.size(), saltar + registrosPorPagina);
                for (int i = saltar; i < limite; i++) {
                    Registro r = leerRegistroEnOffset(raf, entradasOrdenadas.get(i).getOffset(), md.getCampos());
                    if (r.isActivo()) {
                        pagina.add(r);
                    }
                }
            } else {
                // Respaldo secuencial saltando huecos sin deserializar registros de páginas anteriores
                long offset = IOEncabezado.TAM_ENCABEZADO;
                long fin = raf.length();
                int activosVistos = 0;

                while (offset < fin && pagina.size() < registrosPorPagina) {
                    raf.seek(offset);
                    int tamBloque = raf.readInt();
                    boolean activo = raf.readBoolean();
                    if (tamBloque <= 0) {
                        break;
                    }
                    if (activo) {
                        if (activosVistos >= saltar) {
                            pagina.add(leerRegistroEnOffset(raf, offset, md.getCampos()));
                        }
                        activosVistos++;
                    }
                    offset += tamBloque;
                }
            }
        }
        return pagina;
    }

    /**
     * Búsqueda exacta sobre cualquier campo:
     * - Si `forzarSecuencial == false` y el campo tiene un `ArbolB` en memoria, desciende por el Árbol B.
     * - De lo contrario, recorre secuencialmente el archivo .dat registro por registro en flujo.
     * Mide tiempo en ms, registros leídos de disco y nodos visitados del Árbol B (para comparar con y sin índice).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public ResultadoBusqueda buscarExacto(String nombreCampo, String valorTexto, boolean forzarSecuencial) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        int posCampo = ioEncabezado.buscarIndiceCampo(nombreCampo);
        Campo campo = md.getCampos().get(posCampo);
        Object valorBuscado = convertirTextoBusqueda(campo, valorTexto);
        ArbolB arbol = forzarSecuencial ? null : ioEncabezado.obtenerArbolDeCampo(nombreCampo);

        long inicioNs = System.nanoTime();
        ArrayList<Registro> encontrados = new ArrayList<>();
        int leidosDisco = 0;
        int nodosVisitados = 0;

        try (RandomAccessFile raf = new RandomAccessFile(ioEncabezado.getArchivoActual(), "r")) {
            if (arbol != null) {
                ArrayList<Long> offsets = arbol.buscarTodos(IOIndices.aComparable(valorBuscado));
                nodosVisitados = arbol.getNodosVisitados();
                for (Long off : offsets) {
                    Registro r = leerRegistroEnOffset(raf, off, md.getCampos());
                    leidosDisco++;
                    if (r.isActivo()) {
                        encontrados.add(r);
                    }
                }
            } else {
                long offset = IOEncabezado.TAM_ENCABEZADO;
                long fin = raf.length();
                while (offset < fin) {
                    Registro r = leerRegistroEnOffset(raf, offset, md.getCampos());
                    leidosDisco++;
                    if (r.isActivo() && r.getValores() != null) {
                        if (IOEncabezado.sonLlavesIguales(campo.getTipoDato(), valorBuscado, r.getValores().get(posCampo))) {
                            encontrados.add(r);
                        }
                    }
                    if (r.getTamanoBytes() <= 0) {
                        break;
                    }
                    offset += r.getTamanoBytes();
                }
            }
        }

        double ms = (System.nanoTime() - inicioNs) / 1_000_000.0;
        return new ResultadoBusqueda(encontrados, leidosDisco, nodosVisitados, ms, arbol != null);
    }

    /**
     * Búsqueda por rango [textoDesde, textoHasta] (inclusive):
     * - Si el campo está indexado y `!forzarSecuencial`, usa `ArbolB.buscarRango(desde, hasta)` visitando solo ramas útiles.
     * - Si no está indexado (o `forzarSecuencial`), realiza barrido secuencial comparando en flujo.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public ResultadoBusqueda buscarPorRango(String nombreCampo, String textoDesde, String textoHasta, boolean forzarSecuencial) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        int posCampo = ioEncabezado.buscarIndiceCampo(nombreCampo);
        Campo campo = md.getCampos().get(posCampo);

        Comparable desde = (textoDesde == null || textoDesde.trim().isEmpty()) ? null : IOIndices.aComparable(convertirTextoBusqueda(campo, textoDesde));
        Comparable hasta = (textoHasta == null || textoHasta.trim().isEmpty()) ? null : IOIndices.aComparable(convertirTextoBusqueda(campo, textoHasta));
        if (desde != null && hasta != null && desde.compareTo(hasta) > 0) {
            throw new Exception("El límite inicial ('Desde') no puede ser mayor que el límite final ('Hasta').");
        }

        ArbolB arbol = forzarSecuencial ? null : ioEncabezado.obtenerArbolDeCampo(nombreCampo);
        long inicioNs = System.nanoTime();
        ArrayList<Registro> encontrados = new ArrayList<>();
        int leidosDisco = 0;
        int nodosVisitados = 0;

        try (RandomAccessFile raf = new RandomAccessFile(ioEncabezado.getArchivoActual(), "r")) {
            if (arbol != null) {
                ArrayList<Indice> entradas = arbol.buscarRango(desde, hasta);
                nodosVisitados = arbol.getNodosVisitados();
                for (Indice ind : entradas) {
                    Registro r = leerRegistroEnOffset(raf, ind.getOffset(), md.getCampos());
                    leidosDisco++;
                    if (r.isActivo()) {
                        encontrados.add(r);
                    }
                }
            } else {
                long offset = IOEncabezado.TAM_ENCABEZADO;
                long fin = raf.length();
                while (offset < fin) {
                    Registro r = leerRegistroEnOffset(raf, offset, md.getCampos());
                    leidosDisco++;
                    if (r.isActivo() && r.getValores() != null) {
                        Object val = r.getValores().get(posCampo);
                        if (val != null) {
                            Comparable cmpVal = IOIndices.aComparable(val);
                            boolean cumpleDesde = (desde == null || cmpVal.compareTo(desde) >= 0);
                            boolean cumpleHasta = (hasta == null || cmpVal.compareTo(hasta) <= 0);
                            if (cumpleDesde && cumpleHasta) {
                                encontrados.add(r);
                            }
                        }
                    }
                    if (r.getTamanoBytes() <= 0) {
                        break;
                    }
                    offset += r.getTamanoBytes();
                }
            }
        }

        double ms = (System.nanoTime() - inicioNs) / 1_000_000.0;
        return new ResultadoBusqueda(encontrados, leidosDisco, nodosVisitados, ms, arbol != null);
    }

    private Object convertirTextoBusqueda(Campo campo, String texto) throws Exception {
        if (texto == null || texto.trim().isEmpty()) {
            throw new Exception("Debe ingresar un valor para buscar en '" + campo.getNombre() + "'.");
        }
        String limpio = texto.trim();
        switch (campo.getTipoDato()) {
            case ENTERO:
                return Integer.valueOf(limpio);
            case DECIMAL:
                return Double.valueOf(limpio);
            case BOOLEANO:
                return Boolean.valueOf(limpio);
            default:
                return limpio;
        }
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
        int longitudTotal = raf.readInt();
        boolean activo = raf.readBoolean();

        if (!activo) {
            return new Registro(offset, longitudTotal, false, null);
        }

        int longitudContenido = raf.readInt();
        byte[] contenidoEnBytes = new byte[longitudContenido];
        raf.readFully(contenidoEnBytes);

        ArrayList<Object> valores = deserializarCampos(contenidoEnBytes, campos);
        return new Registro(offset, longitudTotal, true, valores);
    }

    public static ArrayList<Object> deserializarCampos(byte[] contenidoEnBytes, ArrayList<Campo> campos) {
        String linea = new String(contenidoEnBytes, StandardCharsets.UTF_8);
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
}
