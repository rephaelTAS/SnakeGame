package com.ossobo.snake.audio;

import com.ossobo.snake.storage.Profile;
import java.util.prefs.Preferences;

/**
 * Síntese procedural de áudio.
 * Todos os sons são gerados em tempo real (senóides com ataque/decay).
 * Nenhum arquivo de áudio externo necessário.
 */
public class SoundSynthesizer {
    // Usa o mesmo nó de preferências que Profile para sincronizar som
    private final Preferences prefs = Preferences.userNodeForPackage(Profile.class);

    public boolean soundEnabled() {
        return prefs.getBoolean("soundEnabled", true);
    }

    public void setSoundEnabled(boolean enabled) {
        prefs.putBoolean("soundEnabled", enabled);
    }

    public void play(double fromHz, double toHz, int durationMs) {
        if (!soundEnabled()) return;
        new Thread(() -> {
            try {
                float rate = 22050f;
                int n = (int) (rate * durationMs / 1000);
                byte[] pcm = new byte[n * 2];
                for (int i = 0; i < n; i++) {
                    double p = i / (double) n;
                    double f = fromHz + (toHz - fromHz) * p;
                    double envelope = Math.min(1.0, i / (rate * 0.008))
                        * Math.min(1.0, (n - i) / (rate * 0.025));
                    double sample = Math.sin(2 * Math.PI * f * i / rate) * envelope * 0.22;
                    short v = (short) (sample * 32767);
                    pcm[i * 2] = (byte) v;
                    pcm[i * 2 + 1] = (byte) (v >> 8);
                }
                javax.sound.sampled.AudioFormat fmt =
                    new javax.sound.sampled.AudioFormat(rate, 16, 1, true, false);
                javax.sound.sampled.Clip clip = javax.sound.sampled.AudioSystem.getClip();
                clip.open(fmt, pcm, 0, pcm.length);
                clip.start();
                clip.addLineListener(e -> {
                    if (e.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
            } catch (Exception ignored) {
            }
        }, "sound-synth-" + System.nanoTime()).start();
    }

    // Eventos de áudio nomeados (conforme documentação do design)
    public void playStart() { play(430, 720, 130); }
    public void playEatSmall() { play(690, 950, 80); }
    public void playEatGold() { play(760, 1140, 100); play(1140, 1520, 130); }
    public void playGoldSpawn() { play(520, 1040, 220); }
    public void playGoldExpire() { play(460, 150, 280); }
    public void playWrap() { play(560, 290, 150); }
    public void playMazeShift() { play(175, 80, 300); }
    public void playGameOver() { play(310, 78, 520); }
    public void playWin() { play(660, 880, 180); play(990, 1320, 220); }
    public void playUiClick() { play(1080, 940, 42); }
    public void playUiToggle() { play(600, 1000, 40); }
}