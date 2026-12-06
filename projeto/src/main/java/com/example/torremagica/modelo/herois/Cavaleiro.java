package com.example.torremagica.modelo.herois;

/**
 * Herói da classe {@link TipoHeroi#CAVALEIRO}, forte e resistente, que aumenta
 * a vida máxima/inicial em {@value #VIDA_EXTRA} pontos através da sua armadura
 * pesada.
 */
public class Cavaleiro extends Heroi {

    /** Vida extra concedida pela habilidade especial do cavaleiro. */
    public static final int VIDA_EXTRA = 30;

    /**
     * Devolve o nome do herói.
     *
     * @return {@code "Cavaleiro"}
     */
    @Override
    public String getNome() {
        return "Cavaleiro";
    }

    /**
     * Devolve a descrição da habilidade especial do cavaleiro.
     *
     * @return texto descritivo do bónus de vida máxima
     */
    @Override
    public String getHabilidade() {
        return "Armadura pesada: +" + VIDA_EXTRA + " de vida máxima.";
    }

    /**
     * Devolve o tipo desta classe de herói ({@link TipoHeroi#CAVALEIRO}).
     *
     * @return {@link TipoHeroi#CAVALEIRO}
     */
    @Override
    public TipoHeroi getTipo() {
        return TipoHeroi.CAVALEIRO;
    }

    /**
     * Calcula a vida inicial somando {@value #VIDA_EXTRA} à vida base indicada.
     *
     * @param vidaBase valor base de vida antes da aplicação do bónus do herói
     * @return vida inicial calculada ({@code vidaBase + VIDA_EXTRA})
     */
    @Override
    public int calcularVidaInicial(int vidaBase) {
        return vidaBase + VIDA_EXTRA;
    }
}
