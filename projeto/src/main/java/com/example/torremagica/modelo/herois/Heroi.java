package com.example.torremagica.modelo.herois;

import com.example.torremagica.modelo.cartas.Carta;

/**
 * Classe base abstrata que representa a personagem escolhida pelo jogador.
 * Cada herói define a sua identidade e pode especializar comportamentos de forma
 * polimórfica através da redefinição de métodos de gancho (hook methods):
 * <ul>
 *   <li>{@link #calcularVidaInicial(int)} – vida no início da partida;</li>
 *   <li>{@link #ajustarDado(int, Carta)} – bónus ou ajuste no dado contra certas cartas;</li>
 *   <li>{@link #ajustarCura(int)} – quantidade de vida recuperada com poções e descanso;</li>
 *   <li>{@link #evitarDescida()} – capacidade de evitar descer de andar.</li>
 * </ul>
 * A partida invoca estes métodos através da referência abstrata {@code Heroi} sem
 * depender da subclasse concreta.
 */
public abstract class Heroi {

    /**
     * Devolve o nome da personagem.
     *
     * @return nome do herói
     */
    public abstract String getNome();

    /**
     * Devolve uma descrição curta da habilidade especial do herói.
     *
     * @return descrição da habilidade especial
     */
    public abstract String getHabilidade();

    /**
     * Devolve o tipo de herói associado a esta classe (utilizado, por exemplo,
     * para selecionar a representação visual correspondente).
     *
     * @return {@link TipoHeroi} do herói
     */
    public abstract TipoHeroi getTipo();

    /**
     * Calcula a vida inicial a partir da vida base definida pela dificuldade.
     * Por omissão, devolve a própria {@code vidaBase}.
     *
     * @param vidaBase vida inicial definida pela dificuldade escolhida
     * @return vida inicial calculada para este herói
     */
    public int calcularVidaInicial(int vidaBase) {
        return vidaBase;
    }

    /**
     * Ajusta o valor obtido no dado conforme a carta em resolução. Por omissão,
     * devolve {@code valorDado} sem alterações.
     *
     * @param valorDado valor resultante do lançamento do dado
     * @param carta     carta atualmente a ser resolvida
     * @return valor efetivo do dado a considerar na jogada
     */
    public int ajustarDado(int valorDado, Carta carta) {
        return valorDado;
    }

    /**
     * Ajusta a quantidade de vida recuperada em ações de cura (como poções ou
     * fogueira). Por omissão, devolve o valor {@code cura} original.
     *
     * @param cura quantidade de vida base a recuperar
     * @return quantidade final de vida recuperada pelo herói
     */
    public int ajustarCura(int cura) {
        return cura;
    }

    /**
     * Indica se o herói consegue impedir uma descida de andar numa jogada que
     * faria recuar. Por omissão, devolve {@code false}.
     *
     * @return {@code true} se evitar descer de andar, {@code false} caso contrário
     */
    public boolean evitarDescida() {
        return false;
    }

    /**
     * Devolve informação textual adicional sobre o estado atual do herói, ou uma
     * string vazia caso não exista estado ativo a assinalar.
     *
     * @return descrição do estado atual do herói
     */
    public String getEstado() {
        return "";
    }

    /**
     * Devolve a representação textual do herói, correspondente ao seu nome.
     *
     * @return nome do herói
     */
    @Override
    public String toString() {
        return getNome();
    }
}
