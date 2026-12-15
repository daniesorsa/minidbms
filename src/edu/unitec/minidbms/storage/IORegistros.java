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

    // variables para guardar los datos de la ultima busqueda y mostrarlos en pantalla
    public int ultimosLeidos = 0;
    public int ultimosNodos = 0;
    public double ultimoTiempo = 0;
    public boolean ultimoUsoIndice = false;

    public IORegistros(IOEncabezado ioEncabezado) {
        this.ioEncabezado = ioEncabezado;
        this.gestorAvailList = new AvailList();
    }

    // guarda un registro nuevo buscando espacio en el avail list o al final del archivo
    public Registro insertarRegistro(ArrayList<String> entradas) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();
        ArrayList<Campo> campos = md.getCampos();

        ArrayList<Object> valores = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            valores.add(IOEncabezado.serializarCampoDeRegistro(campos.get(i), entradas.get(i)));
        }

        // revisa en los arboles B unicos que no este repetida la llave
        ArrayList<ArbolB> arboles = md.getIndices();
        for (int i = 0; i < arboles.size(); i++) {
            ArbolB arb = arboles.get(i);
            if (arb.isEsUnico()) {
                int pos = ioEncabezado.obtenerPosicionCampo(arb.getCampo());
                if (pos >= 0 && valores.get(pos) != null) {
                    Comparable llave = IOEncabezado.aComparable(valores.get(pos));
                    if (arb.buscar(llave) != -1L) {
                        throw new Exception("La llave " + llave + " ya existe en " + arb.getCampo());
                    }
                }
            }
        }

        RandomAccessFile raf = new RandomAccessFile(archivo, "rw");
        Registro insertado;
        try {
            byte[] bytesTexto = serializarDatos(campos, valores);
            int tamNatural = BYTES_ESTRUCTURA_RESGISTRO + bytesTexto.length;
            Registro espacio = gestorAvailList.reservarEspacio(raf, md, tamNatural);
            escribirBloqueActivo(raf, espacio.getOffset(), bytesTexto, espacio.getTamanoBytes());

            md.setRegistrosActivos(md.getRegistrosActivos() + 1);
            insertado = new Registro(espacio.getOffset(), espacio.getTamanoBytes(), true, valores);
        } finally {
            raf.close();
        }

        // metemos la llave y su offset en todos los arboles B del archivo
        for (int i = 0; i < arboles.size(); i++) {
            ArbolB arb = arboles.get(i);
            int pos = ioEncabezado.obtenerPosicionCampo(arb.getCampo());
            if (pos >= 0 && valores.get(pos) != null) {
                arb.insertar(IOEncabezado.aComparable(valores.get(pos)), insertado.getOffset());
            }
        }

        ioEncabezado.setModificado(true);
        return insertado;
    }

    // marca el registro como hueco en el avail list y lo saca de los arboles B
    public Registro borrarRegistro(long offset) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();

        RandomAccessFile raf = new RandomAccessFile(archivo, "rw");
        Registro eliminado;
        try {
            eliminado = leerRegistroEnOffset(raf, offset, md.getCampos());
            if (!eliminado.isActivo()) {
                throw new Exception("Ese registro ya estaba eliminado");
            }
            gestorAvailList.liberarEspacio(raf, md, offset, eliminado.getTamanoBytes());
            md.setRegistrosActivos(md.getRegistrosActivos() - 1);
            eliminado.setActivo(false);
        } finally {
            raf.close();
        }

        ArrayList<ArbolB> arboles = md.getIndices();
        for (int i = 0; i < arboles.size(); i++) {
            ArbolB arb = arboles.get(i);
            int pos = ioEncabezado.obtenerPosicionCampo(arb.getCampo());
            if (pos >= 0 && eliminado.getValores() != null && eliminado.getValores().get(pos) != null) {
                arb.eliminar(IOEncabezado.aComparable(eliminado.getValores().get(pos)), offset);
            }
        }

        ioEncabezado.setModificado(true);
        return eliminado;
    }

    // modifica un registro en el mismo lugar si cabe o lo mueve a otro espacio si crecio
    public Registro modificarRegistro(long offsetViejo, ArrayList<String> nuevasEntradas) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();
        ArrayList<Campo> campos = md.getCampos();

        ArrayList<Object> valoresNuevos = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            valoresNuevos.add(IOEncabezado.serializarCampoDeRegistro(campos.get(i), nuevasEntradas.get(i)));
        }

        ArrayList<ArbolB> arboles = md.getIndices();
        long offsetNuevo;
        int tamFinal;

        RandomAccessFile raf = new RandomAccessFile(archivo, "rw");
        try {
            Registro viejo = leerRegistroEnOffset(raf, offsetViejo, campos);
            ArrayList<Object> valoresViejos = viejo.getValores();

            // si cambio alguna llave unica revisamos que no exista ya en otro registro
            for (int i = 0; i < arboles.size(); i++) {
                ArbolB arb = arboles.get(i);
                if (arb.isEsUnico()) {
                    int pos = ioEncabezado.obtenerPosicionCampo(arb.getCampo());
                    if (pos >= 0 && valoresNuevos.get(pos) != null) {
                        if (!IOEncabezado.sonLlavesIguales(campos.get(pos).getTipoDato(), valoresViejos.get(pos), valoresNuevos.get(pos))) {
                            long encontrado = arb.buscar(IOEncabezado.aComparable(valoresNuevos.get(pos)));
                            if (encontrado != -1L && encontrado != offsetViejo) {
                                throw new Exception("La llave " + valoresNuevos.get(pos) + " ya existe");
                            }
                        }
                    }
                }
            }

            byte[] bytesNuevos = serializarDatos(campos, valoresNuevos);
            int tamNatural = BYTES_ESTRUCTURA_RESGISTRO + bytesNuevos.length;
            int tamRequerido = tamNatural;
            if (tamRequerido < md.getTamMinimoHueco()) {
                tamRequerido = md.getTamMinimoHueco();
            }
            int tamViejo = viejo.getTamanoBytes();

            if (tamRequerido <= tamViejo) { // si cabe en el mismo espacio se queda ahi
                offsetNuevo = offsetViejo;
                int sobrante = tamViejo - tamRequerido;
                if (sobrante >= md.getTamMinimoHueco()) { // si sobra bastante dejamos el sobrante como hueco
                    tamFinal = tamRequerido;
                    escribirBloqueActivo(raf, offsetNuevo, bytesNuevos, tamFinal);
                    gestorAvailList.liberarEspacio(raf, md, offsetNuevo + tamFinal, sobrante);
                } else {
                    tamFinal = tamViejo;
                    escribirBloqueActivo(raf, offsetNuevo, bytesNuevos, tamFinal);
                }
            } else { // si crecio y no cabe liberamos el espacio viejo y buscamos otro
                gestorAvailList.liberarEspacio(raf, md, offsetViejo, tamViejo);
                Registro nuevoEspacio = gestorAvailList.reservarEspacio(raf, md, tamNatural);
                offsetNuevo = nuevoEspacio.getOffset();
                tamFinal = nuevoEspacio.getTamanoBytes();
                escribirBloqueActivo(raf, offsetNuevo, bytesNuevos, tamFinal);
            }

            // actualizamos los arboles B si cambio la llave o si se movio de posicion
            for (int i = 0; i < arboles.size(); i++) {
                ArbolB arb = arboles.get(i);
                int pos = ioEncabezado.obtenerPosicionCampo(arb.getCampo());
                if (pos < 0) {
                    continue;
                }
                Object vViejo = valoresViejos.get(pos);
                Object vNuevo = valoresNuevos.get(pos);
                if (!IOEncabezado.sonLlavesIguales(campos.get(pos).getTipoDato(), vViejo, vNuevo)) {
                    if (vViejo != null) {
                        arb.eliminar(IOEncabezado.aComparable(vViejo), offsetViejo);
                    }
                    if (vNuevo != null) {
                        arb.insertar(IOEncabezado.aComparable(vNuevo), offsetNuevo);
                    }
                } else if (offsetNuevo != offsetViejo && vNuevo != null) {
                    arb.actualizarOffset(IOEncabezado.aComparable(vNuevo), offsetViejo, offsetNuevo);
                }
            }
        } finally {
            raf.close();
        }

        ioEncabezado.setModificado(true);
        return new Registro(offsetNuevo, tamFinal, true, valoresNuevos);
    }

    // copia solo los registros activos a un archivo limpio para quitar todos los huecos
    public String compactarArchivo() throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        File archivoTrabajo = ioEncabezado.getArchivoActual();
        long tamAntes = archivoTrabajo.length();
        long huecosAntes = md.getRegistrosEliminados();

        File aux = new File(archivoTrabajo.getParentFile(), archivoTrabajo.getName() + ".aux");
        long contActivos = 0;

        RandomAccessFile rafOrigen = new RandomAccessFile(archivoTrabajo, "r");
        RandomAccessFile rafDest = new RandomAccessFile(aux, "rw");
        try {
            byte[] encabezado = new byte[IOEncabezado.TAM_ENCABEZADO];
            rafOrigen.seek(0);
            rafOrigen.readFully(encabezado);
            rafDest.setLength(0);
            rafDest.write(encabezado);

            long offLectura = IOEncabezado.TAM_ENCABEZADO;
            long offEscritura = IOEncabezado.TAM_ENCABEZADO;
            long fin = rafOrigen.length();

            while (offLectura < fin) {
                Registro reg = leerRegistroEnOffset(rafOrigen, offLectura, md.getCampos());
                if (reg.isActivo() && reg.getValores() != null) {
                    byte[] bytesTexto = serializarDatos(md.getCampos(), reg.getValores());
                    int tamLimpio = BYTES_ESTRUCTURA_RESGISTRO + bytesTexto.length;
                    if (tamLimpio < md.getTamMinimoHueco()) {
                        tamLimpio = md.getTamMinimoHueco();
                    }
                    escribirBloqueActivo(rafDest, offEscritura, bytesTexto, tamLimpio);
                    offEscritura += tamLimpio;
                    contActivos++;
                }
                if (reg.getTamanoBytes() <= 0) {
                    break;
                }
                offLectura += reg.getTamanoBytes();
            }
        } finally {
            rafOrigen.close();
            rafDest.close();
        }

        IOEncabezado.copiarArchivo(aux, archivoTrabajo);
        aux.delete();

        md.setCabeza(-1L);
        md.setRegistrosEliminados(0L);
        md.setBytesLibres(0L);
        md.setRegistrosActivos(contActivos);

        ioEncabezado.reconstruirTodosLosIndices();
        ioEncabezado.setModificado(true);

        long tamDespues = archivoTrabajo.length();
        return "Archivo compactado\nTamano antes: " + tamAntes + " bytes\nTamano ahora: " + tamDespues + " bytes\nHuecos quitados: " + huecosAntes;
    }

    // lee solo los registros de la pagina actual usando los offsets ordenados del arbol primario
    public ArrayList<Registro> leerPaginaActivos(int numPagina, int porPagina) throws Exception {
        ArrayList<Registro> pagina = new ArrayList<>();
        MetaData md = ioEncabezado.getMetadataActual();
        File archivo = ioEncabezado.getArchivoActual();
        if (md == null || archivo == null || !archivo.exists()) {
            return pagina;
        }

        int saltar = (numPagina - 1) * porPagina;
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
                    Registro r = leerRegistroEnOffset(raf, ordenados.get(i).getOffset(), md.getCampos());
                    if (r.isActivo()) {
                        pagina.add(r);
                    }
                }
            }
        } finally {
            raf.close();
        }
        return pagina;
    }

    // busca un valor exacto usando el arbol B (si tiene) o recorriendo todo el archivo
    public ArrayList<Registro> buscarExacto(String nombreCampo, String valorTexto, boolean forzarSecuencial) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        int posCampo = ioEncabezado.obtenerPosicionCampo(nombreCampo);
        Campo campo = md.getCampos().get(posCampo);
        Object buscado = convertirBusqueda(campo, valorTexto);
        ArbolB arbol = forzarSecuencial ? null : ioEncabezado.obtenerArbolDeCampo(nombreCampo);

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
                    Registro r = leerRegistroEnOffset(raf, offsets.get(i), md.getCampos());
                    ultimosLeidos++;
                    if (r.isActivo()) {
                        encontrados.add(r);
                    }
                }
            } else {
                long offset = IOEncabezado.TAM_ENCABEZADO;
                long fin = raf.length();
                while (offset < fin) {
                    Registro r = leerRegistroEnOffset(raf, offset, md.getCampos());
                    ultimosLeidos++;
                    if (r.isActivo() && r.getValores() != null) {
                        if (IOEncabezado.sonLlavesIguales(campo.getTipoDato(), buscado, r.getValores().get(posCampo))) {
                            encontrados.add(r);
                        }
                    }
                    if (r.getTamanoBytes() <= 0) {
                        break;
                    }
                    offset += r.getTamanoBytes();
                }
            }
        } finally {
            raf.close();
        }

        ultimoTiempo = ((System.nanoTime() - inicio) / 1000) / 1000.0; // pasamos a milisegundos
        return encontrados;
    }

    // busca registros dentro de un rango desde - hasta
    public ArrayList<Registro> buscarPorRango(String nombreCampo, String txtDesde, String txtHasta, boolean forzarSecuencial) throws Exception {
        MetaData md = ioEncabezado.getMetadataActual();
        int posCampo = ioEncabezado.obtenerPosicionCampo(nombreCampo);
        Campo campo = md.getCampos().get(posCampo);

        Comparable desde = (txtDesde == null || txtDesde.trim().equals("")) ? null : IOEncabezado.aComparable(convertirBusqueda(campo, txtDesde));
        Comparable hasta = (txtHasta == null || txtHasta.trim().equals("")) ? null : IOEncabezado.aComparable(convertirBusqueda(campo, txtHasta));

        ArbolB arbol = forzarSecuencial ? null : ioEncabezado.obtenerArbolDeCampo(nombreCampo);
        long inicio = System.nanoTime();
        ArrayList<Registro> encontrados = new ArrayList<>();
        ultimosLeidos = 0;
        ultimosNodos = 0;
        ultimoUsoIndice = (arbol != null);

        RandomAccessFile raf = new RandomAccessFile(ioEncabezado.getArchivoActual(), "r");
        try {
            if (arbol != null) {
                ArrayList<Indice> entradas = arbol.buscarRango(desde, hasta);
                ultimosNodos = arbol.getNodosVisitados();
                for (int i = 0; i < entradas.size(); i++) {
                    Registro r = leerRegistroEnOffset(raf, entradas.get(i).getOffset(), md.getCampos());
                    ultimosLeidos++;
                    if (r.isActivo()) {
                        encontrados.add(r);
                    }
                }
            } else {
                long offset = IOEncabezado.TAM_ENCABEZADO;
                long fin = raf.length();
                while (offset < fin) {
                    Registro r = leerRegistroEnOffset(raf, offset, md.getCampos());
                    ultimosLeidos++;
                    if (r.isActivo() && r.getValores() != null) {
                        Object val = r.getValores().get(posCampo);
                        if (val != null) {
                            Comparable cmp = IOEncabezado.aComparable(val);
                            boolean okDesde = (desde == null || cmp.compareTo(desde) >= 0);
                            boolean okHasta = (hasta == null || cmp.compareTo(hasta) <= 0);
                            if (okDesde && okHasta) {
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
        } finally {
            raf.close();
        }

        ultimoTiempo = ((System.nanoTime() - inicio) / 1000) / 1000.0;
        return encontrados;
    }

    private Object convertirBusqueda(Campo campo, String texto) throws Exception {
        if (texto == null || texto.trim().equals("")) {
            throw new Exception("Escriba un valor para buscar");
        }
        String t = texto.trim();
        if (campo.getTipoDato() == TipoDato.ENTERO) {
            return Integer.parseInt(t);
        } else if (campo.getTipoDato() == TipoDato.DECIMAL) {
            return Double.parseDouble(t);
        } else if (campo.getTipoDato() == TipoDato.BOOLEANO) {
            return Boolean.parseBoolean(t);
        }
        return t;
    }

    // une los valores de los campos con | para guardarlos en bytes UTF-8
    public static byte[] serializarDatos(ArrayList<Campo> campos, ArrayList<Object> valores) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.size(); i++) {
            if (i > 0) {
                sb.append(DELIMITADOR);
            }
            if (valores.get(i) != null) {
                sb.append(valores.get(i).toString());
            }
        }
        return sb.toString().getBytes("UTF-8");
    }

    // escribe el bloque del registro activo directamente en el RandomAccessFile
    public static void escribirBloqueActivo(RandomAccessFile raf, long offset, byte[] bytesContenido, int tamFinal) throws Exception {
        raf.seek(offset);
        raf.writeInt(tamFinal); // tamano total al inicio
        raf.writeBoolean(true); // activo = true
        raf.writeInt(bytesContenido.length); // cuantos bytes mide el texto
        raf.write(bytesContenido); // campos separados por |
        int relleno = tamFinal - (BYTES_ESTRUCTURA_RESGISTRO + bytesContenido.length);
        if (relleno > 0) {
            raf.write(new byte[relleno]); // relleno si el hueco era un poquito mas grande
        }
        raf.writeInt(tamFinal); // tamano repetido al final (boundary tag)
    }

    // lee un bloque en una posicion del archivo .dat
    public static Registro leerRegistroEnOffset(RandomAccessFile raf, long offset, ArrayList<Campo> campos) throws Exception {
        raf.seek(offset);
        int tamTotal = raf.readInt();
        boolean activo = raf.readBoolean();

        if (!activo) {
            return new Registro(offset, tamTotal, false, null); // es un hueco borrado
        }

        int tamContenido = raf.readInt();
        byte[] bytes = new byte[tamContenido];
        raf.readFully(bytes);

        ArrayList<Object> valores = deserializarCampos(bytes, campos);
        return new Registro(offset, tamTotal, true, valores);
    }

    // separa la linea por | y convierte cada parte a su tipo
    public static ArrayList<Object> deserializarCampos(byte[] bytes, ArrayList<Campo> campos) throws Exception {
        String linea = new String(bytes, "UTF-8");
        String[] partes = linea.split("\\|", -1);

        ArrayList<Object> valores = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            String txt = (i < partes.length) ? partes[i] : "";
            if (txt.equals("")) {
                valores.add(null);
                continue;
            }
            TipoDato tipo = campos.get(i).getTipoDato();
            if (tipo == TipoDato.ENTERO) {
                valores.add(Integer.parseInt(txt));
            } else if (tipo == TipoDato.DECIMAL) {
                valores.add(Double.parseDouble(txt));
            } else if (tipo == TipoDato.BOOLEANO) {
                valores.add(Boolean.parseBoolean(txt));
            } else {
                valores.add(txt);
            }
        }
        return valores;
    }

    public AvailList getGestorAvailList() {
        return gestorAvailList;
    }
    
    public static ArrayList<long[]> cruzarArchivos(int posCampo1, ArbolB indice2, IOEncabezado enc1, IOEncabezado enc2, boolean sinCoincidencia) throws Exception{
        ArrayList<long[]> pares = new ArrayList<>();
        MetaData md1 = enc1.getMetadataActual();
        MetaData md2 = enc2.getMetadataActual();
            
        long leidos = 0;
        long nodosVisitados = 0;
        
        RandomAccessFile raf1 = new RandomAccessFile(enc1.getArchivoActual(), "r");
        RandomAccessFile raf2 = new RandomAccessFile(enc2.getArchivoActual(), "r");
        
        try{
            long off1 = IOEncabezado.TAM_ENCABEZADO;
            long fin1 = raf1.length();
            //Recorre los valores de el campo de 
            while (off1<fin1) {
                Registro r1 = leerRegistroEnOffset(raf1, off1, md1.getCampos());
                leidos++;
                if (r1.isActivo() && r1.getValores() != null) {
                    Object valor = r1.getValores().get(posCampo1);
                    ArrayList<Long> matches = new ArrayList<>();

                    //El valor podria ser null, para buscar el valor en las llaves de el campo del segundo archivo revisa que no lo sea
                    if (valor != null) {
                        Comparable k = IOEncabezado.aComparable(valor);
                        matches = indice2.buscarTodos(k);
                        nodosVisitados += indice2.getNodosVisitados();
                    }
                    
                    if (!matches.isEmpty()) {
                        
                        for (int i = 0; i < matches.size(); i++) {
                            Registro r2 = leerRegistroEnOffset(raf2, matches.get(i), md2.getCampos());
                            leidos++;
                            if (r2.isActivo()) {
                                pares.add(new long[]{off1,matches.get(i)});
                            }
                        }
                    }
                    else if(sinCoincidencia){
                        pares.add(new long[]{off1,-1L});
                    }
                }
                off1 += r1.getTamanoBytes();
            }
        }
        finally{
            raf1.close();
            raf2.close();
        }
        
        System.out.println("Registros leidos: "+ leidos + "\nNodos Visitados" + nodosVisitados);
        return pares;
    }
}
