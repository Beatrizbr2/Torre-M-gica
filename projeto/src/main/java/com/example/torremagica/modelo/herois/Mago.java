package com.example.torremagica.modelo.herois;

/**
 * Mago: sábio e protegido por magia. As curas valem o dobro e tem escudos
 * mágicos que evitam descer de andar quando falha (um escudo por vez).
 */
public class Mago extends Heroi {

    /** Número de escudos mágicos no início da partida. */
    public static final int ESCUDOS_INICIAIS = 3;

    private int escudos = ESCUDOS_INICIAIS;

    @Override
    public String getNome() {
        return "Mago";
    }

    @Override
    public String getHabilidade() {
        return "Magia: curas a dobrar e " + ESCUDOS_INICIAIS + " escudos que evitam descer de andar.";
    }

    @Override
    public TipoHeroi getTipo() {
        return TipoHeroi.MAGO;
    }

    @Override
    public int ajustarCura(int cura) {
        return cura * 2;
    }

    @Override
    public boolean evitarDescida() {
        if (escudos > 0) {
            escudos--;
            return true;
        }
        return false;
    }

    @Override
    public String getEstado() {
        return "Escudos mágicos: " + escudos;
    }

    /** @return o número de escudos mágicos que restam */
    public int getEscudos() {
        return escudos;
    }
}
