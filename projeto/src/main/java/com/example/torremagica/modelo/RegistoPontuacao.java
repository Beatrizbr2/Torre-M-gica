package com.example.torremagica.modelo;

// Representa um registo do ranking ordenável por pontuação e andar máximo.
public class RegistoPontuacao implements Comparable<RegistoPontuacao> {

    // Campos guardados de cada partida concluída ou terminada.
    private final String nome;
    private final String heroi;
    private final String dificuldade;
    private final int andarMaximo;
    private final int pontos;

    // Inicializa o registo sanitizando os campos de texto para persistência.
    public RegistoPontuacao(String nome, String heroi, String dificuldade, int andarMaximo, int pontos) {
        this.nome = limpar(nome);
        this.heroi = limpar(heroi);
        this.dificuldade = limpar(dificuldade);
        this.andarMaximo = andarMaximo;
        this.pontos = pontos;
    }

    // Substitui ";" por "," para preservar o delimitador de colunas no ficheiro.
    private static String limpar(String texto) {
        if (texto == null) {
            return "-";
        }
        return texto.replace(";", ",").trim();
    }

    // Ordena de forma decrescente por pontos; em empate, prioriza o maior andar máximo.
    @Override
    public int compareTo(RegistoPontuacao outro) {
        if (this.pontos != outro.pontos) {
            return outro.pontos - this.pontos;
        }
        return outro.andarMaximo - this.andarMaximo;
    }

    // Formata o registo numa linha separada por ponto e vírgula.
    public String paraLinha() {
        return nome + ";" + heroi + ";" + dificuldade + ";" + andarMaximo + ";" + pontos;
    }

    // Converte e valida uma linha de texto num objeto RegistoPontuacao.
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

    // Devolve o nome do jogador.
    public String getNome() {
        return nome;
    }

    // Devolve o nome do herói utilizado.
    public String getHeroi() {
        return heroi;
    }

    // Devolve o nome da dificuldade.
    public String getDificuldade() {
        return dificuldade;
    }

    // Devolve a pontuação obtida.
    public int getPontos() {
        return pontos;
    }

    // Devolve o andar mais alto alcançado.
    public int getAndarMaximo() {
        return andarMaximo;
    }
}