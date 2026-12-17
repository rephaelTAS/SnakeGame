package com.ossobo.snake.core;

import java.util.*;

/**
 * Gera posições válidas para comida e ouro no grid, evitando cobra e labirinto.
 */
public class FoodSpawner {
    private final Random random = new Random();
    private final int size;

    public FoodSpawner(int size) {
        this.size = size;
    }

    /**
     * Posição aleatória livre (não ocupada por cobra, labirinto, comida ou ouro).
     */
    public Cell freeCell(Deque<Cell> snake, Set<Cell> maze, Cell food, Cell gold) {
        List<Cell> free = new ArrayList<>();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                Cell c = new Cell(x, y);
                if (!snake.contains(c) && !maze.contains(c)
                    && !c.equals(food) && !c.equals(gold)) {
                    free.add(c);
                }
            }
        }
        if (free.isEmpty()) return null;
        return free.get(random.nextInt(free.size()));
    }

    public Cell spawnFood(Deque<Cell> snake, Set<Cell> maze, Cell food, Cell gold) {
        Cell c = freeCell(snake, maze, food, gold);
        return c == null ? food : c;
    }

    public Cell spawnGold(Deque<Cell> snake, Set<Cell> maze, Cell food, Cell gold) {
        Cell c = freeCell(snake, maze, food, gold);
        return c == null ? gold : c;
    }
}