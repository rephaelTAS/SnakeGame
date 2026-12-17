package com.ossobo.snake.ui.screens;

import com.ossobo.snake.core.State;
import com.ossobo.snake.storage.Profile;
import com.ossobo.snake.ui.theme.Theme;
import com.ossobo.snake.util.Draw;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.Map;

/**
 * Overlays modais: Pronto, Pausado, Fim de Jogo, Vitória.
 */
public class OverlayScreen {
    private record ButtonSpec(String key, String label, boolean danger) {}

    private final Profile profile;

    public OverlayScreen(Profile profile) {
        this.profile = profile;
    }

    public void draw(Graphics2D g, Map<String, Rectangle> hits, int width, int height,
                     State state, int score, int best, boolean isNewRecord,
                     String title, String subtitle, String hint, String difficultyTitle,
                     List<String[]> buttons) {
        g.setColor(new Color(5, 10, 14, 190));
        g.fillRect(0, 0, width, height);

        int w = 440, h = buttons.isEmpty() ? 245 : 330;
        int x = (width - w) / 2, y = (height - h) / 2;
        Draw.card(g, x, y, w, h, Theme.PANEL);

        String eyebrow = switch (state) {
            case WON -> "Vitória";
            case OVER -> "Fim de Jogo";
            case PAUSED -> "Pausado";
            default -> "";
        };

        g.setColor(Theme.GREEN);
        g.setFont(Draw.font(Font.BOLD, 12));
        Draw.center(g, eyebrow, width / 2, y + 40);

        g.setColor(Theme.TEXT);
        g.setFont(Draw.font(Font.BOLD, 31));
        Draw.center(g, title, width / 2, y + 83);

        g.setColor(Theme.MUTED);
        g.setFont(Draw.font(Font.PLAIN, 15));
        Draw.center(g, subtitle, width / 2, y + 113);

        g.setColor(Theme.GOLD);
        g.setFont(Draw.font(Font.BOLD, 34));
        Draw.center(g, "" + score, width / 2, y + 163);

        g.setColor(Theme.MUTED);
        g.setFont(Draw.font(Font.BOLD, 10));
        String recLine = "PONTOS     ·     RECORDE " + Math.max(score, best)
            + (isNewRecord ? "  ·  NOVO RECORDE" : "");
        Draw.center(g, recLine, width / 2, y + 185);

        if (!hint.isEmpty()) {
            g.setColor(Theme.MUTED);
            g.setFont(Draw.font(Font.PLAIN, 12));
            Draw.center(g, hint, width / 2, y + 211);
        }

        int by = y + h - 60;
        for (int i = 0; i < buttons.size(); i++) {
            String[] b = buttons.get(i);
            int bw = buttons.size() == 3 ? 125 : 150;
            int bx = width / 2 - buttons.size() * bw / 2 + i * bw;
            Draw.button(g, b[0], bx, by, bw - 9, 42, b[1], false, hits);
        }
    }
}