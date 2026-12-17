package com.ossobo.snake.core;

/**
 * Níveis de dificuldade.
 * Cada um define: intervalo inicial (ms/tick), mínimo (ms/tick) e aceleração (ms/tick por fruta pequena).
 */
public enum Difficulty {
    FACIL("Fácil", 180, 110, 3),
    MEDIO("Médio", 150, 72, 4),
    DIFICIL("Difícil", 110, 55, 5),
    INSANO("Insano", 80, 40, 6);

    public final String title;
    public final int startMs;   // velocidade inicial (ms por tick)
    public final int minMs;     // velocidade mínima (ms por tick)
    public final int stepMs;    // aceleração por fruta pequena

    Difficulty(String title, int startMs, int minMs, int stepMs) {
        this.title = title;
        this.startMs = startMs;
        this.minMs = minMs;
        this.stepMs = stepMs;
    }

    public long intervalMs(int score) {
        long value = startMs - (long) score * stepMs;
        return Math.max(minMs, value);
    }
}
