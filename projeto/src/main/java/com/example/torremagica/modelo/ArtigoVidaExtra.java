package com.example.torremagica.modelo;

// Exceção lançada quando não é possível comprar mais vidas
import com.example.torremagica.modelo.excecoes.CompraInvalidaException;

/**
 * Representa um artigo da loja do acampamento que concede uma vida extra ao
 * jogador até ao limite de {@value #MAXIMO_VIDAS} vidas, com custo base
 * progressivo consoante o número de vidas já adquiridas na partida e ajustado
 * pela dificuldade.
 */
public class ArtigoVidaExtra extends ArtigoLoja {

    /** Custo base inicial antes de incrementos por compras anteriores e ajuste de dificuldade. */
    public static final int PRECO_BASE = 2000;
    /** Número máximo de vidas que o jogador pode possuir em simultâneo. */
    public static final int MAXIMO_VIDAS = 6;

    /**
     * Cria o artigo de Vida Extra com nome e descrição predefinidos.
     */
    public ArtigoVidaExtra() {
        super("Vida Extra", "Mais um coração: renasces mais uma vez.");
    }

    /**
     * Calcula o preço final da vida extra somando {@code 1000} pontos base por
     * cada vida já comprada na partida e aplicando o multiplicador da dificuldade.
     *
     * @param partida partida em curso
     * @return preço ajustado em pontos
     */
    @Override
    public int getPreco(PartidaJogo partida) {
        return ajustar(PRECO_BASE + partida.getVidasCompradas() * 1000, partida);
    }

    /**
     * Verifica se o jogador ainda pode adquirir mais vidas sem ultrapassar
     * {@value #MAXIMO_VIDAS}.
     *
     * @param partida partida em curso
     * @throws CompraInvalidaException se o jogador já tiver atingido ou ultrapassado
     *                                 o máximo de vidas permitido
     */
    @Override
    public void validar(PartidaJogo partida) throws CompraInvalidaException {
        if (partida.getJogador().getVidas() >= MAXIMO_VIDAS) {
            throw new CompraInvalidaException("Já tens o máximo de " + MAXIMO_VIDAS + " vidas.");
        }
    }

    /**
     * Regista a aquisição de uma vida extra na partida e incrementa o contador de
     * vidas do jogador.
     *
     * @param partida partida em curso
     */
    @Override
    void aplicar(PartidaJogo partida) {
        partida.registarVidaComprada();
        partida.getJogador().ganharUmaVida();
    }
}