package com.ossobo.snake.ui.theme;

import java.awt.Color;
import java.awt.Font;

/**
 * Tema LCD retrô (img3).
 * Fundo cinza-oliva, cobra pixelizada preta.
 */
public class RetroTheme implements Theme {
    @Override
    public Color grid1() { return new Color(219, 212, 131); } // amarelo-oliva
    @Override
    public Color grid2() { return new Color(204, 198, 116); }
    @Override
    public Color cellFrame() { return new Color(190, 184, 102); }
    @Override
    public Color apple() { return new Color(237, 28, 36); }
    @Override
    public Color goldRing() { return new Color(255, 202, 80); }
    @Override
    public Font font(int style, int size) { return new Font("Monospaced", style, size); }
}