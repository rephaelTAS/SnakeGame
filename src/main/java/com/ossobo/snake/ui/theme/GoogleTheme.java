package com.ossobo.snake.ui.theme;

import java.awt.Color;
import java.awt.Font;

/**
 * Tema estilo Google Snake (img1).
 * Fundo escuro, tabuleiro xadrez verde-claro, cobra arredondada.
 */
public class GoogleTheme implements Theme {
    @Override
    public Color grid1() { return new Color(166, 202, 124); } // verde claro
    @Override
    public Color grid2() { return new Color(143, 181, 107); } // verde escuro
    @Override
    public Color cellFrame() { return new Color(166, 202, 124); }
    @Override
    public Color apple() { return new Color(237, 28, 36); } // vermelho maçã
    @Override
    public Color goldRing() { return new Color(255, 202, 80); }
    @Override
    public Font font(int style, int size) { return new Font("SansSerif", style, size); }
}