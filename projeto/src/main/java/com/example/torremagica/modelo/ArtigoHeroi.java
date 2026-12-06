package com.example.torremagica.modelo;

// Exceção de compra e tipos de herói disponíveis
import com.example.torremagica.modelo.excecoes.CompraInvalidaException;
import com.example.torremagica.modelo.herois.TipoHeroi;

// Artigo da loja que permite desbloquear e equipar um herói.
public class ArtigoHeroi extends ArtigoLoja {

    // Tipo de herói associado a este artigo.
    private final TipoHeroi tipo;

    // Cria o artigo do herói com o seu tipo, nome e descrição.
    public ArtigoHeroi(TipoHeroi tipo, String nome, String descricao) {
        super(nome, descricao);
        this.tipo = tipo;
    }

    // Devolve o tipo de herói correspondente.
    public TipoHeroi getTipo() {
        return tipo;
    }

    // Devolve 0 se o herói já foi comprado, ou o preço ajustado pela dificuldade.
    @Override
    public int getPreco(PartidaJogo partida) {
        if (partida.temHeroi(tipo)) {
            return 0;
        }
        return ajustar(tipo.getPrecoBase(), partida);
    }

    // Impede equipar um herói que já está em uso.
    @Override
    public void validar(PartidaJogo partida) throws CompraInvalidaException {
        if (partida.getJogador().getHeroi().getTipo() == tipo) {
            throw new CompraInvalidaException("Já estás a jogar com o " + getNome() + ".");
        }
    }

    // Equipa o herói comprado na partida atual.
    @Override
    void aplicar(PartidaJogo partida) {
        partida.equiparHeroi(tipo);
    }

    // Devolve o texto do botão consoante o estado do herói (em uso, desbloqueado ou por comprar).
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