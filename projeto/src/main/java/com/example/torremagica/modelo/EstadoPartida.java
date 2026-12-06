package com.example.torremagica.modelo;

/**
 * Enumeração que representa os estados possíveis ao longo do ciclo de vida de
 * uma partida na Torre Mágica, distinguindo fases ativas de jogabilidade e
 * acampamento dos estados terminais de vitória ou derrota.
 */
public enum EstadoPartida {
    /** Aguarda que o jogador retire ou revele a próxima carta do andar. */
    AGUARDA_CARTA,

    /** Aguarda que o jogador selecione uma opção numa carta com escolha prévia. */
    AGUARDA_ESCOLHA,

    /** Aguarda o lançamento do dado para resolver a carta ou ação atual. */
    AGUARDA_DADO,

    /** O jogador encontra-se num andar de acampamento, com acesso à loja. */
    NO_ACAMPAMENTO,

    /** Estado final atingido ao completar a subida da torre e vencer a partida. */
    VITORIA,

    /** Estado final atingido quando o jogador fica sem vidas restantes. */
    DERROTA;

    /**
     * Indica se a partida já atingiu um estado terminal ({@link #VITORIA} ou
     * {@link #DERROTA}).
     *
     * @return {@code true} se a partida estiver terminada, {@code false} caso contrário
     */
    public boolean isTerminada() {
        return this == VITORIA || this == DERROTA;
    }
}