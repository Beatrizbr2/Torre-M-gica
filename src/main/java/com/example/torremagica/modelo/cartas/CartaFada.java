package com.example.torremagica.modelo.cartas;

// Efeitos especiais e resultado devolvido após aplicar a bênção
import com.example.torremagica.modelo.EfeitoEspecial;
import com.example.torremagica.modelo.ResultadoCarta;

// Carta mágica que concede pontos e um bónus temporário no dado.
public class CartaFada extends Carta {

    // Duração da bênção em número de cartas seguintes.
    public static final int DURACAO = 3;

    // Cria a carta da Fada Madrinha com nome e descrição fixos.
    public CartaFada() {
        super("Fada Madrinha", "Espalha pó mágico por onde passa.");
    }

    // Calcula os pontos e ativa o efeito especial de bênção.
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        return new ResultadoCarta(true, 20 + valorDado * 5, 0,
                "A fada abençoou-te: +1 no dado nas próximas " + DURACAO + " cartas!", 1, EfeitoEspecial.BENCAO);
    }

    // Devolve o tipo da carta.
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.MAGIA;
    }

    // Resume a duração e o efeito da bênção.
    @Override
    public String getDetalhes() {
        return "Bênção: +1 no dado (" + DURACAO + " cartas)";
    }
}