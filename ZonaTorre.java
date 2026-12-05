package com.example.torremagica.modelo;

// Enumeração das zonas da torre com modificadores progressivos de dificuldade e pontuação.
public enum ZonaTorre {

    // Zonas de 10 andares, do início na base até ao topo com o Dragão Ancião.
    MASMORRAS("Masmorras", 0, 1.0, 32, 1.0),
    BIBLIOTECA("Biblioteca Proibida", 0, 1.1, 35, 1.3),
    PONTE("Ponte do Troll", 0, 1.2, 38, 1.6),
    CRIPTA("Cripta Gelada", 1, 1.3, 41, 1.9),
    COVIL("Covil do Dragão", 1, 1.4, 44, 2.2);

    // Quantidade de andares que compõem cada zona.
    public static final int ANDARES_POR_ZONA = 10;

    private final String nome;
    private final int bonusForca;
    private final double multiplicadorDano;
    private final int percentagemAmeacas;
    private final double multiplicadorPontos;

    // Inicializa os atributos de equilíbrio de cada zona.
    ZonaTorre(String nome, int bonusForca, double multiplicadorDano, int percentagemAmeacas,
              double multiplicadorPontos) {
        this.nome = nome;
        this.bonusForca = bonusForca;
        this.multiplicadorDano = multiplicadorDano;
        this.percentagemAmeacas = percentagemAmeacas;
        this.multiplicadorPontos = multiplicadorPontos;
    }

    // Mapeia um número de andar para a respetiva zona e valida os limites da torre.
    public static ZonaTorre doAndar(int andar) {
        int indice = (andar - 1) / ANDARES_POR_ZONA;
        if (andar < 1 || indice >= values().length) {
            throw new IllegalArgumentException("Andar fora da torre: " + andar);
        }
        return values()[indice];
    }

    // Devolve o número ordinal da zona (começando em 1).
    public int getNumero() {
        return ordinal() + 1;
    }

    // Devolve o andar inicial da zona.
    public int getPrimeiroAndar() {
        return ordinal() * ANDARES_POR_ZONA + 1;
    }

    // Devolve o andar final da zona.
    public int getUltimoAndar() {
        return getPrimeiroAndar() + ANDARES_POR_ZONA - 1;
    }

    // Devolve o nome da zona.
    public String getNome() {
        return nome;
    }

    // Devolve a força extra adicionada às ameaças nesta zona.
    public int getBonusForca() {
        return bonusForca;
    }

    // Devolve o multiplicador de dano aplicado nesta zona.
    public double getMultiplicadorDano() {
        return multiplicadorDano;
    }

    // Devolve a probabilidade base de sair uma carta de ameaça.
    public int getPercentagemAmeacas() {
        return percentagemAmeacas;
    }

    // Devolve o multiplicador de pontos desta zona.
    public double getMultiplicadorPontos() {
        return multiplicadorPontos;
    }

    // Devolve o nome da zona para apresentação.
    @Override
    public String toString() {
        return nome;
    }
}