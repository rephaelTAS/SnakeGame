package com.ossobo.snake.ui.theme;

import java.awt.Color;
import java.awt.Font;

/**
 * Tema branco/minimalista (img2).
 * Fundo verde-escuro, cobra branca/creme, olhos expressivos.
 */
public class WhiteTheme implements Theme {
    @Override
    public Color grid1() { return new Color(46, 90, 60); }
    @Override
    public Color grid2() { return new Color(42, 82, 55); }
    @Override
    public Color cellFrame() { return new Color(46, 90, 60); }
    @Override
    public Color apple() { return new Color(255, 0, 0); }
    @Override
    public Color goldRing() { return new Color(255, 202, 80); }
    @Override
    public Font font(int style, int size) { return new Font("SansSerif", style, size); }
}