package com.example.torremagica.modelo.herois;

/**
 * Cavaleiro: forte e resistente. Começa com mais 30 de vida.
 */
public class Cavaleiro extends Heroi {

    /** Vida extra do cavaleiro. */
    public static final int VIDA_EXTRA = 30;

    @Override
    public String getNome() {
        return "Cavaleiro";
    }

    @Override
    public String getHabilidade() {
        return "Armadura pesada: +" + VIDA_EXTRA + " de vida máxima.";
    }

    @Override
    public TipoHeroi getTipo() {
        return TipoHeroi.CAVALEIRO;
    }

    @Override
    public int calcularVidaInicial(int vidaBase) {
        return vidaBase + VIDA_EXTRA;
    }
}
