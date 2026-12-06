package com.example.torremagica.modelo.herois;

import com.example.torremagica.modelo.cartas.Carta;
import com.example.torremagica.modelo.cartas.CartaChefe;
import com.example.torremagica.modelo.cartas.TipoCarta;

/**
 * Arqueira: ágil e certeira. Tem +1 no dado contra os monstros normais
 * (os chefes, como o Troll e o Dragão, são demasiado fortes para isso).
 */
public class Arqueira extends Heroi {

    @Override
    public String getNome() {
        return "Arqueira";
    }

    @Override
    public String getHabilidade() {
        return "Pontaria certeira: +1 no dado contra monstros (exceto chefes).";
    }

    @Override
    public TipoHeroi getTipo() {
        return TipoHeroi.ARQUEIRA;
    }

    @Override
    public int ajustarDado(int valorDado, Carta carta) {
        if (carta.getTipo() == TipoCarta.MONSTRO && !(carta instanceof CartaChefe)) {
            return valorDado + 1;
        }
        return valorDado;
    }
}
