package com.example.torremagica.modelo.cartas;

// Resultado devolvido após usar a poção
import com.example.torremagica.modelo.ResultadoCarta;

/**
 * Representa uma carta de poção do tipo {@link TipoCarta#POCAO} que recupera
 * pontos de vida do jogador proporcionalmente ao valor obtido no dado.
 */
public class CartaPocao extends Carta {

    // Quantidade de vida recuperada por cada ponto do dado.
    private final int curaPorPonto;

    /**
     * Cria uma nova carta de poção após validar a taxa de cura por ponto do dado.
     *
     * @param nome         nome da poção
     * @param descricao    descrição textual da poção
     * @param curaPorPonto quantidade de vida recuperada por cada ponto obtido no dado
     *                     (não pode ser negativa)
     * @throws IllegalArgumentException se {@code nome} for inválido ou {@code curaPorPonto}
     *                                  for negativo
     */
    public CartaPocao(String nome, String descricao, int curaPorPonto) {
        super(nome, descricao);
        if (curaPorPonto < 0) {
            throw new IllegalArgumentException("A cura não pode ser negativa.");
        }
        this.curaPorPonto = curaPorPonto;
    }

    /**
     * Calcula a cura total com base no valor do dado e devolve o respetivo
     * {@link ResultadoCarta}.
     *
     * @param valorDado valor resultante do lançamento do dado
     * @return instância de {@link ResultadoCarta} com a variação positiva de vida
     */
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        int cura = valorDado * curaPorPonto;
        return new ResultadoCarta(true, 0, cura,"Bebeste a " + getNome() + " e recuperaste até " + cura + " de vida.");
    }

    /**
     * Devolve o tipo desta carta ({@link TipoCarta#POCAO}).
     *
     * @return {@link TipoCarta#POCAO}
     */
    @Override
    public TipoCarta getTipo() {

        return TipoCarta.POCAO;
    }

    /**
     * Devolve um resumo da fórmula de cura da poção.
     *
     * @return texto formatado com a regra de cura por ponto do dado
     */
    @Override
    public String getDetalhes() {

        return "Cura: dado × " + curaPorPonto;
    }

    /**
     * Devolve a quantidade de vida recuperada por cada ponto do dado.
     *
     * @return cura por ponto do dado
     */
    public int getCuraPorPonto() {

        return curaPorPonto;
    }
}