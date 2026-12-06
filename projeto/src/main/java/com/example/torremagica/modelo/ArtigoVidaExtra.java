package com.example.torremagica.modelo;

// Exceção lançada quando não é possível comprar mais vidas
import com.example.torremagica.modelo.excecoes.CompraInvalidaException;

// Artigo da loja que concede uma vida extra ao jogador.
public class ArtigoVidaExtra extends ArtigoLoja {

    // Custo base inicial e limite máximo de vidas permitidas.
    public static final int PRECO_BASE = 2000;
    public static final int MAXIMO_VIDAS = 6;

    // Cria o artigo da Vida Extra com nome e descrição fixos.
    public ArtigoVidaExtra() {
        super("Vida Extra", "Mais um coração: renasces mais uma vez.");
    }

    // Calcula o preço aumentando 1000 pontos base por cada vida já comprada.
    @Override
    public int getPreco(PartidaJogo partida) {
        return ajustar(PRECO_BASE + partida.getVidasCompradas() * 1000, partida);
    }

    // Impede a compra se o jogador já atingiu o limite máximo de vidas.
    @Override
    public void validar(PartidaJogo partida) throws CompraInvalidaException {
        if (partida.getJogador().getVidas() >= MAXIMO_VIDAS) {
            throw new CompraInvalidaException("Já tens o máximo de " + MAXIMO_VIDAS + " vidas.");
        }
    }

    // Regista a compra e adiciona uma vida ao jogador.
    @Override
    void aplicar(PartidaJogo partida) {
        partida.registarVidaComprada();
        partida.getJogador().ganharUmaVida();
    }
}