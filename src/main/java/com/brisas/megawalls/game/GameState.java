package com.brisas.megawalls.game;

/**
 * As fases da partida, em ordem.
 */
public enum GameState {
    /** Esperando jogadores no lobby. */
    ESPERANDO,
    /** Jogadores suficientes: contagem regressiva para comecar. */
    CONTAGEM,
    /** Fase de preparacao: walls levantadas, cada time no seu lado. */
    PREPARACAO,
    /** Walls cairam: combate liberado, withers vivos. */
    COMBATE,
    /** Partida acabou, mostrando o vencedor. */
    FIM
}
