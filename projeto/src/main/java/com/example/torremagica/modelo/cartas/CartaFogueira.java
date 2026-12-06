package com.example.torremagica.modelo.cartas;

// Resultado devolvido após escolher descansar ou treinar
import com.example.torremagica.modelo.ResultadoCarta;

/**
 * Representa uma carta de descanso do tipo {@link TipoCarta#DESCANSO} em que o
 * jogador escolhe entre descansar para recuperar vida ou treinar para ganhar pontos,
 * sendo o efeito calculado com base no valor do dado.
 */
public class CartaFogueira extends Carta implements CartaComEscolha {

    /** Identificador da opção de descansar para recuperar vida. */
    public static final int DESCANSAR = 0;

    /** Identificador da opção de treinar para ganhar pontos. */
    public static final int TREINAR = 1;

    // Guarda a opção escolhida (-1 indica que ainda não foi escolhida).
    private int escolha = -1;

    /**
     * Cria uma carta da Fogueira com nome e descrição predefinidos.
     */
    public CartaFogueira() {
        super("Fogueira", "Um sítio quente e seguro para recuperar forças.");
    }

    /**
     * Aplica o efeito correspondente à escolha feita pelo jogador ({@link #TREINAR}
     * ou {@link #DESCANSAR}) em função do valor obtido no dado.
     *
     * @param valorDado valor resultante do lançamento do dado
     * @return instância de {@link ResultadoCarta} com os pontos ou a cura calculados
     */
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        if (escolha == TREINAR) {
            int pontos = valorDado * 25;
            return new ResultadoCarta(true, pontos, 0, "Treinaste junto à fogueira e ganhaste " + pontos + " pontos base.");
        }
        int cura = 10 + valorDado * 4;
        return new ResultadoCarta(true, 0, cura, "Descansaste junto à fogueira e recuperaste até " + cura + " de vida.");
    }

    /**
     * Devolve a pergunta apresentada ao jogador para escolher entre descansar e treinar.
     *
     * @return texto da pergunta de escolha
     */
    @Override
    public String getPergunta() {
        return "Descansas para recuperar vida ou treinas para ganhar pontos?";
    }

    /**
     * Devolve as opções disponíveis para o jogador na fogueira.
     *
     * @return vetor com as opções de descansar ou treinar
     */
    @Override
    public String[] getOpcoes() {
        return new String[]{"Descansar (+vida)", "Treinar (+pontos)"};
    }

    /**
     * Regista e valida a opção escolhida pelo jogador.
     *
     * @param opcao opção selecionada ({@link #DESCANSAR} ou {@link #TREINAR})
     * @throws IllegalArgumentException se {@code opcao} não for válida
     */
    @Override
    public void escolher(int opcao) {
        if (opcao != DESCANSAR && opcao != TREINAR) {
            throw new IllegalArgumentException("Opção inválida: " + opcao);
        }
        escolha = opcao;
    }

    /**
     * Indica se o jogador já efetuou uma escolha nesta carta.
     *
     * @return {@code true} se a escolha já foi registada, {@code false} caso contrário
     */
    @Override
    public boolean isEscolhaFeita() {
        return escolha >= 0;
    }

    /**
     * Devolve o tipo desta carta ({@link TipoCarta#DESCANSO}).
     *
     * @return {@link TipoCarta#DESCANSO}
     */
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.DESCANSO;
    }

    /**
     * Devolve um resumo das fórmulas utilizadas para calcular a cura e os pontos.
     *
     * @return texto formatado com os detalhes de descanso e treino
     */
    @Override
    public String getDetalhes() {
        return "Descansar: 10 + dado × 4 vida\nTreinar: dado × 25 pontos";
    }
}