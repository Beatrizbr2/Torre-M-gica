package com.example.torremagica.modelo;

/**
 * Enumeração que representa as diferentes zonas da Torre Mágica, cada uma
 * composta por {@value #ANDARES_POR_ZONA} andares e associada a modificadores
 * progressivos de força, dano, probabilidade de ameaças e pontuação.
 */
public enum ZonaTorre {

    // Zonas de 10 andares, do início na base até ao topo com o Dragão Ancião.
    /** Primeira zona da torre, na base da subida. */
    MASMORRAS("Masmorras", 0, 1.0, 32, 1.0),

    /** Segunda zona da torre, com maior multiplicador de pontos e ameaças. */
    BIBLIOTECA("Biblioteca Proibida", 0, 1.1, 35, 1.3),

    /** Terceira zona da torre, onde se situa o encontro do Troll da Ponte. */
    PONTE("Ponte do Troll", 0, 1.2, 38, 1.6),

    /** Quarta zona da torre, com aumento de força nas ameaças e dano superior. */
    CRIPTA("Cripta Gelada", 1, 1.3, 41, 1.9),

    /** Última zona da torre, que conduz ao topo e ao Dragão Ancião. */
    COVIL("Covil do Dragão", 1, 1.4, 44, 2.2);

    /** Quantidade de andares que compõem cada zona da torre. */
    public static final int ANDARES_POR_ZONA = 10;

    private final String nome;
    private final int bonusForca;
    private final double multiplicadorDano;
    private final int percentagemAmeacas;
    private final double multiplicadorPontos;

    /**
     * Inicializa uma zona da torre com os respetivos parâmetros de equilíbrio.
     *
     * @param nome              nome legível da zona
     * @param bonusForca        bónus de força adicionado às ameaças desta zona
     * @param multiplicadorDano fator multiplicativo aplicado ao dano das ameaças
     * @param percentagemAmeacas probabilidade base (em percentagem) de sortear uma ameaça
     * @param multiplicadorPontos fator multiplicativo aplicado à pontuação obtida
     */
    ZonaTorre(String nome, int bonusForca, double multiplicadorDano, int percentagemAmeacas,
              double multiplicadorPontos) {
        this.nome = nome;
        this.bonusForca = bonusForca;
        this.multiplicadorDano = multiplicadorDano;
        this.percentagemAmeacas = percentagemAmeacas;
        this.multiplicadorPontos = multiplicadorPontos;
    }

    /**
     * Determina a {@link ZonaTorre} correspondente ao número de andar indicado.
     *
     * @param andar número do andar na torre (a partir de {@code 1})
     * @return zona correspondente ao andar
     * @throws IllegalArgumentException se {@code andar} for menor que {@code 1} ou
     *                                  estiver fora do intervalo válido da torre
     */
    public static ZonaTorre doAndar(int andar) {
        int indice = (andar - 1) / ANDARES_POR_ZONA;
        if (andar < 1 || indice >= values().length) {
            throw new IllegalArgumentException("Andar fora da torre: " + andar);
        }
        return values()[indice];
    }

    /**
     * Devolve o número de ordem da zona, começando em {@code 1}.
     *
     * @return número da zona (de {@code 1} até ao total de zonas)
     */
    public int getNumero() {
        return ordinal() + 1;
    }

    /**
     * Devolve o primeiro andar pertencente a esta zona.
     *
     * @return número do andar inicial da zona
     */
    public int getPrimeiroAndar() {
        return ordinal() * ANDARES_POR_ZONA + 1;
    }

    /**
     * Devolve o último andar pertencente a esta zona.
     *
     * @return número do andar final da zona
     */
    public int getUltimoAndar() {
        return getPrimeiroAndar() + ANDARES_POR_ZONA - 1;
    }

    /**
     * Devolve o nome da zona.
     *
     * @return nome da zona
     */
    public String getNome() {
        return nome;
    }

    /**
     * Devolve a força extra adicionada às ameaças nesta zona.
     *
     * @return bónus de força da zona
     */
    public int getBonusForca() {
        return bonusForca;
    }

    /**
     * Devolve o multiplicador de dano aplicado às ameaças nesta zona.
     *
     * @return multiplicador de dano
     */
    public double getMultiplicadorDano() {
        return multiplicadorDano;
    }

    /**
     * Devolve a probabilidade base (em percentagem) de sair uma carta de ameaça.
     *
     * @return percentagem base de ameaças
     */
    public int getPercentagemAmeacas() {
        return percentagemAmeacas;
    }

    /**
     * Devolve o multiplicador de pontuação aplicado nesta zona.
     *
     * @return multiplicador de pontos
     */
    public double getMultiplicadorPontos() {
        return multiplicadorPontos;
    }

    /**
     * Devolve o nome da zona para apresentação na interface.
     *
     * @return nome da zona
     */
    @Override
    public String toString() {
        return nome;
    }
}