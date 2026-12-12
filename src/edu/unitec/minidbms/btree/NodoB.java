package edu.unitec.minidbms.btree;

import java.util.ArrayList;

/**
 * Representa un nodo del Árbol B de orden (vías) configurable m = t (por defecto 6 vías).
 *
 * Propiedades matemáticas para un árbol B de orden m (según especificación):
 * - Máximo de hijos por nodo:  m
 * - Máximo de llaves por nodo: m - 1
 * - Mínimo de hijos (no raíz): ceil(m / 2) = (m + 1) / 2
 * - Mínimo de llaves (no raíz): ceil(m / 2) - 1 = ((m + 1) / 2) - 1
 *
 * Soporta tanto órdenes pares (ej. 4, 6, 8) como impares (ej. 5, 7):
 * durante split() de un hijo lleno con maxLlaves = m - 1:
 * - El hijo izquierdo conserva `medio = maxLlaves / 2` llaves.
 * - Sube 1 llave mediana al padre (`llaves[medio]`).
 * - El nuevo hermano derecho recibe `maxLlaves - 1 - medio` llaves (que equivale a minLlaves).
 */
public class NodoB<K extends Comparable<K>> {

    private Indice<K>[] llaves;
    private NodoB[] hijos;
    private int cantidadLlaves;
    private boolean esHoja;
    private int t; // Orden m del árbol (máximo de hijos por nodo)
    private int minLlaves;
    private int maxLlaves;

    @SuppressWarnings("unchecked")
    public NodoB(int t, boolean esHoja) {
        this.esHoja = esHoja;
        this.cantidadLlaves = 0;
        // Reservamos 1 casilla temporal extra (t llaves y t+1 hijos) para soportar órdenes impares
        // (ej. orden 5: minLlaves=2, maxLlaves=4; al fusionar dos nodos con 2 llaves + 1 del padre = 5 llaves)
        // y deshacer el desborde temporal al subir o en la siguiente división proactiva.
        this.llaves = (Indice<K>[]) new Indice<?>[t];
        this.hijos = new NodoB[t + 1];
        this.t = t;
        // Techo ceil(t / 2) - 1 según especificación del PDF (pág. 5)
        this.minLlaves = ((t + 1) / 2) - 1;
        this.maxLlaves = t - 1;
    }

    public NodoB(Indice<K>[] llaves, NodoB[] hijos, int cantidadLlaves, boolean esHoja) {
        this.llaves = llaves;
        this.hijos = hijos;
        this.cantidadLlaves = cantidadLlaves;
        this.esHoja = esHoja;
        this.t = (hijos != null) ? hijos.length : 6;
        this.minLlaves = ((t + 1) / 2) - 1;
        this.maxLlaves = t - 1;
    }

    public Indice<K>[] getLlaves() {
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

    public void setEsHoja(boolean esHoja) {
        this.esHoja = esHoja;
    }

    /**
     * Localiza el primer índice i dentro del nodo tal que llaves[i] >= k.
     */
    int buscarEnNodo(Indice<K> k) {
        int i = 0;
        while (i < cantidadLlaves && k.compareTo(llaves[i]) > 0) {
            i++;
        }
        return i;
    }

    /**
     * Búsqueda exacta en un índice único descendiendo desde este nodo.
     * Incrementa nodosVisitados[0] por cada nodo inspeccionado para el reporte de métricas.
     */
    @SuppressWarnings("unchecked")
    long buscar(Indice<K> k, int[] nodosVisitados) {
        nodosVisitados[0]++;
        int i = buscarEnNodo(k);
        if (i < cantidadLlaves && k.compareTo(llaves[i]) == 0) {
            return llaves[i].getOffset();
        }
        if (esHoja) {
            return -1L;
        }
        return ((NodoB<K>) hijos[i]).buscar(k, nodosVisitados);
    }

    /**
     * Búsqueda por rango [desde, hasta] (ambos inclusive) mediante recorrido en orden con poda:
     * - Solo desciende al hijo j si puede contener llaves >= desde y <= hasta.
     * - Si desde == null, no hay cota inferior; si hasta == null, no hay cota superior.
     * - También resuelve búsquedas por valor en índices NO únicos pasando desde = valor y hasta = valor.
     */
    @SuppressWarnings("unchecked")
    void buscarRango(K desde, K hasta, ArrayList<Indice<K>> resultados, int[] nodosVisitados) {
        nodosVisitados[0]++;

        // Saltamos los subárboles e índices estrictamente menores que 'desde'
        int i = 0;
        if (desde != null) {
            while (i < cantidadLlaves && llaves[i].getLlave().compareTo(desde) < 0) {
                i++;
            }
        }

        // Recorremos en orden únicamente las posiciones que intersectan el intervalo [desde, hasta]
        while (i < cantidadLlaves) {
            int cmpHasta = (hasta != null) ? llaves[i].getLlave().compareTo(hasta) : -1;

            // Si llaves[i] todavía no supera 'hasta' (o puede haber valores <= hasta en su hijo izquierdo),
            // visitamos primero el hijo izquierdo hijos[i] para mantener el orden ascendente.
            if (!esHoja) {
                ((NodoB<K>) hijos[i]).buscarRango(desde, hasta, resultados, nodosVisitados);
            }

            // Si llaves[i] ya es mayor que 'hasta', ninguna llave posterior ni hijo derecho entrará al rango: podar.
            if (cmpHasta > 0) {
                return;
            }

            // llaves[i] está dentro de [desde, hasta], la agregamos al resultado
            if (desde == null || llaves[i].getLlave().compareTo(desde) >= 0) {
                resultados.add(llaves[i]);
            }
            i++;
        }

        // Si llegamos al final del nodo sin haber superado 'hasta', exploramos el último hijo derecho
        if (!esHoja) {
            ((NodoB<K>) hijos[cantidadLlaves]).buscarRango(desde, hasta, resultados, nodosVisitados);
        }
    }

    /**
     * Recolecta todas las entradas del subárbol en orden ascendente (in-order).
     */
    @SuppressWarnings("unchecked")
    void recolectarEnOrden(ArrayList<Indice<K>> salida) {
        for (int i = 0; i < cantidadLlaves; i++) {
            if (!esHoja) {
                ((NodoB<K>) hijos[i]).recolectarEnOrden(salida);
            }
            salida.add(llaves[i]);
        }
        if (!esHoja) {
            ((NodoB<K>) hijos[cantidadLlaves]).recolectarEnOrden(salida);
        }
    }

    /**
     * Divide el hijo lleno y = hijos[i] (que tiene maxLlaves = t - 1 llaves) en dos nodos
     * y promueve su llave mediana hacia este nodo padre en la posición i.
     *
     * Funciona para cualquier orden t >= 3 (par o impar):
     * - Izquierdo (y) se queda con `medio = maxLlaves / 2` llaves.
     * - Mediana `y.llaves[medio]` sube al padre.
     * - Derecho (z) recibe `cantDerecha = maxLlaves - 1 - medio` llaves (= minLlaves).
     */
    @SuppressWarnings("unchecked")
    void split(int i) {
        NodoB<K> y = (NodoB<K>) hijos[i];
        NodoB<K> z = new NodoB<>(t, y.esHoja);

        int totalEnY = y.cantidadLlaves;
        int medio = totalEnY / 2;
        int cantDerecha = totalEnY - 1 - medio;
        Indice<K> llaveMediana = y.llaves[medio];

        // Copiamos la mitad derecha de las llaves de 'y' hacia el nuevo nodo 'z' y limpiamos en 'y'
        z.setCantidadLlaves(cantDerecha);
        for (int j = 0; j < cantDerecha; j++) {
            z.llaves[j] = y.llaves[medio + 1 + j];
            y.llaves[medio + 1 + j] = null;
        }
        y.llaves[medio] = null;

        // Si 'y' no es hoja, también transferimos sus punteros hijos derechos hacia 'z'
        if (!y.esHoja) {
            for (int j = 0; j <= cantDerecha; j++) {
                z.hijos[j] = y.hijos[medio + 1 + j];
                y.hijos[medio + 1 + j] = null;
            }
        }

        // 'y' conserva únicamente las 'medio' llaves izquierdas
        y.cantidadLlaves = medio;

        // Abrimos espacio en los hijos de este padre para enlazar a 'z' en i + 1
        for (int j = cantidadLlaves; j >= i + 1; j--) {
            hijos[j + 1] = hijos[j];
        }
        hijos[i + 1] = z;

        // Abrimos espacio en las llaves de este padre para subir la llave mediana
        for (int j = cantidadLlaves - 1; j >= i; j--) {
            llaves[j + 1] = llaves[j];
        }
        llaves[i] = llaveMediana;
        cantidadLlaves++;
    }

    /**
     * Inserta una nueva entrada en un subárbol cuya raíz se garantiza que NO está llena.
     * Si en el descenso encuentra un hijo lleno, lo divide proactivamente (split) antes de bajar.
     */
    @SuppressWarnings("unchecked")
    void insertarNoLleno(Indice<K> k) {
        // Verificamos duplicados en el nodo actual cuando el índice es único
        int pos = buscarEnNodo(k);
        if (pos < cantidadLlaves && k.isEsUnico() && k.compareTo(llaves[pos]) == 0) {
            throw new IllegalArgumentException("Llave duplicada en índice único: " + k.getLlave());
        }

        int i = cantidadLlaves - 1;
        if (esHoja) {
            // Desplazamos las llaves mayores hacia la derecha e insertamos en su lugar ordenado
            while (i >= 0 && k.compareTo(llaves[i]) < 0) {
                llaves[i + 1] = llaves[i];
                i--;
            }
            if (i >= 0 && k.compareTo(llaves[i]) == 0) {
                throw new IllegalArgumentException("Entrada duplicada en el índice: " + k.getLlave());
            }
            llaves[i + 1] = k;
            cantidadLlaves++;
        } else {
            while (i >= 0 && k.compareTo(llaves[i]) < 0) {
                i--;
            }
            i++;
            if (((NodoB<K>) hijos[i]).cantidadLlaves >= maxLlaves) {
                split(i);
                if (k.isEsUnico() && k.compareTo(llaves[i]) == 0) {
                    throw new IllegalArgumentException("Llave duplicada en índice único: " + k.getLlave());
                }
                if (k.compareTo(llaves[i]) > 0) {
                    i++;
                }
            }
            ((NodoB<K>) hijos[i]).insertarNoLleno(k);
        }
    }

    /**
     * Redistribución desde el hermano derecho hijos[i + 1] hacia hijos[i]:
     * baja llaves[i] del padre al final de hijos[i] y sube la primera llave del hermano derecho al padre.
     */
    @SuppressWarnings("unchecked")
    void prestarDerecha(int i) {
        NodoB<K> hijo = (NodoB<K>) hijos[i];
        NodoB<K> her = (NodoB<K>) hijos[i + 1];

        hijo.llaves[hijo.cantidadLlaves] = llaves[i];
        if (!hijo.esHoja) {
            hijo.hijos[hijo.cantidadLlaves + 1] = her.hijos[0];
        }
        llaves[i] = her.llaves[0];

        for (int j = 1; j <= her.cantidadLlaves - 1; j++) {
            her.llaves[j - 1] = her.llaves[j];
        }
        her.llaves[her.cantidadLlaves - 1] = null;

        if (!her.esHoja) {
            for (int j = 0; j <= her.cantidadLlaves - 1; j++) {
                her.hijos[j] = her.hijos[j + 1];
            }
            her.hijos[her.cantidadLlaves] = null;
        }
        hijo.cantidadLlaves++;
        her.cantidadLlaves--;
    }

    /**
     * Redistribución desde el hermano izquierdo hijos[i - 1] hacia hijos[i]:
     * baja llaves[i - 1] del padre al inicio de hijos[i] y sube la última llave del hermano izquierdo al padre.
     */
    @SuppressWarnings("unchecked")
    void prestarIzquierda(int i) {
        NodoB<K> hijo = (NodoB<K>) hijos[i];
        NodoB<K> her = (NodoB<K>) hijos[i - 1];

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
            hijo.hijos[0] = her.hijos[her.cantidadLlaves];
            her.hijos[her.cantidadLlaves] = null;
        }

        llaves[i - 1] = her.llaves[her.cantidadLlaves - 1];
        her.llaves[her.cantidadLlaves - 1] = null;

        hijo.cantidadLlaves++;
        her.cantidadLlaves--;
    }

    /**
     * Obtiene la menor llave del subárbol derecho hijos[i + 1] (sucesor in-order de llaves[i]).
     */
    @SuppressWarnings("unchecked")
    Indice<K> obtenerSucesor(int i) {
        NodoB<K> x = (NodoB<K>) hijos[i + 1];
        while (!x.esHoja) {
            x = (NodoB<K>) x.hijos[0];
        }
        return x.llaves[0];
    }

    /**
     * Obtiene la mayor llave del subárbol izquierdo hijos[i] (predecesor in-order de llaves[i]).
     */
    @SuppressWarnings("unchecked")
    Indice<K> obtenerPredecesor(int i) {
        NodoB<K> x = (NodoB<K>) hijos[i];
        while (!x.esHoja) {
            x = (NodoB<K>) x.hijos[x.cantidadLlaves];
        }
        return x.llaves[x.cantidadLlaves - 1];
    }

    /**
     * Fusiona hijos[i] (y), la llave separadora llaves[i] del padre y hijos[i + 1] (z)
     * dentro de un solo nodo 'y'.
     */
    @SuppressWarnings("unchecked")
    void merge(int i) {
        NodoB<K> y = (NodoB<K>) hijos[i];
        NodoB<K> z = (NodoB<K>) hijos[i + 1];

        // Bajamos la llave separadora del padre y concatenamos todas las llaves de 'z'
        y.llaves[y.cantidadLlaves] = llaves[i];
        for (int j = 0; j < z.cantidadLlaves; j++) {
            y.llaves[y.cantidadLlaves + 1 + j] = z.llaves[j];
        }
        if (!y.esHoja) {
            for (int j = 0; j <= z.cantidadLlaves; j++) {
                y.hijos[y.cantidadLlaves + 1 + j] = z.hijos[j];
            }
        }
        y.cantidadLlaves = y.cantidadLlaves + z.cantidadLlaves + 1;

        // Compactamos las llaves e hijos restantes en el padre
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

    /**
     * Garantiza que hijos[i] tenga al menos minLlaves + 1 llaves antes de descender a él en una eliminación:
     * 1. Intenta pedir prestada una llave al hermano izquierdo.
     * 2. Si no puede, intenta pedir prestada al hermano derecho.
     * 3. Si ambos hermanos están en el mínimo, fusiona (merge) con uno de ellos.
     */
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

    /**
     * Elimina la entrada k del subárbol manejando todos los casos del Árbol B:
     * - Caso 1: Llave en nodo hoja -> eliminación directa desplazando a la izquierda.
     * - Caso 2: Llave en nodo interno -> reemplazo por predecesor, sucesor o fusión de hijos.
     * - Caso 3: Llave no está en este nodo -> asegura que el hijo destino tenga > minLlaves antes de bajar.
     */
    @SuppressWarnings("unchecked")
    boolean eliminar(Indice<K> k) {
        int i = buscarEnNodo(k);
        if (i < cantidadLlaves && k.compareTo(llaves[i]) == 0) {
            if (esHoja) {
                for (int j = i + 1; j < cantidadLlaves; j++) {
                    llaves[j - 1] = llaves[j];
                }
                llaves[cantidadLlaves - 1] = null;
                cantidadLlaves--;
                return true;
            } else if (((NodoB<K>) hijos[i]).cantidadLlaves > minLlaves) {
                Indice<K> p = obtenerPredecesor(i);
                llaves[i] = p;
                return ((NodoB<K>) hijos[i]).eliminar(p);
            } else if (((NodoB<K>) hijos[i + 1]).cantidadLlaves > minLlaves) {
                Indice<K> s = obtenerSucesor(i);
                llaves[i] = s;
                return ((NodoB<K>) hijos[i + 1]).eliminar(s);
            } else {
                merge(i);
                boolean ok = ((NodoB<K>) hijos[i]).eliminar(k);
                // En órdenes impares (ej. m=5), si 'k' estaba más abajo y no en hijos[i], tras fusionar 2+1+2=5
                // y sacar 1 de un nieto, hijos[i] podría quedar con m llaves (5 > maxLlaves=4): lo dividimos de inmediato.
                if (((NodoB<K>) hijos[i]).cantidadLlaves > maxLlaves) {
                    split(i);
                }
                return ok;
            }
        } else {
            if (esHoja) {
                return false;
            }
            boolean eraUltimoHijo = (i == cantidadLlaves);
            if (((NodoB<K>) hijos[i]).cantidadLlaves <= minLlaves) {
                asegurarMinimo(i);
            }
            int idxHijo;
            if (eraUltimoHijo && i > cantidadLlaves) {
                idxHijo = i - 1;
            } else {
                int nuevoIndice = buscarEnNodo(k);
                if (nuevoIndice < cantidadLlaves && k.compareTo(llaves[nuevoIndice]) == 0) {
                    return eliminar(k);
                }
                idxHijo = nuevoIndice;
            }
            boolean ok = ((NodoB<K>) hijos[idxHijo]).eliminar(k);
            // En órdenes impares, si se fusionaron dos nodos de minLlaves (2+1+2 = 5 > maxLlaves=4)
            // y la eliminación ocurrió en un descendiente dejando 5 llaves en hijos[idxHijo], dividimos para respetar <= m-1.
            if (idxHijo <= cantidadLlaves && hijos[idxHijo] != null && ((NodoB<K>) hijos[idxHijo]).cantidadLlaves > maxLlaves) {
                split(idxHijo);
            }
            return ok;
        }
    }
}
