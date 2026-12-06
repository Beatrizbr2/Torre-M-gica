package com.example.torremagica.modelo;

// Classe base das cartas do jogo
import com.example.torremagica.modelo.cartas.Carta;

/**
 * Objeto imutável que resume o desfecho completo de uma jogada após o
 * lançamento do dado, reunindo a {@link Carta} resolvida, os valores bruto e
 * efetivo do dado, o {@link ResultadoCarta} base, os impactos na pontuação,
 * vida e posição na torre, bem como indicadores de eventos especiais para
 * atualização da interface.
 */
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

    /**
     * Cria um resumo completo com todos os dados apurados durante a resolução
     * da jogada.
     *
     * @param carta               carta que foi resolvida na jogada
     * @param valorDado           valor bruto sorteado no dado antes de modificadores
     * @param valorEfetivo        valor final do dado após ajustes do herói, bênção e limites
     * @param resultadoCarta      resultado base devolvido pela aplicação do efeito da carta
     * @param pontosGanhos        pontuação final adicionada ao jogador após multiplicadores
     * @param variacaoVida        variação efetiva de vida aplicada ao jogador (positiva ou negativa)
     * @param andarAntes          número do andar onde o jogador se encontrava antes da jogada
     * @param andarDepois         número do andar onde o jogador ficou após o movimento ou renascimento
     * @param protegidoPeloHeroi {@code true} se a habilidade do herói impediu uma descida de andar
     * @param renasceu            {@code true} se o jogador morreu e renasceu nesta jogada
     * @param chegouAcampamento   {@code true} se a jogada terminou num andar de acampamento
     */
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

    /**
     * Devolve a carta que foi resolvida nesta jogada.
     *
     * @return carta jogada
     */
    public Carta getCarta() {
        return carta;
    }

    /**
     * Devolve o valor bruto obtido no lançamento do dado, antes de modificadores.
     *
     * @return valor bruto do dado
     */
    public int getValorDado() {
        return valorDado;
    }

    /**
     * Devolve o valor efetivo do dado utilizado para aplicar o efeito da carta,
     * já com ajustes do herói e bênção ativa.
     *
     * @return valor efetivo do dado
     */
    public int getValorEfetivo() {
        return valorEfetivo;
    }

    /**
     * Devolve o objeto {@link ResultadoCarta} produzido pela carta resolvida.
     *
     * @return resultado base da carta
     */
    public ResultadoCarta getResultadoCarta() {
        return resultadoCarta;
    }

    /**
     * Devolve a quantidade de pontos finais somados na jogada.
     *
     * @return pontos ganhos
     */
    public int getPontosGanhos() {
        return pontosGanhos;
    }

    /**
     * Devolve a variação real de pontos de vida sofrida pelo jogador (positiva
     * para cura, negativa para dano, {@code 0} se sem alteração).
     *
     * @return variação efetiva de vida
     */
    public int getVariacaoVida() {
        return variacaoVida;
    }

    /**
     * Devolve o andar inicial do jogador antes da movimentação da jogada.
     *
     * @return andar anterior à jogada
     */
    public int getAndarAntes() {
        return andarAntes;
    }

    /**
     * Devolve o andar final do jogador após a movimentação ou eventual
     * renascimento.
     *
     * @return andar posterior à jogada
     */
    public int getAndarDepois() {
        return andarDepois;
    }

    /**
     * Indica se a habilidade do herói evitou que o jogador descesse de andar.
     *
     * @return {@code true} se o herói bloqueou a descida, {@code false} caso contrário
     */
    public boolean isProtegidoPeloHeroi() {
        return protegidoPeloHeroi;
    }

    /**
     * Indica se o jogador terminou a jogada num andar superior ao inicial.
     *
     * @return {@code true} se {@code andarDepois > andarAntes}, {@code false} caso contrário
     */
    public boolean subiu() {
        return andarDepois > andarAntes;
    }

    /**
     * Indica se o jogador terminou a jogada num andar inferior ao inicial.
     *
     * @return {@code true} se {@code andarDepois < andarAntes}, {@code false} caso contrário
     */
    public boolean desceu() {
        return andarDepois < andarAntes;
    }

    /**
     * Devolve a mensagem descritiva associada ao {@link ResultadoCarta} da jogada.
     *
     * @return mensagem do resultado da carta
     */
    public String getMensagem() {
        return resultadoCarta.getMensagem();
    }

    /**
     * Indica se o jogador perdeu todos os pontos de vida e renasceu nesta jogada.
     *
     * @return {@code true} se houve renascimento, {@code false} caso contrário
     */
    public boolean isRenasceu() {
        return renasceu;
    }

    /**
     * Indica se a jogada terminou num andar de acampamento com loja disponível.
     *
     * @return {@code true} se chegou a um acampamento, {@code false} caso contrário
     */
    public boolean isChegouAcampamento() {
        return chegouAcampamento;
    }
}