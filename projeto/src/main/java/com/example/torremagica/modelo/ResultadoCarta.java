package com.example.torremagica.modelo;

/**
 * Objeto imutável que representa o resultado da aplicação do efeito de uma
 * carta, encapsulando o indicador de sucesso, os pontos base, a variação de
 * vida, a mensagem descritiva, o deslocamento em andares e um eventual
 * {@link EfeitoEspecial}.
 */
public class ResultadoCarta {

    // Indicadores de sucesso, pontuação, vida, mensagem, movimento e efeito extra.
    private final boolean sucesso;
    private final int pontos;
    private final int variacaoVida;
    private final String mensagem;
    private final int movimento;
    private final EfeitoEspecial efeito;

    /**
     * Cria um resultado padrão sem efeito especial ({@link EfeitoEspecial#NENHUM}),
     * definindo o movimento de andares como {@code +1} em caso de sucesso ou
     * {@code -1} em caso de falha.
     *
     * @param sucesso      indica se a resolução da carta foi bem-sucedida
     * @param pontos       pontuação base atribuída pela carta
     * @param variacaoVida variação de vida (positiva para cura, negativa para dano)
     * @param mensagem     mensagem descritiva do ocorrido
     */
    public ResultadoCarta(boolean sucesso, int pontos, int variacaoVida, String mensagem) {
        this(sucesso, pontos, variacaoVida, mensagem, movimentoNormal(sucesso), EfeitoEspecial.NENHUM);
    }

    /**
     * Calcula o deslocamento padrão em andares com base no sucesso da jogada.
     *
     * @param sucesso indica se a jogada foi bem-sucedida
     * @return {@code 1} se {@code sucesso} for {@code true}, ou {@code -1} caso contrário
     */
    private static int movimentoNormal(boolean sucesso) {
        if (sucesso) {
            return 1;
        }
        return -1;
    }

    /**
     * Cria um resultado completo com deslocamento em andares e efeito especial
     * explícitos, normalizando um efeito {@code null} para {@link EfeitoEspecial#NENHUM}.
     *
     * @param sucesso      indica se a resolução da carta foi bem-sucedida
     * @param pontos       pontuação base atribuída pela carta
     * @param variacaoVida variação de vida (positiva para cura, negativa para dano)
     * @param mensagem     mensagem descritiva do ocorrido
     * @param movimento    deslocamento em andares (positivo sobe, negativo desce, {@code 0} mantém)
     * @param efeito       efeito especial associado ao resultado (se {@code null}, assume {@link EfeitoEspecial#NENHUM})
     */
    public ResultadoCarta(boolean sucesso, int pontos, int variacaoVida, String mensagem,
                          int movimento, EfeitoEspecial efeito) {
        this.sucesso = sucesso;
        this.pontos = pontos;
        this.variacaoVida = variacaoVida;
        this.mensagem = mensagem;
        this.movimento = movimento;
        if (efeito == null) {
            this.efeito = EfeitoEspecial.NENHUM;
        } else {
            this.efeito = efeito;
        }
    }

    /**
     * Devolve o deslocamento em andares provocado pelo resultado (positivo para
     * subir, negativo para descer e {@code 0} para permanecer no mesmo andar).
     *
     * @return deslocamento em andares
     */
    public int getMovimento() {
        return movimento;
    }

    /**
     * Devolve o efeito especial associado a este resultado.
     *
     * @return {@link EfeitoEspecial} correspondente (nunca {@code null})
     */
    public EfeitoEspecial getEfeito() {
        return efeito;
    }

    /**
     * Indica se a resolução da carta foi bem-sucedida.
     *
     * @return {@code true} se foi bem-sucedida, {@code false} caso contrário
     */
    public boolean isSucesso() {
        return sucesso;
    }

    /**
     * Devolve os pontos base obtidos com esta carta.
     *
     * @return pontuação base
     */
    public int getPontos() {
        return pontos;
    }

    /**
     * Devolve a variação de pontos de vida (positiva para recuperação, negativa
     * para perda de vida).
     *
     * @return variação de vida
     */
    public int getVariacaoVida() {
        return variacaoVida;
    }

    /**
     * Devolve a mensagem descritiva do acontecimento.
     *
     * @return texto descritivo do resultado
     */
    public String getMensagem() {
        return mensagem;
    }
}