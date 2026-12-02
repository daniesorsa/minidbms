package edu.unitec.minidbms.modelo;

import java.util.ArrayList;
import java.util.List;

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

    public Campo(String nombre, TipoDato tipoDato, int longitudMax, boolean obligatorio, String valorPred, boolean esLlave) {
        this(nombre, tipoDato, longitudMax, obligatorio, valorPred, esLlave, null);
    }

    public Campo(String nombre, TipoDato tipoDato, int longitudMax, boolean obligatorio, String valorPred, boolean esLlave, List<String> valoresEnum) {
        this.nombre = nombre;
        this.tipoDato = tipoDato;
        this.longitudMax = (tipoDato == TipoDato.TEXTO) ? longitudMax : 0;
        this.esLlave = esLlave;
        if (esLlave) {
            this.obligatorio = true;
        } else {
            this.obligatorio = obligatorio;
        }
        this.valorPred = valorPred != null ? valorPred : "";
        if (valoresEnum != null) {
            for (String v : valoresEnum) {
                if (v != null && !v.trim().isEmpty()) {
                    this.valoresEnum.add(v.trim());
                }
            }
        }
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    public String getNombre() {
        return nombre;
    }

    public TipoDato getTipoDato() {
        return tipoDato;
    }

    public int getLongitudMax() {
        return longitudMax;
    }

    public boolean isObligatorio() {
        return obligatorio;
    }

    public String getValorPred() {
        return valorPred;
    }

    public boolean getEsLlave() {
        return esLlave;
    }

    public ArrayList<String> getValoresEnum() {
        return valoresEnum;
    }

    public String[] getOpcionesEnumArray() {
        return valoresEnum.toArray(new String[0]);
    }

    public void setValoresEnum(List<String> valoresEnum) {
        this.valoresEnum.clear();
        if (valoresEnum != null) {
            for (String v : valoresEnum) {
                if (v != null && !v.trim().isEmpty()) {
                    this.valoresEnum.add(v.trim());
                }
            }
        }
    }

    public void setLongitudMax(int longitudMax) {
        this.longitudMax = (this.tipoDato == TipoDato.TEXTO) ? longitudMax : 0;
    }

    public void setObligatorio(boolean obligatorio) {
        this.obligatorio = obligatorio;
    }

    public void setValorPred(String valorPred) {
        this.valorPred = valorPred;
    }

    public void setEsLlave(boolean esLlave) {
        this.esLlave = esLlave;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
