package com.example.torremagica.modelo.cartas;

// Efeitos especiais e resultado devolvido após resolver o enigma
import com.example.torremagica.modelo.EfeitoEspecial;
import com.example.torremagica.modelo.ResultadoCarta;

/**
 * Representa uma carta de enigma do tipo {@link TipoCarta#ENIGMA} onde o jogador
 * escolhe previamente se o dado sairá alto (4 a 6) ou baixo (1 a 3). Acertar
 * concede pontuação e ativa {@link EfeitoEspecial#ENIGMA_RESOLVIDO} com avanço de
 * andar; errar causa dano direto na vida.
 */
public class CartaEsfinge extends Carta implements CartaComEscolha {

    /** Identificador da opção de aposta em valor alto no dado (4 a 6). */
    public static final int ALTO = 0;

    /** Identificador da opção de aposta em valor baixo no dado (1 a 3). */
    public static final int BAIXO = 1;

    /** Pontos atribuídos quando o jogador acerta no enigma da Esfinge. */
    public static final int PONTOS_ENIGMA = 150;

    // Guarda a opção escolhida (-1 significa que ainda não respondeu).
    private int escolha = -1;

    /**
     * Cria uma carta da Esfinge com nome e descrição predefinidos.
     */
    public CartaEsfinge() {
        super("Esfinge", "Guardiã dos enigmas. Só deixa passar quem acerta.");
    }

    /**
     * Avalia se o valor obtido no dado corresponde à aposta feita pelo jogador e
     * devolve o respetivo {@link ResultadoCarta}.
     *
     * @param valorDado valor resultante do lançamento do dado
     * @return resultado da resolução do enigma (sucesso com pontos e avanço ou falha com dano)
     * @throws IllegalStateException se o método for invocado antes de o jogador escolher uma opção
     */
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        if (!isEscolhaFeita()) {
            throw new IllegalStateException("O jogador ainda não respondeu à Esfinge.");
        }
        boolean saiuAlto = valorDado >= 4;
        boolean acertou = (escolha == ALTO) == saiuAlto;
        if (acertou) {
            return new ResultadoCarta(true, PONTOS_ENIGMA, 0, "Acertaste no enigma da Esfinge! (saiu " + valorDado + ")",
                    1, EfeitoEspecial.ENIGMA_RESOLVIDO);
        }
        return new ResultadoCarta(false, 0, -10, "Erraste o enigma (saiu " + valorDado + ")! A Esfinge atacou-te.");
    }

    /**
     * Devolve a pergunta apresentada ao jogador para resolver o enigma.
     *
     * @return pergunta sobre o resultado alto ou baixo do dado
     */
    @Override
    public String getPergunta() {
        return "A Esfinge pergunta: o dado vai dar um número alto ou baixo?";
    }

    /**
     * Devolve as opções disponíveis para responder ao enigma.
     *
     * @return vetor com as opções de aposta alta e baixa
     */
    @Override
    public String[] getOpcoes() {
        return new String[]{"Alto (4 a 6)", "Baixo (1 a 3)"};
    }

    /**
     * Regista a opção escolhida pelo jogador após validar o índice fornecido.
     *
     * @param opcao opção escolhida ({@link #ALTO} ou {@link #BAIXO})
     * @throws IllegalArgumentException se {@code opcao} não corresponder a uma opção válida
     */
    @Override
    public void escolher(int opcao) {
        if (opcao != ALTO && opcao != BAIXO) {
            throw new IllegalArgumentException("Opção inválida: " + opcao);
        }
        escolha = opcao;
    }

    /**
     * Indica se o jogador já selecionou uma opção para o enigma.
     *
     * @return {@code true} se a escolha já foi registada, {@code false} caso contrário
     */
    @Override
    public boolean isEscolhaFeita() {
        return escolha >= 0;
    }

    /**
     * Devolve o tipo desta carta ({@link TipoCarta#ENIGMA}).
     *
     * @return {@link TipoCarta#ENIGMA}
     */
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.ENIGMA;
    }

    /**
     * Devolve um resumo da recompensa em pontos e da penalização de vida do enigma.
     *
     * @return texto formatado com os detalhes da carta
     */
    @Override
    public String getDetalhes() {
        return "Acertar: +" + PONTOS_ENIGMA + " pontos   Errar: -10 vida";
    }
}