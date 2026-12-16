package edu.unitec.minidbms.btree;

import java.util.ArrayList;

public class NodoB {

    public Indice[] llaves;
    public NodoB[] hijos;
    public int cantidadLlaves;
    public boolean esHoja;
    private int orden; // maximo de hijos del nodo
    private int minLlaves;
    private int maxLlaves;

    public NodoB(int orden, boolean esHoja) {
        this.esHoja = esHoja;
        this.cantidadLlaves = 0;
        this.llaves = new Indice[orden]; // 1 espacio extra por si el orden es impar al hacer merge
        this.hijos = new NodoB[orden + 1];
        this.orden = orden;
        this.minLlaves = ((orden + 1) / 2) - 1;
        this.maxLlaves = orden - 1;
    }

    public Indice[] getLlaves() {
        return llaves;
    }

    public NodoB[] getHijos() {
        return hijos;
    }

    public void setUnHijo(int posicion, NodoB nodo) {
        this.hijos[posicion] = nodo;
    }

    public int getCantidadLlaves() {
        return cantidadLlaves;
    }

    public void setCantidadLlaves(int cantidadLlaves) {
        this.cantidadLlaves = cantidadLlaves;
    }

    public boolean isEsHoja() {
        return esHoja;
    }

    int buscarEnNodo(Indice buscado) {
        int i = 0;
        while (i < cantidadLlaves && buscado.compareTo(llaves[i]) > 0) {
            i++;
        }
        return i;
    }

    long buscar(Indice buscado, int[] visitados) {
        visitados[0]++; // se cuenta este nodo visitado
        int i = buscarEnNodo(buscado);
        if (i < cantidadLlaves && buscado.compareTo(llaves[i]) == 0) {
            return llaves[i].getOffset();
        }
        if (esHoja) {
            return -1L;
        }
        return hijos[i].buscar(buscado, visitados);
    }

    void buscarRango(Comparable desde, Comparable hasta, ArrayList<Indice> resultados, int[] visitados) {
        visitados[0]++;
        int i = 0;
        if (desde != null) {
            while (i < cantidadLlaves && llaves[i].getLlave().compareTo(desde) < 0) {
                i++; // salta las menores que desde
            }
        }

        while (i < cantidadLlaves) {
            int comparacionHasta = -1;
            if (hasta != null) {
                comparacionHasta = llaves[i].getLlave().compareTo(hasta);
            }

            if (!esHoja) {
                hijos[i].buscarRango(desde, hasta, resultados, visitados);
            }

            if (comparacionHasta > 0) {
                return; // ya paso el limite hasta
            }

            if (desde == null || llaves[i].getLlave().compareTo(desde) >= 0) {
                resultados.add(llaves[i]);
            }
            i++;
        }

        if (!esHoja) {
            hijos[cantidadLlaves].buscarRango(desde, hasta, resultados, visitados);
        }
    }

    void recolectarEnOrden(ArrayList<Indice> lista) {
        for (int i = 0; i < cantidadLlaves; i++) {
            if (!esHoja) {
                hijos[i].recolectarEnOrden(lista);
            }
            lista.add(llaves[i]);
        }
        if (!esHoja) {
            hijos[cantidadLlaves].recolectarEnOrden(lista);
        }
    }

    // parte en dos un hijo lleno y sube la llave del medio al padre
    void split(int i) {
        NodoB hijoIzquierdo = hijos[i];
        NodoB hijoDerecho = new NodoB(orden, hijoIzquierdo.esHoja);

        int total = hijoIzquierdo.cantidadLlaves;
        int medio = total / 2;
        int cantidadDerecha = total - 1 - medio;
        Indice mediana = hijoIzquierdo.llaves[medio];

        // se pasa la mitad derecha al nuevo nodo
        hijoDerecho.cantidadLlaves = cantidadDerecha;
        for (int j = 0; j < cantidadDerecha; j++) {
            hijoDerecho.llaves[j] = hijoIzquierdo.llaves[medio + 1 + j];
            hijoIzquierdo.llaves[medio + 1 + j] = null;
        }
        hijoIzquierdo.llaves[medio] = null;

        if (!hijoIzquierdo.esHoja) {
            for (int j = 0; j <= cantidadDerecha; j++) {
                hijoDerecho.hijos[j] = hijoIzquierdo.hijos[medio + 1 + j];
                hijoIzquierdo.hijos[medio + 1 + j] = null;
            }
        }

        hijoIzquierdo.cantidadLlaves = medio;

        for (int j = cantidadLlaves; j >= i + 1; j--) {
            hijos[j + 1] = hijos[j];
        }
        hijos[i + 1] = hijoDerecho;

        for (int j = cantidadLlaves - 1; j >= i; j--) {
            llaves[j + 1] = llaves[j];
        }
        llaves[i] = mediana;
        cantidadLlaves++;
    }

    void insertarNoLleno(Indice nuevo) {
        int i = cantidadLlaves - 1;
        if (esHoja) {
            while (i >= 0 && nuevo.compareTo(llaves[i]) < 0) {
                llaves[i + 1] = llaves[i];
                i--;
            }
            llaves[i + 1] = nuevo;
            cantidadLlaves++;
        } else {
            while (i >= 0 && nuevo.compareTo(llaves[i]) < 0) {
                i--;
            }
            i++;
            if (hijos[i].cantidadLlaves >= maxLlaves) { // si el hijo esta lleno se parte antes de bajar
                split(i);
                if (nuevo.compareTo(llaves[i]) > 0) {
                    i++;
                }
            }
            hijos[i].insertarNoLleno(nuevo);
        }
    }

    void prestarDerecha(int i) {
        NodoB hijo = hijos[i];
        NodoB hermano = hijos[i + 1];

        hijo.llaves[hijo.cantidadLlaves] = llaves[i];
        if (!hijo.esHoja) {
            hijo.hijos[hijo.cantidadLlaves + 1] = hermano.hijos[0];
        }
        llaves[i] = hermano.llaves[0];

        for (int j = 1; j <= hermano.cantidadLlaves - 1; j++) {
            hermano.llaves[j - 1] = hermano.llaves[j];
        }
        hermano.llaves[hermano.cantidadLlaves - 1] = null;

        if (!hermano.esHoja) {
            for (int j = 0; j <= hermano.cantidadLlaves - 1; j++) {
                hermano.hijos[j] = hermano.hijos[j + 1];
            }
            hermano.hijos[hermano.cantidadLlaves] = null;
        }
        hijo.cantidadLlaves++;
        hermano.cantidadLlaves--;
    }

    void prestarIzquierda(int i) {
        NodoB hijo = hijos[i];
        NodoB hermano = hijos[i - 1];

        for (int j = hijo.cantidadLlaves - 1; j >= 0; j--) {
            hijo.llaves[j + 1] = hijo.llaves[j];
        }
        if (!hijo.esHoja) {
            for (int j = hijo.cantidadLlaves; j >= 0; j--) {
                hijo.hijos[j + 1] = hijo.hijos[j];
            }
        }

        hijo.llaves[0] = llaves[i - 1];
        if (!hijo.esHoja) {
            hijo.hijos[0] = hermano.hijos[hermano.cantidadLlaves];
            hermano.hijos[hermano.cantidadLlaves] = null;
        }

        llaves[i - 1] = hermano.llaves[hermano.cantidadLlaves - 1];
        hermano.llaves[hermano.cantidadLlaves - 1] = null;

        hijo.cantidadLlaves++;
        hermano.cantidadLlaves--;
    }

    Indice obtenerSucesor(int i) {
        NodoB auxiliar = hijos[i + 1];
        while (!auxiliar.esHoja) {
            auxiliar = auxiliar.hijos[0];
        }
        return auxiliar.llaves[0];
    }

    Indice obtenerPredecesor(int i) {
        NodoB auxiliar = hijos[i];
        while (!auxiliar.esHoja) {
            auxiliar = auxiliar.hijos[auxiliar.cantidadLlaves];
        }
        return auxiliar.llaves[auxiliar.cantidadLlaves - 1];
    }

    // une dos hijos y baja la llave del padre que los separaba
    void merge(int i) {
        NodoB izquierdo = hijos[i];
        NodoB derecho = hijos[i + 1];

        izquierdo.llaves[izquierdo.cantidadLlaves] = llaves[i];
        for (int j = 0; j < derecho.cantidadLlaves; j++) {
            izquierdo.llaves[izquierdo.cantidadLlaves + 1 + j] = derecho.llaves[j];
        }
        if (!izquierdo.esHoja) {
            for (int j = 0; j <= derecho.cantidadLlaves; j++) {
                izquierdo.hijos[izquierdo.cantidadLlaves + 1 + j] = derecho.hijos[j];
            }
        }
        izquierdo.cantidadLlaves = izquierdo.cantidadLlaves + derecho.cantidadLlaves + 1;

        for (int j = i + 1; j < cantidadLlaves; j++) {
            llaves[j - 1] = llaves[j];
        }
        llaves[cantidadLlaves - 1] = null;

        for (int j = i + 2; j <= cantidadLlaves; j++) {
            hijos[j - 1] = hijos[j];
        }
        hijos[cantidadLlaves] = null;
        cantidadLlaves--;
    }

    void asegurarMinimo(int i) {
        if (i > 0 && hijos[i - 1].cantidadLlaves > minLlaves) {
            prestarIzquierda(i);
        } else if (i < cantidadLlaves && hijos[i + 1].cantidadLlaves > minLlaves) {
            prestarDerecha(i);
        } else if (i < cantidadLlaves) {
            merge(i);
        } else {
            merge(i - 1);
        }
    }

    boolean eliminar(Indice buscado) {
        int i = buscarEnNodo(buscado);
        if (i < cantidadLlaves && buscado.compareTo(llaves[i]) == 0) {
            if (esHoja) { // si esta en hoja se quita y se corren las demas
                for (int j = i + 1; j < cantidadLlaves; j++) {
                    llaves[j - 1] = llaves[j];
                }
                llaves[cantidadLlaves - 1] = null;
                cantidadLlaves--;
                return true;
            } else if (hijos[i].cantidadLlaves > minLlaves) { // se reemplaza con el predecesor
                Indice predecesor = obtenerPredecesor(i);
                llaves[i] = predecesor;
                return hijos[i].eliminar(predecesor);
            } else if (hijos[i + 1].cantidadLlaves > minLlaves) { // se reemplaza con el sucesor
                Indice sucesor = obtenerSucesor(i);
                llaves[i] = sucesor;
                return hijos[i + 1].eliminar(sucesor);
            } else { // si ambos hijos tienen el minimo se unen con merge
                merge(i);
                boolean borrado = hijos[i].eliminar(buscado);
                if (hijos[i].cantidadLlaves > maxLlaves) {
                    split(i);
                }
                return borrado;
            }
        } else {
            if (esHoja) {
                return false;
            }
            boolean ultimo = (i == cantidadLlaves);
            if (hijos[i].cantidadLlaves <= minLlaves) {
                asegurarMinimo(i); // se asegura que el hijo tenga mas del minimo antes de bajar
            }
            int posicionHijo;
            if (ultimo && i > cantidadLlaves) {
                posicionHijo = i - 1;
            } else {
                int nuevo = buscarEnNodo(buscado);
                if (nuevo < cantidadLlaves && buscado.compareTo(llaves[nuevo]) == 0) {
                    return eliminar(buscado);
                }
                posicionHijo = nuevo;
            }
            boolean borrado = hijos[posicionHijo].eliminar(buscado);
            if (posicionHijo <= cantidadLlaves && hijos[posicionHijo] != null && hijos[posicionHijo].cantidadLlaves > maxLlaves) {
                split(posicionHijo);
            }
            return borrado;
        }
    }
}
