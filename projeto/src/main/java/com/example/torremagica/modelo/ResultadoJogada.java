package com.example.torremagica.modelo;

// Classe base das cartas do jogo
import com.example.torremagica.modelo.cartas.Carta;

// Resumo imutável de uma jogada completa enviado à interface para atualização visual.
public class ResultadoJogada {

    // Dados da carta, valores do dado e resultado base aplicado.
    private final Carta carta;
    private final int valorDado;
    private final int valorEfetivo;
    private final ResultadoCarta resultadoCarta;
    // Impacto na pontuação, vida, posição e eventos especiais da jogada.
    private final int pontosGanhos;
    private final int variacaoVida;
    private final int andarAntes;
    private final int andarDepois;
    private final boolean protegidoPeloHeroi;
    private final boolean renasceu;
    private final boolean chegouAcampamento;

    // Guarda todos os detalhes apurados na resolução da jogada.
    public ResultadoJogada(Carta carta, int valorDado, int valorEfetivo, ResultadoCarta resultadoCarta,
                           int pontosGanhos, int variacaoVida, int andarAntes, int andarDepois,
                           boolean protegidoPeloHeroi,
                           boolean renasceu, boolean chegouAcampamento) {
        this.carta = carta;
        this.valorDado = valorDado;
        this.valorEfetivo = valorEfetivo;
        this.resultadoCarta = resultadoCarta;
        this.pontosGanhos = pontosGanhos;
        this.variacaoVida = variacaoVida;
        this.andarAntes = andarAntes;
        this.andarDepois = andarDepois;
        this.protegidoPeloHeroi = protegidoPeloHeroi;
        this.renasceu = renasceu;
        this.chegouAcampamento = chegouAcampamento;
    }

    // Devolve a carta resolvida.
    public Carta getCarta() {
        return carta;
    }

    // Devolve o valor bruto obtido no dado.
    public int getValorDado() {
        return valorDado;
    }

    // Devolve o valor final do dado após modificadores e bênção.
    public int getValorEfetivo() {
        return valorEfetivo;
    }

    // Devolve o objeto com o efeito base da carta.
    public ResultadoCarta getResultadoCarta() {
        return resultadoCarta;
    }

    // Devolve os pontos finais somados na jogada.
    public int getPontosGanhos() {
        return pontosGanhos;
    }

    // Devolve a variação real de vida (positiva ou negativa).
    public int getVariacaoVida() {
        return variacaoVida;
    }

    // Devolve o andar inicial antes do movimento.
    public int getAndarAntes() {
        return andarAntes;
    }

    // Devolve o andar final após o movimento ou renascimento.
    public int getAndarDepois() {
        return andarDepois;
    }

    // Indica se o herói bloqueou uma descida de andar.
    public boolean isProtegidoPeloHeroi() {
        return protegidoPeloHeroi;
    }

    // Indica se o jogador terminou num andar superior.
    public boolean subiu() {
        return andarDepois > andarAntes;
    }

    // Indica se o jogador terminou num andar inferior.
    public boolean desceu() {
        return andarDepois < andarAntes;
    }

    // Devolve a mensagem de resultado da carta.
    public String getMensagem() {
        return resultadoCarta.getMensagem();
    }

    // Indica se houve morte com renascimento nesta jogada.
    public boolean isRenasceu() {
        return renasceu;
    }

    // Indica se a jogada terminou num acampamento com loja disponível.
    public boolean isChegouAcampamento() {
        return chegouAcampamento;
    }
}