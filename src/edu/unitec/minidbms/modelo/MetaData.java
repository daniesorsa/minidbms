package edu.unitec.minidbms.modelo;

import edu.unitec.minidbms.btree.ArbolB;
import java.util.ArrayList;

public class MetaData {

    private String archivo;
    private boolean llaveEstablecida = false;
    private ArrayList<Campo> campos = new ArrayList<Campo>();
    private ArrayList<ArbolB> indices = new ArrayList<ArbolB>(); // arboles B del archivo
    private long cabeza = -1L;
    private PoliticaDeReutilizacion estrategia = PoliticaDeReutilizacion.FIRST_FIT;
    private int tamMinimoHueco = 32;
    private long registrosActivos = 0;
    private long registrosEliminados = 0;
    private long bytesLibres = 0;

    public MetaData() {
    }

    public MetaData(String archivo, PoliticaDeReutilizacion estrategia) {
        this.archivo = archivo;
        if (estrategia != null) {
            this.estrategia = estrategia;
        }
    }

    public void agregarCampo(String nombre, TipoDato tipoDato, int longitudMax, boolean obligatorio, String valorPred, boolean esLlave, ArrayList<String> valoresEnum) throws Exception {
        if (nombre == null || nombre.trim().equals("")) {
            throw new Exception("El nombre del campo esta vacio");
        }
        if (this.llaveEstablecida && esLlave) {
            throw new Exception("Ya existe una llave primaria");
        }
        if (tipoDato == TipoDato.TEXTO && longitudMax < 1) {
            throw new Exception("La longitud debe ser mayor a 0");
        }
        if (tipoDato == TipoDato.ENUM && (valoresEnum == null || valoresEnum.isEmpty())) {
            throw new Exception("Ingrese opciones para el ENUM");
        }

        for (int i = 0; i < campos.size(); i++) {
            if (campos.get(i).getNombre().equalsIgnoreCase(nombre.trim())) {
                throw new Exception("Ese nombre de campo ya existe");
            }
        }

        Campo nuevo = new Campo(nombre.trim(), tipoDato, longitudMax, obligatorio, valorPred, esLlave, valoresEnum);
        if (esLlave) {
            this.campos.add(0, nuevo); // la llave primaria va de primero
            ArbolB arbolPrimario = new ArbolB(nuevo.getNombre(), 6, true, this.archivo + "_" + nuevo.getNombre() + ".idx");
            this.indices.add(arbolPrimario);
            this.llaveEstablecida = true;
        } else {
            this.campos.add(nuevo);
        }
    }

    public void borrarCampo(int posicion) throws Exception {
        if (this.campos.get(posicion).getEsLlave()) {
            throw new Exception("No se puede borrar la llave primaria");
        }
        this.campos.remove(posicion);
    }

    public ArrayList<Campo> getCampos() {
        return campos;
    }

    public String getArchivo() {
        return archivo;
    }

    public void setNombreArchivo(String nombreTabla) {
        this.archivo = nombreTabla;
    }

    public boolean isLlaveEstablecida() {
        return llaveEstablecida;
    }

    public void setLlaveEstablecida(boolean llaveEstablecida) {
        this.llaveEstablecida = llaveEstablecida;
    }

    public ArrayList<ArbolB> getIndices() {
        return indices;
    }

    public long getCabeza() {
        return cabeza;
    }

    public void setCabeza(long cabeza) {
        this.cabeza = cabeza;
    }

    public PoliticaDeReutilizacion getEstrategia() {
        return estrategia;
    }

    public void setEstrategia(PoliticaDeReutilizacion estrategia) {
        if (estrategia != null) {
            this.estrategia = estrategia;
        }
    }

    public int getTamMinimoHueco() {
        return tamMinimoHueco;
    }

    public void setTamMinimoHueco(int tamMinimoHueco) {
        if (tamMinimoHueco >= Registro.TAM_MINIMO_HUECO) {
            this.tamMinimoHueco = tamMinimoHueco;
        }
    }

    public long getRegistrosActivos() {
        return registrosActivos;
    }

    public void setRegistrosActivos(long registrosActivos) {
        this.registrosActivos = registrosActivos;
    }

    public long getRegistrosEliminados() {
        return registrosEliminados;
    }

    public void setRegistrosEliminados(long registrosEliminados) {
        this.registrosEliminados = registrosEliminados;
    }

    public long getBytesLibres() {
        return bytesLibres;
    }

    public void setBytesLibres(long bytesLibres) {
        this.bytesLibres = bytesLibres;
    }
}
