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

/**
 * Gere a classificação das melhores pontuações da Torre Mágica e a respetiva
 * persistência em ficheiro de texto codificado em UTF-8, mantendo apenas os
 * primeiros {@value #TAMANHO_RANKING} registos ordenados.
 */
public class GestorPontuacao {

    /** Nome padrão do ficheiro utilizado para persistir o ranking. */
    public static final String FICHEIRO_POR_OMISSAO = "ranking_torre.txt";

    /** Número máximo de entradas mantidas no topo do ranking. */
    public static final int TAMANHO_RANKING = 5;

    private final Path ficheiro;
    private final List<RegistoPontuacao> ranking = new ArrayList<>();

    /**
     * Cria um gestor de pontuação associado ao ficheiro padrão
     * ({@value #FICHEIRO_POR_OMISSAO}) no diretório de trabalho atual.
     */
    public GestorPontuacao() {
        this(Paths.get(FICHEIRO_POR_OMISSAO));
    }

    /**
     * Cria um gestor de pontuação apontando para um caminho de ficheiro específico.
     *
     * @param ficheiro caminho do ficheiro de ranking a ler e gravar
     */
    public GestorPontuacao(Path ficheiro) {
        this.ficheiro = ficheiro;
    }

    /**
     * Carrega os registos existentes no ficheiro, ordena-os e limita o ranking a
     * {@value #TAMANHO_RANKING} entradas. Se o ficheiro ainda não existir, limpa a
     * lista em memória sem lançar erro.
     *
     * @throws PontuacaoException se ocorrer erro de leitura do ficheiro ou se os
     *                            dados armazenados forem inválidos
     */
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

    /**
     * Regista uma nova pontuação, atualiza e ordena o ranking e, caso a entrada
     * permaneça no top, persiste o ranking atualizado no ficheiro.
     *
     * @param nome        nome do jogador
     * @param heroi       nome ou tipo do herói utilizado
     * @param dificuldade nome ou nível de dificuldade da partida
     * @param andarMaximo andar mais alto alcançado na partida
     * @param pontos      pontuação final obtida
     * @return posição (baseada em {@code 1}) ocupada no ranking, ou {@code 0} se
     *         não tiver entrado na tabela final
     * @throws PontuacaoException se ocorrer erro ao gravar o ficheiro do ranking
     */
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

    /**
     * Remove os últimos elementos da lista até o ranking conter no máximo
     * {@value #TAMANHO_RANKING} registos.
     */
    private void cortar() {
        while (ranking.size() > TAMANHO_RANKING) {
            ranking.remove(ranking.size() - 1);
        }
    }

    /**
     * Serializa todos os registos atuais do ranking e escreve-os no ficheiro em UTF-8.
     *
     * @throws PontuacaoException se falhar a escrita no ficheiro
     */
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

    /**
     * Devolve a maior pontuação presente no ranking, ou {@code 0} se este estiver vazio.
     *
     * @return pontuação máxima registada ou {@code 0}
     */
    public int getPontuacaoMaxima() {
        if (ranking.isEmpty()) {
            return 0;
        }
        return ranking.get(0).getPontos();
    }
}