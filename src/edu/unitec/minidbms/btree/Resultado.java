/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.unitec.minidbms.btree;

/**
 *
 * @author USER DELL
 */
public class Resultado<K extends Comparable<K>>{
    NodoB<K> nodo;
    int posicion;

    public Resultado(NodoB<K> nodo, int posicion) {
        this.nodo = nodo;
        this.posicion = posicion;
    }

    public NodoB<K> getNodo() {
        return nodo;
    }

    public int getPosicion() {
        return posicion;
    }
    
}
