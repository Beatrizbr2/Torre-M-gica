package com.example.torremagica.modelo;

/**
 * Enumeração que identifica os efeitos especiais produzidos pela resolução de
 * cartas, utilizados para ajustar o estado da partida e orientar reações ou
 * animações na interface.
 */
public enum EfeitoEspecial {
    /** Ausência de efeito especial adicional na jogada. */
    NENHUM,

    /** Efeito de bênção que concede um bónus temporário no dado nas cartas seguintes. */
    BENCAO,

    /** Efeito de teletransporte mágico entre andares da torre. */
    PORTAL,

    /** Efeito de fuga de um encontro, com deslocamento para o andar inferior. */
    FUGA,

    /** Efeito ativado ao resolver corretamente um enigma, com avanço de andar. */
    ENIGMA_RESOLVIDO
}