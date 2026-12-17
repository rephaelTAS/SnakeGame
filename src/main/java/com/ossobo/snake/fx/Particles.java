package com.ossobo.snake.fx;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Gerencia partículas (sparks, poeira).
 * Partículas têm vida limitada e são renderizadas com fade-out.
 */
public class Particles {
    private final List<Particle> particles = new ArrayList<>();
    private final Color defaultColor = Color.GREEN;

    public void add(Particle p) {
        particles.add(p);
    }

    public void clear() { particles.clear(); }

    public void update(List<Particle> allParticles, long currentTime, int cellSize) {
        particles.removeIf(p -> !p.isAlive(currentTime));
        for (Particle p : particles) {
            p.update(currentTime, cellSize);
        }
    }

    public void draw(java.awt.Graphics2D g, int ox, int oy, int cellSize, long currentTime) {
        for (Particle p : particles) {
            p.update(currentTime, cellSize);
            float t = Math.max(0f, Math.min(1f, (currentTime - p.born) / (float) p.life));
            g.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(),
                Math.round(255 * (1f - t))));
            double size = Math.max(2, cellSize * 0.14);
            g.fill(new java.awt.geom.Ellipse2D.Double(p.x * cellSize + ox, p.y * cellSize + oy, size, size));
        }
    }
}
