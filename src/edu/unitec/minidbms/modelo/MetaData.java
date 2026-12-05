package edu.unitec.minidbms.modelo;

import java.util.ArrayList;

public class MetaData {

    public static final int TAM_MINIMO_HUECO_ESTRUCTURA = 25;
    public static final int TAM_MINIMO_HUECO_DEFECTO = 32;

    private String archivo;
    private double version = 2.0;
    private boolean llaveEstablecida = false;
    private ArrayList<Campo> campos = new ArrayList<Campo>();
    private ArrayList<IndiceDefinido> indices = new ArrayList<IndiceDefinido>();
    private ArrayList<LlaveForanea> llavesForaneas = new ArrayList<LlaveForanea>();
    private long cabeza = -1L;
    private PoliticaDeReutilizacion estrategia = PoliticaDeReutilizacion.FIRST_FIT;
    private int tamMinimoHueco = TAM_MINIMO_HUECO_DEFECTO;
    private long registrosActivos = 0;
    private long registrosEliminados = 0;
    private long bytesLibres = 0;

    public MetaData() {
    }

    public MetaData(String archivo, PoliticaDeReutilizacion estrategia) {
        this.archivo = archivo;
        this.estrategia = estrategia != null ? estrategia : PoliticaDeReutilizacion.FIRST_FIT;
        this.tamMinimoHueco = TAM_MINIMO_HUECO_DEFECTO;
    }

    public void agregarCampo(String nombre, TipoDato tipoDato, int longitudMax, boolean obligatorio, String valorPred, boolean esLlave, ArrayList<String> valoresEnum) throws Exception {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new Exception("El nombre no puede estar en blanco");
        }
        if (this.llaveEstablecida && esLlave) {
            throw new Exception("Ya existe un campo como llave primaria");
        }
        if (esLlave && (tipoDato == TipoDato.ENUM || tipoDato == TipoDato.BOOLEANO)) {
            throw new Exception("Un campo de tipo " + tipoDato + " no puede ser llave primaria");
        }
        if (tipoDato == TipoDato.TEXTO && longitudMax < 1) {
            throw new Exception("La longitud máxima para TEXTO debe ser al menos 1");
        }

        ArrayList<String> opcionesEnumLimpias = validarEnums(tipoDato, valoresEnum, valorPred);
        int longitudFinal = (tipoDato == TipoDato.TEXTO) ? longitudMax : 0;

        for (Campo campoActual : this.campos) {
            if (nombre.equalsIgnoreCase(campoActual.getNombre())) {
                throw new Exception("No pueden haber nombres duplicados");
            }
        }

        Campo nuevoCampo = new Campo(nombre, tipoDato, longitudFinal, obligatorio, valorPred, esLlave, opcionesEnumLimpias);
        if (esLlave) {
            this.campos.add(0, nuevoCampo);
            IndiceDefinido nuevoIndice = new IndiceDefinido(nombre, 6, true, this.archivo + "_" + nombre + ".idx");
            this.indices.add(nuevoIndice);
            this.llaveEstablecida = true;
        } else {
            this.campos.add(nuevoCampo);
        }
    }

    public ArrayList<String> validarEnums(TipoDato tipoDato, ArrayList<String> opcionesIngresadas, String valorPorDefecto) throws Exception {
        ArrayList<String> opcionesValidadas = new ArrayList<>();
        if (tipoDato == TipoDato.ENUM && opcionesIngresadas != null) {
            for (String opcionCruda : opcionesIngresadas) {
                if (opcionCruda != null && !opcionCruda.trim().isEmpty()) {
                    String opcionLimpia = opcionCruda.trim();
                    for (String opcionYaGuardada : opcionesValidadas) {
                        if (opcionYaGuardada.equalsIgnoreCase(opcionLimpia)) {
                            throw new Exception("No se permiten valores duplicados en el ENUM: " + opcionLimpia);
                        }
                    }
                    opcionesValidadas.add(opcionLimpia);
                }
            }
            if (opcionesValidadas.isEmpty()) {
                throw new Exception("Debe ingresar al menos un valor para el campo ENUM");
            }
            if (valorPorDefecto != null && !valorPorDefecto.trim().isEmpty()) {
                boolean existeValorPorDefecto = false;
                for (String opcionGuardada : opcionesValidadas) {
                    if (opcionGuardada.equalsIgnoreCase(valorPorDefecto.trim())) {
                        existeValorPorDefecto = true;
                        break;
                    }
                }
                if (!existeValorPorDefecto) {
                    throw new Exception("El valor predeterminado debe estar en la lista del ENUM");
                }
            }
        }
        return opcionesValidadas;
    }

    public void cambiarTipo(int indideCampo, TipoDato nuevoTipo) throws Exception {
        Campo campo = this.campos.get(indideCampo);
        if (campo.getEsLlave() && (nuevoTipo == TipoDato.ENUM || nuevoTipo == TipoDato.BOOLEANO)) {
            throw new Exception("La llave primaria no puede ser de tipo " + nuevoTipo);
        }
        campo.setTipoDato(nuevoTipo);
    }

    public void redcirLongitudMax(int nuevaLongitud, int indiceCampo) throws Exception {
        Campo campo = this.campos.get(indiceCampo);
        if (campo.getTipoDato() == TipoDato.TEXTO) {
            if (nuevaLongitud < 1) {
                throw new Exception("La nueva longitud debe ser al menos 1");
            }
            campo.setLongitudMax(nuevaLongitud);
        } else {
            campo.setLongitudMax(0);
        }
    }

    public void borrarCampo(int indiceCampo) throws Exception {
        if (this.campos.get(indiceCampo).getEsLlave()) {
            throw new Exception("El campo es una llave primaria y no se puede borrar");
        }
        this.campos.remove(indiceCampo);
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

    public int getTamMinimoHueco() {
        return tamMinimoHueco;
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

    public void setEstrategia(PoliticaDeReutilizacion estrategia) throws Exception {
        if (estrategia == null) {
            throw new Exception("La política de reutilización no puede ser nula");
        }
        this.estrategia = estrategia;
    }

    public void setTamMinimoHueco(int tamMinimoHueco) throws Exception {
        if (tamMinimoHueco < TAM_MINIMO_HUECO_ESTRUCTURA) {
            throw new Exception("El tamaño mínimo de hueco debe ser al menos " + TAM_MINIMO_HUECO_ESTRUCTURA + " bytes");
        }
        this.tamMinimoHueco = tamMinimoHueco;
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
