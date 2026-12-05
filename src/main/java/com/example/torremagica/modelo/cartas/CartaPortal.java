package com.example.torremagica.modelo.cartas;

// Efeitos especiais e resultado devolvido após usar o portal
import com.example.torremagica.modelo.EfeitoEspecial;
import com.example.torremagica.modelo.ResultadoCarta;

// Carta mágica que transporta o jogador entre andares conforme o dado.
public class CartaPortal extends Carta {

    // Cria a carta do Portal Mágico com nome e descrição fixos.
    public CartaPortal() {
        super("Portal Mágico", "Um redemoinho de luz roxa. Para onde levará?");
    }

    // Define a subida ou descida de andares consoante o valor do dado.
    @Override
    public ResultadoCarta aplicarEfeito(int valorDado) {
        if (valorDado >= 5) {
            return new ResultadoCarta(true, 40, 0, "O portal levou-te dois andares acima!", 2, EfeitoEspecial.PORTAL);
        }
        if (valorDado >= 3) {
            return new ResultadoCarta(true, 15, 0, "O portal levou-te ao andar seguinte.", 1, EfeitoEspecial.PORTAL);
        }
        return new ResultadoCarta(false, 0, 0, "O portal avariou e atirou-te dois andares abaixo!",
                -2, EfeitoEspecial.PORTAL);
    }

    // Devolve o tipo da carta.
    @Override
    public TipoCarta getTipo() {
        return TipoCarta.MAGIA;
    }

    // Resume os efeitos para cada faixa do dado.
    @Override
    public String getDetalhes() {
        return "5-6: sobe 2   3-4: sobe 1   1-2: desce 2";
    }
}