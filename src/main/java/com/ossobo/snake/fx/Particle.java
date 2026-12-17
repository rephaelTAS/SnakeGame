package com.ossobo.snake.fx;

import java.awt.Color;

/**
 * Partícula visual (sparks, poeira).
 * Representa uma partícula com posição, velocidade, vida e cor.
 */
public class Particle {
    final double x0, y0;      // posição inicial (imutável)
    double x, y;              // posição atual (calculada em update)
    final double vx, vy;
    final long born;
    final long life;
    final Color color;

    public Particle(double x, double y, double vx, double vy, long born, long life, Color color) {
        this.x0 = x;
        this.y0 = y;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.born = born;
        this.life = life;
        this.color = color;
    }

    public boolean isAlive(long currentTime) {
        return (currentTime - born) < life;
    }

    public void update(long currentTime, int cellSize) {
        double t = (currentTime - born) / (double) life;  // 0.0 a 1.0
        x = x0 + vx * t * 2;
        y = y0 + vy * t * 2 + 0.35 * t * t;
    }
}
