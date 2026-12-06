package com.example.torremagica.modelo.excecoes;

/**
 * Exceção verificada ({@code checked}) lançada quando é pedida uma ação que
 * não é permitida no estado atual da partida, por exemplo lançar o dado sem
 * ter tirado uma carta antes.
 */
public class AcaoInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com a mensagem de erro.
     *
     * @param mensagem texto descritivo do erro
     */
    public AcaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}