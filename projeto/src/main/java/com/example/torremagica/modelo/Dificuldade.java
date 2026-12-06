package com.example.torremagica.modelo;

/**
 * Enumeração que define os níveis de dificuldade disponíveis na partida e os
 * respetivos modificadores de vida inicial, número de vidas, pontuação, força e
 * dano das ameaças, frequência de ameaças e preços na loja.
 */
public enum Dificuldade {

    /** Nível mais acessível, com mais vidas, menor dano e preços reduzidos. */
    FACIL("Fácil", 100, 5, 1.0, 0, 0.9, 0, 0.7),

    /** Nível intermédio, com equilíbrio moderado entre risco e recompensa. */
    MEDIO("Médio", 100, 4, 1.5, 0, 1.45, 6, 0.9),

    /** Nível mais exigente, com menos vidas, maior dano e maior frequência de ameaças. */
    DIFICIL("Difícil", 100, 3, 2.0, 0, 1.75, 10, 1.1);

    private final String nome;
    private final int vidaInicial;
    private final int vidas;
    private final double multiplicadorPontos;
    private final int bonusForca;
    private final double multiplicadorDano;
    private final int bonusAmeacas;
    private final double multiplicadorPrecos;

    /**
     * Inicializa uma dificuldade com todos os seus parâmetros de equilíbrio do jogo.
     *
     * @param nome                nome legível da dificuldade
     * @param vidaInicial         pontos de vida base iniciais do jogador
     * @param vidas               número inicial de vidas (corações)
     * @param multiplicadorPontos fator multiplicativo aplicado aos pontos ganhos
     * @param bonusForca          bónus adicional de força aplicado às ameaças
     * @param multiplicadorDano   fator multiplicativo aplicado ao dano das ameaças
     * @param bonusAmeacas        acréscimo percentual na probabilidade de sortear ameaças
     * @param multiplicadorPrecos fator multiplicativo aplicado aos preços dos artigos da loja
     */
    Dificuldade(String nome, int vidaInicial, int vidas, double multiplicadorPontos, int bonusForca,
                double multiplicadorDano, int bonusAmeacas, double multiplicadorPrecos) {
        this.nome = nome;
        this.vidaInicial = vidaInicial;
        this.vidas = vidas;
        this.multiplicadorPontos = multiplicadorPontos;
        this.bonusForca = bonusForca;
        this.multiplicadorDano = multiplicadorDano;
        this.bonusAmeacas = bonusAmeacas;
        this.multiplicadorPrecos = multiplicadorPrecos;
    }

    /**
     * Devolve o nome da dificuldade.
     *
     * @return nome da dificuldade
     */
    public String getNome() {
        return nome;
    }

    /**
     * Devolve a vida inicial base definida para esta dificuldade.
     *
     * @return vida inicial base
     */
    public int getVidaInicial() {
        return vidaInicial;
    }

    /**
     * Devolve o número inicial de vidas do jogador nesta dificuldade.
     *
     * @return número inicial de vidas
     */
    public int getVidas() {
        return vidas;
    }

    /**
     * Devolve o multiplicador de pontuação associado à dificuldade.
     *
     * @return multiplicador de pontos
     */
    public double getMultiplicadorPontos() {
        return multiplicadorPontos;
    }

    /**
     * Devolve o bónus de força aplicado às ameaças geradas nesta dificuldade.
     *
     * @return bónus de força
     */
    public int getBonusForca() {
        return bonusForca;
    }

    /**
     * Devolve o multiplicador aplicado ao dano das ameaças nesta dificuldade.
     *
     * @return multiplicador de dano
     */
    public double getMultiplicadorDano() {
        return multiplicadorDano;
    }

    /**
     * Devolve o bónus percentual adicionado à probabilidade base de ameaças.
     *
     * @return bónus percentual de ameaças
     */
    public int getBonusAmeacas() {
        return bonusAmeacas;
    }

    /**
     * Devolve o multiplicador aplicado aos preços da loja nesta dificuldade.
     *
     * @return multiplicador de preços
     */
    public double getMultiplicadorPrecos() {
        return multiplicadorPrecos;
    }

    /**
     * Devolve o nome da dificuldade para apresentação na interface.
     *
     * @return nome da dificuldade
     */
    @Override
    public String toString() {
        return nome;
    }
}