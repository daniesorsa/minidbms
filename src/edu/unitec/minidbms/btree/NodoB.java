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
    private K[] llaves;
    private NodoB[] hijos;
    private int cantidadLlaves;
    private boolean esHoja;
    private int t;
    private int minLlaves;
    private int maxLlaves;

    public NodoB(int t, boolean esHoja) {
        this.esHoja = esHoja;
        this.cantidadLlaves = 0;
        this.llaves = (K[]) new Indice[t-1];
        this.hijos = new NodoB[t];
        this.t=t;
        this.minLlaves = (t/2)-1;
        this.maxLlaves = t-1;
    }

    public NodoB(K[] llaves, NodoB[] hijos, int cantidadLlaves, boolean esHoja) {
        this.llaves = llaves;
        this.hijos = hijos;
        this.cantidadLlaves = cantidadLlaves;
        this.esHoja = esHoja;
    }

    public K[] getLlaves() {
        return llaves;
    }

    public NodoB[] getHijos() {
        return hijos;
    }

    public void setUnHijo(int posicion, NodoB nodo) {
        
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
    
    int buscarEnNodo(K k){
        int i = 0;
        while (i < cantidadLlaves && k.compareTo(llaves[i]) > 0){
            i++;
        }
        return i;
    }
    
    Resultado buscar (K k){
        int i = buscarEnNodo(k);
        if (i < cantidadLlaves && k.compareTo(llaves[i]) == 0){
            return new Resultado(this, i);
        }
        if (esHoja){
            return new Resultado(null, -1);
        }
        return hijos[i].buscar(k);
    }
    
    void split(int i){
        NodoB y = hijos[i];
        NodoB z = new NodoB(t, y.esHoja);
        int medio = maxLlaves/2;
        z.setCantidadLlaves(minLlaves);
        for (int j= 0; j<= minLlaves-1; j++){
            z.llaves[j] = y.llaves[medio +1 +j];
        }
        if (!y.esHoja){
            for (int j= 0; j<= minLlaves; j++){
                z.hijos[j] = y.hijos[medio +1 +j];
            }
        }
        y.cantidadLlaves = medio;
        for (int j = cantidadLlaves; j>=i+1; j--){
            hijos[j+1]=hijos[j];
        }
        hijos[i+1] = z;
        for (int j = cantidadLlaves - 1; j>=i; j--){
            llaves[j+1]=llaves[j];
        }
        llaves[i]=(K) y.llaves[medio];
        cantidadLlaves++;
    }//Split
    
    void insertarNoLleno (K k){
        int i = cantidadLlaves -1;
        if(esHoja){
            while (i>=0 && k.compareTo(llaves[i]) < 0){
                llaves[i + 1] = llaves[i];
                i--;
            }
            llaves[i+1]=k;
            cantidadLlaves++;
        }
        else{
            while (i>=0 && k.compareTo(llaves[i]) < 0){
                i--;
            }
            i++;
            if (hijos[i].cantidadLlaves==maxLlaves){
                split(i);
                if(k.compareTo(llaves[i]) > 0){
                    i++;
                }
                hijos[i].insertarNoLleno(k);
            }
        }
    }//insertar no lleno
    
    void prestarDerecha(int i){
        NodoB hijo = hijos[i];
        NodoB her = hijos[i+1];
        hijo.llaves[hijo.cantidadLlaves]=llaves[i];
        if(!hijo.esHoja){
            hijo.hijos[hijo.cantidadLlaves+1]=her.hijos[0];
        }
        llaves[i]=(K) her.llaves[0];
        for (int j= 1;j<=her.cantidadLlaves-1;j++){
            her.llaves[j-1]=her.llaves[j];
        }
        if (!her.esHoja){
            for (int j= 0;j<=her.cantidadLlaves-1;j++){
                her.hijos[j]=her.hijos[j+1];
            } 
        }
        hijo.cantidadLlaves++;
        her.cantidadLlaves--;
    }
    
    void prestarIzquierda(int i){
        NodoB hijo = hijos[i];
        NodoB her = hijos[i-1];
        for (int j = hijo.cantidadLlaves -1; j>=0; j--) {
            hijo.llaves[j+1] = hijo.llaves[j];
        }
        if (!hijo.esHoja) {
            for (int j = hijo.cantidadLlaves; j>= 0;j--) {
                hijo.hijos[j+1] = hijo.hijos[j];
            }
        }
        hijo.llaves[0]=llaves[i-1];
        if(!hijo.esHoja){
            hijo.hijos[0]=her.hijos[her.cantidadLlaves];
        }
        llaves[i-1]=(K) her.llaves[her.cantidadLlaves-1];
        hijo.cantidadLlaves++;
        her.cantidadLlaves--;
    }
    
    K obtenerSucesor(int i){
        NodoB x = (NodoB) (K) hijos[i+1];
        while (!x.esHoja){
            x=x.hijos[0];
        }
        return (K) x.llaves[0];
    }
    
    K obtenerPredecesor(int i){
        NodoB x = (NodoB) (K) hijos[i];
        while (!x.esHoja){
            x=x.hijos[x.cantidadLlaves];
        }
        return (K) x.llaves[x.cantidadLlaves-1];
    }
    
    void merge(int i){
        NodoB y= hijos[i];
        NodoB z= hijos[i+1];
        y.llaves[y.cantidadLlaves] = llaves[i];
        for (int j = 0; j<=z.cantidadLlaves-1;j++){
            y.llaves[y.cantidadLlaves+1+j]=z.llaves[j];
        }
        if (!y.esHoja){
            for (int j=0;j<=z.cantidadLlaves;j++){
                y.hijos[y.cantidadLlaves+1+j]=z.hijos[j];
            }
        }
        y.cantidadLlaves=y.cantidadLlaves+z.cantidadLlaves+1;
        for(int j=i+1;j<=cantidadLlaves-1;j++){
            llaves[j-1]=llaves[j];
        }
        for(int j=i+2;j<=cantidadLlaves;j++){
            hijos[j-1]=hijos[j];
        }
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
    
    void eliminar(K k){
        int i = buscarEnNodo(k);
        if (i < cantidadLlaves && k.compareTo(llaves[i]) == 0) {
            if (esHoja) {
                for (int j = i+1;j< cantidadLlaves;j++) {
                    llaves[j-1] = llaves[j];
                }
                cantidadLlaves--;
            } else if (hijos[i].cantidadLlaves > minLlaves) {
                K p = obtenerPredecesor(i);
                llaves[i] = p;
                hijos[i].eliminar(p);
            } else if (hijos[i + 1].cantidadLlaves > minLlaves) {
                K s = obtenerSucesor(i);
                llaves[i] = s;
                hijos[i + 1].eliminar(s);
            } else {
                merge(i);
                hijos[i].eliminar(k);
            }
        } else {
            if (esHoja) {
                JOptionPane.showMessageDialog(null, "El registro no existe");
                return;
            }
            if (hijos[i].cantidadLlaves == minLlaves) {
                asegurarMinimo(i);
                if (i > cantidadLlaves) {
                    i--;
                }
            }
            hijos[i].eliminar(k);
        }
    }
    
}
