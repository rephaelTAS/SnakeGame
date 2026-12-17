package com.ossobo.snake.core;

/**
 * Modos de jogo disponíveis.
 */
public enum Mode {
    WRAP("Wrap", "Atravesse as bordas"),
    CLASSIC("Clássico", "Cuidado com as paredes"),
    MAZE("Labirinto", "O labirinto está em movimento");

    public final String title;
    public final String desc;

    Mode(String title, String desc) {
        this.title = title;
        this.desc = desc;
    }
}