package com.ossobo.snake.core;

/**
 * Uma célula do grid do jogo (x, y).
 * y=0 é o topo, y cresce para baixo.
 */
public record Cell(int x, int y) {
    public Cell moved(Dir dir, int size) {
        return new Cell(
            Math.floorMod(x + dir.x, size),
            Math.floorMod(y + dir.y, size)
        );
    }
}