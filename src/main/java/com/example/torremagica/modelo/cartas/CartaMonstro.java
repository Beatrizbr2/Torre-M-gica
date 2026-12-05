package com.example.torremagica.modelo.cartas;

// Efeitos especiais e resultado devolvido após lutar ou fugir
import com.example.torremagica.modelo.EfeitoEspecial;
import com.example.torremagica.modelo.ResultadoCarta;

// Carta de monstro com escolha entre combater ou fugir antes de lançar o dado.
public class CartaMonstro extends Carta implements CartaComEscolha {

    // Identificadores das ações possíveis perante o monstro.
    public static final int LUTAR = 0;
    public static final int FUGIR = 1;

    // Atributos de combate e estado da escolha do jogador.
    private final int forca;
    private final int dano;
    private final int recompensa;
    private int escolha = -1;

    // Cria e valida os valores de força, dano e recompensa do monstro.
    public CartaMonstro(String nome, String descricao, int forca, int dano, int recompensa) {
        super(nome, descricao);
        if (forca < 1 || forca > 6) {
            throw new IllegalArgumentException("A força do monstro tem de estar entre 1 e 6.");
        }
        if (dano < 0 || recompensa < 0) {
            throw new IllegalArgumentException("Dano e recompensa não podem ser negativos.");
        }
        this.forca = forca;
        this.dano = dano;
        this.recompensa = recompensa;
    }

    // Encaminha a resolução para fuga ou combate conforme a opção escolhida.
    @Override
    public final ResultadoCarta aplicarEfeito(int valorDado) {
        if (escolha == FUGIR) {
            return fugir(valorDado);
        }
        return combater(valorDado);
    }

    // Avalia o combate comparando o dado com a força do monstro.
    protected ResultadoCarta combater(int valorDado) {
        if (valorDado >= forca) {
            return new ResultadoCarta(true, recompensa, 0,
                    "Derrotaste o " + getNome() + "! (" + valorDado + " ≥ " + forca + ")");
        }
        return new ResultadoCarta(false, 0, -dano,
                "O " + getNome() + " atacou-te! (" + valorDado + " < " + forca + ") Perdeste " + dano + " de vida.");
    }

    // Resolve a fuga com descida de andar e metade do dano apenas se sair 1.
    protected ResultadoCarta fugir(int valorDado) {
        if (valorDado >= 2) {
            return new ResultadoCarta(false, 0, 0, "Fugiste do " + getNome() + " sem um arranhão!",
                    -1, EfeitoEspecial.FUGA);
        }
        int metade = dano / 2;
        return new ResultadoCarta(false, 0, -metade, "Tentaste fugir, mas o " + getNome()
                + " apanhou-te! Perdeste " + metade + " de vida.", -1, EfeitoEspecial.FUGA);
    }

    // Devolve a pergunta de combate ou fuga.
    @Override
    public String getPergunta() {
        return "Lutas contra o " + getNome() + " ou foges para o andar de baixo?";
    }

    // Devolve as opções de lutar ou fugir.
    @Override
    public String[] getOpcoes() {
        return new String[]{"⚔ Lutar", "🏃 Fugir"};
    }

    // Valida e guarda a escolha do jogador.
    @Override
    public void escolher(int opcao) {
        if (opcao != LUTAR && opcao != FUGIR) {
            throw new IllegalArgumentException("Opção inválida: " + opcao);
        }
        escolha = opcao;
    }

    // Indica se já foi feita uma escolha válida.
    @Override
    public boolean isEscolhaFeita() {
        return escolha >= 0;
    }

    // Devolve o tipo da carta.
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.MONSTRO;
    }

    // Resume força, dano e recompensa da carta.
    @Override
    public String getDetalhes() {
        return "Força: " + forca + "   Dano: " + dano + "   Recompensa: " + recompensa;
    }

    // Devolve a força do monstro.
    public int getForca() {
        return forca;
    }

    // Devolve o dano causado ao falhar.
    public int getDano() {
        return dano;
    }

    // Devolve a recompensa em pontos.
    public int getRecompensa() {
        return recompensa;
    }
}