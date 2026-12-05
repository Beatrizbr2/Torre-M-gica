package com.example.torremagica.modelo.excecoes;

// Exceção para compras inválidas na loja do acampamento.
public class CompraInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    // Cria a exceção com a mensagem do motivo da falha.
    public CompraInvalidaException(String mensagem) {
        super(mensagem);
    }
}