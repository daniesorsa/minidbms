package edu.unitec.minidbms.btree;

import java.util.ArrayList;

public class NodoB {

    public Indice[] llaves;
    public NodoB[] hijos;
    public int cantidadLlaves;
    public boolean esHoja;
    private int t; // orden del arbol (maximo de hijos)
    private int minLlaves;
    private int maxLlaves;

    public NodoB(int t, boolean esHoja) {
        this.esHoja = esHoja;
        this.cantidadLlaves = 0;
        this.llaves = new Indice[t]; // se deja 1 espacio extra por si el orden es impar al hacer merge
        this.hijos = new NodoB[t + 1];
        this.t = t;
        this.minLlaves = ((t + 1) / 2) - 1; // minimo de llaves permitido
        this.maxLlaves = t - 1; // maximo de llaves por nodo
    }

    public Indice[] getLlaves() {
        return llaves;
    }

    public NodoB[] getHijos() {
        return hijos;
    }

    public void setUnHijo(int pos, NodoB nodo) {
        this.hijos[pos] = nodo;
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

    // busca la posicion donde deberia ir la llave dentro de este nodo
    int buscarEnNodo(Indice k) {
        int i = 0;
        while (i < cantidadLlaves && k.compareTo(llaves[i]) > 0) {
            i++;
        }
        return i;
    }

    // busqueda normal bajando por los hijos
    long buscar(Indice k, int[] visitados) {
        visitados[0]++; // contamos este nodo visitado
        int i = buscarEnNodo(k);
        if (i < cantidadLlaves && k.compareTo(llaves[i]) == 0) {
            return llaves[i].getOffset(); // encontro la llave
        }
        if (esHoja) {
            return -1L; // llego a hoja y no estaba
        }
        return hijos[i].buscar(k, visitados);
    }

    // busca todas las llaves que esten entre desde y hasta
    void buscarRango(Comparable desde, Comparable hasta, ArrayList<Indice> resultados, int[] visitados) {
        visitados[0]++;
        int i = 0;
        if (desde != null) {
            while (i < cantidadLlaves && llaves[i].getLlave().compareTo(desde) < 0) {
                i++; // salta las que son menores que desde
            }
        }

        while (i < cantidadLlaves) {
            int compHasta = -1;
            if (hasta != null) {
                compHasta = llaves[i].getLlave().compareTo(hasta);
            }

            if (!esHoja) {
                hijos[i].buscarRango(desde, hasta, resultados, visitados); // revisa el hijo izquierdo primero
            }

            if (compHasta > 0) {
                return; // ya se paso del limite hasta
            }

            if (desde == null || llaves[i].getLlave().compareTo(desde) >= 0) {
                resultados.add(llaves[i]); // esta dentro del rango
            }
            i++;
        }

        if (!esHoja) {
            hijos[cantidadLlaves].buscarRango(desde, hasta, resultados, visitados); // revisa el ultimo hijo derecho
        }
    }

    // recorrido en orden para sacar todas las llaves ordenadas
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

    // parte en dos un nodo hijo que ya se lleno y sube la llave del medio
    void split(int i) {
        NodoB hijoIzq = hijos[i];
        NodoB hijoDer = new NodoB(t, hijoIzq.esHoja);

        int total = hijoIzq.cantidadLlaves;
        int medio = total / 2;
        int cantDer = total - 1 - medio;
        Indice mediana = hijoIzq.llaves[medio]; // esta llave sube al padre

        // pasamos la mitad derecha al nuevo nodo
        hijoDer.cantidadLlaves = cantDer;
        for (int j = 0; j < cantDer; j++) {
            hijoDer.llaves[j] = hijoIzq.llaves[medio + 1 + j];
            hijoIzq.llaves[medio + 1 + j] = null;
        }
        hijoIzq.llaves[medio] = null;

        // si tiene hijos tambien pasamos la mitad derecha de los hijos
        if (!hijoIzq.esHoja) {
            for (int j = 0; j <= cantDer; j++) {
                hijoDer.hijos[j] = hijoIzq.hijos[medio + 1 + j];
                hijoIzq.hijos[medio + 1 + j] = null;
            }
        }

        hijoIzq.cantidadLlaves = medio;

        // corremos los hijos del padre para meter el nuevo nodo derecho
        for (int j = cantidadLlaves; j >= i + 1; j--) {
            hijos[j + 1] = hijos[j];
        }
        hijos[i + 1] = hijoDer;

        // corremos las llaves del padre para poner la mediana
        for (int j = cantidadLlaves - 1; j >= i; j--) {
            llaves[j + 1] = llaves[j];
        }
        llaves[i] = mediana;
        cantidadLlaves++;
    }

    // inserta en un nodo que todavia tiene espacio
    void insertarNoLleno(Indice k) {
        int i = cantidadLlaves - 1;
        if (esHoja) {
            // corre las llaves mayores a la derecha para hacer campo
            while (i >= 0 && k.compareTo(llaves[i]) < 0) {
                llaves[i + 1] = llaves[i];
                i--;
            }
            llaves[i + 1] = k;
            cantidadLlaves++;
        } else {
            while (i >= 0 && k.compareTo(llaves[i]) < 0) {
                i--;
            }
            i++;
            if (hijos[i].cantidadLlaves >= maxLlaves) { // si el hijo donde toca bajar esta lleno lo partimos
                split(i);
                if (k.compareTo(llaves[i]) > 0) {
                    i++;
                }
            }
            hijos[i].insertarNoLleno(k);
        }
    }

    // pide prestada una llave al hermano derecho
    void prestarDerecha(int i) {
        NodoB hijo = hijos[i];
        NodoB hermano = hijos[i + 1];

        hijo.llaves[hijo.cantidadLlaves] = llaves[i]; // baja llave del padre
        if (!hijo.esHoja) {
            hijo.hijos[hijo.cantidadLlaves + 1] = hermano.hijos[0];
        }
        llaves[i] = hermano.llaves[0]; // sube la primera del hermano al padre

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

    // pide prestada una llave al hermano izquierdo
    void prestarIzquierda(int i) {
        NodoB hijo = hijos[i];
        NodoB hermano = hijos[i - 1];

        for (int j = hijo.cantidadLlaves - 1; j >= 0; j--) {
            hijo.llaves[j + 1] = hijo.llaves[j]; // corre todo un puesto a la derecha
        }
        if (!hijo.esHoja) {
            for (int j = hijo.cantidadLlaves; j >= 0; j--) {
                hijo.hijos[j + 1] = hijo.hijos[j];
            }
        }

        hijo.llaves[0] = llaves[i - 1]; // baja la llave del padre al inicio
        if (!hijo.esHoja) {
            hijo.hijos[0] = hermano.hijos[hermano.cantidadLlaves];
            hermano.hijos[hermano.cantidadLlaves] = null;
        }

        llaves[i - 1] = hermano.llaves[hermano.cantidadLlaves - 1]; // sube la ultima del hermano
        hermano.llaves[hermano.cantidadLlaves - 1] = null;

        hijo.cantidadLlaves++;
        hermano.cantidadLlaves--;
    }

    Indice obtenerSucesor(int i) {
        NodoB aux = hijos[i + 1];
        while (!aux.esHoja) {
            aux = aux.hijos[0]; // baja todo a la izquierda
        }
        return aux.llaves[0];
    }

    Indice obtenerPredecesor(int i) {
        NodoB aux = hijos[i];
        while (!aux.esHoja) {
            aux = aux.hijos[aux.cantidadLlaves]; // baja todo a la derecha
        }
        return aux.llaves[aux.cantidadLlaves - 1];
    }

    // une dos nodos hijos y baja la llave del padre que los separaba
    void merge(int i) {
        NodoB izq = hijos[i];
        NodoB der = hijos[i + 1];

        izq.llaves[izq.cantidadLlaves] = llaves[i]; // baja la del padre
        for (int j = 0; j < der.cantidadLlaves; j++) {
            izq.llaves[izq.cantidadLlaves + 1 + j] = der.llaves[j];
        }
        if (!izq.esHoja) {
            for (int j = 0; j <= der.cantidadLlaves; j++) {
                izq.hijos[izq.cantidadLlaves + 1 + j] = der.hijos[j];
            }
        }
        izq.cantidadLlaves = izq.cantidadLlaves + der.cantidadLlaves + 1;

        // quitamos la llave y el puntero del padre corriendo a la izquierda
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

    // revisa si un hermano le puede prestar llaves o si toca unirlos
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

    boolean eliminar(Indice k) {
        int i = buscarEnNodo(k);
        if (i < cantidadLlaves && k.compareTo(llaves[i]) == 0) {
            if (esHoja) { // 1. si esta en una hoja solo la quitamos y corremos las demas
                for (int j = i + 1; j < cantidadLlaves; j++) {
                    llaves[j - 1] = llaves[j];
                }
                llaves[cantidadLlaves - 1] = null;
                cantidadLlaves--;
                return true;
            } else if (hijos[i].cantidadLlaves > minLlaves) { // 2a. si el hijo izquierdo tiene mas del minimo usamos predecesor
                Indice pred = obtenerPredecesor(i);
                llaves[i] = pred;
                return hijos[i].eliminar(pred);
            } else if (hijos[i + 1].cantidadLlaves > minLlaves) { // 2b. si el hijo derecho tiene mas del minimo usamos sucesor
                Indice suc = obtenerSucesor(i);
                llaves[i] = suc;
                return hijos[i + 1].eliminar(suc);
            } else { // 2c. si los dos hijos estan en el minimo se unen con merge
                merge(i);
                boolean borrado = hijos[i].eliminar(k);
                if (hijos[i].cantidadLlaves > maxLlaves) {
                    split(i); // por si quedo con una llave de mas en orden impar
                }
                return borrado;
            }
        } else {
            if (esHoja) {
                return false; // no existe la llave
            }
            boolean ultimo = (i == cantidadLlaves);
            if (hijos[i].cantidadLlaves <= minLlaves) {
                asegurarMinimo(i); // antes de bajar nos aseguramos que no tenga el minimo
            }
            int posHijo;
            if (ultimo && i > cantidadLlaves) {
                posHijo = i - 1;
            } else {
                int nuevo = buscarEnNodo(k);
                if (nuevo < cantidadLlaves && k.compareTo(llaves[nuevo]) == 0) {
                    return eliminar(k);
                }
                posHijo = nuevo;
            }
            boolean borrado = hijos[posHijo].eliminar(k);
            if (posHijo <= cantidadLlaves && hijos[posHijo] != null && hijos[posHijo].cantidadLlaves > maxLlaves) {
                split(posHijo);
            }
            return borrado;
        }
    }
}
