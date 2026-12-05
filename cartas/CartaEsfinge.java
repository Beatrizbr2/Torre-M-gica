package com.example.torremagica.modelo.cartas;

// Efeitos especiais e resultado devolvido após resolver o enigma
import com.example.torremagica.modelo.EfeitoEspecial;
import com.example.torremagica.modelo.ResultadoCarta;

// Carta de enigma onde o jogador aposta se o dado sai alto ou baixo.
public class CartaEsfinge extends Carta implements CartaComEscolha {

    // Identificadores das opções e recompensa do enigma.
    public static final int ALTO = 0;
    public static final int BAIXO = 1;
    public static final int PONTOS_ENIGMA = 150;

    // Guarda a opção escolhida (-1 significa que ainda não respondeu).
    private int escolha = -1;

    // Cria a carta da Esfinge com nome e descrição fixos.
    public CartaEsfinge() {
        super("Esfinge", "Guardiã dos enigmas. Só deixa passar quem acerta.");
    }

    // Verifica se o dado corresponde à escolha feita e devolve o resultado.
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        if (!isEscolhaFeita()) {
            throw new IllegalStateException("O jogador ainda não respondeu à Esfinge.");
        }
        boolean saiuAlto = valorDado >= 4;
        boolean acertou = (escolha == ALTO) == saiuAlto;
        if (acertou) {
            return new ResultadoCarta(true, PONTOS_ENIGMA, 0, "Acertaste no enigma da Esfinge! (saiu " + valorDado + ")",
                    1, EfeitoEspecial.ENIGMA_RESOLVIDO);
        }
        return new ResultadoCarta(false, 0, -10, "Erraste o enigma (saiu " + valorDado + ")! A Esfinge atacou-te.");
    }

    // Devolve a pergunta do enigma.
    @Override
    public String getPergunta() {
        return "A Esfinge pergunta: o dado vai dar um número alto ou baixo?";
    }

    // Devolve as duas apostas possíveis.
    @Override
    public String[] getOpcoes() {
        return new String[]{"Alto (4 a 6)", "Baixo (1 a 3)"};
    }

    // Valida e guarda a opção escolhida pelo jogador.
    @Override
    public void escolher(int opcao) {
        if (opcao != ALTO && opcao != BAIXO) {
            throw new IllegalArgumentException("Opção inválida: " + opcao);
        }
        escolha = opcao;
    }

    // Indica se já existe uma escolha válida registada.
    @Override
    public boolean isEscolhaFeita() {
        return escolha >= 0;
    }

    // Devolve o tipo da carta.
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.ENIGMA;
    }

    // Devolve os ganhos e penalizações do enigma.
    @Override
    public String getDetalhes() {
        return "Acertar: +" + PONTOS_ENIGMA + " pontos   Errar: -10 vida";
    }
}