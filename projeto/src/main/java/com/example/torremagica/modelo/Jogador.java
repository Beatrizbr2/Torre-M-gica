package com.example.torremagica.modelo;

// Classe base do herói selecionado pelo jogador
import com.example.torremagica.modelo.herois.Heroi;

// Representa o estado do jogador numa partida (vida, vidas, herói, pontuação e carteira).
public class Jogador {

    // Limite máximo de caracteres para o nome do jogador.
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

    // Valida os parâmetros iniciais e cria o jogador com vida cheia e sem pontos.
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

    // Subtrai vida sem permitir valores negativos.
    public void perderVida(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }
        vida = Math.max(0, vida - quantidade);
    }

    // Recupera vida sem ultrapassar a vida máxima atual.
    public void ganharVida(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }
        vida = Math.min(vidaMaxima, vida + quantidade);
    }

    // Restaura a vida ao valor máximo.
    public void curarTudo() {
        vida = vidaMaxima;
    }

    // Soma pontos tanto à pontuação total como à carteira.
    public void adicionarPontos(int pontos) {
        if (pontos < 0) {
            throw new IllegalArgumentException("Os pontos não podem ser negativos.");
        }
        pontuacao += pontos;
        carteira += pontos;
    }

    // Deduz pontos da carteira mantendo a pontuação total inalterada.
    public void gastar(int pontos) {
        if (pontos < 0 || pontos > carteira) {
            throw new IllegalArgumentException("Não tens pontos suficientes.");
        }
        carteira -= pontos;
    }

    // Decrementa uma vida e reduz a carteira para metade.
    public void perderUmaVida() {
        vidas = Math.max(0, vidas - 1);
        carteira = carteira / 2;
    }

    // Adiciona uma vida extra.
    public void ganharUmaVida() {
        vidas++;
    }

    // Atualiza o herói e a vida máxima sem curar a vida já perdida.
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

    // Indica se o jogador ainda tem pontos de vida.
    public boolean estaVivo() {
        return vida > 0;
    }

    // Devolve o herói atual.
    public Heroi getHeroi() {
        return heroi;
    }

    // Devolve o nome do jogador.
    public String getNome() {
        return nome;
    }

    // Devolve a vida atual.
    public int getVida() {
        return vida;
    }

    // Devolve a vida máxima com o herói atual.
    public int getVidaMaxima() {
        return vidaMaxima;
    }

    // Devolve o número de vidas restantes.
    public int getVidas() {
        return vidas;
    }

    // Devolve a pontuação acumulada.
    public int getPontuacao() {
        return pontuacao;
    }

    // Devolve o saldo atual da carteira.
    public int getCarteira() {
        return carteira;
    }
}