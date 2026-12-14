package edu.unitec.minidbms.btree;

import java.util.ArrayList;

public class ArbolB {

    private NodoB raiz;
    private int grado; // orden del arbol (por defecto 6)
    private int minLlaves;
    private int maxLlaves;
    private boolean esUnico = true;
    private int cantidadEntradas = 0;
    private int ultimosNodosVisitados = 0;
    private String campo = ""; // nombre del campo que indexa este arbol
    private String archivoDeIndice = ""; // nombre del archivo .idx

    public ArbolB(int grado, boolean esUnico) {
        this.grado = grado;
        this.minLlaves = ((grado + 1) / 2) - 1;
        this.maxLlaves = grado - 1;
        this.esUnico = esUnico;
        this.raiz = new NodoB(grado, true); // al inicio la raiz es hoja
    }

    public ArbolB(String campo, int grado, boolean esUnico, String archivoDeIndice) {
        this(grado, esUnico);
        this.campo = campo;
        this.archivoDeIndice = archivoDeIndice;
    }

    public NodoB getRaiz() {
        return raiz;
    }

    public void setRaiz(NodoB raiz) {
        this.raiz = raiz;
    }

    public int getGrado() {
        return grado;
    }

    public void setGrado(int grado) {
        this.grado = grado;
        this.minLlaves = ((grado + 1) / 2) - 1;
        this.maxLlaves = grado - 1;
    }

    public boolean isEsUnico() {
        return esUnico;
    }

    public void setEsUnico(boolean esUnico) {
        this.esUnico = esUnico;
    }

    public int getCantidadEntradas() {
        return cantidadEntradas;
    }

    public void setCantidadEntradas(int cantidadEntradas) {
        this.cantidadEntradas = cantidadEntradas;
    }

    public int getNodosVisitados() {
        return ultimosNodosVisitados;
    }

    public String getCampo() {
        return campo;
    }

    public void setCampo(String campo) {
        this.campo = campo;
    }

    public String getArchivoDeIndice() {
        return archivoDeIndice;
    }

    public void setArchivoDeIndice(String archivoDeIndice) {
        this.archivoDeIndice = archivoDeIndice;
    }

    public void limpiar() {
        this.raiz = new NodoB(grado, true);
        this.cantidadEntradas = 0;
        this.ultimosNodosVisitados = 0;
    }

    // busca una llave y devuelve el offset en el .dat o -1 si no esta
    public long buscar(Comparable k) {
        if (k == null) {
            ultimosNodosVisitados = 0;
            return -1L;
        }
        if (esUnico) {
            int[] visitados = new int[]{0};
            long off = raiz.buscar(new Indice(k, 0L, true), visitados);
            ultimosNodosVisitados = visitados[0];
            return off;
        } else {
            ArrayList<Long> todos = buscarTodos(k);
            if (todos.isEmpty()) {
                return -1L;
            }
            return todos.get(0);
        }
    }

    // devuelve todos los offsets que tengan esa llave (sirve cuando el indice no es unico)
    public ArrayList<Long> buscarTodos(Comparable k) {
        ArrayList<Long> offsets = new ArrayList<>();
        if (k == null) {
            ultimosNodosVisitados = 0;
            return offsets;
        }
        if (esUnico) {
            long encontrado = buscar(k);
            if (encontrado != -1L) {
                offsets.add(encontrado);
            }
            return offsets;
        }
        ArrayList<Indice> entradas = buscarRango(k, k);
        for (int i = 0; i < entradas.size(); i++) {
            offsets.add(entradas.get(i).getOffset());
        }
        return offsets;
    }

    // busca las entradas entre desde y hasta
    public ArrayList<Indice> buscarRango(Comparable desde, Comparable hasta) {
        ArrayList<Indice> resultados = new ArrayList<>();
        int[] visitados = new int[]{0};
        if (desde != null && hasta != null && desde.compareTo(hasta) > 0) {
            ultimosNodosVisitados = 0;
            return resultados;
        }
        raiz.buscarRango(desde, hasta, resultados, visitados);
        ultimosNodosVisitados = visitados[0];
        return resultados;
    }

    public ArrayList<Indice> obtenerEntradasEnOrden() {
        ArrayList<Indice> lista = new ArrayList<>();
        raiz.recolectarEnOrden(lista);
        return lista;
    }

    // inserta la llave con su posicion en bytes
    public void insertar(Comparable k, long offset) {
        Indice nueva = new Indice(k, offset, esUnico);
        NodoB r = raiz;
        if (r.getCantidadLlaves() >= maxLlaves) { // si la raiz esta llena creamos una nueva raiz arriba
            NodoB nuevaRaiz = new NodoB(grado, false);
            nuevaRaiz.setUnHijo(0, r);
            raiz = nuevaRaiz;
            nuevaRaiz.split(0);
            nuevaRaiz.insertarNoLleno(nueva);
        } else {
            r.insertarNoLleno(nueva);
        }
        cantidadEntradas++;
    }

    // borra una llave del arbol
    public boolean eliminar(Comparable k, long offset) {
        if (k == null || cantidadEntradas == 0) {
            return false;
        }
        boolean eliminado = raiz.eliminar(new Indice(k, offset, esUnico));
        if (eliminado) {
            cantidadEntradas--;
            if (raiz.getCantidadLlaves() == 0 && !raiz.isEsHoja()) {
                raiz = raiz.getHijos()[0]; // si la raiz se quedo vacia baja un nivel
            } else if (raiz.getCantidadLlaves() > maxLlaves) {
                NodoB nuevaRaiz = new NodoB(grado, false);
                nuevaRaiz.setUnHijo(0, raiz);
                raiz = nuevaRaiz;
                nuevaRaiz.split(0);
            }
        }
        return eliminado;
    }

    // cambia solo el offset cuando un registro se mueve de lugar en el .dat
    public boolean actualizarOffset(Comparable k, long offsetViejo, long offsetNuevo) {
        if (k == null || offsetViejo == offsetNuevo) {
            return true;
        }
        if (esUnico) {
            NodoB actual = raiz;
            Indice buscado = new Indice(k, offsetViejo, true);
            while (actual != null) {
                int i = actual.buscarEnNodo(buscado);
                if (i < actual.getCantidadLlaves() && buscado.compareTo(actual.getLlaves()[i]) == 0) {
                    actual.getLlaves()[i].setOffset(offsetNuevo);
                    return true;
                }
                if (actual.isEsHoja()) {
                    return false;
                }
                actual = actual.getHijos()[i];
            }
            return false;
        } else {
            // si no es unico lo quitamos y lo volvemos a meter con el nuevo offset
            if (eliminar(k, offsetViejo)) {
                insertar(k, offsetNuevo);
                return true;
            }
            return false;
        }
    }

    public int obtenerNiveles() {
        if (raiz == null || raiz.getCantidadLlaves() == 0) {
            return 0;
        }
        int niv = 1;
        NodoB actual = raiz;
        while (!actual.isEsHoja() && actual.getHijos()[0] != null) {
            niv++;
            actual = actual.getHijos()[0];
        }
        return niv;
    }

    // arma el texto para mostrar el arbol nivel por nivel en pantalla
    public String generarTextoPorNiveles() {
        if (raiz == null || raiz.getCantidadLlaves() == 0) {
            return "Arbol vacio (Orden: " + grado + ")\n";
        }
        String texto = "Orden: " + grado + " | Niveles: " + obtenerNiveles()
                + " | Unico: " + (esUnico ? "Si" : "No")
                + " | Total llaves: " + cantidadEntradas + "\n\n";

        ArrayList<NodoB> actual = new ArrayList<>();
        actual.add(raiz);
        int nivel = 0;

        while (!actual.isEmpty()) {
            texto += "Nivel " + nivel + ":\n";
            ArrayList<NodoB> siguiente = new ArrayList<>();

            for (int n = 0; n < actual.size(); n++) {
                NodoB nodo = actual.get(n);
                texto += "  Nodo " + (n + 1) + (nodo.isEsHoja() ? " (Hoja): " : " (Interno): ");
                for (int i = 0; i < nodo.getCantidadLlaves(); i++) {
                    texto += nodo.getLlaves()[i].toString() + " ";
                }
                texto += "\n";

                if (!nodo.isEsHoja()) {
                    for (int h = 0; h <= nodo.getCantidadLlaves(); h++) {
                        if (nodo.getHijos()[h] != null) {
                            siguiente.add(nodo.getHijos()[h]);
                        }
                    }
                }
            }
            texto += "\n";
            actual = siguiente;
            nivel++;
        }
        return texto;
    }
}
