package com.example.torremagica.modelo;

// Exceção de compra e tipos de herói disponíveis
import com.example.torremagica.modelo.excecoes.CompraInvalidaException;
import com.example.torremagica.modelo.herois.TipoHeroi;

/**
 * Artigo da loja que permite desbloquear e equipar um {@link com.example.torremagica.modelo.herois.Heroi}.
 * Depois de comprado, o herói pode ser voltado a escolher gratuitamente.
 */
public class ArtigoHeroi extends ArtigoLoja {

    // Tipo de herói associado a este artigo.
    private final TipoHeroi tipo;

    /**
     * Cria o artigo do herói com o seu tipo, nome e descrição.
     *
     * @param tipo      tipo de herói associado ao artigo
     * @param nome      nome apresentado na loja
     * @param descricao descrição da habilidade do herói
     */
    public ArtigoHeroi(TipoHeroi tipo, String nome, String descricao) {
        super(nome, descricao);
        this.tipo = tipo;
    }

    /**
     * Devolve o tipo de herói correspondente.
     *
     * @return tipo de herói associado ao artigo
     */
    public TipoHeroi getTipo() {
        return tipo;
    }

    /**
     * Devolve 0 se o herói já foi comprado, ou o preço ajustado pela dificuldade.
     *
     * @param partida referência à partida em curso
     * @return preço do artigo
     */

    @Override
    public int getPreco(PartidaJogo partida) {
        if (partida.temHeroi(tipo)) {
            return 0;
        }
        return ajustar(tipo.getPrecoBase(), partida);
    }

    /**
     * Impede equipar um herói que já está em uso.
     *
     * @param partida partida em curso
     * @throws CompraInvalidaException se o jogador já estiver a usar este herói
     */
    @Override
    public void validar(PartidaJogo partida) throws CompraInvalidaException {
        if (partida.getJogador().getHeroi().getTipo() == tipo) {
            throw new CompraInvalidaException("Já estás a jogar com o " + getNome() + ".");
        }
    }

    /**
     * Equipa o herói na partida atual.
     *
     * @param partida partida em curso
     */
    @Override
    void aplicar(PartidaJogo partida) {
        partida.equiparHeroi(tipo);
    }

    /**
     * Devolve o texto do botão consoante o estado do herói:
     * "Em uso", "Usar" (já desbloqueado) ou "Comprar".
     *
     * @param partida partida em curso
     * @return texto a mostrar no botão da loja
     */
    @Override
    public String getAcao(PartidaJogo partida) {
        if (partida.getJogador().getHeroi().getTipo() == tipo) {
            return "Em uso";
        }
        if (partida.temHeroi(tipo)) {
            return "Usar";
        }
        return "Comprar";
    }
}