package edu.unitec.minidbms.modelo;
import java.util.ArrayList;
public class Registro {
    private long offset;
    private boolean activo;
    private ArrayList<Object> valores;

    public Registro() {
    }

    public Registro(long offset, boolean activo, ArrayList<Object> valores) {
        this.offset = offset;
        this.activo = activo;
        this.valores = valores;
    }

    public long getOffset() {
        return offset;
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

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void setValores(ArrayList<Object> valores) {
        this.valores = valores;
    }
    
    
}
