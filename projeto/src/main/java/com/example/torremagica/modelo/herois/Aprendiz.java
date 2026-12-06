package com.example.torremagica.modelo.herois;

/**
 * Aprendiz: o herói com que todas as partidas começam. Não tem nenhuma
 * habilidade especial; usa sempre os comportamentos por omissão de {@link Heroi}.
 * Nos acampamentos pode ser trocado por heróis mais fortes.
 */
public class Aprendiz extends Heroi {

    @Override
    public String getNome() {
        return "Aprendiz";
    }

    @Override
    public String getHabilidade() {
        return "Ainda não tem habilidades. Junta pontos e compra heróis nos acampamentos!";
    }

    @Override
    public TipoHeroi getTipo() {
        return TipoHeroi.APRENDIZ;
    }
}
