package com.example.torremagica.modelo.cartas;

// Resultado devolvido após usar a poção
import com.example.torremagica.modelo.ResultadoCarta;

// Carta de poção que recupera vida com base no valor do dado.
public class CartaPocao extends Carta {

    // Quantidade de vida recuperada por cada ponto do dado.
    private final int curaPorPonto;

    // Cria e valida a taxa de cura da poção.
    public CartaPocao(String nome, String descricao, int curaPorPonto) {
        super(nome, descricao);
        if (curaPorPonto < 0) {
            throw new IllegalArgumentException("A cura não pode ser negativa.");
        }
        this.curaPorPonto = curaPorPonto;
    }

    // Calcula a cura total a partir do dado e devolve o resultado.
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        int cura = valorDado * curaPorPonto;
        return new ResultadoCarta(true, 0, cura,
                "Bebeste a " + getNome() + " e recuperaste até " + cura + " de vida.");
    }

    // Devolve o tipo da carta.
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.POCAO;
    }

    // Resume a fórmula de cura da poção.
    @Override
    public String getDetalhes() {
        return "Cura: dado × " + curaPorPonto;
    }

    // Devolve a cura por ponto do dado.
    public int getCuraPorPonto() {
        return curaPorPonto;
    }
}