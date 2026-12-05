package edu.unitec.minidbms.availlist;

import edu.unitec.minidbms.modelo.MetaData;
import edu.unitec.minidbms.modelo.PoliticaDeReutilizacion;
import edu.unitec.minidbms.storage.IOEncabezado;
import java.io.RandomAccessFile;

public class AvailList {

    public HuecoAvailList leerHueco(RandomAccessFile raf, long offset) throws Exception {
        raf.seek(offset);
        int tamano = raf.readInt();
        boolean estado = raf.readBoolean();
        if (estado) {
            throw new Exception("El bloque en la posición " + offset + " está activo y no es un hueco.");
        }
        long anterior = raf.readLong();
        long siguiente = raf.readLong();
        return new HuecoAvailList(offset, tamano, estado, anterior, siguiente);
    }

    public void escribirHueco(RandomAccessFile raf, HuecoAvailList hueco) throws Exception {
        int tamano = hueco.getTamano();
        raf.seek(hueco.getOffset());
        raf.writeInt(tamano);
        raf.writeBoolean(hueco.isEstado());
        raf.writeLong(hueco.getOffsetAnterior());
        raf.writeLong(hueco.getOffsetSiguiente());
        int bytesIntermedios = tamano - HuecoAvailList.TAM_ESTRUCTURA_MINIMA;
        if (bytesIntermedios > 0) {
            raf.write(new byte[bytesIntermedios]);
        }
        raf.seek(hueco.getOffset() + tamano - 4);
        raf.writeInt(tamano);
    }

    public HuecoAvailList buscarHueco(RandomAccessFile raf, long cabeza, PoliticaDeReutilizacion politica, int tamRequerido) throws Exception {
        if (cabeza < IOEncabezado.TAM_ENCABEZADO) {
            return null;
        }
        long actualOffset = cabeza;
        HuecoAvailList candidato = null;

        while (actualOffset != -1L) {
            HuecoAvailList huecoActual = leerHueco(raf, actualOffset);
            if (huecoActual.getTamano() >= tamRequerido) {
                if (politica == PoliticaDeReutilizacion.FIRST_FIT) {
                    return huecoActual;
                } else if (politica == PoliticaDeReutilizacion.BEST_FIT) {
                    if (candidato == null || huecoActual.getTamano() < candidato.getTamano()) {
                        candidato = huecoActual;
                    }
                    if (candidato.getTamano() == tamRequerido) {
                        break;
                    }
                } else if (politica == PoliticaDeReutilizacion.WORST_FIT) {
                    if (candidato == null || huecoActual.getTamano() > candidato.getTamano()) {
                        candidato = huecoActual;
                    }
                }
            }
            actualOffset = huecoActual.getOffsetSiguiente();
        }
        return candidato;
    }

    public HuecoAvailList reservarEspacio(RandomAccessFile raf, MetaData md, int tamNatural) throws Exception {
        int tamRequerido = Math.max(tamNatural, md.getTamMinimoHueco());
        HuecoAvailList elegido = buscarHueco(raf, md.getCabeza(), md.getEstrategia(), tamRequerido);

        if (elegido == null) {
            long offsetFinal = raf.length();
            return new HuecoAvailList(offsetFinal, tamRequerido, true, -1L, -1L);
        }

        int sobrante = elegido.getTamano() - tamRequerido;
        if (sobrante >= md.getTamMinimoHueco()) {
            long offsetSobrante = elegido.getOffset() + tamRequerido;
            HuecoAvailList huecoSobrante = new HuecoAvailList(
                    offsetSobrante,
                    sobrante,
                    false,
                    elegido.getOffsetAnterior(),
                    elegido.getOffsetSiguiente()
            );
            escribirHueco(raf, huecoSobrante);

            if (elegido.getOffsetAnterior() == -1L) {
                md.setCabeza(huecoSobrante.getOffset());
            } else {
                HuecoAvailList anterior = leerHueco(raf, elegido.getOffsetAnterior());
                anterior.setOffsetSiguiente(huecoSobrante.getOffset());
                escribirHueco(raf, anterior);
            }
            if (elegido.getOffsetSiguiente() != -1L) {
                HuecoAvailList siguiente = leerHueco(raf, elegido.getOffsetSiguiente());
                siguiente.setOffsetAnterior(huecoSobrante.getOffset());
                escribirHueco(raf, siguiente);
            }

            md.setBytesLibres(Math.max(0L, md.getBytesLibres() - tamRequerido));
            return new HuecoAvailList(elegido.getOffset(), tamRequerido, true, -1L, -1L);
        } else {
            md.setCabeza(desenlazarHueco(raf, md.getCabeza(), elegido));
            md.setBytesLibres(Math.max(0L, md.getBytesLibres() - elegido.getTamano()));
            md.setRegistrosEliminados(Math.max(0L, md.getRegistrosEliminados() - 1));
            return new HuecoAvailList(elegido.getOffset(), elegido.getTamano(), true, -1L, -1L);
        }
    }

    public void liberarEspacio(RandomAccessFile raf, MetaData md, long offset, int tamano) throws Exception {
        long offsetFinal = offset;
        int tamanoFinal = tamano;

        if (offsetFinal > IOEncabezado.TAM_ENCABEZADO) {
            raf.seek(offsetFinal - 4);
            int tamVecinoIzq = raf.readInt();
            long offsetVecinoIzq = offsetFinal - tamVecinoIzq;
            if (tamVecinoIzq >= HuecoAvailList.TAM_ESTRUCTURA_MINIMA && offsetVecinoIzq >= IOEncabezado.TAM_ENCABEZADO) {
                raf.seek(offsetVecinoIzq + 4);
                boolean estadoIzq = raf.readBoolean();
                if (!estadoIzq) {
                    HuecoAvailList vecinoIzq = leerHueco(raf, offsetVecinoIzq);
                    md.setCabeza(desenlazarHueco(raf, md.getCabeza(), vecinoIzq));
                    md.setRegistrosEliminados(Math.max(0L, md.getRegistrosEliminados() - 1));
                    md.setBytesLibres(Math.max(0L, md.getBytesLibres() - vecinoIzq.getTamano()));
                    offsetFinal = offsetVecinoIzq;
                    tamanoFinal += vecinoIzq.getTamano();
                }
            }
        }

        long offsetVecinoDer = offsetFinal + tamanoFinal;
        if (offsetVecinoDer + HuecoAvailList.TAM_ESTRUCTURA_MINIMA <= raf.length()) {
            raf.seek(offsetVecinoDer);
            int tamVecinoDer = raf.readInt();
            boolean estadoDer = raf.readBoolean();
            if (!estadoDer && tamVecinoDer >= HuecoAvailList.TAM_ESTRUCTURA_MINIMA) {
                HuecoAvailList vecinoDer = leerHueco(raf, offsetVecinoDer);
                md.setCabeza(desenlazarHueco(raf, md.getCabeza(), vecinoDer));
                md.setRegistrosEliminados(Math.max(0L, md.getRegistrosEliminados() - 1));
                md.setBytesLibres(Math.max(0L, md.getBytesLibres() - vecinoDer.getTamano()));
                tamanoFinal += vecinoDer.getTamano();
            }
        }

        HuecoAvailList nuevoHueco = new HuecoAvailList(offsetFinal, tamanoFinal, false, -1L, -1L);
        md.setCabeza(insertarHuecoAlInicio(raf, md.getCabeza(), nuevoHueco));
        md.setRegistrosEliminados(md.getRegistrosEliminados() + 1);
        md.setBytesLibres(md.getBytesLibres() + tamanoFinal);
    }

    public long insertarHuecoAlInicio(RandomAccessFile raf, long cabezaActual, HuecoAvailList nuevo) throws Exception {
        nuevo.setEstado(false);
        nuevo.setOffsetAnterior(-1L);
        nuevo.setOffsetSiguiente(cabezaActual);
        escribirHueco(raf, nuevo);

        if (cabezaActual >= IOEncabezado.TAM_ENCABEZADO) {
            HuecoAvailList anteriorCabeza = leerHueco(raf, cabezaActual);
            anteriorCabeza.setOffsetAnterior(nuevo.getOffset());
            escribirHueco(raf, anteriorCabeza);
        }
        return nuevo.getOffset();
    }

    public long desenlazarHueco(RandomAccessFile raf, long cabezaActual, HuecoAvailList hueco) throws Exception {
        long nuevaCabeza = cabezaActual;
        if (hueco.getOffsetAnterior() == -1L) {
            nuevaCabeza = hueco.getOffsetSiguiente();
        } else {
            HuecoAvailList anterior = leerHueco(raf, hueco.getOffsetAnterior());
            anterior.setOffsetSiguiente(hueco.getOffsetSiguiente());
            escribirHueco(raf, anterior);
        }

        if (hueco.getOffsetSiguiente() != -1L) {
            HuecoAvailList siguiente = leerHueco(raf, hueco.getOffsetSiguiente());
            siguiente.setOffsetAnterior(hueco.getOffsetAnterior());
            escribirHueco(raf, siguiente);
        }
        return nuevaCabeza;
    }
}
