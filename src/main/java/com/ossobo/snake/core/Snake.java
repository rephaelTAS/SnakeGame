package com.ossobo.snake.core;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Representa o corpo da cobra: fila de células da cabeça para a cauda.
 * Responsabilidades: mover, crescer, colisão própria, direção atual.
 */
public class Snake {
    private final Deque<Cell> body = new ArrayDeque<>();
    private Dir dir = Dir.RIGHT;
    private final Deque<Dir> turns = new ArrayDeque<>();

    public Snake(int startX, int startY, int startLength, int size) {
        // Inicializa o corpo da cabeça para trás
        for (int i = 0; i < startLength; i++) {
            body.addLast(new Cell(startX - i, startY));
        }
    }

    public Deque<Cell> body() {
        return body;
    }

    public Cell head() {
        return body.peekFirst();
    }

    public Dir dir() {
        return dir;
    }

    /**
     * Aplica o próximo comando de curva, se válido.
     * Buffer máximo de 2 curvas. Não permite meia-volta nem repetição imediata.
     */
    public void turn(Dir newDir) {
        if (turns.size() >= 2) return;
        Dir last = turns.isEmpty() ? dir : turns.peekLast();
        if (newDir == last || newDir == last.opposite()) return;
        turns.addLast(newDir);
    }

    /**
     * Avança um tick.
     * Retorna true se a cobra sobreviveu (não colidiu consigo mesma).
     */
    public boolean step(Cell foodPos, Cell goldPos) {
        if (!turns.isEmpty()) {
            dir = turns.removeFirst();
        }

        Cell head = head();
        Cell next = head.moved(dir, 22);

        // Se comeu, não remove a cauda (cresce)
        boolean eating = next.equals(foodPos) || next.equals(goldPos);

        // Colisão própria: verifica se a nova posição já está ocupada pelo corpo
        // (não inclui a cauda que será removida se não estiver comendo)
        // Itera pelo corpo ignorando a cauda se não estiver comendo
        int skipTail = eating ? 0 : 1;
        int idx = 0;
        for (Cell c : body) {
            idx++;
            if (idx > body.size() - skipTail) break;
            if (c.equals(next)) return false;
        }

        body.addFirst(next);

        if (!eating) {
            body.removeLast();
        }
        return true;
    }

    public int length() {
        return body.size();
    }
}