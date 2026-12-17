package com.ossobo.snake.ui.screens;

import com.ossobo.snake.core.Difficulty;
import com.ossobo.snake.core.Mode;
import com.ossobo.snake.storage.Profile;
import com.ossobo.snake.ui.theme.Theme;
import com.ossobo.snake.util.Draw;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Map;

/**
 * Tela inicial: título + seleção de modo e dificuldade.
 */
public class HomeScreen {
    private final Profile profile;
    private final Theme theme;

    public HomeScreen(Profile profile, Theme theme) {
        this.profile = profile;
        this.theme = theme;
    }

    public void draw(Graphics2D g, Map<String, Rectangle> hits, int width, int height,
                     int focusedMode, int focusedDifficulty) {
        Draw.header(g, "COBRINHA", "Arcade clássico, com novas voltas.", width,
                Theme.GREEN, Theme.TEXT, Theme.MUTED);

        Mode[] modes = Mode.values();
        Difficulty[] diffs = Difficulty.values();
        int modeCount = Math.min(3, modes.length);
        int diffCount = Math.min(4, diffs.length);

        int y = 190;
        for (int i = 0; i < modeCount; i++) {
            Mode m = modes[i];
            int yy = y + i * 126;
            Draw.card(g, 130, yy, width - 260, 102, Theme.PANEL);
            g.setColor(i == focusedMode ? Theme.GREEN : Theme.TEXT);
            g.setFont(Draw.font(Font.BOLD, 22));
            g.drawString((i + 1) + "   " + m.title, 160, yy + 36);
            g.setColor(Theme.MUTED);
            g.setFont(Draw.font(Font.PLAIN, 14));
            g.drawString(m.desc, 160, yy + 62);
            g.setColor(Theme.GOLD);
            g.setFont(Draw.font(Font.BOLD, 12));
            g.drawString("RECORDES", 160, yy + 83);

            int px = width - 390;
            for (int d = 0; d < diffCount; d++) {
                Difficulty diff = diffs[d];
                String abbrev = diff.title.substring(0, Math.min(3, diff.title.length())).toUpperCase();
                Draw.pill(g, px + d * 58, yy + 29, 50, 32, abbrev, d == focusedDifficulty);
                g.setColor(Theme.MUTED);
                g.setFont(Draw.font(Font.PLAIN, 10));
                int record = profile.best(m, diff);
                String best = record == 0 ? "—" : String.valueOf(record);
                g.drawString(best, px + d * 58 + 18, yy + 78);
            }
            Draw.button(g, "play:" + i, 130, yy, width - 260, 102, "", false, hits);
        }

        Draw.button(g, "records", 150, 600, 190, 48, "Recordes", false, hits);
        Draw.button(g, "settings", width - 340, 600, 190, 48, "Configurações", false, hits);
        g.setColor(Theme.MUTED);
        g.setFont(Draw.font(Font.PLAIN, 13));
        Draw.center(g, "A cada 5 bolinhas, uma dourada vale 5 pontos — e some rápido.", width / 2, 690);
    }
}
