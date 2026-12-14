package edu.unitec.minidbms.availlist;

import edu.unitec.minidbms.modelo.MetaData;
import edu.unitec.minidbms.modelo.PoliticaDeReutilizacion;
import edu.unitec.minidbms.modelo.Registro;
import edu.unitec.minidbms.storage.IOEncabezado;
import java.io.RandomAccessFile;

public class AvailList {

    // lee los datos de un hueco guardado en el archivo .dat
    public Registro leerHueco(RandomAccessFile raf, long offset) throws Exception {
        raf.seek(offset);
        int tamano = raf.readInt();
        boolean activo = raf.readBoolean();
        long anterior = raf.readLong();
        long siguiente = raf.readLong();
        return new Registro(offset, tamano, activo, anterior, siguiente);
    }

    // escribe el hueco en disco con sus punteros y su tamano al inicio y al final
    public void escribirHueco(RandomAccessFile raf, Registro hueco) throws Exception {
        int tamano = hueco.getTamanoBytes();
        raf.seek(hueco.getOffset());
        raf.writeInt(tamano);
        raf.writeBoolean(false); // false porque esta borrado
        raf.writeLong(hueco.getOffsetAnterior());
        raf.writeLong(hueco.getOffsetSiguiente());
        int relleno = tamano - Registro.TAM_MINIMO_HUECO;
        if (relleno > 0) {
            raf.write(new byte[relleno]); // llenamos el espacio del medio con ceros
        }
        raf.seek(hueco.getOffset() + tamano - 4);
        raf.writeInt(tamano); // guardamos el tamano tambien al final del bloque
    }

    // recorre la lista de huecos segun la politica elegida (first, best o worst fit)
    public Registro buscarHueco(RandomAccessFile raf, long cabeza, PoliticaDeReutilizacion politica, int tamNecesario) throws Exception {
        if (cabeza < IOEncabezado.TAM_ENCABEZADO) {
            return null; // no hay huecos disponibles
        }
        long posActual = cabeza;
        Registro elegido = null;

        while (posActual != -1L) {
            Registro actual = leerHueco(raf, posActual);
            if (actual.getTamanoBytes() >= tamNecesario) {
                if (politica == PoliticaDeReutilizacion.FIRST_FIT) {
                    return actual; // devuelve el primero donde quepa
                } else if (politica == PoliticaDeReutilizacion.BEST_FIT) {
                    if (elegido == null || actual.getTamanoBytes() < elegido.getTamanoBytes()) {
                        elegido = actual; // busca el hueco donde sobre menos espacio
                    }
                } else if (politica == PoliticaDeReutilizacion.WORST_FIT) {
                    if (elegido == null || actual.getTamanoBytes() > elegido.getTamanoBytes()) {
                        elegido = actual; // busca el hueco mas grande
                    }
                }
            }
            posActual = actual.getOffsetSiguiente();
        }
        return elegido;
    }

    // busca un hueco para meter un registro nuevo o lo manda al final del archivo
    public Registro reservarEspacio(RandomAccessFile raf, MetaData md, int tamNatural) throws Exception {
        int tamUsar = tamNatural;
        if (tamUsar < md.getTamMinimoHueco()) {
            tamUsar = md.getTamMinimoHueco(); // nunca menos de 32 bytes para que luego quepa un hueco
        }
        Registro elegido = buscarHueco(raf, md.getCabeza(), md.getEstrategia(), tamUsar);

        if (elegido == null) {
            long finalArchivo = raf.length();
            return new Registro(finalArchivo, tamUsar, true, -1L, -1L); // se escribe al final
        }

        int sobrante = elegido.getTamanoBytes() - tamUsar;
        if (sobrante >= md.getTamMinimoHueco()) { // si lo que sobra alcanza para otro hueco lo partimos
            long posSobrante = elegido.getOffset() + tamUsar;
            Registro huecoSobrante = new Registro(posSobrante, sobrante, false, elegido.getOffsetAnterior(), elegido.getOffsetSiguiente());
            escribirHueco(raf, huecoSobrante);

            if (elegido.getOffsetAnterior() == -1L) {
                md.setCabeza(huecoSobrante.getOffset());
            } else {
                Registro ant = leerHueco(raf, elegido.getOffsetAnterior());
                ant.setOffsetSiguiente(huecoSobrante.getOffset());
                escribirHueco(raf, ant);
            }
            if (elegido.getOffsetSiguiente() != -1L) {
                Registro sig = leerHueco(raf, elegido.getOffsetSiguiente());
                sig.setOffsetAnterior(huecoSobrante.getOffset());
                escribirHueco(raf, sig);
            }

            md.setBytesLibres(md.getBytesLibres() - tamUsar);
            return new Registro(elegido.getOffset(), tamUsar, true, -1L, -1L);
        } else {
            // si sobra muy poquito usamos todo el hueco completo
            md.setCabeza(desenlazarHueco(raf, md.getCabeza(), elegido));
            md.setBytesLibres(md.getBytesLibres() - elegido.getTamanoBytes());
            md.setRegistrosEliminados(md.getRegistrosEliminados() - 1);
            return new Registro(elegido.getOffset(), elegido.getTamanoBytes(), true, -1L, -1L);
        }
    }

    // marca un bloque como borrado y lo une si tiene huecos pegados a los lados
    public void liberarEspacio(RandomAccessFile raf, MetaData md, long offset, int tamano) throws Exception {
        long posFinal = offset;
        int tamFinal = tamano;

        // revisa si el bloque de la izquierda tambien es un hueco leyendo sus ultimos 4 bytes
        if (posFinal > IOEncabezado.TAM_ENCABEZADO) {
            raf.seek(posFinal - 4);
            int tamIzq = raf.readInt();
            long posIzq = posFinal - tamIzq;
            if (tamIzq >= Registro.TAM_MINIMO_HUECO && posIzq >= IOEncabezado.TAM_ENCABEZADO) {
                raf.seek(posIzq + 4);
                boolean activoIzq = raf.readBoolean();
                if (!activoIzq) { // si esta borrado los unimos
                    Registro vecinoIzq = leerHueco(raf, posIzq);
                    md.setCabeza(desenlazarHueco(raf, md.getCabeza(), vecinoIzq));
                    md.setRegistrosEliminados(md.getRegistrosEliminados() - 1);
                    md.setBytesLibres(md.getBytesLibres() - vecinoIzq.getTamanoBytes());
                    posFinal = posIzq;
                    tamFinal += vecinoIzq.getTamanoBytes();
                }
            }
        }

        // revisa si el bloque de la derecha tambien es un hueco
        long posDer = posFinal + tamFinal;
        if (posDer + Registro.TAM_MINIMO_HUECO <= raf.length()) {
            raf.seek(posDer);
            int tamDer = raf.readInt();
            boolean activoDer = raf.readBoolean();
            if (!activoDer && tamDer >= Registro.TAM_MINIMO_HUECO) {
                Registro vecinoDer = leerHueco(raf, posDer);
                md.setCabeza(desenlazarHueco(raf, md.getCabeza(), vecinoDer));
                md.setRegistrosEliminados(md.getRegistrosEliminados() - 1);
                md.setBytesLibres(md.getBytesLibres() - vecinoDer.getTamanoBytes());
                tamFinal += vecinoDer.getTamanoBytes();
            }
        }

        // mete el hueco resultante al inicio de la lista
        Registro nuevo = new Registro(posFinal, tamFinal, false, -1L, -1L);
        md.setCabeza(insertarHuecoAlInicio(raf, md.getCabeza(), nuevo));
        md.setRegistrosEliminados(md.getRegistrosEliminados() + 1);
        md.setBytesLibres(md.getBytesLibres() + tamFinal);
    }

    public long insertarHuecoAlInicio(RandomAccessFile raf, long cabezaActual, Registro nuevo) throws Exception {
        nuevo.setActivo(false);
        nuevo.setOffsetAnterior(-1L);
        nuevo.setOffsetSiguiente(cabezaActual);
        escribirHueco(raf, nuevo);

        if (cabezaActual >= IOEncabezado.TAM_ENCABEZADO) {
            Registro viejaCabeza = leerHueco(raf, cabezaActual);
            viejaCabeza.setOffsetAnterior(nuevo.getOffset());
            escribirHueco(raf, viejaCabeza);
        }
        return nuevo.getOffset();
    }

    // saca un hueco de la lista doblemente enlazada cambiando los punteros de sus vecinos
    public long desenlazarHueco(RandomAccessFile raf, long cabezaActual, Registro hueco) throws Exception {
        long nuevaCabeza = cabezaActual;
        if (hueco.getOffsetAnterior() == -1L) {
            nuevaCabeza = hueco.getOffsetSiguiente(); // era el primero de la lista
        } else {
            Registro ant = leerHueco(raf, hueco.getOffsetAnterior());
            ant.setOffsetSiguiente(hueco.getOffsetSiguiente());
            escribirHueco(raf, ant);
        }

        if (hueco.getOffsetSiguiente() != -1L) {
            Registro sig = leerHueco(raf, hueco.getOffsetSiguiente());
            sig.setOffsetAnterior(hueco.getOffsetAnterior());
            escribirHueco(raf, sig);
        }
        return nuevaCabeza;
    }
}
