package com.example.torremagica.modelo.excecoes;

/**
 * Exceção para falhas ao ler ou gravar o ranking.
 */
public class PontuacaoException extends Exception {

    /**
     * Identificador de versão para serialização da exceção.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com mensagem descritiva e causa original.
     *
     * @param mensagem texto descritivo do erro
     * @param causa exceção original que levou à falha
     */
    public PontuacaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}