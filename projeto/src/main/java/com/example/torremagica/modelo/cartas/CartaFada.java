package com.example.torremagica.modelo.cartas;

// Efeitos especiais e resultado devolvido após aplicar a bênção
import com.example.torremagica.modelo.EfeitoEspecial;
import com.example.torremagica.modelo.ResultadoCarta;

/**
 * Representa uma carta mágica do tipo {@link TipoCarta#MAGIA} que recompensa o
 * jogador com pontos dependentes do valor do dado, permite avançar um andar e
 * ativa o {@link EfeitoEspecial#BENCAO} por um número limitado de cartas seguintes.
 */
public class CartaFada extends Carta {

    /** Número de cartas seguintes em que a bênção permanece ativa. */
    public static final int DURACAO = 3;

    /**
     * Cria uma carta da Fada Madrinha com nome e descrição predefinidos.
     */
    public CartaFada() {
        super("Fada Madrinha", "Espalha pó mágico por onde passa.");
    }

    /**
     * Calcula os pontos obtidos com base no valor do dado, avança um andar e
     * devolve um {@link ResultadoCarta} com o efeito de {@link EfeitoEspecial#BENCAO}.
     *
     * @param valorDado valor resultante do lançamento do dado
     * @return resultado com sucesso, pontuação calculada, avanço e efeito de bênção
     */
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        return new ResultadoCarta(true, 20 + valorDado * 5, 0,
                "A fada abençoou-te: +1 no dado nas próximas " + DURACAO + " cartas!", 1, EfeitoEspecial.BENCAO);
    }

    /**
     * Devolve o tipo desta carta ({@link TipoCarta#MAGIA}).
     *
     * @return {@link TipoCarta#MAGIA}
     */
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.MAGIA;
    }

    /**
     * Devolve um resumo da duração e do bónus conferido pela bênção.
     *
     * @return texto formatado com os detalhes da bênção
     */
    @Override
    public String getDetalhes() {
        return "Bênção: +1 no dado (" + DURACAO + " cartas)";
    }
}