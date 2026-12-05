package com.example.torremagica.modelo;

// Enumeração dos estados possíveis durante o ciclo de uma partida.
public enum EstadoPartida {
    // Fases de jogabilidade e acampamento.
    AGUARDA_CARTA,
    AGUARDA_ESCOLHA,
    AGUARDA_DADO,
    NO_ACAMPAMENTO,
    // Estados finais da partida.
    VITORIA,
    DERROTA;

    // Indica se a partida chegou a um estado final.
    public boolean isTerminada() {
        return this == VITORIA || this == DERROTA;
    }
}