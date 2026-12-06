package com.example.torremagica.modelo.cartas;

// Resultado devolvido após resolver o efeito da carta
import com.example.torremagica.modelo.ResultadoCarta;

/**
 * Classe base abstrata que representa uma carta encontrada durante a subida
 * na Torre Mágica. Define os atributos comuns ({@code nome} e {@code descricao})
 * e o contrato polimórfico para aplicação de efeitos com base no lançamento
 * do dado, obtenção do tipo e apresentação de detalhes.
 */
public abstract class Carta {

    // Dados básicos da carta.
    private final String nome;
    private final String descricao;

    /**
     * Construtor protegido que valida e inicializa os dados base de uma carta.
     * Se a {@code descricao} for {@code null}, é normalizada para uma string vazia.
     *
     * @param nome      nome identificador da carta (não pode ser nulo nem em branco)
     * @param descricao texto descritivo do efeito ou contexto da carta
     * @throws IllegalArgumentException se {@code nome} for {@code null} ou estiver em branco
     */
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

    /**
     * Aplica o efeito da carta em função do valor obtido no dado e devolve o
     * respetivo resultado.
     *
     * @param valorDado valor resultante do lançamento do dado
     * @return instância de {@link ResultadoCarta} com os efeitos calculados
     */
    public abstract ResultadoCarta aplicarEfeito(int valorDado);

    /**
     * Devolve a categoria da carta.
     *
     * @return {@link TipoCarta} associado à carta
     */
    public abstract TipoCarta getTipo();

    /**
     * Devolve um resumo textual dos parâmetros, valores ou condições da carta.
     *
     * @return cadeia de caracteres com os detalhes da carta
     */
    public abstract String getDetalhes();

    /**
     * Devolve o nome da carta.
     *
     * @return nome da carta
     */
    public String getNome() {
        return nome;
    }

    /**
     * Devolve a descrição da carta.
     *
     * @return descrição da carta (nunca {@code null})
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Devolve uma representação textual resumida da carta no formato
     * {@code "<Tipo>: <Nome>"}.
     *
     * @return representação textual da carta
     */
    @Override
    public String toString() {
        return getTipo().getNome() + ": " + nome;
    }
}