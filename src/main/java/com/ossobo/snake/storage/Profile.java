package com.ossobo.snake.storage;

import com.ossobo.snake.core.Difficulty;
import com.ossobo.snake.core.Mode;
import com.ossobo.snake.core.Skin;
import java.util.prefs.Preferences;

/**
 * Persistência do perfil do jogador.
 * Recordes independentes por (Modo × Dificuldade) = 12 combinações.
 * Preferências globais: som e skin.
 * Uma classe, uma responsabilidade: ler/escrever preferências do usuário.
 */
public class Profile {
    private final Preferences prefs = Preferences.userNodeForPackage(Profile.class);

    public boolean soundEnabled() {
        return prefs.getBoolean("soundEnabled", true);
    }

    public void soundEnabled(boolean v) {
        prefs.putBoolean("soundEnabled", v);
    }

    public Skin skin() {
        try {
            return Skin.valueOf(prefs.get("snakeSkin", "CLASSIC"));
        } catch (Exception e) {
            return Skin.CLASSIC;
        }
    }

    public void skin(Skin s) {
        prefs.put("snakeSkin", s.name());
    }

    public int best(Mode m, Difficulty d) {
        return prefs.getInt(key(m, d), 0);
    }

    public void best(Mode m, Difficulty d, int v) {
        prefs.putInt(key(m, d), v);
    }

    public void reset() {
        for (Mode m : Mode.values()) {
            for (Difficulty d : Difficulty.values()) {
                prefs.remove(key(m, d));
            }
        }
    }

    private String key(Mode m, Difficulty d) {
        return m.name().toLowerCase() + "_" + d.name().toLowerCase();
    }
}