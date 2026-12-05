package com.example.torremagica.modelo.cartas;

// Enumeração com as categorias de cartas do jogo.
public enum TipoCarta {
    // Valores possíveis para o tipo de carta.
    MONSTRO("Monstro"),
    TESOURO("Tesouro"),
    ARMADILHA("Armadilha"),
    POCAO("Poção"),
    MAGIA("Magia"),
    ENIGMA("Enigma"),
    DESCANSO("Descanso");

    // Nome legível associado a cada tipo.
    private final String nome;

    // Guarda o nome de apresentação do tipo.
    TipoCarta(String nome) {
        this.nome = nome;
    }

    // Devolve o nome do tipo para mostrar na interface.
    public String getNome() {
        return nome;
    }
}