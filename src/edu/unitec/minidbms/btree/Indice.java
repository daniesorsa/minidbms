package edu.unitec.minidbms.btree;

import java.util.Objects;

/**
 * Representa una entrada dentro de un nodo del Árbol B:
 * asocia una llave (valor del campo indexado) con el byte offset del registro
 * dentro del archivo de datos (.dat).
 *
 * - Si el índice es ÚNICO (esUnico == true), la comparación entre dos entradas
 *   depende exclusivamente de la llave, impidiendo llaves repetidas.
 * - Si el índice es NO ÚNICO (esUnico == false), la llave efectiva se compone
 *   del par (llave, offset), permitiendo que múltiples registros compartan el
 *   mismo valor de campo pero manteniéndolos ordenados y diferenciables por su offset.
 */
public class Indice<K extends Comparable<K>> implements Comparable<Indice<K>> {

    private K llave;
    private long offset;
    private boolean esUnico;

    public Indice(K llave, long offset) {
        this(llave, offset, true);
    }

    public Indice(K llave, long offset, boolean esUnico) {
        // Valida que la llave no sea nula porque compareTo, equals y hashCode operan sobre ella.
        if (llave == null) {
            throw new IllegalArgumentException("La llave del índice no puede ser nula");
        }
        this.llave = llave;
        this.offset = offset;
        this.esUnico = esUnico;
    }

    public K getLlave() {
        return llave;
    }

    public void setLlave(K llave) {
        this.llave = llave;
    }

    public long getOffset() {
        return offset;
    }

    public void setOffset(long offset) {
        this.offset = offset;
    }

    public boolean isEsUnico() {
        return esUnico;
    }

    public void setEsUnico(boolean esUnico) {
        this.esUnico = esUnico;
    }

    /**
     * Compara dos entradas del árbol B:
     * 1. Primero compara el valor de la llave (K).
     * 2. Si las llaves son iguales y ambos índices son únicos, son equivalentes (0).
     * 3. Si el índice NO es único, desempata comparando el offset en bytes del registro
     *    para que cada entrada (llave + offset) sea única y ordenable dentro del árbol.
     */
    @Override
    public int compareTo(Indice<K> indice) {
        int cmp = this.llave.compareTo(indice.llave);
        if (cmp != 0) {
            return cmp;
        }
        if (this.esUnico && indice.esUnico) {
            return 0;
        }
        return Long.compare(this.offset, indice.offset);
    }

    @Override
    public int hashCode() {
        if (this.esUnico) {
            return Objects.hash(llave);
        }
        return Objects.hash(llave, offset);
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        } else if (!(objeto instanceof Indice<?>)) {
            return false;
        }
        Indice<?> otro = (Indice<?>) objeto;
        if (this.esUnico && otro.esUnico) {
            return Objects.equals(this.llave, otro.llave);
        }
        return Objects.equals(this.llave, otro.llave) && this.offset == otro.offset;
    }

    @Override
    public String toString() {
        return "[" + llave + " | " + offset + ']';
    }
}
