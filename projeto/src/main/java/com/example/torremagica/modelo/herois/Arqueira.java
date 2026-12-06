package com.example.torremagica.modelo.herois;

import com.example.torremagica.modelo.cartas.Carta;
import com.example.torremagica.modelo.cartas.CartaChefe;
import com.example.torremagica.modelo.cartas.TipoCarta;

/**
 * Herói da classe {@link TipoHeroi#ARQUEIRA}, ágil e certeira, que recebe um
 * bónus de {@code +1} no valor do dado ao enfrentar cartas de monstro normais
 * ({@link TipoCarta#MONSTRO}), excluindo cartas de chefe ({@link CartaChefe}).
 */
public class Arqueira extends Heroi {

    /**
     * Devolve o nome do herói.
     *
     * @return {@code "Arqueira"}
     */
    @Override
    public String getNome() {
        return "Arqueira";
    }

    /**
     * Devolve a descrição da habilidade especial da arqueira.
     *
     * @return texto descritivo do bónus contra monstros não-chefe
     */
    @Override
    public String getHabilidade() {
        return "Pontaria certeira: +1 no dado contra monstros (exceto chefes).";
    }

    /**
     * Devolve o tipo desta classe de herói ({@link TipoHeroi#ARQUEIRA}).
     *
     * @return {@link TipoHeroi#ARQUEIRA}
     */
    @Override
    public TipoHeroi getTipo() {
        return TipoHeroi.ARQUEIRA;
    }

    /**
     * Ajusta o valor do dado adicionando {@code 1} quando a carta atual é do tipo
     * {@link TipoCarta#MONSTRO} e não é uma instância de {@link CartaChefe};
     * caso contrário, devolve {@code valorDado} inalterado.
     *
     * @param valorDado valor base obtido no dado
     * @param carta     carta atualmente em resolução
     * @return valor do dado ajustado para a jogada
     */
    @Override
    public int ajustarDado(int valorDado, Carta carta) {
        if (carta.getTipo() == TipoCarta.MONSTRO && !(carta instanceof CartaChefe)) {
            return valorDado + 1;
        }
        return valorDado;
    }
}
