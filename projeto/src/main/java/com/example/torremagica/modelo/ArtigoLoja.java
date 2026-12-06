package com.example.torremagica.modelo;

// Exceção lançada quando a compra de um artigo não é válida
import com.example.torremagica.modelo.excecoes.CompraInvalidaException;

// Classe base abstrata para os artigos disponíveis na loja do acampamento.
public abstract class ArtigoLoja {

    // Identificação e efeito resumido do artigo.
    private final String nome;
    private final String descricao;

    // Inicializa os dados base do artigo.
    protected ArtigoLoja(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    // Calcula o preço atual do artigo na partida.
    public abstract int getPreco(PartidaJogo partida);

    // Verifica se o artigo pode ser comprado no estado atual da partida.
    public abstract void validar(PartidaJogo partida) throws CompraInvalidaException;

    // Aplica o efeito do artigo após a compra ser concluída.
    abstract void aplicar(PartidaJogo partida);

    // Devolve o rótulo da ação para o artigo (por omissão, "Comprar").
    public String getAcao(PartidaJogo partida) {
        return "Comprar";
    }

    // Devolve o nome do artigo.
    public String getNome() {
        return nome;
    }

    // Devolve a descrição do efeito do artigo.
    public String getDescricao() {
        return descricao;
    }

    // Ajusta o preço base pela dificuldade e arredonda para múltiplos de 10.
    static int ajustar(int precoBase, PartidaJogo partida) {
        return (int) Math.round(precoBase * partida.getDificuldade().getMultiplicadorPrecos() / 10.0) * 10;
    }
}