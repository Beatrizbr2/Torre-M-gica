package com.example.torremagica.modelo;

// Enumeração com os níveis de dificuldade e respetivos modificadores de jogo.
public enum Dificuldade {

    // Parâmetros de cada dificuldade (nome, vida inicial, vidas, pontos, força, dano, ameaças, preços).
    FACIL("Fácil", 100, 5, 1.0, 0, 0.9, 0, 0.7),
    MEDIO("Médio", 100, 4, 1.5, 0, 1.45, 6, 0.9),
    DIFICIL("Difícil", 100, 3, 2.0, 0, 1.75, 10, 1.1);

    private final String nome;
    private final int vidaInicial;
    private final int vidas;
    private final double multiplicadorPontos;
    private final int bonusForca;
    private final double multiplicadorDano;
    private final int bonusAmeacas;
    private final double multiplicadorPrecos;

    // Inicializa os parâmetros de configuração da dificuldade.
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

    // Devolve o nome da dificuldade.
    public String getNome() {
        return nome;
    }

    // Devolve a vida inicial do jogador.
    public int getVidaInicial() {
        return vidaInicial;
    }

    // Devolve o número inicial de vidas.
    public int getVidas() {
        return vidas;
    }

    // Devolve o multiplicador de pontuação.
    public double getMultiplicadorPontos() {
        return multiplicadorPontos;
    }

    // Devolve o bónus de força aplicado às ameaças.
    public int getBonusForca() {
        return bonusForca;
    }

    // Devolve o multiplicador de dano das ameaças.
    public double getMultiplicadorDano() {
        return multiplicadorDano;
    }

    // Devolve o bónus percentual de probabilidade de ameaças.
    public int getBonusAmeacas() {
        return bonusAmeacas;
    }

    // Devolve o multiplicador aplicado aos preços da loja.
    public double getMultiplicadorPrecos() {
        return multiplicadorPrecos;
    }

    // Devolve o nome para apresentação na interface.
    @Override
    public String toString() {
        return nome;
    }
}