package com.example.torremagica.modelo.herois;

import com.example.torremagica.modelo.cartas.Carta;

/**
 * Personagem escolhida pelo jogador. Cada herói tem uma habilidade especial,
 * implementada redefinindo um ou mais destes métodos (polimorfismo):
 * <ul>
 *   <li>{@link #calcularVidaInicial(int)} – vida no início da partida;</li>
 *   <li>{@link #ajustarDado(int, Carta)} – bónus no dado contra certas cartas;</li>
 *   <li>{@link #ajustarCura(int)} – quanto recupera com poções e descanso;</li>
 *   <li>{@link #evitarDescida()} – se consegue evitar descer de andar.</li>
 * </ul>
 * A partida chama estes métodos sem saber qual é o herói concreto.
 */
public abstract class Heroi {

    /** @return o nome da personagem */
    public abstract String getNome();

    /** @return descrição curta da habilidade especial */
    public abstract String getHabilidade();

    /** @return o tipo de herói (usado para escolher o desenho) */
    public abstract TipoHeroi getTipo();

    /**
     * Calcula a vida inicial a partir da vida base da dificuldade.
     *
     * @param vidaBase vida definida pela dificuldade
     * @return a vida inicial deste herói
     */
    public int calcularVidaInicial(int vidaBase) {
        return vidaBase;
    }

    /**
     * Ajusta o valor do dado conforme a carta que está a enfrentar.
     *
     * @param valorDado valor obtido no dado
     * @param carta     carta a resolver
     * @return o valor que conta para a carta
     */
    public int ajustarDado(int valorDado, Carta carta) {
        return valorDado;
    }

    /**
     * Ajusta a vida recuperada (poções, fogueira).
     *
     * @param cura vida que a carta dá
     * @return a vida que o herói recupera
     */
    public int ajustarCura(int cura) {
        return cura;
    }

    /**
     * Pergunta ao herói se consegue evitar descer de andar desta vez.
     *
     * @return {@code true} se o herói fica no mesmo andar em vez de descer
     */
    public boolean evitarDescida() {
        return false;
    }

    /** @return informação extra sobre o estado do herói (vazio se não houver) */
    public String getEstado() {
        return "";
    }

    @Override
    public String toString() {
        return getNome();
    }
}
