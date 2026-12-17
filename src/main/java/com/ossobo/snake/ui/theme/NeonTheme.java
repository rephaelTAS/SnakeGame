package com.ossobo.snake.ui.theme;

import java.awt.Color;
import java.awt.Font;

/**
 * Tema neon (img4).
 * Fundo preto, cobra vermelha/neon, comida azul.
 */
public class NeonTheme implements Theme {
    @Override
    public Color grid1() { return new Color(0, 0, 0); }
    @Override
    public Color grid2() { return new Color(0, 0, 0); }
    @Override
    public Color cellFrame() { return new Color(255, 255, 255); }
    @Override
    public Color apple() { return new Color(0, 100, 255); } // comida azul
    @Override
    public Color goldRing() { return new Color(255, 255, 0); }
    @Override
    public Font font(int style, int size) { return new Font("Monospaced", style, size); }
}