package com.ossobo.snake.core;

/**
 * Direções de movimento da cobra.
 */
public enum Dir {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    public final int x, y;
    Dir(int x, int y) { this.x = x; this.y = y; }

    Dir opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}