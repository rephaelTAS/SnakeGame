package com.ossobo.snake.fx;

/**
 * Efeitos de tela (shake, flash, vida).
 * Implementados como classes separadas para facilitar testes e reutilização.
 */
public class ScreenFx {
    private long shakeUntil = 0;
    private long flashUntil = 0;
    private long mazeFlashUntil = 0;
    private long pulseUntil = 0;

    public void shake(long durationMs) {
        shakeUntil = System.currentTimeMillis() + durationMs;
    }

    public void flash(long durationMs) {
        flashUntil = System.currentTimeMillis() + durationMs;
    }

    public void mazeFlash(long durationMs) {
        mazeFlashUntil = System.currentTimeMillis() + durationMs;
    }

    public void pulse(long durationMs) {
        pulseUntil = System.currentTimeMillis() + durationMs;
    }

    public boolean isShaking() {
        return System.currentTimeMillis() < shakeUntil;
    }

    public boolean isFlashing() {
        return System.currentTimeMillis() < flashUntil;
    }

    public boolean isMazeFlash() {
        return System.currentTimeMillis() < mazeFlashUntil;
    }

    public boolean isPulsing() {
        return System.currentTimeMillis() < pulseUntil;
    }
}