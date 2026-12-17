package com.ossobo;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Main entry point for the Cobrinha game.
 * Modular structure:
 *   com.ossobo.snake.core       – game state/logic (no Swing)
 *   com.ossobo.snake.storage    – profile persistence
 *   com.ossobo.snake.audio      – procedural audio
 *   com.ossobo.snake.fx         – particles / screen effects
 *   com.ossobo.snake.ui         – Swing presentation (screens + renderers + theme)
 */
public final class SnakeGame {
    private SnakeGame() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Cobrinha");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setMinimumSize(new java.awt.Dimension(960, 800));
            frame.setContentPane(new com.ossobo.snake.ui.GamePanel());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}