package com.example.torremagica.modelo.cartas;

// Resultado devolvido após escolher descansar ou treinar
import com.example.torremagica.modelo.ResultadoCarta;

// Carta de descanso onde o jogador escolhe entre recuperar vida ou ganhar pontos.
public class CartaFogueira extends Carta implements CartaComEscolha {

    // Identificadores das opções disponíveis na fogueira.
    public static final int DESCANSAR = 0;
    public static final int TREINAR = 1;

    // Guarda a opção escolhida (-1 indica que ainda não foi escolhida).
    private int escolha = -1;

    // Cria a carta da Fogueira com nome e descrição fixos.
    public CartaFogueira() {
        super("Fogueira", "Um sítio quente e seguro para recuperar forças.");
    }

    // Aplica o efeito de treino ou descanso com base na escolha e no dado.
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        if (escolha == TREINAR) {
            int pontos = valorDado * 25;
            return new ResultadoCarta(true, pontos, 0, "Treinaste junto à fogueira e ganhaste " + pontos + " pontos base.");
        }
        int cura = 10 + valorDado * 4;
        return new ResultadoCarta(true, 0, cura, "Descansaste junto à fogueira e recuperaste até " + cura + " de vida.");
    }

    // Devolve a pergunta apresentada ao jogador.
    @Override
    public String getPergunta() {
        return "Descansas para recuperar vida ou treinas para ganhar pontos?";
    }

    // Devolve as opções de descanso ou treino.
    @Override
    public String[] getOpcoes() {
        return new String[]{"Descansar (+vida)", "Treinar (+pontos)"};
    }

    // Valida e guarda a escolha feita pelo jogador.
    @Override
    public void escolher(int opcao) {
        if (opcao != DESCANSAR && opcao != TREINAR) {
            throw new IllegalArgumentException("Opção inválida: " + opcao);
        }
        escolha = opcao;
    }

    // Indica se o jogador já escolheu uma opção.
    @Override
    public boolean isEscolhaFeita() {
        return escolha >= 0;
    }

    // Devolve o tipo da carta.
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.DESCANSO;
    }

    // Resume as fórmulas de cura e de pontuação.
    @Override
    public String getDetalhes() {
        return "Descansar: 10 + dado × 4 vida\nTreinar: dado × 25 pontos";
    }
}