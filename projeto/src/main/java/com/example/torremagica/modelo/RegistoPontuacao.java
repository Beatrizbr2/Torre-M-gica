package com.example.torremagica.modelo;

/**
 * Representa uma entrada do ranking da Torre Mágica, ordenável de forma
 * decrescente por pontuação e, em caso de empate, por maior andar máximo
 * alcançado. Suporta serialização e validação a partir de linhas separadas por
 * ponto e vírgula ({@code ;}).
 */
public class RegistoPontuacao implements Comparable<RegistoPontuacao> {

    // Campos guardados de cada partida concluída ou terminada.
    private final String nome;
    private final String heroi;
    private final String dificuldade;
    private final int andarMaximo;
    private final int pontos;

    /**
     * Cria um registo de pontuação sanitizando os campos textuais para
     * preservação do formato de persistência.
     *
     * @param nome        nome do jogador
     * @param heroi       nome ou tipo do herói utilizado
     * @param dificuldade nome da dificuldade da partida
     * @param andarMaximo andar mais alto alcançado
     * @param pontos      pontuação final obtida
     */
    public RegistoPontuacao(String nome, String heroi, String dificuldade, int andarMaximo, int pontos) {
        this.nome = limpar(nome);
        this.heroi = limpar(heroi);
        this.dificuldade = limpar(dificuldade);
        this.andarMaximo = andarMaximo;
        this.pontos = pontos;
    }

    /**
     * Substitui ocorrências de {@code ;} por {@code ,} e remove espaços nas
     * extremidades para não quebrar o separador de campos na linha persistida;
     * devolve {@code "-"} se o texto for {@code null}.
     *
     * @param texto cadeia de caracteres a limpar
     * @return texto sanitizado ou {@code "-"} quando nulo
     */
    private static String limpar(String texto) {
        if (texto == null) {
            return "-";
        }
        return texto.replace(";", ",").trim();
    }

    /**
     * Compara este registo com outro ordenando primeiro por maior pontuação
     * ({@code pontos} decrescente) e, em caso de igualdade, por maior andar
     * máximo ({@code andarMaximo} decrescente).
     *
     * @param outro outro registo de pontuação com o qual comparar
     * @return valor negativo, zero ou positivo conforme a ordem de classificação
     */
    @Override
    public int compareTo(RegistoPontuacao outro) {
        if (this.pontos != outro.pontos) {
            return outro.pontos - this.pontos;
        }
        return outro.andarMaximo - this.andarMaximo;
    }

    /**
     * Formata o registo numa linha de texto separada por {@code ;} para
     * armazenamento em ficheiro.
     *
     * @return linha serializada com nome, herói, dificuldade, andar máximo e pontos
     */
    public String paraLinha() {
        return nome + ";" + heroi + ";" + dificuldade + ";" + andarMaximo + ";" + pontos;
    }

    /**
     * Converte e valida uma linha formatada com {@code ;} num objeto
     * {@link RegistoPontuacao}.
     *
     * @param linha linha de texto no formato {@code nome;heroi;dificuldade;andarMaximo;pontos}
     * @return instância válida de {@link RegistoPontuacao}
     * @throws IllegalArgumentException se a linha não tiver exatamente {@code 5}
     *                                  campos, se os valores numéricos forem
     *                                  inválidos ou se {@code pontos} for negativo
     *                                  ou {@code andarMaximo} for menor que {@code 1}
     */
    public static RegistoPontuacao deLinha(String linha) {
        String[] partes = linha.split(";");
        if (partes.length != 5) {
            throw new IllegalArgumentException("Linha inválida: " + linha);
        }
        int andar = Integer.parseInt(partes[3].trim());
        int pontos = Integer.parseInt(partes[4].trim());
        if (pontos < 0 || andar < 1) {
            throw new IllegalArgumentException("Valores inválidos: " + linha);
        }
        return new RegistoPontuacao(partes[0], partes[1], partes[2], andar, pontos);
    }

    /**
     * Devolve o nome do jogador associado ao registo.
     *
     * @return nome do jogador
     */
    public String getNome() {
        return nome;
    }

    /**
     * Devolve o nome do herói utilizado na partida.
     *
     * @return nome do herói
     */
    public String getHeroi() {
        return heroi;
    }

    /**
     * Devolve o nome da dificuldade em que a partida foi jogada.
     *
     * @return nome da dificuldade
     */
    public String getDificuldade() {
        return dificuldade;
    }

    /**
     * Devolve a pontuação obtida na partida.
     *
     * @return pontuação final
     */
    public int getPontos() {
        return pontos;
    }

    /**
     * Devolve o andar mais elevado alcançado durante a partida.
     *
     * @return andar máximo alcançado
     */
    public int getAndarMaximo() {
        return andarMaximo;
    }
}