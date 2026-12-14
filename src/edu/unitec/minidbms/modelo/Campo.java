package edu.unitec.minidbms.modelo;

import java.util.ArrayList;

public class Campo {

    private String nombre;
    private TipoDato tipoDato;
    private int longitudMax;
    private boolean obligatorio;
    private String valorPred = "";
    private boolean esLlave;
    private ArrayList<String> valoresEnum = new ArrayList<>();

    public Campo() {
    }

    public Campo(String nombre, TipoDato tipoDato, int longitudMax, boolean obligatorio, String valorPred, boolean esLlave, ArrayList<String> valoresEnum) {
        this.nombre = nombre;
        this.tipoDato = tipoDato;
        if (tipoDato == TipoDato.TEXTO) {
            this.longitudMax = longitudMax; // solo TEXTO usa longitud maxima
        } else {
            this.longitudMax = 0;
        }
        this.esLlave = esLlave;
        if (esLlave) {
            this.obligatorio = true; // la llave primaria siempre es obligatoria
        } else {
            this.obligatorio = obligatorio;
        }
        if (valorPred != null) {
            this.valorPred = valorPred;
        }
        if (valoresEnum != null) {
            this.valoresEnum = valoresEnum;
        }
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoDato getTipoDato() {
        return tipoDato;
    }

    public void setTipoDato(TipoDato tipoDato) {
        this.tipoDato = tipoDato;
        if (tipoDato != TipoDato.TEXTO) {
            this.longitudMax = 0;
        }
        if (tipoDato != TipoDato.ENUM) {
            this.valoresEnum.clear();
        }
    }

    public int getLongitudMax() {
        return longitudMax;
    }

    public void setLongitudMax(int longitudMax) {
        if (this.tipoDato == TipoDato.TEXTO) {
            this.longitudMax = longitudMax;
        } else {
            this.longitudMax = 0;
        }
    }

    public boolean isObligatorio() {
        return obligatorio;
    }

    public void setObligatorio(boolean obligatorio) {
        this.obligatorio = obligatorio;
    }

    public String getValorPred() {
        return valorPred;
    }

    public void setValorPred(String valorPred) {
        this.valorPred = valorPred;
    }

    public boolean getEsLlave() {
        return esLlave;
    }

    public void setEsLlave(boolean esLlave) {
        this.esLlave = esLlave;
    }

    public ArrayList<String> getValoresEnum() {
        return valoresEnum;
    }

    public void setValoresEnum(ArrayList<String> valoresEnum) {
        if (valoresEnum != null) {
            this.valoresEnum = valoresEnum;
        } else {
            this.valoresEnum = new ArrayList<>();
        }
    }

    @Override
    public String toString() {
        return nombre;
    }
}
