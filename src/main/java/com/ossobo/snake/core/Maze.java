package com.ossobo.snake.core;

import java.util.HashSet;
import java.util.Collection;
import java.util.Random;
import java.util.Set;

/**
 * Gera e move o labirinto (modo MAZE).
 * 36 peças base: 4 Ls nos cantos, 4 portões centrais, 8 colunas laterais.
 * Shift toroidal: desloca o padrão mantendo wrap.
 * Nunca spawn no corpo da cabeça, frutas ou ouro ou zona de segurança.
 */
public class Maze {
    private final int size;
    private final Random random = new Random();
    private Set<Cell> cells = new HashSet<>();
    private int version;

    public Maze(int size) {
        this.size = size;
    }

    public Set<Cell> cells() {
        return Set.copyOf(cells);
    }

    public int version() { return version; }

    public void clear() {
        cells.clear();
    }

    private static Set<Cell> baseMaze(int size) {
        Set<Cell> b = new HashSet<>();
        int[][] corners = {
            {2, 2, 1, 1},
            {size - 3, 2, -1, 1},
            {2, size - 3, 1, -1},
            {size - 3, size - 3, -1, -1}
        };
        for (int[] q : corners) {
            for (int i = 0; i < 3; i++) {
                b.add(new Cell(q[0] + q[2] * i, q[1]));
                b.add(new Cell(q[0], q[1] + q[3] * i));
            }
        }
        int mid = size / 2;
        for (int x = mid - 1; x <= mid; x++) {
            for (int y : new int[]{mid - 3, mid + 2}) {
                b.add(new Cell(x, y));
            }
        }
        int[] xs = {4, size - 5};
        for (int x : xs) {
            for (int y = 8; y <= 13; y++) {
                b.add(new Cell(x, y));
            }
        }
        return b;
    }

    private Set<Cell> shifted(Set<Cell> base, int dx, int dy) {
        Set<Cell> s = new HashSet<>();
        for (Cell c : base) {
            s.add(new Cell((c.x() + dx + size) % size, (c.y() + dy + size) % size));
        }
        return s;
    }

    private Set<Cell> safeZone(Cell head, Dir dir) {
        Set<Cell> s = new HashSet<>();
        s.add(head);
        for (Dir d : Dir.values()) {
            s.add(head.moved(d, size));
        }
        s.add(head.moved(dir, size).moved(dir, size));
        return s;
    }

    private boolean valid(Set<Cell> candidate, Collection<Cell> snakeBody,
                          Cell food, Cell gold, Cell head, Dir dir) {
        Set<Cell> safe = safeZone(head, dir);
        for (Cell c : candidate) {
            if (snakeBody.contains(c) || safe.contains(c)
                || c.equals(food) || c.equals(gold)) {
                return false;
            }
        }
        return true;
    }

    public void shift(Cell head, Dir dir, Collection<Cell> snakeBody,
                      Cell food, Cell gold, int tries) {
        Set<Cell> base = baseMaze(size);
        Set<Cell> chosen = null;
        for (int i = 0; i < tries; i++) {
            Set<Cell> candidate = shifted(base, random.nextInt(size), random.nextInt(size));
            if (valid(candidate, snakeBody, food, gold, head, dir)) {
                chosen = candidate;
                break;
            }
        }
        if (chosen == null) {
            chosen = shifted(base, random.nextInt(size), random.nextInt(size));
            chosen.removeIf(c -> snakeBody.contains(c)
                || c.equals(food) || c.equals(gold) || safeZone(head, dir).contains(c));
        }
        cells = chosen;
        version++;
    }
}
