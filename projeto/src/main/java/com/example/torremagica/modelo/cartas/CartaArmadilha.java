package com.example.torremagica.modelo.cartas;

// Resultado devolvido após resolver a armadilha
import com.example.torremagica.modelo.ResultadoCarta;

/**
 * Representa uma carta do tipo {@link TipoCarta#ARMADILHA} que testa a capacidade
 * do jogador de escapar através do lançamento do dado. Se o valor obtido for igual
 * ou superior a {@code valorFuga}, o jogador escapa e ganha pontos; caso contrário,
 * sofre dano na vida.
 */
public class CartaArmadilha extends Carta {

    /** Pontos atribuídos quando o jogador consegue escapar da armadilha. */
    public static final int PONTOS_FUGA = 15;

    // Parâmetros de dificuldade e penalização da armadilha.
    private final int valorFuga;
    private final int dano;

    /**
     * Cria uma nova carta de armadilha após validar os limites de fuga e dano.
     *
     * @param nome      nome da armadilha
     * @param descricao descrição textual da armadilha
     * @param valorFuga valor mínimo no dado (entre 1 e 6) necessário para escapar
     * @param dano      quantidade de vida perdida ao falhar a fuga (não pode ser negativa)
     * @throws IllegalArgumentException se {@code nome} for inválido, {@code valorFuga}
     *                                  estiver fora do intervalo [1, 6] ou {@code dano}
     *                                  for negativo
     */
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

    /**
     * Avalia o lançamento do dado face a {@code valorFuga} e devolve o resultado
     * correspondente (fuga com pontuação ou queda com perda de vida).
     *
     * @param valorDado valor obtido no dado
     * @return instância de {@link ResultadoCarta} com o desfecho da armadilha
     */
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        if (valorDado >= valorFuga) {
            return new ResultadoCarta(true, PONTOS_FUGA, 0,
                    "Escapaste da armadilha " + getNome() + "!");
        }
        return new ResultadoCarta(false, 0, -dano,
                "Caíste na armadilha " + getNome() + "! Perdeste " + dano + " de vida.");
    }

    /**
     * Devolve o tipo desta carta ({@link TipoCarta#ARMADILHA}).
     *
     * @return {@link TipoCarta#ARMADILHA}
     */
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.ARMADILHA;
    }

    /**
     * Devolve uma síntese dos parâmetros da armadilha (valor de fuga e dano).
     *
     * @return texto formatado com o valor de fuga e o dano
     */
    @Override
    public String getDetalhes() {
        return "Fuga com: " + valorFuga + "+   Dano: " + dano;
    }

    /**
     * Devolve o valor mínimo no dado necessário para escapar da armadilha.
     *
     * @return valor de fuga (entre 1 e 6)
     */
    public int getValorFuga() {
        return valorFuga;
    }

    /**
     * Devolve o dano aplicado à vida do jogador quando a fuga falha.
     *
     * @return dano da armadilha
     */
    public int getDano() {
        return dano;
    }
}