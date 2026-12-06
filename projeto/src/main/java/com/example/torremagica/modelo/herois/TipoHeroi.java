package com.example.torremagica.modelo.herois;

/**
 * Tipos de herói do jogo. O jogador começa como {@link #APRENDIZ} e compra os
 * outros nas lojas dos acampamentos. Cada tipo sabe o seu preço base e sabe
 * criar o seu objeto {@link Heroi} (uma pequena "fábrica").
 */
public enum TipoHeroi {
    /** O herói inicial, sem habilidade. */
    APRENDIZ(0),
    /** Cavaleiro: mais vida. */
    CAVALEIRO(800),
    /** Arqueira: +1 no dado contra monstros. */
    ARQUEIRA(1800),
    /** Mago: curas a dobrar e escudos mágicos. */
    MAGO(3000);

    private final int precoBase;

    TipoHeroi(int precoBase) {
        this.precoBase = precoBase;
    }

    /**
     * Preço do herói na loja antes do multiplicador da dificuldade.
     *
     * @return preço base em pontos
     */
    public int getPrecoBase() {
        return precoBase;
    }

    /**
     * Cria um herói novo deste tipo.
     *
     * @return o herói
     */
    public Heroi criar() {
        if (this == CAVALEIRO) {
            return new Cavaleiro();
        }
        if (this == ARQUEIRA) {
            return new Arqueira();
        }
        if (this == MAGO) {
            return new Mago();
        }
        return new Aprendiz();
    }
}
