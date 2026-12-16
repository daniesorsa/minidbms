package edu.unitec.minidbms.btree;

public class Indice implements Comparable<Indice> {

    private Comparable llave; // valor del campo indexado
    private long offset; // posicion en bytes en el .dat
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

    // compara la llave y si no es unico desempata con el offset
    @Override
    public int compareTo(Indice otro) {
        int comparacion = this.llave.compareTo(otro.llave);
        if (comparacion != 0) {
            return comparacion;
        }
        if (this.esUnico && otro.esUnico) {
            return 0;
        }
        return Long.compare(this.offset, otro.offset);
    }

    @Override
    public String toString() {
        return "[" + llave + " | " + offset + "]";
    }
}
