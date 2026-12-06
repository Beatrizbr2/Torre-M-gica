package com.example.torremagica.modelo.cartas;

/**
 * Interface implementada por cartas que permitem ou exigem uma decisão do jogador
 * antes da resolução do efeito através do lançamento do dado.
 */
public interface CartaComEscolha {

    /**
     * Devolve a pergunta apresentada ao jogador para selecionar uma opção.
     *
     * @return texto da pergunta de escolha
     */
    String getPergunta();

    /**
     * Devolve o vetor de opções disponíveis para o jogador escolher.
     *
     * @return vetor com os textos das opções
     */
    String[] getOpcoes();

    /**
     * Regista a opção escolhida pelo jogador com base no índice indicado.
     *
     * @param opcao índice da opção selecionada
     */
    void escolher(int opcao);

    /**
     * Indica se o jogador já efetuou uma escolha válida para esta carta.
     *
     * @return {@code true} se a escolha já foi realizada, {@code false} caso contrário
     */
    boolean isEscolhaFeita();

    /**
     * Indica se esta carta requer que o jogador faça uma escolha antes de lançar
     * o dado. Por omissão devolve {@code true}, podendo ser redefinido em implementações
     * onde a escolha seja opcional ou dispensável em certos contextos.
     *
     * @return {@code true} se exigir escolha prévia, {@code false} caso contrário
     */
    default boolean precisaDeEscolha() {
        return true;
    }
}