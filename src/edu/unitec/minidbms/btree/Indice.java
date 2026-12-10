/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.unitec.minidbms.btree;

/**
 * @author Roussy
 * Maneja los registros en el árbol b a través de su llave primaria y permite el acceso al byte offset
 */
public class Indice <K extends Comparable<K>> {
    private K llave;
    private int offset;

    public Indice(K llave, int offset) {
        this.llave = llave;
        this.offset = offset;
    }

    public K getLlave() {
        return llave;
    }

    public void setLlave(K llave) {
        this.llave = llave;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }
    
    public int compareTo(Indice <K> indice){
        return this.llave.compareTo(indice.llave);
    }
    
    public int getHashCode(){
        return llave.hashCode();
    }

    public boolean equals(Object objeto){
        if (this == objeto){
            return true;
        }
        else if (!(objeto instanceof Indice)){
            return false;
        }
        return this.llave.equals(((Indice<?>) objeto).llave); 
    }
    
    @Override
    public String toString() {
        return "[" + llave + " | " + offset + ']';
    }
    
}
