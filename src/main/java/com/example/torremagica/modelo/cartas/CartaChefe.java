package com.example.torremagica.modelo.cartas;

// Subclasse especial de monstro para chefes da torre (sem opção de fuga).
public class CartaChefe extends CartaMonstro {

    // Cria um chefe com os mesmos atributos base de um monstro.
    public CartaChefe(String nome, String descricao, int forca, int dano, int recompensa) {
        super(nome, descricao, forca, dano, recompensa);
    }

    // Impede a fuga: o combate contra o chefe é obrigatório.
    @Override
    public boolean precisaDeEscolha() {
        return false;
    }

    // Acrescenta a indicação de chefe aos detalhes da carta.
    @Override
    public String getDetalhes() {
        return "CHEFE   " + super.getDetalhes();
    }
}