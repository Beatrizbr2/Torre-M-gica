package com.example.torremagica.modelo;

// Exceção lançada quando não é possível comprar a poção
import com.example.torremagica.modelo.excecoes.CompraInvalidaException;

// Artigo da loja que recupera metade da vida máxima do jogador.
public class ArtigoPocao extends ArtigoLoja {

    // Custo base antes do ajuste pela dificuldade.
    public static final int PRECO_BASE = 400;

    // Cria o artigo da Poção Grande com nome e descrição fixos.
    public ArtigoPocao() {
        super("Poção Grande", "Recupera metade da vida máxima.");
    }

    // Calcula o preço ajustado pela dificuldade da partida.
    @Override
    public int getPreco(PartidaJogo partida) {
        return ajustar(PRECO_BASE, partida);
    }

    // Impede a compra se o jogador já estiver com a vida máxima.
    @Override
    public void validar(PartidaJogo partida) throws CompraInvalidaException {
        Jogador j = partida.getJogador();
        if (j.getVida() >= j.getVidaMaxima()) {
            throw new CompraInvalidaException("Já tens a vida cheia!");
        }
    }

    // Restaura metade da vida máxima, aplicando o bónus de cura do herói.
    @Override
    void aplicar(PartidaJogo partida) {
        Jogador j = partida.getJogador();
        j.ganharVida(partida.getJogador().getHeroi().ajustarCura(j.getVidaMaxima() / 2));
    }
}