package com.example.torremagica.modelo;

// Exceção lançada quando a compra de um artigo não é válida
import com.example.torremagica.modelo.excecoes.CompraInvalidaException;

/**
 * Classe base abstrata para os artigos disponíveis na loja do acampamento.
 * Cada subclasse define o seu preço, as condições de compra e o efeito
 * aplicado à {@link PartidaJogo}.
 *
 * @see ArtigoHeroi
 * @see ArtigoPocao
 * @see ArtigoVidaExtra
 */
public abstract class ArtigoLoja {

    // Identificação e efeito resumido do artigo.
    private final String nome;
    private final String descricao;

    /**
     * Inicializa os dados base do artigo.
     *
     * @param nome      nome apresentado na loja
     * @param descricao descrição resumida do efeito do artigo
     */
    protected ArtigoLoja(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    /**
     * Calcula o preço atual do artigo na partida.
     *
     * @param partida partida em curso
     * @return preço em pontos para gastar
     */
    public abstract int getPreco(PartidaJogo partida);

    /**
     * Verifica se o artigo pode ser comprado no estado atual da partida.
     *
     * @param partida partida em curso
     * @throws CompraInvalidaException se o artigo não puder ser comprado
     */
    public abstract void validar(PartidaJogo partida) throws CompraInvalidaException;

    /**
     * Aplica o efeito do artigo depois de a compra ser concluída.
     *
     * @param partida partida em curso
     */
    abstract void aplicar(PartidaJogo partida);

    /**
     * Devolve o rótulo da ação do botão da loja para este artigo.
     * Por omissão devolve "Comprar".
     *
     * @param partida partida em curso
     * @return texto a mostrar no botão
     */
    public String getAcao(PartidaJogo partida) {
        return "Comprar";
    }

    /**
     * Devolve o nome do artigo.
     *
     * @return nome do artigo
     */
    public String getNome() {
        return nome;
    }

    /**
     * Devolve a descrição do efeito do artigo.
     *
     * @return descrição do efeito
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Ajusta o preço base pelo multiplicador de preços da dificuldade e
     * arredonda o resultado para múltiplos de 10.
     *
     * @param precoBase preço base do artigo
     * @param partida   partida em curso, de onde vem a dificuldade
     * @return preço final, múltiplo de 10
     */
    static int ajustar(int precoBase, PartidaJogo partida) {
        return (int) Math.round(precoBase * partida.getDificuldade().getMultiplicadorPrecos() / 10.0) * 10;
    }
}