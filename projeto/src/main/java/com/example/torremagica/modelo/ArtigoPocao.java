package com.example.torremagica.modelo;

// Exceção lançada quando não é possível comprar a poção
import com.example.torremagica.modelo.excecoes.CompraInvalidaException;

/**
 * Representa um artigo da loja do acampamento que restaura metade da vida
 * máxima do jogador, aplicando eventuais modificadores de cura do herói atual
 * e ajustando o custo de acordo com a dificuldade da partida.
 */
public class ArtigoPocao extends ArtigoLoja {

    /** Custo base da poção antes da aplicação do multiplicador da dificuldade. */
    public static final int PRECO_BASE = 400;

    /**
     * Cria o artigo da Poção Grande com nome e descrição predefinidos.
     */
    public ArtigoPocao() {
        super("Poção Grande", "Recupera metade da vida máxima.");
    }

    /**
     * Calcula o preço final da poção na loja de acordo com a dificuldade da partida.
     *
     * @param partida partida em curso onde o artigo será adquirido
     * @return preço ajustado em pontos
     */
    @Override
    public int getPreco(PartidaJogo partida) {
        return ajustar(PRECO_BASE, partida);
    }

    /**
     * Verifica se o jogador pode comprar a poção, impedindo a compra caso já
     * tenha a vida no máximo.
     *
     * @param partida partida em curso
     * @throws CompraInvalidaException se a vida atual do jogador já for igual ou
     *                                 superior à vida máxima
     */
    @Override
    public void validar(PartidaJogo partida) throws CompraInvalidaException {
        Jogador j = partida.getJogador();
        if (j.getVida() >= j.getVidaMaxima()) {
            throw new CompraInvalidaException("Já tens a vida cheia!");
        }
    }

    /**
     * Aplica o efeito de cura correspondente a metade da vida máxima do jogador,
     * passando esse valor pelo ajuste de cura do herói ativo.
     *
     * @param partida partida em curso onde o efeito será aplicado
     */
    @Override
    void aplicar(PartidaJogo partida) {
        Jogador j = partida.getJogador();
        j.ganharVida(partida.getJogador().getHeroi().ajustarCura(j.getVidaMaxima() / 2));
    }
}