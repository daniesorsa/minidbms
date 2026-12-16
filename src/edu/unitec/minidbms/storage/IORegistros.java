package edu.unitec.minidbms.storage;

import edu.unitec.minidbms.availlist.AvailList;
import edu.unitec.minidbms.btree.ArbolB;
import edu.unitec.minidbms.btree.Indice;
import edu.unitec.minidbms.modelo.Campo;
import edu.unitec.minidbms.modelo.MetaData;
import edu.unitec.minidbms.modelo.Registro;
import edu.unitec.minidbms.modelo.TipoDato;
import java.io.File;
import java.io.RandomAccessFile;
import java.util.ArrayList;

public class IORegistros {

    public static final char DELIMITADOR = '|';
    // 4 tamano inicial + 1 activo + 4 largo texto + 4 tamano final = 13 bytes fijos
    public static final int BYTES_ESTRUCTURA_RESGISTRO = 13;

    private IOEncabezado ioEncabezado;
    private AvailList gestorAvailList;

    // datos de la ultima busqueda para mostrarlos en pantalla
    public int ultimosLeidos = 0;
    public int ultimosNodos = 0;
    public double ultimoTiempo = 0;
    public boolean ultimoUsoIndice = false;

    public IORegistros(IOEncabezado ioEncabezado) {
        this.ioEncabezado = ioEncabezado;
        this.gestorAvailList = new AvailList();
    }

    public Registro insertarRegistro(ArrayList<String> entradas) throws Exception {
        RandomAccessFile raf = new RandomAccessFile(ioEncabezado.getArchivoActual(), "rw");
        try {
            return insertarRegistroEnArchivo(entradas, raf);
        } finally {
            raf.close();
        }
    }

    public Registro insertarRegistroEnArchivo(ArrayList<String> entradas, RandomAccessFile raf) throws Exception {
        MetaData metadata = ioEncabezado.getMetadataActual();
        ArrayList<Campo> campos = metadata.getCampos();

        ArrayList<Object> valores = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            valores.add(IOEncabezado.serializarCampoDeRegistro(campos.get(i), entradas.get(i)));
        }

        // se revisa en los arboles unicos que no exista la llave
        ArrayList<ArbolB> arboles = metadata.getIndices();
        for (int i = 0; i < arboles.size(); i++) {
            ArbolB arbol = arboles.get(i);
            if (arbol.isEsUnico()) {
                int posicion = ioEncabezado.obtenerPosicionCampo(arbol.getCampo());
                if (posicion >= 0 && valores.get(posicion) != null) {
                    Comparable llave = IOEncabezado.aComparable(valores.get(posicion));
                    if (arbol.buscar(llave) != -1L) {
                        throw new Exception("La llave " + llave + " ya existe en " + arbol.getCampo());
                    }
                }
            }
        }

        byte[] bytesTexto = serializarDatos(campos, valores);
        int tamRequerido = BYTES_ESTRUCTURA_RESGISTRO + bytesTexto.length;
        Registro espacio = gestorAvailList.reservarEspacio(raf, metadata, tamRequerido);
        escribirBloqueActivo(raf, espacio.getOffset(), bytesTexto, espacio.getTamanoBytes());

        metadata.setRegistrosActivos(metadata.getRegistrosActivos() + 1);
        Registro insertado = new Registro(espacio.getOffset(), espacio.getTamanoBytes(), true, valores);

        // metemos la llave offset en los arboles
        for (int i = 0; i < arboles.size(); i++) {
            ArbolB arbol = arboles.get(i);
            int posicion = ioEncabezado.obtenerPosicionCampo(arbol.getCampo());
            if (posicion >= 0 && valores.get(posicion) != null) {
                arbol.insertar(IOEncabezado.aComparable(valores.get(posicion)), insertado.getOffset());
            }
        }

        ioEncabezado.setModificado(true);
        return insertado;
    }

    public Registro borrarRegistro(long offset) throws Exception {
        MetaData metadata = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();

        RandomAccessFile raf = new RandomAccessFile(archivo, "rw");
        Registro eliminado;
        try {
            eliminado = leerRegistroEnOffset(raf, offset, metadata.getCampos());
            if (!eliminado.isActivo()) {
                throw new Exception("Ese registro ya estaba eliminado");
            }
            gestorAvailList.liberarEspacio(raf, metadata, offset, eliminado.getTamanoBytes());
            metadata.setRegistrosActivos(metadata.getRegistrosActivos() - 1);
            eliminado.setActivo(false);
        } finally {
            raf.close();
        }

        ArrayList<ArbolB> arboles = metadata.getIndices();
        for (int i = 0; i < arboles.size(); i++) {
            ArbolB arbol = arboles.get(i);
            int posicion = ioEncabezado.obtenerPosicionCampo(arbol.getCampo());
            if (posicion >= 0 && eliminado.getValores() != null && eliminado.getValores().get(posicion) != null) {
                arbol.eliminar(IOEncabezado.aComparable(eliminado.getValores().get(posicion)), offset);
            }
        }

        ioEncabezado.setModificado(true);
        return eliminado;
    }

    // si cabe se sobreescribe ahi mismo y si no cabe se mueve usando el avail list
    public Registro modificarRegistro(long offsetViejo, ArrayList<String> nuevasEntradas) throws Exception {
        MetaData metadata = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();
        ArrayList<Campo> campos = metadata.getCampos();

        ArrayList<Object> valoresNuevos = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            valoresNuevos.add(IOEncabezado.serializarCampoDeRegistro(campos.get(i), nuevasEntradas.get(i)));
        }

        ArrayList<ArbolB> arboles = metadata.getIndices();
        long offsetNuevo;
        int tamanoFinal;

        RandomAccessFile raf = new RandomAccessFile(archivo, "rw");
        try {
            Registro viejo = leerRegistroEnOffset(raf, offsetViejo, campos);
            ArrayList<Object> valoresViejos = viejo.getValores();

            // si cambio alguna llave unica se revisa que no exista en otro registro
            for (int i = 0; i < arboles.size(); i++) {
                ArbolB arbol = arboles.get(i);
                if (arbol.isEsUnico()) {
                    int posicion = ioEncabezado.obtenerPosicionCampo(arbol.getCampo());
                    if (posicion >= 0 && valoresNuevos.get(posicion) != null) {
                        if (!IOEncabezado.sonLlavesIguales(campos.get(posicion).getTipoDato(), valoresViejos.get(posicion), valoresNuevos.get(posicion))) {
                            long encontrado = arbol.buscar(IOEncabezado.aComparable(valoresNuevos.get(posicion)));
                            if (encontrado != -1L && encontrado != offsetViejo) {
                                throw new Exception("La llave " + valoresNuevos.get(posicion) + " ya existe");
                            }
                        }
                    }
                }
            }

            byte[] bytesNuevos = serializarDatos(campos, valoresNuevos);
            int tamRequerido = BYTES_ESTRUCTURA_RESGISTRO + bytesNuevos.length;
            if (tamRequerido < metadata.getTamMinimoHueco()) {
                tamRequerido = metadata.getTamMinimoHueco();
            }
            int tamanoViejo = viejo.getTamanoBytes();

            if (tamRequerido <= tamanoViejo) { // si cabe en el mismo espacio se queda
                offsetNuevo = offsetViejo;
                int sobrante = tamanoViejo - tamRequerido;
                if (sobrante >= metadata.getTamMinimoHueco()) { // si sobra bastante se deja como hueco
                    tamanoFinal = tamRequerido;
                    escribirBloqueActivo(raf, offsetNuevo, bytesNuevos, tamanoFinal);
                    gestorAvailList.liberarEspacio(raf, metadata, offsetNuevo + tamanoFinal, sobrante);
                } else {
                    tamanoFinal = tamanoViejo;
                    escribirBloqueActivo(raf, offsetNuevo, bytesNuevos, tamanoFinal);
                }
            } else {
                gestorAvailList.liberarEspacio(raf, metadata, offsetViejo, tamanoViejo);
                Registro nuevoEspacio = gestorAvailList.reservarEspacio(raf, metadata, tamRequerido);
                offsetNuevo = nuevoEspacio.getOffset();
                tamanoFinal = nuevoEspacio.getTamanoBytes();
                escribirBloqueActivo(raf, offsetNuevo, bytesNuevos, tamanoFinal);
            }

            // se actualizan las llaves en los arboles si cambiaron de valor o posicion
            for (int i = 0; i < arboles.size(); i++) {
                ArbolB arbol = arboles.get(i);
                int posicion = ioEncabezado.obtenerPosicionCampo(arbol.getCampo());
                if (posicion < 0) {
                    continue;
                }
                Object valorViejo = valoresViejos.get(posicion);
                Object valorNuevo = valoresNuevos.get(posicion);
                if (!IOEncabezado.sonLlavesIguales(campos.get(posicion).getTipoDato(), valorViejo, valorNuevo)) {
                    if (valorViejo != null) {
                        arbol.eliminar(IOEncabezado.aComparable(valorViejo), offsetViejo);
                    }
                    if (valorNuevo != null) {
                        arbol.insertar(IOEncabezado.aComparable(valorNuevo), offsetNuevo);
                    }
                } else if (offsetNuevo != offsetViejo && valorNuevo != null) {
                    arbol.actualizarOffset(IOEncabezado.aComparable(valorNuevo), offsetViejo, offsetNuevo);
                }
            }
        } finally {
            raf.close();
        }

        ioEncabezado.setModificado(true);
        return new Registro(offsetNuevo, tamanoFinal, true, valoresNuevos);
    }

    public String compactarArchivo() throws Exception {
        MetaData metadata = ioEncabezado.getMetadataActual();
        File archivoTrabajo = ioEncabezado.getArchivoActual();
        long tamanoAntes = archivoTrabajo.length();
        long huecosAntes = metadata.getRegistrosEliminados();

        File auxiliar = new File(archivoTrabajo.getParentFile(), archivoTrabajo.getName() + ".aux");
        long contadorActivos = 0;

        RandomAccessFile rafOrigen = new RandomAccessFile(archivoTrabajo, "r");
        RandomAccessFile rafDestino = new RandomAccessFile(auxiliar, "rw");
        try {
            byte[] encabezado = new byte[IOEncabezado.TAM_ENCABEZADO];
            rafOrigen.seek(0);
            rafOrigen.readFully(encabezado);
            rafDestino.setLength(0);
            rafDestino.write(encabezado);

            long offsetLectura = IOEncabezado.TAM_ENCABEZADO;
            long offsetEscritura = IOEncabezado.TAM_ENCABEZADO;
            long fin = rafOrigen.length();

            while (offsetLectura < fin) {
                Registro registro = leerRegistroEnOffset(rafOrigen, offsetLectura, metadata.getCampos());
                if (registro.isActivo() && registro.getValores() != null) {
                    byte[] bytesTexto = serializarDatos(metadata.getCampos(), registro.getValores());
                    int tamanoLimpio = BYTES_ESTRUCTURA_RESGISTRO + bytesTexto.length;
                    if (tamanoLimpio < metadata.getTamMinimoHueco()) {
                        tamanoLimpio = metadata.getTamMinimoHueco();
                    }
                    escribirBloqueActivo(rafDestino, offsetEscritura, bytesTexto, tamanoLimpio);
                    offsetEscritura += tamanoLimpio;
                    contadorActivos++;
                }
                if (registro.getTamanoBytes() <= 0) {
                    break;
                }
                offsetLectura += registro.getTamanoBytes();
            }
        } finally {
            rafOrigen.close();
            rafDestino.close();
        }

        IOEncabezado.copiarArchivo(auxiliar, archivoTrabajo);
        auxiliar.delete();

        metadata.setCabeza(-1L);
        metadata.setRegistrosEliminados(0L);
        metadata.setBytesLibres(0L);
        metadata.setRegistrosActivos(contadorActivos);

        ioEncabezado.reconstruirTodosLosIndices();
        ioEncabezado.setModificado(true);

        long tamanoDespues = archivoTrabajo.length();
        return "Archivo compactado\nTamano antes: " + tamanoAntes + " bytes\nTamano ahora: " + tamanoDespues + " bytes\nHuecos quitados: " + huecosAntes;
    }

    public ArrayList<Registro> leerPaginaActivos(int numeroPagina, int porPagina) throws Exception {
        ArrayList<Registro> pagina = new ArrayList<>();
        MetaData metadata = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();
        if (metadata == null || archivo == null || !archivo.exists()) {
            return pagina;
        }

        int saltar = (numeroPagina - 1) * porPagina;
        if (saltar < 0) {
            saltar = 0;
        }
        ArbolB primario = ioEncabezado.obtenerArbolPrimario();

        RandomAccessFile raf = new RandomAccessFile(archivo, "r");
        try {
            if (primario != null && primario.getCantidadEntradas() > 0) {
                ArrayList<Indice> ordenados = primario.obtenerEntradasEnOrden();
                int limite = saltar + porPagina;
                if (limite > ordenados.size()) {
                    limite = ordenados.size();
                }
                for (int i = saltar; i < limite; i++) {
                    Registro registro = leerRegistroEnOffset(raf, ordenados.get(i).getOffset(), metadata.getCampos());
                    if (registro.isActivo()) {
                        pagina.add(registro);
                    }
                }
            }
        } finally {
            raf.close();
        }
        return pagina;
    }

    public ArrayList<Registro> buscarExacto(String nombreCampo, String valorTexto) throws Exception {
        MetaData metadata = ioEncabezado.getMetadataActual();
        int posicionCampo = ioEncabezado.obtenerPosicionCampo(nombreCampo);
        Campo campo = metadata.getCampos().get(posicionCampo);
        Object buscado = convertirBusqueda(campo, valorTexto);
        ArbolB arbol = ioEncabezado.obtenerArbolDeCampo(nombreCampo);

        long inicio = System.nanoTime();
        ArrayList<Registro> encontrados = new ArrayList<>();
        ultimosLeidos = 0;
        ultimosNodos = 0;
        ultimoUsoIndice = (arbol != null);

        RandomAccessFile raf = new RandomAccessFile(ioEncabezado.getArchivoActual(), "r");
        try {
            if (arbol != null) {
                ArrayList<Long> offsets = arbol.buscarTodos(IOEncabezado.aComparable(buscado));
                ultimosNodos = arbol.getNodosVisitados();
                for (int i = 0; i < offsets.size(); i++) {
                    Registro registro = leerRegistroEnOffset(raf, offsets.get(i), metadata.getCampos());
                    ultimosLeidos++;
                    if (registro.isActivo()) {
                        encontrados.add(registro);
                    }
                }
            } else {
                long offset = IOEncabezado.TAM_ENCABEZADO;
                long fin = raf.length();
                while (offset < fin) {
                    Registro registro = leerRegistroEnOffset(raf, offset, metadata.getCampos());
                    ultimosLeidos++;
                    if (registro.isActivo() && registro.getValores() != null) {
                        if (IOEncabezado.sonLlavesIguales(campo.getTipoDato(), buscado, registro.getValores().get(posicionCampo))) {
                            encontrados.add(registro);
                        }
                    }
                    if (registro.getTamanoBytes() <= 0) {
                        break;
                    }
                    offset += registro.getTamanoBytes();
                }
            }
        } finally {
            raf.close();
        }

        ultimoTiempo = ((System.nanoTime() - inicio) / 1000) / 1000.0; // se pasa a milisegundos
        return encontrados;
    }

    public ArrayList<Registro> buscarPorRango(String nombreCampo, String textoDesde, String textoHasta) throws Exception {
        MetaData metadata = ioEncabezado.getMetadataActual();
        int posicionCampo = ioEncabezado.obtenerPosicionCampo(nombreCampo);
        Campo campo = metadata.getCampos().get(posicionCampo);
        TipoDato tipo = campo.getTipoDato();

        if (tipo == TipoDato.BOOLEANO || tipo == TipoDato.FECHA) {
            throw new Exception("La busqueda por rango solo es para valores numericos");
        }

        boolean vacioDesde = (textoDesde == null || textoDesde.trim().equals(""));
        boolean vacioHasta = (textoHasta == null || textoHasta.trim().equals(""));
        if (vacioDesde && vacioHasta) {
            throw new Exception("Escriba un rango numerico para buscar");
        }

        ArbolB arbol = ioEncabezado.obtenerArbolDeCampo(nombreCampo);
        long inicio = System.nanoTime();
        ArrayList<Registro> encontrados = new ArrayList<>();
        ultimosLeidos = 0;
        ultimosNodos = 0;
        ultimoUsoIndice = (arbol != null);

        // si el campo es numerico usa el rango directo, y si es texto intenta pasarlo a numeros
        if (tipo == TipoDato.ENTERO || tipo == TipoDato.DECIMAL) {
            Comparable desde;
            Comparable hasta;
            try {
                desde = vacioDesde ? null : IOEncabezado.aComparable(convertirBusqueda(campo, textoDesde));
                hasta = vacioHasta ? null : IOEncabezado.aComparable(convertirBusqueda(campo, textoHasta));
            } catch (NumberFormatException ex) {
                throw new Exception("La busqueda por rango solo permite valores numericos");
            }

            RandomAccessFile raf = new RandomAccessFile(ioEncabezado.getArchivoActual(), "r");
            try {
                if (arbol != null) {
                    ArrayList<Indice> entradas = arbol.buscarRango(desde, hasta);
                    ultimosNodos = arbol.getNodosVisitados();
                    for (int i = 0; i < entradas.size(); i++) {
                        Registro registro = leerRegistroEnOffset(raf, entradas.get(i).getOffset(), metadata.getCampos());
                        ultimosLeidos++;
                        if (registro.isActivo()) {
                            encontrados.add(registro);
                        }
                    }
                } else {
                    long offset = IOEncabezado.TAM_ENCABEZADO;
                    long fin = raf.length();
                    while (offset < fin) {
                        Registro registro = leerRegistroEnOffset(raf, offset, metadata.getCampos());
                        ultimosLeidos++;
                        if (registro.isActivo() && registro.getValores() != null) {
                            Object valor = registro.getValores().get(posicionCampo);
                            if (valor != null) {
                                Comparable comparable = IOEncabezado.aComparable(valor);
                                boolean cumpleDesde = (desde == null || comparable.compareTo(desde) >= 0);
                                boolean cumpleHasta = (hasta == null || comparable.compareTo(hasta) <= 0);
                                if (cumpleDesde && cumpleHasta) {
                                    encontrados.add(registro);
                                }
                            }
                        }
                        if (registro.getTamanoBytes() <= 0) {
                            break;
                        }
                        offset += registro.getTamanoBytes();
                    }
                }
            } finally {
                raf.close();
            }
        } else {
            Double numeroDesde = null;
            Double numeroHasta = null;
            try {
                if (!vacioDesde) {
                    numeroDesde = Double.parseDouble(textoDesde.trim());
                }
                if (!vacioHasta) {
                    numeroHasta = Double.parseDouble(textoHasta.trim());
                }
            } catch (NumberFormatException ex) {
                throw new Exception("La busqueda por rango solo permite valores numericos");
            }

            RandomAccessFile raf = new RandomAccessFile(ioEncabezado.getArchivoActual(), "r");
            try {
                if (arbol != null) {
                    ArrayList<Indice> entradas = arbol.buscarRango(null, null);
                    ultimosNodos = arbol.getNodosVisitados();
                    for (int i = 0; i < entradas.size(); i++) {
                        try {
                            double numeroValor = Double.parseDouble(entradas.get(i).getLlave().toString().trim());
                            boolean cumpleDesde = (numeroDesde == null || numeroValor >= numeroDesde);
                            boolean cumpleHasta = (numeroHasta == null || numeroValor <= numeroHasta);
                            if (cumpleDesde && cumpleHasta) {
                                Registro registro = leerRegistroEnOffset(raf, entradas.get(i).getOffset(), metadata.getCampos());
                                ultimosLeidos++;
                                if (registro.isActivo()) {
                                    encontrados.add(registro);
                                }
                            }
                        } catch (NumberFormatException ex) {
                        }
                    }
                } else {
                    long offset = IOEncabezado.TAM_ENCABEZADO;
                    long fin = raf.length();
                    while (offset < fin) {
                        Registro registro = leerRegistroEnOffset(raf, offset, metadata.getCampos());
                        ultimosLeidos++;
                        if (registro.isActivo() && registro.getValores() != null) {
                            Object valor = registro.getValores().get(posicionCampo);
                            if (valor != null) {
                                try {
                                    double numeroValor = Double.parseDouble(valor.toString().trim());
                                    boolean cumpleDesde = (numeroDesde == null || numeroValor >= numeroDesde);
                                    boolean cumpleHasta = (numeroHasta == null || numeroValor <= numeroHasta);
                                    if (cumpleDesde && cumpleHasta) {
                                        encontrados.add(registro);
                                    }
                                } catch (NumberFormatException ex) {
                                }
                            }
                        }
                        if (registro.getTamanoBytes() <= 0) {
                            break;
                        }
                        offset += registro.getTamanoBytes();
                    }
                }
            } finally {
                raf.close();
            }
        }

        ultimoTiempo = ((System.nanoTime() - inicio) / 1000) / 1000.0;
        return encontrados;
    }

    private Object convertirBusqueda(Campo campo, String texto) throws Exception {
        if (texto == null || texto.trim().equals("")) {
            throw new Exception("Escriba un valor para buscar");
        }
        String limpio = texto.trim();
        if (campo.getTipoDato() == TipoDato.ENTERO) {
            return Integer.parseInt(limpio);
        } else if (campo.getTipoDato() == TipoDato.DECIMAL) {
            return Double.parseDouble(limpio);
        } else if (campo.getTipoDato() == TipoDato.BOOLEANO) {
            return Boolean.parseBoolean(limpio);
        }
        return limpio;
    }

    public static byte[] serializarDatos(ArrayList<Campo> campos, ArrayList<Object> valores) throws Exception {
        StringBuilder constructor = new StringBuilder();
        for (int i = 0; i < campos.size(); i++) {
            if (i > 0) {
                constructor.append(DELIMITADOR);
            }
            if (valores.get(i) != null) {
                constructor.append(valores.get(i).toString());
            }
        }
        return constructor.toString().getBytes("UTF-8");
    }

    public static void escribirBloqueActivo(RandomAccessFile raf, long offset, byte[] bytesContenido, int tamanoFinal) throws Exception {
        raf.seek(offset);
        raf.writeInt(tamanoFinal); // tamano total al inicio
        raf.writeBoolean(true); // activo
        raf.writeInt(bytesContenido.length); // largo del texto
        raf.write(bytesContenido); // campos separados por |
        int relleno = tamanoFinal - (BYTES_ESTRUCTURA_RESGISTRO + bytesContenido.length);
        if (relleno > 0) {
            raf.write(new byte[relleno]); // relleno si el hueco era un poco mas grande
        }
        raf.writeInt(tamanoFinal); // tamano repetido al final para fusion
    }

    public static Registro leerRegistroEnOffset(RandomAccessFile raf, long offset, ArrayList<Campo> campos) throws Exception {
        raf.seek(offset);
        int tamanoTotal = raf.readInt();
        boolean activo = raf.readBoolean();

        if (!activo) {
            return new Registro(offset, tamanoTotal, false, null); // hueco borrado
        }

        int tamanoContenido = raf.readInt();
        byte[] bytes = new byte[tamanoContenido];
        raf.readFully(bytes);

        ArrayList<Object> valores = deserializarCampos(bytes, campos);
        return new Registro(offset, tamanoTotal, true, valores);
    }

    public static ArrayList<Object> deserializarCampos(byte[] bytes, ArrayList<Campo> campos) throws Exception {
        String linea = new String(bytes, "UTF-8");
        String[] partes = linea.split("\\|", -1);

        ArrayList<Object> valores = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            String texto = (i < partes.length) ? partes[i] : "";
            if (texto.equals("")) {
                valores.add(null);
                continue;
            }
            TipoDato tipo = campos.get(i).getTipoDato();
            if (tipo == TipoDato.ENTERO) {
                valores.add(Integer.parseInt(texto));
            } else if (tipo == TipoDato.DECIMAL) {
                valores.add(Double.parseDouble(texto));
            } else if (tipo == TipoDato.BOOLEANO) {
                valores.add(Boolean.parseBoolean(texto));
            } else {
                valores.add(texto);
            }
        }
        return valores;
    }

    public AvailList getGestorAvailList() {
        return gestorAvailList;
    }

    public static ArrayList<long[]> cruzarArchivos(int posCampo1, ArbolB indice2, IOEncabezado enc1, IOEncabezado enc2, boolean sinCoincidencia) throws Exception {
        ArrayList<long[]> pares = new ArrayList<>();
        MetaData md1 = enc1.getMetadataActual();
        MetaData md2 = enc2.getMetadataActual();

        long leidos = 0;
        long nodosVisitados = 0;

        RandomAccessFile raf1 = new RandomAccessFile(enc1.getArchivoActual(), "r");
        RandomAccessFile raf2 = new RandomAccessFile(enc2.getArchivoActual(), "r");

        try {
            long off1 = IOEncabezado.TAM_ENCABEZADO;
            long fin1 = raf1.length();
            while (off1 < fin1) {
                Registro r1 = leerRegistroEnOffset(raf1, off1, md1.getCampos());
                leidos++;
                if (r1.isActivo() && r1.getValores() != null) {
                    Object valor = r1.getValores().get(posCampo1);
                    ArrayList<Long> matches = new ArrayList<>();

                    if (valor != null) {
                        Comparable llave = IOEncabezado.aComparable(valor);
                        matches = indice2.buscarTodos(llave);
                        nodosVisitados += indice2.getNodosVisitados();
                    }

                    if (!matches.isEmpty()) {
                        for (int i = 0; i < matches.size(); i++) {
                            Registro r2 = leerRegistroEnOffset(raf2, matches.get(i), md2.getCampos());
                            leidos++;
                            if (r2.isActivo()) {
                                pares.add(new long[]{off1, matches.get(i)});
                            }
                        }
                    } else if (sinCoincidencia) {
                        pares.add(new long[]{off1, -1L});
                    }
                }
                off1 += r1.getTamanoBytes();
            }
        } finally {
            raf1.close();
            raf2.close();
        }

        System.out.println("Registros leidos: " + leidos + "\nNodos Visitados" + nodosVisitados);
        return pares;
    }
}
