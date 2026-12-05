package com.example.torremagica.modelo.cartas;

// Resultado devolvido após resolver a armadilha
import com.example.torremagica.modelo.ResultadoCarta;

// Carta de armadilha que testa a fuga no dado.
public class CartaArmadilha extends Carta {

    // Recompensa em pontos ao escapar com sucesso.
    public static final int PONTOS_FUGA = 15;

    // Parâmetros de dificuldade e penalização da armadilha.
    private final int valorFuga;
    private final int dano;

    // Cria e valida os valores da armadilha.
    public CartaArmadilha(String nome, String descricao, int valorFuga, int dano) {
        super(nome, descricao);
        if (valorFuga < 1 || valorFuga > 6) {
            throw new IllegalArgumentException("O valor de fuga tem de estar entre 1 e 6.");
        }
        if (dano < 0) {
            throw new IllegalArgumentException("O dano não pode ser negativo.");
        }
        this.valorFuga = valorFuga;
        this.dano = dano;
    }

    // Avalia se o dado atinge o valor mínimo para escapar.
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        if (valorDado >= valorFuga) {
            return new ResultadoCarta(true, PONTOS_FUGA, 0,
                    "Escapaste da armadilha " + getNome() + "!");
        }
        return new ResultadoCarta(false, 0, -dano,
                "Caíste na armadilha " + getNome() + "! Perdeste " + dano + " de vida.");
    }

    // Devolve o tipo da carta.
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.ARMADILHA;
    }

    // Resume o valor de fuga e o dano da armadilha.
    @Override
    public String getDetalhes() {
        return "Fuga com: " + valorFuga + "+   Dano: " + dano;
    }

    // Devolve o valor mínimo necessário para escapar.
    public int getValorFuga() {
        return valorFuga;
    }

    // Devolve o dano causado ao falhar.
    public int getDano() {
        return dano;
    }
}