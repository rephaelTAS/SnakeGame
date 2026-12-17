package com.ossobo.snake.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Lógica do jogo Snake: estado, tick, colisão, comida, ouro, labirinto e velocidade.
 * Uma classe, uma responsabilidade: orquestrar a simulação.
 */
public class GameLogic {
    public static final int GRID_SIZE = 22;

    private final Mode mode;
    private final Difficulty difficulty;
    private final Snake snake;
    private final FoodSpawner foodSpawner;
    private final Maze maze;
    private final Random random = new Random();

    private Dir dir = Dir.RIGHT;
    private final Deque<Dir> turns = new ArrayDeque<>();
    private Cell food;
    private Cell gold;
    private long goldUntil = 0;
    private long score = 0;
    private long lastTickMs = 0;
    private long accumulatorMs = 0;

    private State state = State.HOME;
    private String gameOverReason = "";
    private int smallFruitsEaten = 0;
    private List<Cell> previousSnake;
    private long pausedAt;

    public GameLogic(Mode mode, Difficulty difficulty) {
        this.mode = mode;
        this.difficulty = difficulty;
        this.snake = new Snake(GRID_SIZE - 6, GRID_SIZE / 2, 4, GRID_SIZE);
        this.previousSnake = List.copyOf(snake.body());
        this.foodSpawner = new FoodSpawner(GRID_SIZE);
        this.maze = new Maze(GRID_SIZE);
        this.lastTickMs = System.currentTimeMillis();
        spawnFood();
        // Labirinto configura e desloca obstáculos no início (modo Labirinto)
        if (mode == Mode.MAZE) {
            maze.shift(snake.head(), dir, snake.body(), food, gold, 120);
        }
    }

    public Mode mode() {
        return mode;
    }

    public Difficulty difficulty() {
        return difficulty;
    }

    public Deque<Cell> snake() {
        return snake.body();
    }

    public List<Cell> previousSnake() { return previousSnake; }

    public Cell food() {
        return food;
    }

    public Cell gold() {
        return gold;
    }

    public long score() {
        return score;
    }

    public long lastTickMs() {
        return lastTickMs;
    }

    public long accumulatorMs() {
        return accumulatorMs;
    }

    public long goldUntil() {
        return goldUntil;
    }

    public double alpha() {
        long interval = tickIntervalMs();
        if (interval == 0) return 1.0;
        return Math.min(1.0, (double) accumulatorMs / (double) interval);
    }

    public Set<Cell> maze() {
        return maze.cells();
    }

    public int mazeVersion() { return maze.version(); }
    public Dir direction() { return dir; }

    public boolean isRunning() {
        return state == State.RUNNING || state == State.READY;
    }

    public State state() {
        return state;
    }

    public String gameOverReason() {
        return gameOverReason;
    }

    public int smallFruitsEaten() {
        return smallFruitsEaten;
    }

    public void setState(State state) {
        if (state == State.PAUSED && this.state == State.RUNNING) pausedAt = System.currentTimeMillis();
        if (state == State.RUNNING && this.state == State.PAUSED && gold != null && pausedAt > 0) {
            goldUntil += System.currentTimeMillis() - pausedAt;
            pausedAt = 0;
        }
        this.state = state;
    }

    public void tick() {
        if (state != State.RUNNING) return;
        if (gold != null && System.currentTimeMillis() >= goldUntil) {
            gold = null;
            goldUntil = 0;
        }
        // Direção preservada quando não há curva na fila (não reseta para RIGHT)
        if (!turns.isEmpty()) {
            dir = turns.removeFirst();
        }

        Cell head = snake.head();
        Cell next = head.moved(dir, GRID_SIZE);

        // Colisão com parede (modo Clássico) — testa a célula de destino antes do wrap
        if (mode == Mode.CLASSIC) {
            int nx = head.x() + dir.x;
            int ny = head.y() + dir.y;
            if (nx < 0 || nx >= GRID_SIZE || ny < 0 || ny >= GRID_SIZE) {
                state = State.OVER;
            gameOverReason = "A parede não se moveu.";
                return;
            }
        }

        // Colisão com labirinto (modo Labirinto)
        if (mode == Mode.MAZE && maze.cells().contains(next)) {
            state = State.OVER;
            gameOverReason = "Um bloco bloqueou o caminho.";
            return;
        }

        // Detecta travessia de borda (para deslocar o labirinto)
        boolean crossedBorder =
            (head.x() + dir.x < 0 || head.x() + dir.x >= GRID_SIZE ||
             head.y() + dir.y < 0 || head.y() + dir.y >= GRID_SIZE);
        if (mode == Mode.MAZE && crossedBorder) {
            maze.shift(snake.head(), dir, snake.body(), food, gold, 150);
        }

        // Colisão com próprio corpo
        boolean eating = next.equals(food) || next.equals(gold);
        var it = snake.body().iterator();
        while (it.hasNext()) {
            Cell c = it.next();
            if (!eating && c.equals(snake.body().peekLast())) continue;
            if (c.equals(next)) {
                state = State.OVER;
                gameOverReason = "Você mordeu a própria cauda.";
                return;
            }
        }

        previousSnake = List.copyOf(snake.body());
        snake.body().addFirst(next);

        if (next.equals(food)) {
            smallFruitsEaten++;
            score++;
            food = null;
            spawnFood();
            // Ouro a cada 5 frutas pequenas comidas
            if (smallFruitsEaten % 5 == 0 && gold == null) {
                spawnGold();
            }
        } else if (next.equals(gold)) {
            score += 5;
            gold = null;
            goldUntil = 0;
            spawnFood();
        } else {
            snake.body().removeLast();
        }

        // Limpeza: garantir que sempre haja comida
        if (food == null && gold == null) {
            spawnFood();
        }

        // Ouro expira e é removido
        if (gold != null && System.currentTimeMillis() >= goldUntil) {
            gold = null;
            goldUntil = 0;
        }
    }

    private void spawnFood() {
        List<Cell> free = freeCells();
        if (free.isEmpty()) {
            state = State.WON;
            return;
        }
        food = free.get(random.nextInt(free.size()));
    }

    public void spawnGold() {
        List<Cell> free = freeCells();
        if (free.isEmpty()) return;
        gold = free.get(random.nextInt(free.size()));
        goldUntil = System.currentTimeMillis() + 9000;
    }

    private List<Cell> freeCells() {
        List<Cell> free = new ArrayList<>();
        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                Cell c = new Cell(x, y);
                if (!snake.body().contains(c) && !maze.cells().contains(c)
                    && !c.equals(food) && !c.equals(gold)) {
                    free.add(c);
                }
            }
        }
        return free;
    }

    public void turn(Dir newDir) {
        if (state != State.RUNNING && state != State.READY) return;
        // Buffer máximo de 2 curvas
        if (turns.size() >= 2) return;
        Dir current = turns.isEmpty() ? dir : turns.peekLast();
        if (newDir != current && newDir != current.opposite()) {
            turns.addLast(newDir);
        }
    }

    public long tickIntervalMs() {
        // Velocidade baseada apenas em frutas pequenas comidas (ouro não acelera)
        return difficulty.intervalMs(smallFruitsEaten);
    }
}
