package edu.unitec.minidbms.btree;

import java.util.ArrayList;

/**
 * Implementación propia de Árbol B de orden m configurable (por defecto 6 vías).
 *
 * Cubre todas las operaciones requeridas por la especificación del Mini DBMS:
 * - Inserción con división proactiva de nodos (split) y crecimiento por la raíz.
 * - Búsqueda exacta en índices únicos y no únicos, registrando nodos visitados.
 * - Búsqueda por rango [desde, hasta] en orden ascendente podando ramas fuera del rango.
 * - Eliminación completa con redistribución (rotaciones) y fusión (merge), incluyendo decrecimiento de raíz.
 * - Actualización de offset cuando un registro cambia de posición en el archivo .dat sin cambiar su llave.
 * - Recorrido por niveles y en orden para visualización y paginación ordenada.
 */
public class ArbolB<K extends Comparable<K>> {

    private NodoB<K> raiz;
    private int grado; // Orden m del árbol (máximo de hijos por nodo; por defecto 6)
    private int minLlaves;
    private int maxLlaves;
    private boolean esUnico = true;
    private int cantidadEntradas = 0;
    private int ultimosNodosVisitados = 0;

    public ArbolB(int grado) {
        this(grado, true);
    }

    public ArbolB(int grado, boolean esUnico) {
        if (grado < 3) {
            throw new IllegalArgumentException("El orden del Árbol B debe ser al menos 3");
        }
        this.grado = grado;
        this.minLlaves = ((grado + 1) / 2) - 1;
        this.maxLlaves = grado - 1;
        this.esUnico = esUnico;
        this.raiz = new NodoB<>(grado, true);
    }

    public NodoB<K> getRaiz() {
        return raiz;
    }

    public void setRaiz(NodoB<K> raiz) {
        this.raiz = raiz;
    }

    public int getGrado() {
        return grado;
    }

    public void setGrado(int grado) {
        if (grado < 3) {
            throw new IllegalArgumentException("El orden del Árbol B debe ser al menos 3");
        }
        this.grado = grado;
        this.minLlaves = ((grado + 1) / 2) - 1;
        this.maxLlaves = grado - 1;
    }

    public int getMinLlaves() {
        return minLlaves;
    }

    public int getMaxLlaves() {
        return maxLlaves;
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

    /**
     * Retorna cuántos nodos del árbol fueron inspeccionados en la última operación de búsqueda.
     */
    public int getNodosVisitados() {
        return ultimosNodosVisitados;
    }

    /**
     * Reinicia el árbol vacío conservando su orden y configuración de unicidad.
     */
    public void limpiar() {
        this.raiz = new NodoB<>(grado, true);
        this.cantidadEntradas = 0;
        this.ultimosNodosVisitados = 0;
    }

    /**
     * Búsqueda exacta de una llave K:
     * - Si el índice es único, desciende directamente hasta la llave y retorna su offset (o -1L si no existe).
     * - Si el índice NO es único, resuelve la consulta como un rango [k, k] y retorna el primer offset (o -1L).
     */
    public long buscar(K k) {
        if (k == null) {
            ultimosNodosVisitados = 0;
            return -1L;
        }
        if (esUnico) {
            int[] visitados = new int[]{0};
            Indice<K> objetivo = new Indice<>(k, 0L, true);
            long offset = raiz.buscar(objetivo, visitados);
            ultimosNodosVisitados = visitados[0];
            return offset;
        } else {
            ArrayList<Long> todos = buscarTodos(k);
            return todos.isEmpty() ? -1L : todos.get(0);
        }
    }

    /**
     * Retorna todos los offsets asociados a una llave exacta K.
     * Útil tanto en índices únicos (0 o 1 resultado) como en índices secundarios no únicos (1:N resultados).
     */
    public ArrayList<Long> buscarTodos(K k) {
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
        ArrayList<Indice<K>> entradas = buscarRango(k, k);
        for (Indice<K> entrada : entradas) {
            offsets.add(entrada.getOffset());
        }
        return offsets;
    }

    /**
     * Búsqueda por rango [desde, hasta] (ambos inclusive; cualquiera puede ser null para rango abierto).
     * Recorre en orden únicamente los nodos que intersectan el rango y actualiza ultimosNodosVisitados.
     */
    public ArrayList<Indice<K>> buscarRango(K desde, K hasta) {
        ArrayList<Indice<K>> resultados = new ArrayList<>();
        int[] visitados = new int[]{0};
        if (desde != null && hasta != null && desde.compareTo(hasta) > 0) {
            ultimosNodosVisitados = 0;
            return resultados;
        }
        raiz.buscarRango(desde, hasta, resultados, visitados);
        ultimosNodosVisitados = visitados[0];
        return resultados;
    }

    /**
     * Retorna todas las entradas (llave, offset) del árbol ordenadas ascendentemente.
     */
    public ArrayList<Indice<K>> obtenerEntradasEnOrden() {
        ArrayList<Indice<K>> lista = new ArrayList<>(cantidadEntradas);
        raiz.recolectarEnOrden(lista);
        return lista;
    }

    /**
     * Inserta el par (llave, offset) en el Árbol B.
     * Si la raíz está llena (maxLlaves), crea una nueva raíz y divide la raíz anterior (crecimiento hacia arriba).
     */
    public void insertar(K k, long offset) {
        if (esUnico && buscar(k) != -1L) {
            throw new IllegalArgumentException("La llave '" + k + "' ya existe en el índice único.");
        }
        Indice<K> nueva = new Indice<>(k, offset, esUnico);
        NodoB<K> r = raiz;
        if (r.getCantidadLlaves() >= maxLlaves) {
            NodoB<K> s = new NodoB<>(grado, false);
            s.setUnHijo(0, r);
            raiz = s;
            s.split(0);
            s.insertarNoLleno(nueva);
        } else {
            r.insertarNoLleno(nueva);
        }
        cantidadEntradas++;
    }

    /**
     * Elimina el par (llave, offset) del Árbol B.
     * Si tras una fusión la raíz interna queda con 0 llaves, su único hijo pasa a ser la nueva raíz (decrecimiento).
     */
    @SuppressWarnings("unchecked")
    public boolean eliminar(K k, long offset) {
        if (k == null || cantidadEntradas == 0) {
            return false;
        }
        boolean eliminado = raiz.eliminar(new Indice<>(k, offset, esUnico));
        if (eliminado) {
            cantidadEntradas--;
            if (raiz.getCantidadLlaves() == 0 && !raiz.isEsHoja()) {
                raiz = (NodoB<K>) raiz.getHijos()[0];
            } else if (raiz.getCantidadLlaves() > maxLlaves) {
                NodoB<K> s = new NodoB<>(grado, false);
                s.setUnHijo(0, raiz);
                raiz = s;
                s.split(0);
            }
        }
        return eliminado;
    }

    /**
     * Actualiza el byte offset de un registro que cambió de posición física en el archivo .dat
     * sin haber cambiado el valor de su llave K:
     * - En un índice ÚNICO, el orden depende solo de K, por lo que basta localizar el nodo y reemplazar el offset.
     * - En un índice NO ÚNICO, el orden depende del par compuesto (K, offset), por lo que debemos
     *   eliminar (K, offsetViejo) y reinsertar (K, offsetNuevo) para preservar el invariante de orden del Árbol B.
     */
    @SuppressWarnings("unchecked")
    public boolean actualizarOffset(K k, long offsetViejo, long offsetNuevo) {
        if (k == null) {
            return false;
        }
        if (offsetViejo == offsetNuevo) {
            return true;
        }
        if (esUnico) {
            NodoB<K> actual = raiz;
            Indice<K> buscado = new Indice<>(k, offsetViejo, true);
            while (actual != null) {
                int i = actual.buscarEnNodo(buscado);
                if (i < actual.getCantidadLlaves() && buscado.compareTo(actual.getLlaves()[i]) == 0) {
                    actual.getLlaves()[i].setOffset(offsetNuevo);
                    return true;
                }
                if (actual.isEsHoja()) {
                    return false;
                }
                actual = (NodoB<K>) actual.getHijos()[i];
            }
            return false;
        } else {
            boolean borrado = eliminar(k, offsetViejo);
            if (borrado) {
                insertar(k, offsetNuevo);
            }
            return borrado;
        }
    }

    /**
     * Calcula la cantidad de niveles actualmente alcanzados por el Árbol B
     * (0 si está vacío; 1 si solo existe la raíz con llaves; 2, 3... conforme crece en altura).
     */
    @SuppressWarnings("unchecked")
    public int obtenerNivelesAlcanzados() {
        if (raiz == null || raiz.getCantidadLlaves() == 0) {
            return 0;
        }
        int niveles = 1;
        NodoB<K> actual = raiz;
        while (!actual.isEsHoja() && actual.getHijos()[0] != null) {
            niveles++;
            actual = (NodoB<K>) actual.getHijos()[0];
        }
        return niveles;
    }

    /**
     * Genera una representación legible por niveles (BFS) de los nodos y sus llaves,
     * lista para mostrarse en la pestaña de visualización del Árbol B.
     */
    @SuppressWarnings("unchecked")
    public String generarTextoPorNiveles() {
        if (raiz == null || raiz.getCantidadLlaves() == 0) {
            return "Orden Alcanzado: 0 niveles\nÁrbol B vacío (orden máximo configurado: " + grado + " vías, entradas: 0)";
        }
        int nivelesAlcanzados = obtenerNivelesAlcanzados();
        StringBuilder sb = new StringBuilder();
        sb.append("Orden Alcanzado: ").append(nivelesAlcanzados)
          .append(nivelesAlcanzados == 1 ? " nivel\n" : " niveles\n");
        sb.append("Orden (vías): ").append(grado)
          .append(" | Máx llaves: ").append(maxLlaves)
          .append(" | Mín llaves: ").append(minLlaves)
          .append(" | Único: ").append(esUnico ? "Sí" : "No")
          .append(" | Total entradas: ").append(cantidadEntradas).append("\n\n");

        ArrayList<NodoB<K>> nivelActual = new ArrayList<>();
        nivelActual.add(raiz);
        int nivel = 0;

        while (!nivelActual.isEmpty()) {
            sb.append("Nivel ").append(nivel).append(" (").append(nivelActual.size()).append(" nodo(s)):\n");
            ArrayList<NodoB<K>> siguienteNivel = new ArrayList<>();

            for (int n = 0; n < nivelActual.size(); n++) {
                NodoB<K> nodo = nivelActual.get(n);
                sb.append("  Nodo ").append(n + 1).append(nodo.isEsHoja() ? " [Hoja]: " : " [Interno]: ");
                for (int i = 0; i < nodo.getCantidadLlaves(); i++) {
                    if (i > 0) {
                        sb.append("  ");
                    }
                    sb.append(nodo.getLlaves()[i].toString());
                }
                sb.append("\n");

                if (!nodo.isEsHoja()) {
                    for (int h = 0; h <= nodo.getCantidadLlaves(); h++) {
                        if (nodo.getHijos()[h] != null) {
                            siguienteNivel.add((NodoB<K>) nodo.getHijos()[h]);
                        }
                    }
                }
            }
            sb.append("\n");
            nivelActual = siguienteNivel;
            nivel++;
        }
        return sb.toString();
    }
}
