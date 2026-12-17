package com.ossobo.snake.ui.screens;

import com.ossobo.snake.core.Skin;
import com.ossobo.snake.storage.Profile;
import com.ossobo.snake.ui.components.SnakeRenderer;
import com.ossobo.snake.ui.theme.Theme;
import com.ossobo.snake.util.Draw;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Map;

/**
 * Tela de configurações: som, skin e reset de recordes.
 */
public class SettingsScreen {
    private final Profile profile;
    private final SnakeRenderer snakeRenderer;

    public SettingsScreen(Profile profile, SnakeRenderer snakeRenderer) {
        this.profile = profile;
        this.snakeRenderer = snakeRenderer;
    }

    public void draw(Graphics2D g, Map<String, Rectangle> hits, int width, int height,
                     Skin currentSkin, boolean resetConfirm) {
        Draw.header(g, "CONFIGURAÇÕES", "As suas preferências ficam guardadas neste dispositivo.", width,
            Theme.GREEN, Theme.TEXT, Theme.MUTED);

        Draw.card(g, 120, 170, width - 240, 80, Theme.PANEL);
        g.setColor(Theme.TEXT);
        g.setFont(Draw.font(Font.BOLD, 18));
        g.drawString("Som", 155, 217);
        Draw.button(g, "sound", width - 285, 190, 120, 42,
            profile.soundEnabled() ? "Ligado" : "Desligado", false, hits);

        g.setColor(Theme.TEXT);
        g.setFont(Draw.font(Font.BOLD, 20));
        g.drawString("Skin da cobrinha", 120, 315);

        for (int i = 0; i < Skin.values().length; i++) {
            int x = 120 + i * 180;
            Skin s = Skin.values()[i];
            Draw.card(g, x, 340, 160, 155, Theme.PANEL);
            snakeRenderer.drawPreview(g, x + 80, 390, s);
            g.setColor(s == currentSkin ? Theme.GREEN : Theme.TEXT);
            g.setFont(Draw.font(Font.BOLD, 14));
            Draw.center(g, s.title + (s == currentSkin ? "  ✓" : ""), x + 80, 462);
            g.setColor(Theme.MUTED);
            g.setFont(Draw.font(Font.PLAIN, 11));
            Draw.center(g, s.desc, x + 80, 480);
            Draw.button(g, "skin:" + i, x, 340, 160, 155, "", false, hits);
        }

        Draw.button(g, "reset", 120, 555, 230, 48,
            resetConfirm ? "Confirmar reset" : "Resetar recordes", true, hits);
        Draw.button(g, "back", width - 310, 555, 190, 48, "Voltar", false, hits);
    }
}
