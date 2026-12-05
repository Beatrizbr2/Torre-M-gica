package com.example.torremagica.modelo.cartas;

// Interface para cartas que exigem escolha do jogador antes de lançar o dado.
public interface CartaComEscolha {

    // Devolve a pergunta apresentada ao jogador.
    String getPergunta();

    // Devolve as opções disponíveis para escolha.
    String[] getOpcoes();

    // Guarda a opção escolhida pelo jogador.
    void escolher(int opcao);

    // Indica se o jogador já selecionou uma opção.
    boolean isEscolhaFeita();

    // Indica se a carta exige escolha antes de rolar o dado.
    default boolean precisaDeEscolha() {
        return true;
    }
}