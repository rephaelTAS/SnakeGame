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
 * Tela de recordes: tabela de melhores pontuações por modo e dificuldade.
 */
public class RecordsScreen {
    private final Profile profile;

    public RecordsScreen(Profile profile) {
        this.profile = profile;
    }

    public void draw(Graphics2D g, Map<String, Rectangle> hits, int width, int height) {
        Draw.header(g, "RECORDES", "Os melhores resultados, separados por modo e dificuldade.", width,
            Theme.GREEN, Theme.TEXT, Theme.MUTED);

        int x0 = 210, y0 = 250;
        g.setColor(Theme.MUTED);
        g.setFont(Draw.font(Font.BOLD, 13));
        for (int d = 0; d < 4; d++) {
            Draw.center(g, Difficulty.values()[d].title, x0 + 175 + d * 130, y0 - 25);
        }

        for (int m = 0; m < 3; m++) {
            int yy = y0 + m * 105;
            Mode mode = Mode.values()[m];
            g.setColor(Theme.TEXT);
            g.setFont(Draw.font(Font.BOLD, 17));
            g.drawString(mode.title, x0 - 100, yy + 35);
            for (int d = 0; d < 4; d++) {
                Draw.card(g, x0 + d * 130, yy, 112, 65, Theme.PANEL);
                g.setColor(Theme.GOLD);
                g.setFont(Draw.font(Font.BOLD, 23));
                Draw.center(g, "" + profile.best(mode, Difficulty.values()[d]),
                    x0 + d * 130 + 56, yy + 42);
            }
        }

        Draw.button(g, "back", width / 2 - 95, 620, 190, 48, "Voltar", false, hits);
    }
}