package edu.unitec.minidbms.modelo;

import java.util.ArrayList;

public class Registro {

    public static final int TAM_MINIMO_HUECO = 25; // 4 tam + 1 activo + 8 ant + 8 sig + 4 tam final

    private long offset; // posicion en bytes en el archivo
    private int tamanoBytes;
    private boolean activo;
    private ArrayList<Object> valores; // datos de cada campo del registro
    private long offsetAnterior = -1L; // puntero anterior cuando es un hueco del avail list
    private long offsetSiguiente = -1L; // puntero siguiente en el avail list

    public Registro() {
    }

    // constructor para un registro activo con datos
    public Registro(long offset, int tamanoBytes, boolean activo, ArrayList<Object> valores) {
        this.offset = offset;
        this.tamanoBytes = tamanoBytes;
        this.activo = activo;
        this.valores = valores;
    }

    // constructor para cuando el bloque es un hueco en el avail list
    public Registro(long offset, int tamanoBytes, boolean activo, long offsetAnterior, long offsetSiguiente) {
        this.offset = offset;
        this.tamanoBytes = tamanoBytes;
        this.activo = activo;
        this.offsetAnterior = offsetAnterior;
        this.offsetSiguiente = offsetSiguiente;
    }

    public long getOffset() {
        return offset;
    }

    public void setOffset(long offset) {
        this.offset = offset;
    }

    public int getTamanoBytes() {
        return tamanoBytes;
    }

    public void setTamanoBytes(int tamanoBytes) {
        this.tamanoBytes = tamanoBytes;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public ArrayList<Object> getValores() {
        return valores;
    }

    public void setValores(ArrayList<Object> valores) {
        this.valores = valores;
    }

    public long getOffsetAnterior() {
        return offsetAnterior;
    }

    public void setOffsetAnterior(long offsetAnterior) {
        this.offsetAnterior = offsetAnterior;
    }

    public long getOffsetSiguiente() {
        return offsetSiguiente;
    }

    public void setOffsetSiguiente(long offsetSiguiente) {
        this.offsetSiguiente = offsetSiguiente;
    }
}
