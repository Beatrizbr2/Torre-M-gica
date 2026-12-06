package com.example.torremagica.modelo;

// Classe base do herói selecionado pelo jogador
import com.example.torremagica.modelo.herois.Heroi;

/**
 * Representa o estado do jogador numa partida da Torre Mágica, reunindo
 * identidade, {@link Heroi} ativo, pontos de vida atuais e máximos, vidas
 * restantes, pontuação acumulada e saldo da carteira para compras na loja.
 */
public class Jogador {

    /** Número máximo de caracteres permitido para o nome do jogador. */
    public static final int TAMANHO_MAXIMO_NOME = 20;

    private final String nome;
    private final int vidaBase;
    private Heroi heroi;
    private int vidaMaxima;
    private int vida;
    private int vidas;
    // Pontuação acumulada (nunca diminui) e carteira (saldo disponível na loja).
    private int pontuacao;
    private int carteira;

    /**
     * Valida os parâmetros iniciais e cria um novo jogador com vida máxima
     * calculada pelo herói, pontuação e carteira a zero.
     *
     * @param nome     nome do jogador (não pode ser nulo, vazio ou exceder
     *                 {@value #TAMANHO_MAXIMO_NOME} caracteres após {@code trim()})
     * @param heroi    herói inicial escolhido (não pode ser {@code null})
     * @param vidaBase vida base definida pela dificuldade (deve ser positiva)
     * @param vidas    número inicial de vidas (deve ser positivo)
     * @throws IllegalArgumentException se algum parâmetro for inválido ou nulo
     */
    public Jogador(String nome, Heroi heroi, int vidaBase, int vidas) {
        if (heroi == null) {
            throw new IllegalArgumentException("Falta o herói do jogador.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Escreve o teu nome para começar.");
        }
        if (nome.trim().length() > TAMANHO_MAXIMO_NOME) {
            throw new IllegalArgumentException("O nome pode ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres.");
        }
        if (vidaBase <= 0 || vidas <= 0) {
            throw new IllegalArgumentException("A vida e o número de vidas têm de ser positivos.");
        }
        this.nome = nome.trim();
        this.vidaBase = vidaBase;
        this.heroi = heroi;
        this.vidaMaxima = heroi.calcularVidaInicial(vidaBase);
        this.vida = vidaMaxima;
        this.vidas = vidas;
        this.pontuacao = 0;
        this.carteira = 0;
    }

    /**
     * Subtrai {@code quantidade} aos pontos de vida atuais, limitando o valor
     * mínimo a {@code 0}.
     *
     * @param quantidade pontos de vida a perder (não pode ser negativa)
     * @throws IllegalArgumentException se {@code quantidade} for negativa
     */
    public void perderVida(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }
        vida = Math.max(0, vida - quantidade);
    }

    /**
     * Recupera {@code quantidade} pontos de vida sem ultrapassar {@code vidaMaxima}.
     *
     * @param quantidade pontos de vida a recuperar (não pode ser negativa)
     * @throws IllegalArgumentException se {@code quantidade} for negativa
     */
    public void ganharVida(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }
        vida = Math.min(vidaMaxima, vida + quantidade);
    }

    /**
     * Restaura os pontos de vida atuais para o valor de {@code vidaMaxima}.
     */
    public void curarTudo() {
        vida = vidaMaxima;
    }

    /**
     * Adiciona {@code pontos} à pontuação total acumulada e ao saldo da carteira.
     *
     * @param pontos quantidade de pontos a somar (não pode ser negativa)
     * @throws IllegalArgumentException se {@code pontos} for negativo
     */
    public void adicionarPontos(int pontos) {
        if (pontos < 0) {
            throw new IllegalArgumentException("Os pontos não podem ser negativos.");
        }
        pontuacao += pontos;
        carteira += pontos;
    }

    /**
     * Deduz {@code pontos} da carteira sem alterar a pontuação total acumulada.
     *
     * @param pontos quantidade de pontos a gastar (deve estar entre {@code 0} e
     *               o saldo atual da carteira)
     * @throws IllegalArgumentException se {@code pontos} for negativo ou superior
     *                                  ao saldo disponível
     */
    public void gastar(int pontos) {
        if (pontos < 0 || pontos > carteira) {
            throw new IllegalArgumentException("Não tens pontos suficientes.");
        }
        carteira -= pontos;
    }

    /**
     * Decrementa uma vida (até ao mínimo de {@code 0}) e reduz o saldo da
     * carteira para metade (divisão inteira por {@code 2}).
     */
    public void perderUmaVida() {
        vidas = Math.max(0, vidas - 1);
        carteira = carteira / 2;
    }

    /**
     * Incrementa em uma unidade o número de vidas restantes do jogador.
     */
    public void ganharUmaVida() {
        vidas++;
    }

    /**
     * Substitui o herói atual e recalcula a vida máxima a partir de {@code vidaBase},
     * preservando a diferença de vida já perdida para evitar abusos de cura e
     * garantindo pelo menos {@code 1} ponto de vida.
     *
     * @param novo novo herói a atribuir ao jogador (não pode ser {@code null})
     * @throws IllegalArgumentException se {@code novo} for {@code null}
     */
    public void trocarHeroi(Heroi novo) {
        if (novo == null) {
            throw new IllegalArgumentException("Falta o herói.");
        }
        // Mantém o dano já sofrido para evitar exploração de cura ao alternar heróis.
        int vidaEmFalta = vidaMaxima - vida;
        heroi = novo;
        vidaMaxima = novo.calcularVidaInicial(vidaBase);
        vida = Math.max(1, vidaMaxima - vidaEmFalta);
    }

    /**
     * Indica se o jogador possui pontos de vida positivos.
     *
     * @return {@code true} se {@code vida > 0}, {@code false} caso contrário
     */
    public boolean estaVivo() {
        return vida > 0;
    }

    /**
     * Devolve o herói atualmente selecionado pelo jogador.
     *
     * @return herói atual
     */
    public Heroi getHeroi() {
        return heroi;
    }

    /**
     * Devolve o nome do jogador.
     *
     * @return nome do jogador
     */
    public String getNome() {
        return nome;
    }

    /**
     * Devolve os pontos de vida atuais do jogador.
     *
     * @return vida atual
     */
    public int getVida() {
        return vida;
    }

    /**
     * Devolve a vida máxima atual do jogador, já com o ajuste do herói.
     *
     * @return vida máxima atual
     */
    public int getVidaMaxima() {
        return vidaMaxima;
    }

    /**
     * Devolve o número de vidas restantes do jogador.
     *
     * @return número de vidas
     */
    public int getVidas() {
        return vidas;
    }

    /**
     * Devolve a pontuação total acumulada na partida.
     *
     * @return pontuação acumulada
     */
    public int getPontuacao() {
        return pontuacao;
    }

    /**
     * Devolve o saldo disponível na carteira para compras na loja.
     *
     * @return saldo da carteira
     */
    public int getCarteira() {
        return carteira;
    }
}