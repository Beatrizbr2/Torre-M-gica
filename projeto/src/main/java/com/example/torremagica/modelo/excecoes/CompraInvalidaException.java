package com.example.torremagica.modelo.excecoes;

/**
 * Exceção verificada ({@code checked}) lançada quando é feita uma compra que
 * não é permitida na loja do acampamento.
 */
public class CompraInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com a mensagem do motivo da falha.
     *
     * @param mensagem texto descritivo do erro
     */
    public CompraInvalidaException(String mensagem) {
        super(mensagem);
    }
}