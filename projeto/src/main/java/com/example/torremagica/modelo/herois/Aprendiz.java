package com.example.torremagica.modelo.herois;

/**
 * Herói inicial com que todas as partidas começam. Não possui qualquer
 * habilidade especial, mantendo os comportamentos por omissão definidos em
 * {@link Heroi}, podendo ser substituído por heróis mais fortes nos acampamentos.
 */
public class Aprendiz extends Heroi {

    /**
     * Devolve o nome do herói.
     *
     * @return {@code "Aprendiz"}
     */
    @Override
    public String getNome() {
        return "Aprendiz";
    }

    /**
     * Devolve a descrição da habilidade do aprendiz.
     *
     * @return mensagem informativa sobre a ausência de habilidades especiais
     */
    @Override
    public String getHabilidade() {
        return "Ainda não tem habilidades. Junta pontos e compra heróis nos acampamentos!";
    }

    /**
     * Devolve o tipo desta classe de herói ({@link TipoHeroi#APRENDIZ}).
     *
     * @return {@link TipoHeroi#APRENDIZ}
     */
    @Override
    public TipoHeroi getTipo() {
        return TipoHeroi.APRENDIZ;
    }
}
