package com.example.torremagica.modelo.excecoes;

// Exceção para ações não permitidas no estado atual da partida.
public class AcaoInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    // Cria a exceção com a mensagem de erro.
    public AcaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}