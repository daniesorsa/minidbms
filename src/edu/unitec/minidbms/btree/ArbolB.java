/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.unitec.minidbms.btree;
import java.util.List;
/**
 *
 * @author Roussy
 */
public class ArbolB<K extends Comparable<K>> {
    private NodoB<K> raiz;
    private int grado;
    private int minLlaves;
    private int maxLlaves;
    private boolean esUnico = true;
    private int cantidadEntradas = 0;

    public ArbolB(int grado) {
        this.grado = grado;
        this.minLlaves = (grado/2)-1;
        this.maxLlaves = grado-1;
        this.raiz = new NodoB<>(grado, true);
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
        this.minLlaves = (grado/2)-1;
        this.maxLlaves = grado-1;
    }

    public int getMinLlaves() {
        return minLlaves;
    }

    public int getMaxLlaves() {
        return maxLlaves;
    }

    public boolean isEsUnico() {
        return esUnico;
    }

    public void setEsUnico(boolean esUnico) {
        this.esUnico = esUnico;
    }

    public int getCantidadEntradas() {
        return cantidadEntradas;
    }

    public void setCantidadEntradas(int cantidadEntradas) {
        this.cantidadEntradas = cantidadEntradas;
    }
    
    public long buscar(K k) {
        Indice<K> objetivo = new Indice<>(k, 0L, esUnico);
        return raiz.buscar(objetivo, new int[]{0});
    }
    
    public void insertar(K k, long offset){
        Indice<K> nueva = new Indice<>(k, offset, esUnico);
        NodoB<K> r = raiz;
        if (r.getCantidadLlaves() == maxLlaves) {
            NodoB<K> s = new NodoB<>(grado, false);
            s.setUnHijo(0, r);
            raiz = s;
            s.split(0);
            s.insertarNoLleno(nueva);
        } else {
            r.insertarNoLleno(nueva);
        }
        cantidadEntradas++;
    }
    
    public boolean eliminar(K k, long offset) {
        boolean eliminado = raiz.eliminar(new Indice<>(k, offset, esUnico));
        if (eliminado) {
            cantidadEntradas--;
            if (raiz.getCantidadLlaves() == 0 && !raiz.isEsHoja()) {
                raiz = raiz.getHijos()[0];
            }
        }
        return eliminado;
    }
    
}
