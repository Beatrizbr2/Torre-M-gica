package com.example.torremagica.modelo;

// Exceção de leitura/gravação do ranking
import com.example.torremagica.modelo.excecoes.PontuacaoException;

// Manipulação de ficheiros, codificação e coleções
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Gere o top de pontuações e a persistência em ficheiro de texto.
public class GestorPontuacao {

    // Nome padrão do ficheiro e limite de registos no ranking.
    public static final String FICHEIRO_POR_OMISSAO = "ranking_torre.txt";
    public static final int TAMANHO_RANKING = 5;

    private final Path ficheiro;
    private final List<RegistoPontuacao> ranking = new ArrayList<>();

    // Cria o gestor usando o ficheiro padrão na pasta atual.
    public GestorPontuacao() {
        this(Paths.get(FICHEIRO_POR_OMISSAO));
    }

    // Cria o gestor apontando para um caminho específico.
    public GestorPontuacao(Path ficheiro) {
        this.ficheiro = ficheiro;
    }

    // Carrega e ordena os registos existentes no ficheiro.
    public void carregar() throws PontuacaoException {
        ranking.clear();
        if (!Files.exists(ficheiro)) {
            return;
        }
        try {
            for (String linha : Files.readAllLines(ficheiro, StandardCharsets.UTF_8)) {
                if (!linha.isBlank()) {
                    ranking.add(RegistoPontuacao.deLinha(linha));
                }
            }
        } catch (IOException e) {
            throw new PontuacaoException("Não foi possível ler o ficheiro do ranking.", e);
        } catch (IllegalArgumentException e) {
            ranking.clear();
            throw new PontuacaoException("O ficheiro do ranking tem dados inválidos.", e);
        }
        Collections.sort(ranking);
        cortar();
    }

    // Insere uma nova pontuação, atualiza o top e grava se entrar no ranking.
    public int registarPontuacao(String nome, String heroi, String dificuldade, int andarMaximo, int pontos)
            throws PontuacaoException {
        RegistoPontuacao novo = new RegistoPontuacao(nome, heroi, dificuldade, andarMaximo, pontos);
        ranking.add(novo);
        Collections.sort(ranking);
        cortar();
        int posicao = ranking.indexOf(novo) + 1;
        // Só reescreve o ficheiro quando o registo fica no top.
        if (posicao > 0) {
            guardar();
        }
        return posicao;
    }

    // Remove excedentes além do tamanho máximo do ranking.
    private void cortar() {
        while (ranking.size() > TAMANHO_RANKING) {
            ranking.remove(ranking.size() - 1);
        }
    }

    // Escreve todas as linhas do ranking atual no ficheiro.
    private void guardar() throws PontuacaoException {
        List<String> linhas = new ArrayList<>();
        for (RegistoPontuacao r : ranking) {
            linhas.add(r.paraLinha());
        }
        try {
            Files.write(ficheiro, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PontuacaoException("Não foi possível gravar o ranking.", e);
        }
    }

    // Devolve a maior pontuação guardada ou 0 se o ranking estiver vazio.
    public int getPontuacaoMaxima() {
        if (ranking.isEmpty()) {
            return 0;
        }
        return ranking.get(0).getPontos();
    }

}