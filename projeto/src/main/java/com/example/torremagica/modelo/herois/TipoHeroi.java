package com.example.torremagica.modelo.herois;

/**Enumeração que define os tipos de {@link Heroi} disponíveis na Torre Mágica.
 * O jogador inicia a partida como {@link #APRENDIZ} e pode adquirir heróis
 * superiores nas lojas dos acampamentos. Cada valor associa um preço base em
 * pontos e atua como fábrica concreta para instanciar o respetivo {@link Heroi}.
 */
public enum TipoHeroi {
    /** Herói inicial da partida, sem habilidade especial. */
    APRENDIZ(0),
    /** Herói da classe {@link Cavaleiro}, com bónus de vida máxima. */
    CAVALEIRO(800),
    /** Herói da classe {@link Arqueira}, com bónus de {@code +1} no dado contra monstros comuns. */
    ARQUEIRA(1800),
    /** Herói da classe {@link Mago}, com curas a dobrar e escudos mágicos. */
    MAGO(3000);

    private final int precoBase;

    /**Inicializa o tipo de herói com o seu preço base em pontos.
     *
     * @param precoBase preço base na loja antes da aplicação do multiplicador da dificuldade
     */
    TipoHeroi(int precoBase) {
        this.precoBase = precoBase;
    }

    /**Devolve o preço base do herói na loja, antes de aplicar o multiplicador da
     * dificuldade.
     *
     * @return preço base em pontos
     */
    public int getPrecoBase() {
        return precoBase;
    }

    /**Cria e devolve uma nova instância concreta de {@link Heroi} correspondente
     * a este tipo.
     *
     * @return nova instância de {@link Heroi} (por omissão, {@link Aprendiz})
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
