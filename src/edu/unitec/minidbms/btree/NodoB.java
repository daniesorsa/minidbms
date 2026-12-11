/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.unitec.minidbms.btree;
import javax.swing.JOptionPane;
/**
 *
 * @author Roussy
 */
public class NodoB<K extends Comparable<K>> {
    private Indice<K>[] llaves;
    private NodoB[] hijos;
    private int cantidadLlaves;
    private boolean esHoja;
    private int t;
    private int minLlaves;
    private int maxLlaves;

    public NodoB(int t, boolean esHoja) {
        this.esHoja = esHoja;
        this.cantidadLlaves = 0;
        this.llaves = (Indice<K>[]) new Indice<?>[t-1];
        this.hijos = new NodoB[t];
        this.t=t;
        this.minLlaves = (t/2)-1;
        this.maxLlaves = t-1;
    }

    public NodoB(Indice<K>[] llaves, NodoB[] hijos, int cantidadLlaves, boolean esHoja) {
        this.llaves = llaves;
        this.hijos = hijos;
        this.cantidadLlaves = cantidadLlaves;
        this.esHoja = esHoja;
        this.t = (hijos != null) ? hijos.length : 6;
        this.minLlaves = (t / 2) - 1;
        this.maxLlaves = t - 1;
    }

    public Indice<K>[] getLlaves() {
        return llaves;
    }

    public NodoB[] getHijos() {
        return hijos;
    }

    public void setUnHijo(int posicion, NodoB nodo) {
        this.hijos[posicion] = nodo;
    }

    public int getCantidadLlaves() {
        return cantidadLlaves;
    }

    public void setCantidadLlaves(int cantidadLlaves) {
        this.cantidadLlaves = cantidadLlaves;
    }

    public boolean isEsHoja() {
        return esHoja;
    }

    public void setEsHoja(boolean esHoja) {
        this.esHoja = esHoja;
    }
    
    int buscarEnNodo(Indice<K> k){
        int i = 0;
        while (i < cantidadLlaves && k.compareTo(llaves[i]) > 0){
            i++;
        }
        return i;
    }
    
    long buscar(Indice<K> k, int[] nodosVisitados) {
        nodosVisitados[0]++;
        int i=buscarEnNodo(k);
        if (i<cantidadLlaves && k.compareTo(llaves[i])==0) {
            return llaves[i].getOffset();
        }
        if (esHoja) {
            return -1L;
        }
        return ((NodoB<K>) hijos[i]).buscar(k, nodosVisitados);
    }
    
    void split(int i){
        NodoB<K>y=(NodoB<K>) hijos[i];
        NodoB<K>z=new NodoB<>(t, y.esHoja);
        int medio=maxLlaves / 2;
        z.setCantidadLlaves(minLlaves);
        for (int j=0; j <= minLlaves - 1;j++) {
            z.llaves[j]=y.llaves[medio+1+j];
        }
        if (!y.esHoja) {
            for (int j=0; j<=minLlaves; j++) {
                z.hijos[j]=y.hijos[medio+1+j];
            }
        }
        y.cantidadLlaves = minLlaves;
        for (int j=cantidadLlaves; j >= i+1; j--) {
            hijos[j+1] = hijos[j];
        }
        hijos[i+1] = z;
        for (int j = cantidadLlaves-1; j >= i; j--) {
            llaves[j+1] = llaves[j];
        }
        llaves[i]=y.llaves[medio];
        cantidadLlaves++;
    }//Split
    
    void insertarNoLleno (Indice<K> k){
        int i = cantidadLlaves -1;
        if(esHoja){
            while (i>=0 && k.compareTo(llaves[i])<0) {
                llaves[i+1] = llaves[i];
                i--;
            }
            if (i >= 0 && k.isEsUnico() && k.compareTo(llaves[i]) == 0) {
                throw new IllegalArgumentException("Llave duplicada en índice único: "+k.getLlave());
            }
            llaves[i+1] = k;
            cantidadLlaves++;
        }
        else{
            while (i >= 0 && k.compareTo(llaves[i]) < 0) {
                i--;
            }
            i++;
            if (((NodoB<K>) hijos[i]).cantidadLlaves==maxLlaves) {
                split(i);
                if (k.compareTo(llaves[i]) > 0) {
                    i++;
                }
            }
            ((NodoB<K>) hijos[i]).insertarNoLleno(k);
        }
    }//insertar no lleno
    
    void prestarDerecha(int i){
        NodoB<K> hijo=(NodoB<K>) hijos[i];
        NodoB<K> her=(NodoB<K>) hijos[i+1];
        hijo.llaves[hijo.cantidadLlaves]=llaves[i];
        if (!hijo.esHoja) {
            hijo.hijos[hijo.cantidadLlaves + 1] = her.hijos[0];
        }
        llaves[i]=her.llaves[0];
        for (int j=1; j <= her.cantidadLlaves-1;j++) {
            her.llaves[j-1] = her.llaves[j];
        }
        her.llaves[her.cantidadLlaves - 1] = null;
        if (!her.esHoja) {
            for (int j = 0; j <= her.cantidadLlaves- 1; j++) {
                her.hijos[j]=her.hijos[j+1];
            }
            her.hijos[her.cantidadLlaves]=null;
        }
        hijo.cantidadLlaves++;
        her.cantidadLlaves--;
    }
    
    void prestarIzquierda(int i){
        NodoB<K> hijo=(NodoB<K>) hijos[i];
        NodoB<K> her=(NodoB<K>) hijos[i-1];
        for (int j=hijo.cantidadLlaves-1; j >= 0; j--) {
            hijo.llaves[j + 1] = hijo.llaves[j];
        }
        if (!hijo.esHoja) {
            for (int j = hijo.cantidadLlaves; j >= 0;j--) {
                hijo.hijos[j + 1] = hijo.hijos[j];
            }
        }
        hijo.llaves[0] = llaves[i-1];
        if (!hijo.esHoja) {
            hijo.hijos[0] = her.hijos[her.cantidadLlaves];
        }
        llaves[i-1] = her.llaves[her.cantidadLlaves - 1];
        her.llaves[her.cantidadLlaves - 1] = null;
        if (!her.esHoja) {
            her.hijos[her.cantidadLlaves]=null;
        }
        hijo.cantidadLlaves++;
        her.cantidadLlaves--;
    }
    
    Indice<K> obtenerSucesor(int i){
        NodoB<K> x = (NodoB<K>) hijos[i+1];
        while (!x.esHoja){
            x=(NodoB<K>)x.hijos[0];
        }
        return x.llaves[0];
    }
    
    Indice<K> obtenerPredecesor(int i){
        NodoB<K> x = (NodoB<K>)hijos[i];
        while (!x.esHoja){
            x=(NodoB<K>)x.hijos[x.cantidadLlaves];
        }
        return x.llaves[x.cantidadLlaves-1];
    }
    
    void merge(int i){
        NodoB<K> y = (NodoB<K>) hijos[i];
        NodoB<K> z = (NodoB<K>) hijos[i + 1];
        y.llaves[y.cantidadLlaves] = llaves[i];
        for (int j = 0; j <= z.cantidadLlaves - 1; j++) {
            y.llaves[y.cantidadLlaves + 1 + j] = z.llaves[j];
        }
        if (!y.esHoja) {
            for (int j = 0; j <= z.cantidadLlaves; j++) {
                y.hijos[y.cantidadLlaves + 1 + j] = z.hijos[j];
            }
        }
        y.cantidadLlaves = y.cantidadLlaves + z.cantidadLlaves + 1;
        for (int j = i + 1; j <= cantidadLlaves - 1; j++) {
            llaves[j - 1] = llaves[j];
        }
        llaves[cantidadLlaves - 1] = null;
        for (int j = i + 2; j <= cantidadLlaves; j++) {
            hijos[j - 1] = hijos[j];
        }
        hijos[cantidadLlaves] = null;
        cantidadLlaves--;
    }
    
    void asegurarMinimo(int i){
        if (i>0 && hijos[i-1].cantidadLlaves>minLlaves){
            prestarIzquierda(i);
        }
        else if (i<cantidadLlaves && hijos[i+1].cantidadLlaves>minLlaves){
            prestarDerecha(i);
        }
        else if(i<cantidadLlaves){
            merge(i);
        }
        else{
            merge(i-1);
        }
    }
    
    boolean eliminar(Indice<K> k) {
        int i = buscarEnNodo(k);
        if (i < cantidadLlaves && k.compareTo(llaves[i]) == 0) {
            if (esHoja) {
                for (int j = i + 1; j < cantidadLlaves; j++) {
                    llaves[j - 1] = llaves[j];
                }
                llaves[cantidadLlaves - 1] = null;
                cantidadLlaves--;
                return true;
            } else if (((NodoB<K>) hijos[i]).cantidadLlaves > minLlaves) {
                Indice<K> p = obtenerPredecesor(i);
                llaves[i] = p;
                return ((NodoB<K>) hijos[i]).eliminar(p);
            } else if (((NodoB<K>) hijos[i + 1]).cantidadLlaves > minLlaves) {
                Indice<K> s = obtenerSucesor(i);
                llaves[i] = s;
                return ((NodoB<K>) hijos[i + 1]).eliminar(s);
            } else {
                merge(i);
                return ((NodoB<K>) hijos[i]).eliminar(k);
            }
        } else {
            if (esHoja) {
                return false;
            }
            if (((NodoB<K>) hijos[i]).cantidadLlaves == minLlaves) {
                asegurarMinimo(i);
                if (i > cantidadLlaves) {
                    i--;
                }
            }
            return ((NodoB<K>) hijos[i]).eliminar(k);
        }
    }
    
}
