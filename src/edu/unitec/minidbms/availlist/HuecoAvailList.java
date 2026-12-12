package edu.unitec.minidbms.availlist;

public class HuecoAvailList {

    public static final int TAM_ESTRUCTURA_MINIMA = 25;

    private long offset; //8
    private int tamano; //4
    private boolean disponible; //1
    private long offsetAnterior; //4
    private long offsetSiguiente;

    public HuecoAvailList() {
        this.disponible = false;
    }

    public HuecoAvailList(long offset, int tamano, boolean estado, long offsetAnterior, long offsetSiguiente) {
        this.offset = offset;
        this.tamano = tamano;
        this.disponible = estado;
        this.offsetAnterior = offsetAnterior;
        this.offsetSiguiente = offsetSiguiente;
    }

    public long getOffset() {
        return offset;
    }

    public int getTamano() {
        return tamano;
    }

    public boolean isEstado() {
        return disponible;
    }

    public long getOffsetAnterior() {
        return offsetAnterior;
    }

    public long getOffsetSiguiente() {
        return offsetSiguiente;
    }

    public void setOffset(long offset) {
        this.offset = offset;
    }

    public void setTamano(int tamano) {
        this.tamano = tamano;
    }

    public void setEstado(boolean estado) {
        this.disponible = estado;
    }

    public void setOffsetAnterior(long offsetAnterior) {
        this.offsetAnterior = offsetAnterior;
    }

    public void setOffsetSiguiente(long offsetSiguiente) {
        this.offsetSiguiente = offsetSiguiente;
    }
}
