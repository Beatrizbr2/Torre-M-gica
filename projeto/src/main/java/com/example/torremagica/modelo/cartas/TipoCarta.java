package com.example.torremagica.modelo.cartas;

/**
 * Enumeração que define as diferentes categorias de {@link Carta} existentes
 * na Torre Mágica e respetiva designação legível para apresentação.
 */
public enum TipoCarta {
    /** Carta de confronto contra criaturas e chefes. */
    MONSTRO("Monstro"),
    /** Carta de recompensa com atribuição de pontuação. */
    TESOURO("Tesouro"),
    /** Carta de perigo ou obstáculo que testa a fuga do jogador. */
    ARMADILHA("Armadilha"),
    /** Carta de recuperação de pontos de vida. */
    POCAO("Poção"),
    /** Carta com efeitos mágicos, alterações de andar ou bónus temporários. */
    MAGIA("Magia"),
    /** Carta de desafio ou adivinha com escolha prévia do jogador. */
    ENIGMA("Enigma"),
    /** Carta de pausa e recuperação na subida da torre. */
    DESCANSO("Descanso");

    // Nome legível associado a cada tipo.
    private final String nome;

    /**
     * Inicializa o valor da enumeração com o seu nome de apresentação.
     *
     * @param nome designação legível da categoria de carta
     */
    TipoCarta(String nome) {
        this.nome = nome;
    }

    /**
     * Devolve o nome legível associado ao tipo de carta.
     *
     * @return nome de apresentação do tipo
     */
    public String getNome() {
        return nome;
    }
}