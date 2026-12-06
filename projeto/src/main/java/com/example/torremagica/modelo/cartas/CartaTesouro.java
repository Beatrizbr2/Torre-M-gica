package com.example.torremagica.modelo.cartas;

// Resultado devolvido após recolher o tesouro
import com.example.torremagica.modelo.ResultadoCarta;

/**
 * Representa uma carta de tesouro do tipo {@link TipoCarta#TESOURO} que atribui
 * ao jogador uma pontuação base somada a um bónus proporcional ao valor obtido
 * no lançamento do dado.
 */
public class CartaTesouro extends Carta {

    /** Multiplicador aplicado ao valor obtido no dado para calcular o bónus de pontos. */
    public static final int PONTOS_POR_PONTO_DADO = 10;

    // Pontuação base do tesouro.
    private final int valorPontos;

    /**
     * Cria uma nova carta de tesouro após validar que o valor base não é negativo.
     *
     * @param nome        nome do tesouro
     * @param descricao   descrição textual do tesouro
     * @param valorPontos pontuação base do tesouro (não pode ser negativa)
     * @throws IllegalArgumentException se {@code nome} for inválido ou {@code valorPontos}
     *                                  for negativo
     */
    public CartaTesouro(String nome, String descricao, int valorPontos) {
        super(nome, descricao);
        if (valorPontos < 0) {
            throw new IllegalArgumentException("O valor do tesouro não pode ser negativo.");
        }
        this.valorPontos = valorPontos;
    }

    /**
     * Calcula a pontuação total obtida (valor base mais bónus pelo dado) e devolve
     * o respetivo {@link ResultadoCarta}.
     *
     * @param valorDado valor resultante do lançamento do dado
     * @return instância de {@link ResultadoCarta} com a pontuação calculada
     */
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        int pontos = valorPontos + valorDado * PONTOS_POR_PONTO_DADO;
        return new ResultadoCarta(true, pontos, 0,
                "Encontraste " + getNome() + "! Vale " + pontos + " pontos base.");
    }

    /**
     * Devolve o tipo desta carta ({@link TipoCarta#TESOURO}).
     *
     * @return {@link TipoCarta#TESOURO}
     */
    @Override
    public TipoCarta getTipo() {

        return TipoCarta.TESOURO;
    }

    /**
     * Devolve um resumo da fórmula utilizada para calcular os pontos do tesouro.
     *
     * @return texto formatado com o valor base e o multiplicador do dado
     */
    @Override
    public String getDetalhes() {

        return "Valor: " + valorPontos + " + (dado × " + PONTOS_POR_PONTO_DADO + ")";
    }

    /**
     * Devolve a pontuação base da carta de tesouro.
     *
     * @return valor base em pontos
     */
    public int getValorPontos() {
        return valorPontos;
    }
}