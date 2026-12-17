package com.ossobo.snake.ui.theme;

import java.awt.Color;

/**
 * Interface de tema visual para o Swing.
 * Define cores, fontes e estilos usados na renderização.
 */
public interface Theme {
    Color BG = new Color(12, 18, 25);
    Color PANEL = new Color(22, 31, 40);
    Color MUTED = new Color(139, 157, 169);
    Color TEXT = new Color(239, 245, 247);
    Color GREEN = new Color(89, 224, 147);
    Color GOLD = new Color(255, 202, 80);
    Color RED = new Color(255, 80, 80);

    Color grid1();
    Color grid2();
    Color cellFrame();
    Color apple();
    Color goldRing();

    java.awt.Font font(int style, int size);
}