package com.ossobo.snake.ui;

import com.ossobo.snake.core.Cell;
import com.ossobo.snake.core.Difficulty;
import com.ossobo.snake.core.Dir;
import com.ossobo.snake.core.GameLogic;
import com.ossobo.snake.core.Mode;
import com.ossobo.snake.core.Skin;
import com.ossobo.snake.core.State;
import com.ossobo.snake.storage.Profile;
import com.ossobo.snake.ui.components.BoardRenderer;
import com.ossobo.snake.ui.components.FoodRenderer;
import com.ossobo.snake.ui.components.SnakeRenderer;
import com.ossobo.snake.ui.screens.*;
import com.ossobo.snake.ui.theme.GoogleTheme;
import com.ossobo.snake.ui.theme.NeonTheme;
import com.ossobo.snake.ui.theme.RetroTheme;
import com.ossobo.snake.ui.theme.Theme;
import com.ossobo.snake.ui.theme.WhiteTheme;
import com.ossobo.snake.audio.SoundSynthesizer;
import com.ossobo.snake.fx.Particle;
import com.ossobo.snake.fx.Particles;
import com.ossobo.snake.fx.ScorePop;
import com.ossobo.snake.util.Draw;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Painel principal do jogo Swing.
 * Orquestra: GameLogic (simulação), GameScreen (tabuleiro+HUD),
 * telas (Home/Dificuldade/Settings/Records/Overlays), áudio e input.
 *
 * Velocidade: cada dificuldade define seu próprio intervalo de tick,
 * corrigindo o bug anterior onde todos rodavam na mesma velocidade.
 *
 * Interpolação visual: desenha entre ticks para movimento suave.
 */
public class GamePanel extends JPanel {
    private static final int GRID_SIZE = GameLogic.GRID_SIZE;

    // Estado do jogo
    private GameLogic game;
    private Profile profile = new Profile();
    private SoundSynthesizer sound = new SoundSynthesizer();

    // Tema por skin
    private final Map<Skin, Theme> themes = new HashMap<>();
    private Theme currentTheme;

    // Renderers do tabuleiro
    private BoardRenderer boardRenderer;
    private FoodRenderer foodRenderer;
    private SnakeRenderer snakeRenderer;

    // Telas
    private HomeScreen homeScreen;
    private DifficultyScreen difficultyScreen;
    private SettingsScreen settingsScreen;
    private RecordsScreen recordsScreen;
    private GameScreen gameScreen;
    private OverlayScreen overlayScreen;

    // UI state
    private State uiState = State.HOME;
    private int focusedMode = 0;
    private int focusedDifficulty = 1;
    private boolean resetConfirm = false;
    private Mode selectedMode = Mode.WRAP;  // guarda modo selecionado no menu
    private Skin currentSkin = Skin.CLASSIC;  // guarda skin atual para restart() e skin persistida
    private boolean newRecord;

    // Input handlers
    private final Map<String, Rectangle> hits = new HashMap<>();
    private final Particles particles = new Particles();
    private final List<ScorePop> scorePops = new ArrayList<>();
    private final List<FxRing> rings = new ArrayList<>();
    private final Random fxRandom = new Random();
    private long shakeUntil, deathFlashUntil, wrapFlashUntil, mazeFlashUntil, pulseUntil;
    private Color flashColor = Color.RED;
    private record FxRing(Cell cell, Color color, long born, long life) {}

    // Loop de jogo
    private long lastTick = System.currentTimeMillis();
    private long accumulator = 0;
    private long lastRender = System.currentTimeMillis();
    private final int FPS = 60;
    private final long frameIntervalMs = 1000 / FPS;
    private boolean running = true;

    public GamePanel() {
        setPreferredSize(new Dimension(960, 800));
        setFocusable(true);
        setBackground(Color.BLACK);

        // Temas por skin
        themes.put(Skin.CLASSIC, new GoogleTheme());
        themes.put(Skin.SUNGLASSES, new WhiteTheme());
        themes.put(Skin.SUNFLOWER, new RetroTheme());
        themes.put(Skin.PRIDE, new NeonTheme());
        currentSkin = profile.skin();
        currentTheme = themes.get(currentSkin);

        boardRenderer = new BoardRenderer(currentTheme);
        foodRenderer = new FoodRenderer(currentTheme);
        snakeRenderer = new SnakeRenderer(currentTheme, currentSkin);

        homeScreen = new HomeScreen(profile, currentTheme);
        difficultyScreen = new DifficultyScreen(profile);
        settingsScreen = new SettingsScreen(profile, snakeRenderer);
        recordsScreen = new RecordsScreen(profile);
        gameScreen = new GameScreen(currentTheme, profile, Skin.CLASSIC);
        overlayScreen = new OverlayScreen(profile);

        // Inicia novo jogo
        newGame(Mode.WRAP, Difficulty.MEDIO, currentSkin);

        // Timer de renderização + tick (60 FPS)
        Timer renderTimer = new Timer((int) frameIntervalMs, e -> {
            tick();
            repaint();
        });
        renderTimer.start();

        // Input teclado
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                key(e);
            }
        });

        // Input mouse
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                click(e.getPoint());
            }
        });

        // Pausa ao perder foco
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (uiState == State.RUNNING) {
                    uiState = State.PAUSED;
                    game.setState(State.PAUSED);
                    accumulator = 0;
                    lastTick = System.currentTimeMillis();
                }
            }
        });
    }

    private void newGame(Mode mode, Difficulty difficulty, Skin skin) {
        game = new GameLogic(mode, difficulty);
        selectedMode = mode;
        currentSkin = skin;
        currentTheme = themes.get(skin);
        boardRenderer = new BoardRenderer(currentTheme);
        foodRenderer = new FoodRenderer(currentTheme);
        snakeRenderer = new SnakeRenderer(currentTheme, skin);
        gameScreen = new GameScreen(currentTheme, profile, skin);
        settingsScreen = new SettingsScreen(profile, snakeRenderer);
        uiState = State.READY;
        game.setState(State.READY);
        newRecord = false;
        accumulator = 0;
        lastTick = System.currentTimeMillis();
        particles.clear();
        scorePops.clear();
        rings.clear();
        shakeUntil = deathFlashUntil = wrapFlashUntil = mazeFlashUntil = pulseUntil = 0;
    }

    public void restart() {
        if (game != null) {
            newGame(game.mode(), game.difficulty(), currentSkin);
        }
    }

    public void tick() {
        long now = System.currentTimeMillis();
        if (uiState != State.RUNNING) {
            lastTick = now;
            return;
        }
        accumulator += Math.min(100, Math.max(0, now - lastTick));
        lastTick = now;
        int ticks = 0;
        while (ticks < 4 && uiState == State.RUNNING) {
            long interval = game.tickIntervalMs();
            if (accumulator < interval) break;
            long oldScore = game.score();
            int oldSmallCount = game.smallFruitsEaten();
            Cell oldGold = game.gold();
            Cell oldFood = game.food();
            int oldMazeVersion = game.mazeVersion();
            Cell oldHead = game.snake().peekFirst();
            Dir oldDir = game.direction();
            game.tick();
            accumulator -= interval;
            ticks++;

            if (game.smallFruitsEaten() > oldSmallCount) {
                int eaten = game.smallFruitsEaten();
                sound.play(690 + Math.min(280, (eaten - 1) * 28), 950 + Math.min(280, (eaten - 1) * 28), 80);
                scorePops.add(new ScorePop("+1", oldFood.x() + .5, oldFood.y() + .5, now, Theme.GREEN));
                burst(oldFood, 12, Theme.GREEN);
                pulseUntil = now + 210;
            } else if (game.score() > oldScore) {
                sound.playEatGold();
                Cell where = oldGold != null ? oldGold : oldHead;
                scorePops.add(new ScorePop("+5", where.x() + .5, where.y() + .5, now, Theme.GOLD));
                burst(where, 24, Theme.GOLD);
                rings.add(new FxRing(where, Theme.GOLD, now, 500));
                pulseUntil = now + 210;
            }
            if (oldGold == null && game.gold() != null) {
                sound.playGoldSpawn();
                rings.add(new FxRing(game.gold(), Theme.GOLD, now, 500));
                burst(game.gold(), 14, Theme.GOLD);
            }
            else if (oldGold != null && game.gold() == null && game.score() == oldScore) sound.playGoldExpire();

            if (oldHead != null && (oldHead.x() + oldDir.x < 0 || oldHead.x() + oldDir.x >= GRID_SIZE
                    || oldHead.y() + oldDir.y < 0 || oldHead.y() + oldDir.y >= GRID_SIZE)) {
                sound.playWrap();
                wrapFlashUntil = now + 320;
                flashColor = Theme.GREEN;
                rings.add(new FxRing(oldHead, Theme.GREEN, now, 420));
                burst(oldHead, 12, Theme.GREEN);
            }
            if (game.mazeVersion() != oldMazeVersion) {
                sound.playMazeShift();
                mazeFlashUntil = now + 420;
            }

            // Verificar se terminou (o GameLogic atualiza seu state interno)
            if (game.state() == State.OVER || game.state() == State.WON) {
                uiState = game.state();
                if (game.state() == State.OVER) {
                    sound.playGameOver();
                    shakeUntil = now + 420;
                    deathFlashUntil = now + 420;
                    flashColor = Theme.RED;
                    burst(oldHead, 28, Theme.RED);
                } else {
                    sound.playWin();
                    rings.add(new FxRing(oldHead, Theme.GOLD, now, 650));
                    burst(oldHead, 30, Theme.GOLD);
                }
                int finalScore = (int) Math.min(Integer.MAX_VALUE, game.score());
                newRecord = finalScore > profile.best(game.mode(), game.difficulty());
                if (newRecord)
                    profile.best(game.mode(), game.difficulty(), finalScore);
                break;
            }
        }
        if (ticks == 4 && accumulator >= game.tickIntervalMs()) accumulator %= game.tickIntervalMs();
    }

    // ==================== Renderização com interpolação ====================
    @Override
    protected void paintComponent(Graphics raw) {
        super.paintComponent(raw);
        Graphics2D g = (Graphics2D) raw.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        hits.clear();

        long now = System.currentTimeMillis();
        double alpha = (double) accumulator / (double) game.tickIntervalMs();
        if (alpha > 1.0) alpha = 1.0;
        if (alpha < 0.0) alpha = 0.0;

        switch (uiState) {
            case HOME -> homeScreen.draw(g, hits, getWidth(), getHeight(), focusedMode, focusedDifficulty);
            case DIFFICULTY -> difficultyScreen.draw(g, hits, getWidth(), getHeight(), selectedMode, focusedDifficulty);
            case SETTINGS -> settingsScreen.draw(g, hits, getWidth(), getHeight(), getCurrentSkin(), resetConfirm);
            case RECORDS -> recordsScreen.draw(g, hits, getWidth(), getHeight());
            default -> drawGame(g, alpha);
        }

        g.dispose();
    }

    private void drawGame(Graphics2D g, double alpha) {
        long now = System.currentTimeMillis();
        int cellSize = Math.min((getHeight() - 150) / GRID_SIZE, (getWidth() - 140) / GRID_SIZE);
        int board = cellSize * GRID_SIZE;
        int left = (getWidth() - board) / 2;
        int top = (getHeight() - board) / 2 + 25;
        Graphics2D boardGraphics = (Graphics2D) g.create();
        if (shakeUntil > now) boardGraphics.translate(fxRandom.nextInt(9) - 4, fxRandom.nextInt(9) - 4);
        double scoreScale = 1.0;
        if (pulseUntil > now) {
            double progress = 1.0 - (pulseUntil - now) / 210.0;
            scoreScale = progress < .5 ? 1.0 + progress * .12 : 1.06 - (progress - .5) * .12;
        }
        gameScreen.draw(boardGraphics, game, getWidth(), getHeight(), alpha, scoreScale);
        boardGraphics.dispose();
        drawGameEffects(g, left, top, board, cellSize, now);

        // Overlays modais
        int score = (int) game.score();
        int best = profile.best(game.mode(), game.difficulty());
        boolean isNewRecord = newRecord;

        List<String[]> buttons = new ArrayList<>();
        String title = "";
        String subtitle = "";
        String hint = "";
        switch (uiState) {
            case READY -> {
                title = "PRONTO?";
                subtitle = "A cobra está à espera.";
                hint = "Pressione uma direção ou Espaço para começar";
                buttons = List.of();
            }
            case PAUSED -> {
                title = "PAUSADO";
                subtitle = "Respire. A cobrinha também.";
                hint = "";
                buttons = List.of(
                    new String[]{"continue", "Continuar", "false"},
                    new String[]{"menu", "Voltar ao menu", "false"}
                );
            }
            case OVER -> {
                title = "FIM DE JOGO";
                subtitle = game.gameOverReason().isEmpty() ? "Você perdeu!" : game.gameOverReason();
                hint = "";
                buttons = List.of(
                    new String[]{"restart", "Jogar novamente", "false"},
                    new String[]{"change", "Mudar nível", "false"},
                    new String[]{"menu", "Voltar ao menu", "false"}
                );
                // Som de game over na transição
            }
            case WON -> {
                title = "VITÓRIA";
                subtitle = "O tabuleiro inteiro é seu!";
                hint = "";
                buttons = List.of(
                    new String[]{"restart", "Jogar novamente", "false"},
                    new String[]{"change", "Mudar nível", "false"},
                    new String[]{"menu", "Voltar ao menu", "false"}
                );
                // Som de vitória na transição
            }
        }

        if (uiState == State.OVER || uiState == State.WON || uiState == State.PAUSED || uiState == State.READY) {
            overlayScreen.draw(g, hits, getWidth(), getHeight(),
                uiState, score, best, isNewRecord,
                title, subtitle, hint,
                game.difficulty().title,
                buttons);
        }
    }

    private void drawGameEffects(Graphics2D g, int left, int top, int board, int cell, long now) {
        particles.update(List.of(), now, cell);
        scorePops.removeIf(p -> !p.isAlive(now));
        rings.removeIf(r -> now - r.born() >= r.life());
        particles.draw(g, left, top, cell, now);
        for (ScorePop pop : scorePops) pop.draw(g, left, top, cell, now);
        for (FxRing ring : rings) {
            float t = Math.min(1f, (now - ring.born()) / (float) ring.life());
            int radius = Math.max(2, Math.round(cell * (0.25f + t * 1.8f)));
            g.setColor(new Color(ring.color().getRed(), ring.color().getGreen(), ring.color().getBlue(),
                Math.round(190 * (1f - t))));
            int cx = left + ring.cell().x() * cell + cell / 2;
            int cy = top + ring.cell().y() * cell + cell / 2;
            g.setStroke(new BasicStroke(2f));
            g.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
        }
        if (deathFlashUntil > now || wrapFlashUntil > now) {
            long until = Math.max(deathFlashUntil, wrapFlashUntil);
            long duration = deathFlashUntil > now ? 420 : 320;
            int alpha = (int) (105 * Math.max(0, until - now) / (double) duration);
            g.setColor(new Color(flashColor.getRed(), flashColor.getGreen(), flashColor.getBlue(), alpha));
            g.setStroke(new BasicStroke(5f));
            g.drawRoundRect(left - 3, top - 3, board + 6, board + 6, 18, 18);
        }
        if (mazeFlashUntil > now) {
            g.setColor(new Color(150, 210, 225, 65));
            g.setStroke(new BasicStroke(3f));
            g.drawRoundRect(left, top, board, board, 14, 14);
        }
    }

    private void burst(Cell cell, int count, Color color) {
        if (cell == null) return;
        long now = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            double angle = fxRandom.nextDouble() * Math.PI * 2;
            double speed = .15 + fxRandom.nextDouble() * .8;
            particles.add(new Particle(cell.x() + .5, cell.y() + .5, Math.cos(angle) * speed,
                Math.sin(angle) * speed, now, 300 + fxRandom.nextInt(401), color));
        }
    }

    // ==================== Input teclado ====================
    private void key(KeyEvent e) {
        int k = e.getKeyCode();

        // Tecla M global para som em todos os estados
        if (k == KeyEvent.VK_M) {
            sound.setSoundEnabled(!sound.soundEnabled());
            if (sound.soundEnabled()) sound.playUiToggle();
            repaint();
            return;
        }

        if (uiState == State.HOME) {
            if (k == KeyEvent.VK_1) { selectedMode = Mode.WRAP; newGame(selectedMode, Difficulty.values()[focusedDifficulty], getCurrentSkin()); return; }
            if (k == KeyEvent.VK_2) { selectedMode = Mode.CLASSIC; newGame(selectedMode, Difficulty.values()[focusedDifficulty], getCurrentSkin()); return; }
            if (k == KeyEvent.VK_3) { selectedMode = Mode.MAZE; newGame(selectedMode, Difficulty.values()[focusedDifficulty], getCurrentSkin()); return; }
            if (k == KeyEvent.VK_UP) focusedMode = (focusedMode + 2) % 3;
            if (k == KeyEvent.VK_DOWN) focusedMode = (focusedMode + 1) % 3;
            if (k == KeyEvent.VK_LEFT) focusedDifficulty = (focusedDifficulty + 3) % 4;
            if (k == KeyEvent.VK_RIGHT) focusedDifficulty = (focusedDifficulty + 1) % 4;
            if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) {
                Mode m = Mode.values()[focusedMode];
                Difficulty d = Difficulty.values()[focusedDifficulty];
                selectedMode = m;
                newGame(m, d, getCurrentSkin());
            }
            if (k == KeyEvent.VK_R) uiState = State.RECORDS;
            if (k == KeyEvent.VK_S) uiState = State.SETTINGS;
            repaint();
            return;
        }

        if (uiState == State.DIFFICULTY) {
            if (k == KeyEvent.VK_LEFT) focusedDifficulty = (focusedDifficulty + 3) % 4;
            else if (k == KeyEvent.VK_RIGHT) focusedDifficulty = (focusedDifficulty + 1) % 4;
            else if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE)
                newGame(selectedMode, Difficulty.values()[focusedDifficulty], getCurrentSkin());
            else if (k == KeyEvent.VK_ESCAPE) uiState = State.HOME;
            repaint();
            return;
        }

        if (uiState == State.SETTINGS) {
            if (k == KeyEvent.VK_ESCAPE) uiState = State.HOME;
            else if (k >= KeyEvent.VK_1 && k <= KeyEvent.VK_4) {
                Skin selected = Skin.values()[k - KeyEvent.VK_1];
                profile.skin(selected);
                currentSkin = selected;
                currentTheme = themes.get(selected);
                snakeRenderer = new SnakeRenderer(currentTheme, selected);
                settingsScreen = new SettingsScreen(profile, snakeRenderer);
                gameScreen = new GameScreen(currentTheme, profile, selected);
            } else if (k == KeyEvent.VK_R) {
                if (resetConfirm) { profile.reset(); resetConfirm = false; }
                else resetConfirm = true;
            }
            repaint();
            return;
        }

        if (uiState == State.RUNNING || uiState == State.READY) {
            boolean directionPressed = k == KeyEvent.VK_UP || k == KeyEvent.VK_W || k == KeyEvent.VK_DOWN
                || k == KeyEvent.VK_S || k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A
                || k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D;
            if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W) game.turn(Dir.UP);
            if (k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) game.turn(Dir.DOWN);
            if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) game.turn(Dir.LEFT);
            if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) game.turn(Dir.RIGHT);
            if (uiState == State.READY && directionPressed) {
                uiState = State.RUNNING;
                game.setState(State.RUNNING);
                accumulator = 0;
                lastTick = System.currentTimeMillis();
                sound.playStart();
            }
            if (uiState == State.READY && k == KeyEvent.VK_SPACE) {
                uiState = State.RUNNING;
                game.setState(State.RUNNING);
                accumulator = 0;
                lastTick = System.currentTimeMillis();
                sound.playStart();
            } else if (uiState == State.RUNNING && (k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_SPACE)) {
                uiState = State.PAUSED;
                game.setState(State.PAUSED);
                accumulator = 0;
                lastTick = System.currentTimeMillis();
            }
            if (k == KeyEvent.VK_R) restart();
            repaint();
            return;
        }

        if (uiState == State.PAUSED) {
            if (k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_SPACE) {
                uiState = State.RUNNING;
                game.setState(State.RUNNING);
                accumulator = 0;
                lastTick = System.currentTimeMillis();
            }
            if (k == KeyEvent.VK_R) restart();
            repaint();
            return;
        }

        if (uiState == State.OVER || uiState == State.WON) {
            if (k == KeyEvent.VK_ESCAPE) uiState = State.HOME;
            if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_R) restart();
            if (k == KeyEvent.VK_N) {
                focusedDifficulty = game.difficulty().ordinal();
                uiState = State.DIFFICULTY;
            }
            repaint();
            return;
        }

        if (k == KeyEvent.VK_ESCAPE) uiState = State.HOME;
        repaint();
    }

    // ==================== Input mouse ====================
    private void click(Point p) {
        String action = null;
        for (var entry : hits.entrySet()) {
            if (entry.getValue().contains(p)) {
                action = entry.getKey();
                break;
            }
        }
        if (action == null) return;

        sound.playUiClick();

        if (action.startsWith("play:")) {
            int i = Integer.parseInt(action.substring(5));
            Mode m = Mode.values()[i];
            selectedMode = m;
            uiState = State.DIFFICULTY;
            focusedMode = i;
        } else if (action.startsWith("diff:")) {
            int i = Integer.parseInt(action.substring(5));
            Difficulty d = Difficulty.values()[i];
            newGame(selectedMode, d, getCurrentSkin());
        } else if (action.equals("records")) {
            uiState = State.RECORDS;
        } else if (action.equals("settings")) {
            uiState = State.SETTINGS;
        } else if (action.equals("back")) {
            uiState = State.HOME;
            resetConfirm = false;
        } else if (action.equals("sound")) {
            sound.setSoundEnabled(!sound.soundEnabled());
            if (sound.soundEnabled()) sound.playUiToggle();
        } else if (action.startsWith("skin:")) {
            int i = Integer.parseInt(action.substring(5));
            Skin s = Skin.values()[i];
            profile.skin(s);
            currentSkin = s;
            // Aplica tema imediatamente (mantém na tela de configurações)
            currentTheme = themes.get(s);
            snakeRenderer = new SnakeRenderer(currentTheme, s);
            settingsScreen = new SettingsScreen(profile, snakeRenderer);
            gameScreen = new GameScreen(currentTheme, profile, s);
            // NÃO reinicia o jogo, mantém na tela de settings
            uiState = State.SETTINGS;
        } else if (action.equals("reset")) {
            if (resetConfirm) {
                profile.reset();
                resetConfirm = false;
            } else {
                resetConfirm = true;
            }
        } else if (action.equals("continue")) {
            uiState = State.RUNNING;
            game.setState(State.RUNNING);
            accumulator = 0;
            lastTick = System.currentTimeMillis();
        } else if (action.equals("restart")) {
            restart();
        } else if (action.equals("menu")) {
            uiState = State.HOME;
        } else if (action.equals("change")) {
            focusedDifficulty = game.difficulty().ordinal();
            uiState = State.DIFFICULTY;
        }
        repaint();
    }

    // Helpers
    private Skin getCurrentSkin() {
        return currentSkin;
    }

    public void setTickInterval(long ms) {
        // placeholder - velocidade gerenciada internamente pelo GameLogic
    }
}
