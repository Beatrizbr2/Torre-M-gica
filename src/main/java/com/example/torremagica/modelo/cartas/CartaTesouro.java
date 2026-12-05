package com.example.torremagica.modelo.cartas;

// Resultado devolvido após recolher o tesouro
import com.example.torremagica.modelo.ResultadoCarta;

// Carta de tesouro que concede pontos base mais bónus proporcional ao dado.
public class CartaTesouro extends Carta {

    // Multiplicador aplicado a cada ponto obtido no dado.
    public static final int PONTOS_POR_PONTO_DADO = 10;

    // Pontuação base do tesouro.
    private final int valorPontos;

    // Cria e valida o valor base do tesouro.
    public CartaTesouro(String nome, String descricao, int valorPontos) {
        super(nome, descricao);
        if (valorPontos < 0) {
            throw new IllegalArgumentException("O valor do tesouro não pode ser negativo.");
        }
        this.valorPontos = valorPontos;
    }

    // Calcula o total de pontos com base no valor do dado.
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        int pontos = valorPontos + valorDado * PONTOS_POR_PONTO_DADO;
        return new ResultadoCarta(true, pontos, 0,
                "Encontraste " + getNome() + "! Vale " + pontos + " pontos base.");
    }

    // Devolve o tipo da carta.
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.TESOURO;
    }

    // Resume a fórmula de pontuação do tesouro.
    @Override
    public String getDetalhes() {
        return "Valor: " + valorPontos + " + (dado × " + PONTOS_POR_PONTO_DADO + ")";
    }

    // Devolve o valor base do tesouro.
    public int getValorPontos() {
        return valorPontos;
    }
}