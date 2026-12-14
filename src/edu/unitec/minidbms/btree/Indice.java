package edu.unitec.minidbms.btree;

public class Indice implements Comparable<Indice> {

    private Comparable llave; // valor del campo indexado
    private long offset; // posicion en bytes dentro del .dat
    private boolean esUnico;

    public Indice(Comparable llave, long offset, boolean esUnico) {
        this.llave = llave;
        this.offset = offset;
        this.esUnico = esUnico;
    }

    public Comparable getLlave() {
        return llave;
    }

    public void setLlave(Comparable llave) {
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

    // compara primero la llave y si no es unico tambien compara el offset
    @Override
    public int compareTo(Indice otro) {
        int comp = this.llave.compareTo(otro.llave);
        if (comp != 0) {
            return comp;
        }
        if (this.esUnico && otro.esUnico) {
            return 0; // si es unico no pueden repetirse llaves
        }
        return Long.compare(this.offset, otro.offset);
    }

    @Override
    public String toString() {
        return "[" + llave + " | " + offset + "]";
    }
}
