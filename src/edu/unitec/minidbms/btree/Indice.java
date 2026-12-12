/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.unitec.minidbms.btree;
import java.util.Objects;
/**
 * @author Roussy
 * Maneja los registros en el árbol b a través de su llave primaria y permite el acceso al byte offset
 */
public class Indice <K extends Comparable<K>> {
    private K llave;
    private long offset;
    private boolean esUnico;

    public Indice(K llave, long offset) {
        this.llave = llave;
        this.offset = offset;
        this.esUnico=true;
    }
    
    public Indice(K llave, long offset, boolean esUnico) {
        // Valida que la llave no sea nula porque compareTo, equals y hashCode hacen operaciones en ella.
        if (llave == null) {
            throw new IllegalArgumentException("La llave no puede ser nula");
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
    public boolean equals(Object objeto){
        if (this == objeto){
            return true;
        }
        else if (!(objeto instanceof Indice<?>)){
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
