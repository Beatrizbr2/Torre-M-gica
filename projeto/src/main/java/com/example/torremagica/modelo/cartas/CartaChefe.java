package com.example.torremagica.modelo.cartas;

/**
 * Representa uma carta de chefe da torre, subclasse especializada de {@link CartaMonstro}
 * em que o confronto é obrigatório e não é permitida a escolha de fugir.
 */
public class CartaChefe extends CartaMonstro {

    /**
     * Cria uma nova carta de chefe com os mesmos atributos base de um monstro.
     *
     * @param nome       nome do chefe
     * @param descricao  descrição textual do chefe
     * @param forca      valor mínimo no dado necessário para derrotar o chefe
     * @param dano       dano causado ao jogador em caso de derrota
     * @param recompensa pontuação atribuída ao vencer o confronto
     * @throws IllegalArgumentException se os parâmetros violarem as validações de {@link CartaMonstro}
     */
    public CartaChefe(String nome, String descricao, int forca, int dano, int recompensa) {
        super(nome, descricao, forca, dano, recompensa);
    }

    /**
     * Indica que o combate contra o chefe é obrigatório, não permitindo ao jogador
     * optar pela fuga.
     *
     * @return {@code false}, pois não existe escolha de ação nesta carta
     */
    @Override
    public boolean precisaDeEscolha() {
        return false;
    }

    /**
     * Devolve os detalhes da carta prefixados com a indicação de chefe.
     *
     * @return cadeia de caracteres com a etiqueta de chefe e os detalhes base do monstro
     */
    @Override
    public String getDetalhes() {
        return "CHEFE   " + super.getDetalhes();
    }
}