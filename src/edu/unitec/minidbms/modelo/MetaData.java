package edu.unitec.minidbms.modelo;

import java.util.ArrayList;
import java.util.List;

public class MetaData {
    private String archivo;
    private double version = 1.0;
    private boolean llaveEstablecida = false;
    private ArrayList<Campo> campos = new ArrayList<Campo>();
    private ArrayList<IndiceDefinido> indices = new ArrayList<IndiceDefinido>();
    private ArrayList<LlaveForanea> llavesForaneas = new ArrayList<LlaveForanea>();
    private long cabeza = -1L;
    private PoliticaDeReutilizacion estrategia;
    private long registrosActivos = 0;
    private long registrosEliminados = 0;
    private long bytesLibres = 0;

    public MetaData() {
    }

    public MetaData(String archivo, PoliticaDeReutilizacion estrategia) {
        this.archivo = archivo;
        this.estrategia = estrategia;
    }

    public void agregarCampo(String nombre, TipoDato tipoDato, int longitudMax, boolean obligatorio, String valorPred, boolean esLlave) {
        agregarCampo(nombre, tipoDato, longitudMax, obligatorio, valorPred, esLlave, null);
    }

    public void agregarCampo(String nombre, TipoDato tipoDato, int longitudMax, boolean obligatorio, String valorPred, boolean esLlave, List<String> valoresEnum) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar en blanco");
        }
        if (this.llaveEstablecida && esLlave == true) {
            throw new IllegalArgumentException("Ya existe un campo como llave primaria");
        }
        if (tipoDato == TipoDato.TEXTO && longitudMax < 1) {
            throw new IllegalArgumentException("La longitud máxima para TEXTO debe ser al menos 1");
        }

        ArrayList<String> enumsLimpios = validarEnums(tipoDato, valoresEnum, valorPred);
        int longitudFinal = (tipoDato == TipoDato.TEXTO) ? longitudMax : 0;

        for (Campo campoActual : this.campos) {
            if (nombre.equalsIgnoreCase(campoActual.getNombre())) {
                throw new IllegalArgumentException("No pueden haber nombres duplicados");
            }
        }

        Campo c = new Campo(nombre, tipoDato, longitudFinal, obligatorio, valorPred, esLlave, enumsLimpios);
        if (esLlave) {
            this.campos.add(0, c);
            IndiceDefinido nuevoIndice = new IndiceDefinido(nombre, 6, true, this.archivo + "_" + nombre + ".idx");
            this.indices.add(nuevoIndice);
            this.llaveEstablecida = true;
        } else {
            this.campos.add(c);
        }
    }

    public ArrayList<String> validarEnums(TipoDato tipoDato, List<String> valoresEnum, String valorPred) {
        ArrayList<String> limpios = new ArrayList<>();
        if (tipoDato == TipoDato.ENUM) {
            if (valoresEnum != null) {
                for (String val : valoresEnum) {
                    if (val != null && !val.trim().isEmpty()) {
                        String item = val.trim();
                        for (String existente : limpios) {
                            if (existente.equalsIgnoreCase(item)) {
                                throw new IllegalArgumentException("No se permiten valores duplicados en el ENUM: " + item);
                            }
                        }
                        limpios.add(item);
                    }
                }
            }
            if (limpios.isEmpty()) {
                throw new IllegalArgumentException("Debe ingresar al menos un valor para el campo ENUM");
            }
            if (valorPred != null && !valorPred.trim().isEmpty()) {
                boolean coincide = false;
                for (String item : limpios) {
                    if (item.equalsIgnoreCase(valorPred.trim())) {
                        coincide = true;
                        break;
                    }
                }
                if (!coincide) {
                    throw new IllegalArgumentException("El valor predeterminado debe estar en la lista del ENUM");
                }
            }
        }
        return limpios;
    }

    public void cambiarTipo(int indideCampo, TipoDato nuevoTipo) {
        this.campos.get(indideCampo).setTipoDato(nuevoTipo);
    }

    public void redcirLongitudMax(int nuevaLongitud, int indiceCampo) {
        Campo campo = this.campos.get(indiceCampo);
        if (campo.getTipoDato() == TipoDato.TEXTO) {
            if (nuevaLongitud < 1) {
                throw new IllegalArgumentException("La nueva longitud debe ser al menos 1");
            }
            campo.setLongitudMax(nuevaLongitud);
        } else {
            campo.setLongitudMax(0);
        }
    }

    public void borrarCampo(int indiceCampo) {
        if (this.campos.get(indiceCampo).getEsLlave()) {
            throw new IllegalArgumentException("El campo es una llave primaria y no se puede borrar");
        } else {
            this.campos.remove(indiceCampo);
        }
    }

    public ArrayList<Campo> getCampos() {
        return campos;
    }

    public String getArchivo() {
        return archivo;
    }

    public double getVersion() {
        return version;
    }

    public boolean isLlaveEstablecida() {
        return llaveEstablecida;
    }

    public ArrayList<IndiceDefinido> getIndices() {
        return indices;
    }

    public ArrayList<LlaveForanea> getLlavesForaneas() {
        return llavesForaneas;
    }

    public long getCabeza() {
        return cabeza;
    }

    public PoliticaDeReutilizacion getEstrategia() {
        return estrategia;
    }

    public long getRegistrosActivos() {
        return registrosActivos;
    }

    public long getRegistrosEliminados() {
        return registrosEliminados;
    }

    public long getBytesLibres() {
        return bytesLibres;
    }

    public void setNombreArchivo(String nombreTabla) {
        this.archivo = nombreTabla;
    }

    public void setLlaveEstablecida(boolean llaveEstablecida) {
        this.llaveEstablecida = llaveEstablecida;
    }

    public void setCabeza(long cabeza) {
        this.cabeza = cabeza;
    }

    public void setRegistrosActivos(long registrosActivos) {
        this.registrosActivos = registrosActivos;
    }

    public void setRegistrosEliminados(long registrosEliminados) {
        this.registrosEliminados = registrosEliminados;
    }

    public void setBytesLibres(long bytesLibres) {
        this.bytesLibres = bytesLibres;
    }
}
