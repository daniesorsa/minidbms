/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.unitec.minidbms.btree;

/**
 *
 * @author Roussy
 */
public class ArbolB<K extends Comparable<K>> {
    NodoB<K> raiz;
    int grado;
    int minLlaves;
    int maxLlaves;

    public ArbolB(int grado) {
        this.grado = grado;
        this.minLlaves = (grado/2)-1;
        this.maxLlaves = grado-1;
        this.raiz = new NodoB(grado, true);
    }

    public NodoB<K> getRaiz() {
        return raiz;
    }

    public void setRaiz(NodoB<K> raiz) {
        this.raiz = raiz;
    }

    public int getGrado() {
        return grado;
    }

    public void setGrado(int grado) {
        this.grado = grado;
    }

    public int getMinLlaves() {
        return minLlaves;
    }

    public void setMinLlaves(int minLlaves) {
        this.minLlaves = minLlaves;
    }

    public int getMaxLlaves() {
        return maxLlaves;
    }

    public void setMaxLlaves(int maxLlaves) {
        this.maxLlaves = maxLlaves;
    }
    
    Resultado buscar(K k){
        return raiz.buscar(k);
    }
    
    public void insertar(K k){
        NodoB<K> r = raiz;
        if (r.getCantidadLlaves()==maxLlaves){
            NodoB<K> s=new NodoB(grado,false);
            s.setUnHijo(0, r);
            raiz = s;
            s.split(0);
            s.insertarNoLleno(k);
        }
        else{
            r.insertarNoLleno(k);
        }
    }
    
    public void eliminar(K k){
        raiz.eliminar(k);
        if (raiz.getCantidadLlaves()==0 && !raiz.isEsHoja()){
            NodoB<K> vieja = raiz;
            raiz = raiz.getHijos()[0];
        }
    }
    
    public void recorrer(){
        
    }
    
}
