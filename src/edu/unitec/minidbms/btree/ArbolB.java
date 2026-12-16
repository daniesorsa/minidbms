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
    private String campo = ""; // campo indexado
    private String archivoDeIndice = ""; // archivo .idx

    public ArbolB(int grado, boolean esUnico) {
        this.grado = grado;
        this.minLlaves = ((grado + 1) / 2) - 1;
        this.maxLlaves = grado - 1;
        this.esUnico = esUnico;
        this.raiz = new NodoB(grado, true);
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

    // devuelve el offset en el .dat o -1 si no existe
    public long buscar(Comparable llave) {
        if (llave == null) {
            ultimosNodosVisitados = 0;
            return -1L;
        }
        if (esUnico) {
            int[] visitados = new int[]{0};
            long offset = raiz.buscar(new Indice(llave, 0L, true), visitados);
            ultimosNodosVisitados = visitados[0];
            return offset;
        } else {
            ArrayList<Long> todos = buscarTodos(llave);
            if (todos.isEmpty()) {
                return -1L;
            }
            return todos.get(0);
        }
    }

    // devuelve todos los offsets con esa llave (cuando el indice no es unico)
    public ArrayList<Long> buscarTodos(Comparable llave) {
        ArrayList<Long> offsets = new ArrayList<>();
        if (llave == null) {
            ultimosNodosVisitados = 0;
            return offsets;
        }
        if (esUnico) {
            long encontrado = buscar(llave);
            if (encontrado != -1L) {
                offsets.add(encontrado);
            }
            return offsets;
        }
        ArrayList<Indice> entradas = buscarRango(llave, llave);
        for (int i = 0; i < entradas.size(); i++) {
            offsets.add(entradas.get(i).getOffset());
        }
        return offsets;
    }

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

    public void insertar(Comparable llave, long offset) {
        Indice nueva = new Indice(llave, offset, esUnico);
        NodoB raizActual = raiz;
        if (raizActual.getCantidadLlaves() >= maxLlaves) { // si la raiz esta llena se crea una nueva arriba
            NodoB nuevaRaiz = new NodoB(grado, false);
            nuevaRaiz.setUnHijo(0, raizActual);
            raiz = nuevaRaiz;
            nuevaRaiz.split(0);
            nuevaRaiz.insertarNoLleno(nueva);
        } else {
            raizActual.insertarNoLleno(nueva);
        }
        cantidadEntradas++;
    }

    public boolean eliminar(Comparable llave, long offset) {
        if (llave == null || cantidadEntradas == 0) {
            return false;
        }
        boolean eliminado = raiz.eliminar(new Indice(llave, offset, esUnico));
        if (eliminado) {
            cantidadEntradas--;
            if (raiz.getCantidadLlaves() == 0 && !raiz.isEsHoja()) {
                raiz = raiz.getHijos()[0]; // si la raiz queda vacia baja un nivel
            } else if (raiz.getCantidadLlaves() > maxLlaves) {
                NodoB nuevaRaiz = new NodoB(grado, false);
                nuevaRaiz.setUnHijo(0, raiz);
                raiz = nuevaRaiz;
                nuevaRaiz.split(0);
            }
        }
        return eliminado;
    }

    // actualiza el offset cuando un registro cambia de posicion en el .dat
    public boolean actualizarOffset(Comparable llave, long offsetViejo, long offsetNuevo) {
        if (llave == null || offsetViejo == offsetNuevo) {
            return true;
        }
        if (esUnico) {
            NodoB actual = raiz;
            Indice buscado = new Indice(llave, offsetViejo, true);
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
            if (eliminar(llave, offsetViejo)) {
                insertar(llave, offsetNuevo);
                return true;
            }
            return false;
        }
    }

    public int obtenerNiveles() {
        if (raiz == null || raiz.getCantidadLlaves() == 0) {
            return 0;
        }
        int niveles = 1;
        NodoB actual = raiz;
        while (!actual.isEsHoja() && actual.getHijos()[0] != null) {
            niveles++;
            actual = actual.getHijos()[0];
        }
        return niveles;
    }

    public String generarTextoPorNiveles() {
        if (raiz == null || raiz.getCantidadLlaves() == 0) {
            return "Arbol vacio (Orden: " + grado + ")\n";
        }
        String texto = "Orden: " + grado + " | Niveles: " + obtenerNiveles()
                + " | Unico: " + (esUnico ? "Si" : "No")
                + " | Total llaves: " + cantidadEntradas + "\n\n";

        ArrayList<NodoB> nivelActual = new ArrayList<>();
        nivelActual.add(raiz);
        int nivel = 0;

        while (!nivelActual.isEmpty()) {
            texto += "Nivel " + nivel + ":\n";
            ArrayList<NodoB> nivelSiguiente = new ArrayList<>();

            for (int n = 0; n < nivelActual.size(); n++) {
                NodoB nodo = nivelActual.get(n);
                texto += "  Nodo " + (n + 1) + (nodo.isEsHoja() ? " (Hoja): " : " (Interno): ");
                for (int i = 0; i < nodo.getCantidadLlaves(); i++) {
                    texto += nodo.getLlaves()[i].toString() + " ";
                }
                texto += "\n";

                if (!nodo.isEsHoja()) {
                    for (int h = 0; h <= nodo.getCantidadLlaves(); h++) {
                        if (nodo.getHijos()[h] != null) {
                            nivelSiguiente.add(nodo.getHijos()[h]);
                        }
                    }
                }
            }
            texto += "\n";
            nivelActual = nivelSiguiente;
            nivel++;
        }
        return texto;
    }
}
