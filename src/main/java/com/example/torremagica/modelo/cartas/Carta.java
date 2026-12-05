package com.example.torremagica.modelo.cartas;

// Resultado devolvido após resolver o efeito da carta
import com.example.torremagica.modelo.ResultadoCarta;

// Classe base abstrata para as cartas da torre.
public abstract class Carta {

    // Dados básicos da carta.
    private final String nome;
    private final String descricao;

    // Valida e inicializa os campos base da carta.
    protected Carta(String nome, String descricao) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("A carta tem de ter um nome.");
        }
        this.nome = nome;
        // Garante que a descrição nunca é nula.
        if (descricao == null) {
            this.descricao = "";
        } else {
            this.descricao = descricao;
        }
    }

    // Calcula o resultado do efeito conforme o valor do dado.
    public abstract ResultadoCarta aplicarEfeito(int valorDado);

    // Devolve a categoria da carta.
    public abstract TipoCarta getTipo();

    // Devolve informações resumidas sobre os valores da carta.
    public abstract String getDetalhes();

    // Devolve o nome da carta.
    public String getNome() {
        return nome;
    }

    // Devolve a descrição da carta.
    public String getDescricao() {
        return descricao;
    }

    // Representação textual simples da carta.
    @Override
    public String toString() {
        return getTipo().getNome() + ": " + nome;
    }
}