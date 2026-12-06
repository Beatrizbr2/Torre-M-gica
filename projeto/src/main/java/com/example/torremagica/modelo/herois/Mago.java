package com.example.torremagica.modelo.herois;

/**
 * Herói da classe {@link TipoHeroi#MAGO}, sábio e protegido por magia, que
 * duplica a eficácia das curas recebidas e dispõe de escudos mágicos capazes
 * de impedir a descida de andar numa jogada desfavorável (consumindo um escudo
 * de cada vez).
 */
public class Mago extends Heroi {

    /** Número de escudos mágicos no início da partida. */
    public static final int ESCUDOS_INICIAIS = 3;

    private int escudos = ESCUDOS_INICIAIS;

    /**
     * Devolve o nome do herói.
     *
     * @return {@code "Mago"}
     */
    @Override
    public String getNome() {
        return "Mago";
    }

    /**
     * Devolve a descrição da habilidade especial do mago.
     *
     * @return texto descritivo da duplicação de curas e dos escudos mágicos
     */
    @Override
    public String getHabilidade() {
        return "Magia: curas a dobrar e " + ESCUDOS_INICIAIS + " escudos que evitam descer de andar.";
    }

    /**
     * Devolve o tipo desta classe de herói ({@link TipoHeroi#MAGO}).
     *
     * @return {@link TipoHeroi#MAGO}
     */
    @Override
    public TipoHeroi getTipo() {
        return TipoHeroi.MAGO;
    }

    /**
     * Duplica a quantidade de vida recuperada pelo jogador.
     *
     * @param cura quantidade base de vida a recuperar
     * @return valor de cura multiplicado por {@code 2}
     */
    @Override
    public int ajustarCura(int cura) {
        return cura * 2;
    }

    /**
     * Consome um escudo mágico, se existirem escudos disponíveis, para impedir
     * que o jogador desça de andar.
     *
     * @return {@code true} se um escudo foi consumido para evitar a descida,
     *         {@code false} se não restarem escudos
     */
    @Override
    public boolean evitarDescida() {
        if (escudos > 0) {
            escudos--;
            return true;
        }
        return false;
    }

    /**
     * Devolve uma descrição do estado atual dos escudos mágicos do mago.
     *
     * @return texto com o número atual de escudos mágicos
     */
    @Override
    public String getEstado() {
        return "Escudos mágicos: " + escudos;
    }

    /**
     * Devolve o número de escudos mágicos que ainda restam.
     *
     * @return quantidade de escudos restantes
     */
    public int getEscudos() {
        return escudos;
    }
}
