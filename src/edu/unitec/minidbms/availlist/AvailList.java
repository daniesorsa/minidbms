package edu.unitec.minidbms.availlist;

import edu.unitec.minidbms.modelo.MetaData;
import edu.unitec.minidbms.modelo.PoliticaDeReutilizacion;
import edu.unitec.minidbms.modelo.Registro;
import edu.unitec.minidbms.storage.IOEncabezado;
import java.io.RandomAccessFile;

public class AvailList {

    public Registro leerHueco(RandomAccessFile archivo, long offset) throws Exception {
        archivo.seek(offset);
        int tamano = archivo.readInt();
        boolean activo = archivo.readBoolean();
        long anterior = archivo.readLong();
        long siguiente = archivo.readLong();
        return new Registro(offset, tamano, activo, anterior, siguiente);
    }

    // guarda el tamano al inicio y al final del bloque para poder unir huecos vecinos
    public void escribirHueco(RandomAccessFile archivo, Registro hueco) throws Exception {
        int tamano = hueco.getTamanoBytes();
        archivo.seek(hueco.getOffset());
        archivo.writeInt(tamano);
        archivo.writeBoolean(false); // false porque esta borrado
        archivo.writeLong(hueco.getOffsetAnterior());
        archivo.writeLong(hueco.getOffsetSiguiente());
        int relleno = tamano - Registro.TAM_MINIMO_HUECO;
        if (relleno > 0) {
            archivo.write(new byte[relleno]); // relleno con ceros donde iban los valores
        }
        archivo.seek(hueco.getOffset() + tamano - 4);
        archivo.writeInt(tamano);
    }

    public Registro buscarHueco(RandomAccessFile archivo, long cabeza, PoliticaDeReutilizacion politica, int tamRequerido) throws Exception {
        if (cabeza < IOEncabezado.TAM_ENCABEZADO) {
            return null;
        }
        long posicionActual = cabeza;
        Registro elegido = null;

        if (politica == PoliticaDeReutilizacion.FIRST_FIT) {
            while (posicionActual != -1L) {
                Registro actual = leerHueco(archivo, posicionActual);
                if (actual.getTamanoBytes() >= tamRequerido) {
                    return actual; // primero donde quepa
                }
                posicionActual = actual.getOffsetSiguiente();
            }
        } else if (politica == PoliticaDeReutilizacion.BEST_FIT) {
            while (posicionActual != -1L) {
                Registro actual = leerHueco(archivo, posicionActual);
                if (actual.getTamanoBytes() >= tamRequerido) {
                    if (elegido == null || actual.getTamanoBytes() < elegido.getTamanoBytes()) {
                        elegido = actual; // menor tamano posible
                    }
                }
                posicionActual = actual.getOffsetSiguiente();
            }
        } else if (politica == PoliticaDeReutilizacion.WORST_FIT) {
            while (posicionActual != -1L) {
                Registro actual = leerHueco(archivo, posicionActual);
                if (actual.getTamanoBytes() >= tamRequerido) {
                    if (elegido == null || actual.getTamanoBytes() > elegido.getTamanoBytes()) {
                        elegido = actual; // hueco mas grande
                    }
                }
                posicionActual = actual.getOffsetSiguiente();
            }
        }
        return elegido;
    }

    public Registro reservarEspacio(RandomAccessFile archivo, MetaData metadata, int tamRequerido) throws Exception {
        if (tamRequerido < metadata.getTamMinimoHueco()) {
            tamRequerido = metadata.getTamMinimoHueco(); // minimo de 32 bytes para poder partir huecos
        }
        Registro elegido = buscarHueco(archivo, metadata.getCabeza(), metadata.getEstrategia(), tamRequerido);

        if (elegido == null) {
            long finalArchivo = archivo.length();
            return new Registro(finalArchivo, tamRequerido, true, -1L, -1L); // si no hay hueco se escribe al final
        }

        int sobrante = elegido.getTamanoBytes() - tamRequerido;
        if (sobrante >= metadata.getTamMinimoHueco()) { // si sobra suficiente espacio se parte el hueco
            long posicionSobrante = elegido.getOffset() + tamRequerido;
            Registro huecoSobrante = new Registro(posicionSobrante, sobrante, false, elegido.getOffsetAnterior(), elegido.getOffsetSiguiente());
            escribirHueco(archivo, huecoSobrante);

            if (elegido.getOffsetAnterior() == -1L) {
                metadata.setCabeza(huecoSobrante.getOffset());
            } else {
                Registro anterior = leerHueco(archivo, elegido.getOffsetAnterior());
                anterior.setOffsetSiguiente(huecoSobrante.getOffset());
                escribirHueco(archivo, anterior);
            }
            if (elegido.getOffsetSiguiente() != -1L) {
                Registro siguiente = leerHueco(archivo, elegido.getOffsetSiguiente());
                siguiente.setOffsetAnterior(huecoSobrante.getOffset());
                escribirHueco(archivo, siguiente);
            }

            metadata.setBytesLibres(metadata.getBytesLibres() - tamRequerido);
            return new Registro(elegido.getOffset(), tamRequerido, true, -1L, -1L);
        } else {
            metadata.setCabeza(desenlazarHueco(archivo, metadata.getCabeza(), elegido));
            metadata.setBytesLibres(metadata.getBytesLibres() - elegido.getTamanoBytes());
            metadata.setRegistrosEliminados(metadata.getRegistrosEliminados() - 1);
            return new Registro(elegido.getOffset(), elegido.getTamanoBytes(), true, -1L, -1L);
        }
    }

    // convierte el bloque borrado en hueco y lo une si tiene huecos pegados a los lados
    public void liberarEspacio(RandomAccessFile archivo, MetaData metadata, long offset, int tamano) throws Exception {
        long posicionFinal = offset;
        int tamanoFinal = tamano;

        if (posicionFinal > IOEncabezado.TAM_ENCABEZADO) {
            archivo.seek(posicionFinal - 4);
            int tamanoIzquierdo = archivo.readInt();
            long posicionIzquierda = posicionFinal - tamanoIzquierdo;
            if (tamanoIzquierdo >= Registro.TAM_MINIMO_HUECO && posicionIzquierda >= IOEncabezado.TAM_ENCABEZADO) {
                archivo.seek(posicionIzquierda + 4);
                boolean activoIzquierdo = archivo.readBoolean();
                if (!activoIzquierdo) { // si el vecino izquierdo esta borrado se unen
                    Registro vecinoIzquierdo = leerHueco(archivo, posicionIzquierda);
                    metadata.setCabeza(desenlazarHueco(archivo, metadata.getCabeza(), vecinoIzquierdo));
                    metadata.setRegistrosEliminados(metadata.getRegistrosEliminados() - 1);
                    metadata.setBytesLibres(metadata.getBytesLibres() - vecinoIzquierdo.getTamanoBytes());
                    posicionFinal = posicionIzquierda;
                    tamanoFinal += vecinoIzquierdo.getTamanoBytes();
                }
            }
        }

        long posicionDerecha = posicionFinal + tamanoFinal;
        if (posicionDerecha + Registro.TAM_MINIMO_HUECO <= archivo.length()) {
            archivo.seek(posicionDerecha);
            int tamanoDerecho = archivo.readInt();
            boolean activoDerecho = archivo.readBoolean();
            if (!activoDerecho && tamanoDerecho >= Registro.TAM_MINIMO_HUECO) {
                Registro vecinoDerecho = leerHueco(archivo, posicionDerecha);
                metadata.setCabeza(desenlazarHueco(archivo, metadata.getCabeza(), vecinoDerecho));
                metadata.setRegistrosEliminados(metadata.getRegistrosEliminados() - 1);
                metadata.setBytesLibres(metadata.getBytesLibres() - vecinoDerecho.getTamanoBytes());
                tamanoFinal += vecinoDerecho.getTamanoBytes();
            }
        }

        Registro nuevo = new Registro(posicionFinal, tamanoFinal, false, -1L, -1L);
        metadata.setCabeza(insertarHuecoAlInicio(archivo, metadata.getCabeza(), nuevo));
        metadata.setRegistrosEliminados(metadata.getRegistrosEliminados() + 1);
        metadata.setBytesLibres(metadata.getBytesLibres() + tamanoFinal);
    }

    public long insertarHuecoAlInicio(RandomAccessFile archivo, long cabezaActual, Registro nuevo) throws Exception {
        nuevo.setActivo(false);
        nuevo.setOffsetAnterior(-1L);
        nuevo.setOffsetSiguiente(cabezaActual);
        escribirHueco(archivo, nuevo);

        if (cabezaActual >= IOEncabezado.TAM_ENCABEZADO) {
            Registro viejaCabeza = leerHueco(archivo, cabezaActual);
            viejaCabeza.setOffsetAnterior(nuevo.getOffset());
            escribirHueco(archivo, viejaCabeza);
        }
        return nuevo.getOffset();
    }

    public long desenlazarHueco(RandomAccessFile archivo, long cabezaActual, Registro hueco) throws Exception {
        long nuevaCabeza = cabezaActual;
        if (hueco.getOffsetAnterior() == -1L) { // era el primero de la lista
            nuevaCabeza = hueco.getOffsetSiguiente();
        } else {
            Registro anterior = leerHueco(archivo, hueco.getOffsetAnterior());
            anterior.setOffsetSiguiente(hueco.getOffsetSiguiente());
            escribirHueco(archivo, anterior);
        }

        if (hueco.getOffsetSiguiente() != -1L) {
            Registro siguiente = leerHueco(archivo, hueco.getOffsetSiguiente());
            siguiente.setOffsetAnterior(hueco.getOffsetAnterior());
            escribirHueco(archivo, siguiente);
        }
        return nuevaCabeza;
    }
}
