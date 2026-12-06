package com.example.torremagica.modelo.cartas;

// Efeitos especiais e resultado devolvido após usar o portal
import com.example.torremagica.modelo.EfeitoEspecial;
import com.example.torremagica.modelo.ResultadoCarta;

/**
 * Representa uma carta mágica do tipo {@link TipoCarta#MAGIA} que transporta o
 * jogador entre andares consoante o resultado obtido no dado, podendo fazer
 * subir dois andares, subir um andar ou descer dois andares com
 * {@link EfeitoEspecial#PORTAL}.
 */
public class CartaPortal extends Carta {

    /**
     * Cria uma carta do Portal Mágico com nome e descrição predefinidos.
     */
    public CartaPortal() {
        super("Portal Mágico", "Um redemoinho de luz roxa. Para onde levará?");
    }

    /**
     * Calcula o deslocamento de andares, a pontuação e o sucesso em função do
     * valor obtido no dado, devolvendo o respetivo {@link ResultadoCarta}.
     *
     * @param valorDado valor resultante do lançamento do dado
     * @return instância de {@link ResultadoCarta} com o efeito de teletransporte
     */
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        if (valorDado >= 5) {
            return new ResultadoCarta(true, 40, 0, "O portal levou-te dois andares acima!", 2, EfeitoEspecial.PORTAL);
        }
        if (valorDado >= 3) {
            return new ResultadoCarta(true, 15, 0, "O portal levou-te ao andar seguinte.", 1, EfeitoEspecial.PORTAL);
        }
        return new ResultadoCarta(false, 0, 0, "O portal avariou e atirou-te dois andares abaixo!",
                -2, EfeitoEspecial.PORTAL);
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
     * Devolve um resumo dos efeitos de subida ou descida conforme a faixa do dado.
     *
     * @return texto formatado com os intervalos do dado e respetivos movimentos
     */
    @Override
    public String getDetalhes() {
        return "5-6: sobe 2   3-4: sobe 1   1-2: desce 2";
    }
}