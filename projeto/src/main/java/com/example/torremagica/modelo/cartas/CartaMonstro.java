package com.example.torremagica.modelo.cartas;

// Efeitos especiais e resultado devolvido após lutar ou fugir
import com.example.torremagica.modelo.EfeitoEspecial;
import com.example.torremagica.modelo.ResultadoCarta;

/**
 * Representa uma carta de monstro do tipo {@link TipoCarta#MONSTRO} onde o
 * jogador escolhe previamente entre lutar ou tentar fugir antes do lançamento do
 * dado. A resolução delega nos métodos protegidos {@link #combater(int)} e
 * {@link #fugir(int)}, permitindo especialização em subclasses como {@link CartaChefe}.
 */
public class CartaMonstro extends Carta implements CartaComEscolha {

    //** Identificadores das ações possíveis perante o monstro.*/
    public static final int LUTAR = 0;
    /** Identificador da opção de tentar fugir para o andar inferior. */
    public static final int FUGIR = 1;

    // Atributos de combate e estado da escolha do jogador.
    private final int forca;
    private final int dano;
    private final int recompensa;
    private int escolha = -1;

    /**
     * Cria uma nova carta de monstro após validar a força, o dano e a recompensa.
     *
     * @param nome       nome do monstro
     * @param descricao  descrição textual do monstro
     * @param forca      valor mínimo no dado (entre 1 e 6) necessário para vencer o combate
     * @param dano       quantidade de vida perdida se o combate falhar
     * @param recompensa pontuação atribuída ao derrotar o monstro (não pode ser negativa)
     * @throws IllegalArgumentException se {@code nome} for inválido, {@code forca}
     *                                  estiver fora do intervalo [1, 6] ou {@code dano}
     *                                  ou {@code recompensa} forem negativos
     */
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

    /**
     * Encaminha a resolução do efeito para {@link #fugir(int)} ou {@link #combater(int)}
     * de acordo com a escolha efetuada pelo jogador (ou por omissão para combate).
     *
     * @param valorDado valor resultante do lançamento do dado
     * @return instância de {@link ResultadoCarta} com o desfecho da ação
     */
    @Override
    public final ResultadoCarta aplicarEfeito(int valorDado) {
        if (escolha == FUGIR) {
            return fugir(valorDado);
        }
        return combater(valorDado);
    }

    /**
     * Avalia o resultado do combate comparando {@code valorDado} com {@code forca}.
     *
     * @param valorDado valor obtido no dado
     * @return resultado de vitória com recompensa ou derrota com perda de vida
     */
    protected ResultadoCarta combater(int valorDado) {
        if (valorDado >= forca) {
            return new ResultadoCarta(true, recompensa, 0,
                    "Derrotaste o " + getNome() + "! (" + valorDado + " ≥ " + forca + ")");
        }
        return new ResultadoCarta(false, 0, -dano,
                "O " + getNome() + " atacou-te! (" + valorDado + " < " + forca + ") Perdeste " + dano + " de vida.");
    }

    /**
     * Resolve a tentativa de fuga para o andar anterior, aplicando metade do dano
     * (arredondada por defeito) apenas se o dado sair igual a {@code 1}.
     *
     * @param valorDado valor obtido no dado
     * @return resultado da fuga com deslocamento {@code -1} e {@link EfeitoEspecial#FUGA}
     */
    protected ResultadoCarta fugir(int valorDado) {
        if (valorDado >= 2) {
            return new ResultadoCarta(false, 0, 0, "Fugiste do " + getNome() + " sem um arranhão!",
                    -1, EfeitoEspecial.FUGA);
        }
        int metade = dano / 2;
        return new ResultadoCarta(false, 0, -metade, "Tentaste fugir, mas o " + getNome()
                + " apanhou-te! Perdeste " + metade + " de vida.", -1, EfeitoEspecial.FUGA);
    }

    /**
     * Devolve a pergunta apresentada ao jogador antes de lançar o dado.
     *
     * @return pergunta sobre lutar ou fugir
     */
    @Override
    public String getPergunta() {
        return "Lutas contra o " + getNome() + " ou foges para o andar de baixo?";
    }

    /**
     * Devolve as opções disponíveis para enfrentar ou evitar o monstro.
     *
     * @return vetor com as opções de lutar e fugir
     */
    @Override
    public String[] getOpcoes() {
        return new String[]{"⚔ Lutar", "🏃 Fugir"};
    }

    /**
     * Regista e valida a opção escolhida pelo jogador.
     *
     * @param opcao opção selecionada ({@link #LUTAR} ou {@link #FUGIR})
     * @throws IllegalArgumentException se {@code opcao} não for válida
     */
    @Override
    public void escolher(int opcao) {
        if (opcao != LUTAR && opcao != FUGIR) {
            throw new IllegalArgumentException("Opção inválida: " + opcao);
        }
        escolha = opcao;
    }

    /**
     * Indica se o jogador já efetuou uma escolha para esta carta.
     *
     * @return {@code true} se a escolha já foi registada, {@code false} caso contrário
     */
    @Override
    public boolean isEscolhaFeita() {
        return escolha >= 0;
    }

    /**
     * Devolve o tipo desta carta ({@link TipoCarta#MONSTRO}).
     *
     * @return {@link TipoCarta#MONSTRO}
     */
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.MONSTRO;
    }

    /**
     * Devolve um resumo com a força, o dano e a recompensa em pontos do monstro.
     *
     * @return texto formatado com os detalhes do monstro
     */
    @Override
    public String getDetalhes() {
        return "Força: " + forca + "   Dano: " + dano + "   Recompensa: " + recompensa;
    }

    /**
     * Devolve a força mínima no dado necessária para derrotar o monstro.
     *
     * @return força do monstro (entre 1 e 6)
     */
    public int getForca() {
        return forca;
    }

    /**
     * Devolve o dano base causado ao jogador quando o combate falha.
     *
     * @return dano do monstro
     */
    public int getDano() {
        return dano;
    }

    /**
     * Devolve a recompensa em pontos obtida ao derrotar o monstro.
     *
     * @return recompensa em pontos
     */
    public int getRecompensa() {
        return recompensa;
    }
}