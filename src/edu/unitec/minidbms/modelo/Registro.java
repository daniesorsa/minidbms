package edu.unitec.minidbms.modelo;

import java.util.ArrayList;

public class Registro {
    private long offset;
    private int tamanoBytes;
    private boolean activo;
    private ArrayList<Object> valores; // Tipo object para cada tipo de campo

    public Registro() {
    }

    public Registro(long offset, boolean activo, ArrayList<Object> valores) {
        this(offset, 0, activo, valores);
    }

    public Registro(long offset, int tamanoBytes, boolean activo, ArrayList<Object> valores) {
        this.offset = offset;
        this.tamanoBytes = tamanoBytes;
        this.activo = activo;
        this.valores = valores;
    }

    public long getOffset() {
        return offset;
    }

    public int getTamanoBytes() {
        return tamanoBytes;
    }

    public boolean isActivo() {
        return activo;
    }

    public ArrayList<Object> getValores() {
        return valores;
    }

    public void setOffset(long offset) {
        this.offset = offset;
    }

    public void setTamanoBytes(int tamanoBytes) {
        this.tamanoBytes = tamanoBytes;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void setValores(ArrayList<Object> valores) {
        this.valores = valores;
    }
}
