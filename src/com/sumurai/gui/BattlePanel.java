// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import com.sumurai.engine.BattleEngine;
import com.sumurai.model.BattleOutcome;
import com.sumurai.model.Buff;
import com.sumurai.model.Debuff;
import com.sumurai.model.Heal;
import com.sumurai.model.InvalidAnswerException;
import com.sumurai.model.MathProblem;
import com.sumurai.model.Move;
import com.sumurai.model.Shield;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.GeneralPath;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Battle screen matching the Sumurai dojo layout:
 * top level/timer/difficulty header row, compact upper-wall question scroll
 * that leaves the dojo floor and fighters unobstructed, floating fighter HUDs,
 * 6-slot wooden move rack, and a bottom parchment battle log scroll on the tatami floor.
 */
public final class BattlePanel extends JPanel {
    /** Timed status effects that can be shown under a fighter's HP bar. */
    public enum Effect { BUFF, DEBUFF }

    private static final int BATTLE_SECONDS = 60;
    private static final int ANSWER_SECONDS = 10;
    private static final int ANSWER_TICK_MS = 100;
    private static final int MOVE_COOLDOWN_REFRESH_MS = 100;
    private static final int FIRST_OPPONENT_MOVE_DELAY_MS = 3_000;
    private static final String ANSWER_PLACEHOLDER = "Type your answer";

    // Unified Sumurai dojo palette
    private static final Color SCROLL_LIGHT = new Color(250, 243, 228);
    private static final Color SCROLL_DARK = new Color(233, 217, 188);
    private static final Color INK_COLOR = new Color(34, 24, 24);
    private static final Color PLACEHOLDER_GRAY = new Color(128, 120, 110);
    private static final Color WOOD_DARK = new Color(62, 37, 22);
    private static final Color WOOD_MID = new Color(102, 64, 40);
    private static final Color WOOD_LIGHT = new Color(142, 95, 60);
    private static final Color RACK_OUTER = new Color(76, 46, 28);
    private static final Color RACK_INNER = new Color(52, 31, 18);
    private static final Color TATAMI_TOP = new Color(204, 178, 130);
    private static final Color TATAMI_BOTTOM = new Color(180, 152, 104);
    private static final Color TATAMI_SEAM = new Color(46, 36, 26);
    private static final Color BAR_DARK = new Color(50, 42, 37);
    private static final Color TIME_BAR_FILL = new Color(228, 210, 180);
    private static final Color PLAYER_HP = new Color(74, 168, 74);
    private static final Color OPPONENT_HP = new Color(178, 36, 36);
    private static final Color ANSWER_YELLOW = new Color(242, 201, 76);
    private static final Color ANSWER_URGENT = new Color(192, 57, 43);
    private static final Color ANSWER_TRACK = new Color(244, 237, 222);
    private static final Color ATTACK_RED = new Color(168, 34, 42);
    private static final Color READY_GOLD = new Color(218, 178, 74);
    private static final Color COOLDOWN_GREY = new Color(198, 198, 198);
    private static final Color CHIP_SHIELD_BG = new Color(212, 174, 96);
    private static final Color CHIP_BUFF_BG = new Color(92, 168, 92);
    private static final Color CHIP_DEBUFF_BG = new Color(184, 54, 54);
    private static final Color SUBMIT_DISABLED_BG = new Color(136, 122, 108);

    private final BattleEngine battleEngine;
    private final BiConsumer<BattleOutcome, BattleResultMetrics> onFinished;
    private final Runnable onMenu;
    private final List<Move> moves;
    private final MoveActionButton[] moveButtons;

    // Top scrolls & compact top-center timer plaque
    private final JLabel levelLabel = new JLabel("Level 1: Apprentice", SwingConstants.CENTER);
    private final JLabel difficultyLabel = new JLabel("Difficulty: Easy", SwingConstants.CENTER);
    private final ScrollBanner levelBanner = new ScrollBanner(levelLabel, 14, 16);
    private final ScrollBanner difficultyBanner = new ScrollBanner(difficultyLabel, 14, 16);

    private final JLabel timerLabel = new JLabel("Time left: 1:00", SwingConstants.CENTER);
    private final CountdownBar battleBar = new CountdownBar();
    private final TimerPlaquePanel timerPlaque = new TimerPlaquePanel();

    // Compact upper-center question scroll (leaves dojo floor & fighters unobstructed)
    private final JLabel questionLabel = new JLabel("Choose a move", SwingConstants.CENTER);
    private final CountdownBar answerBar = new CountdownBar();
    private final JTextField answerField = new JTextField();
    private final JButton submitButton = createSubmitButton();
    private final QuestionScrollPanel questionScroll = new QuestionScrollPanel();

    // Floating fighter HUDs
    private final JPanel playerHud;
    private final JPanel opponentHud;
    private final JProgressBar playerHealth = new JProgressBar();
    private final JProgressBar opponentHealth = new JProgressBar();
    private final StatusChip playerShield = new StatusChip(StatusIconType.SHIELD, CHIP_SHIELD_BG);
    private final StatusChip playerBuff = new StatusChip(StatusIconType.BUFF, CHIP_BUFF_BG);
    private final StatusChip playerDebuff = new StatusChip(StatusIconType.DEBUFF, CHIP_DEBUFF_BG);
    private final StatusChip opponentShield = new StatusChip(StatusIconType.SHIELD, CHIP_SHIELD_BG);
    private final StatusChip opponentBuff = new StatusChip(StatusIconType.BUFF, CHIP_BUFF_BG);
    private final StatusChip opponentDebuff = new StatusChip(StatusIconType.DEBUFF, CHIP_DEBUFF_BG);

    // Move rack & bottom tatami elements
    private final MoveRackPanel moveRack = new MoveRackPanel();
    private final JTextArea battleLog = new JTextArea();
    private final ScrollBanner logScrollBanner = new ScrollBanner(null, 16, 14);
    private final JButton menuButton = createCornerButton("Home");
    private final JButton forfeitButton = createCornerButton("Forfeit");

    private final Timer timer;
    private final Timer answerTimer;
    private final Timer opponentMoveTimer;
    private final Timer moveCooldownTimer;
    private final BattleArenaPanel arena;
    private final JLayeredPane rootStage;

    private int secondsRemaining = BATTLE_SECONDS;
    private int answeredTurns;
    private int correctAnswers;
    private int currentCorrectStreak;
    private int longestCorrectStreak;
    private long totalAnswerTimeMillis;
    private boolean finished;

    private Move pendingMove;
    private MathProblem pendingProblem;
    private long answerRemainingMs;
    private long answerStartedAt;
    private boolean answerWasRunning;
    private boolean opponentMoveWasRunning;
    private boolean opponentMoveHasActed;

    public BattlePanel(BattleEngine engine, Consumer<BattleOutcome> onFinished) {
        this(engine, onFinished, () -> { });
    }

    public BattlePanel(BattleEngine engine, Consumer<BattleOutcome> onFinished, Runnable onMenu) {
        this(engine, (outcome, metrics) -> onFinished.accept(outcome), onMenu);
    }

    public BattlePanel(BattleEngine engine,
                       BiConsumer<BattleOutcome, BattleResultMetrics> onFinished,
                       Runnable onMenu) {
        this.battleEngine = Objects.requireNonNull(engine, "engine");
        this.onFinished = Objects.requireNonNull(onFinished, "onFinished");
        this.onMenu = Objects.requireNonNull(onMenu, "onMenu");

        this.moves = Objects.requireNonNull(BattleEngine.createStandardMoves(), "availableMoves");
        this.moveButtons = new MoveActionButton[moves.size()];

        setOpaque(true);
        setLayout(new BorderLayout());

        String opponentName = battleEngine.getOpponent().getName();
        arena = new BattleArenaPanel(opponentName);
        levelLabel.setText("Level 1: " + opponentName);
        difficultyLabel.setText("Difficulty: Easy");

        playerHud = createFighterHud(
                battleEngine.getPlayer().getName(),
                battleEngine.getPlayer().getMaxHealth(),
                playerHealth, PLAYER_HP,
                playerShield, playerBuff, playerDebuff,
                false
        );
        opponentHud = createFighterHud(
                opponentName,
                battleEngine.getOpponent().getMaxHealth(),
                opponentHealth, OPPONENT_HP,
                opponentShield, opponentBuff, opponentDebuff,
                true
        );

        configureTopCenterHud();
        configureMoveRack();
        configureBottomArea();

        rootStage = new JLayeredPane() {
            @Override
            public void doLayout() {
                layoutBattleScene(getWidth(), getHeight());
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintTatamiFooter(g, getWidth(), getHeight());
            }
        };
        rootStage.setOpaque(false);

        rootStage.add(arena, Integer.valueOf(0));
        rootStage.add(levelBanner, Integer.valueOf(1));
        rootStage.add(difficultyBanner, Integer.valueOf(1));
        rootStage.add(playerHud, Integer.valueOf(1));
        rootStage.add(opponentHud, Integer.valueOf(1));
        rootStage.add(timerPlaque, Integer.valueOf(2));
        rootStage.add(questionScroll, Integer.valueOf(2));
        rootStage.add(moveRack, Integer.valueOf(2));
        rootStage.add(logScrollBanner, Integer.valueOf(2));
        rootStage.add(menuButton, Integer.valueOf(2));
        rootStage.add(forfeitButton, Integer.valueOf(2));

        add(rootStage, BorderLayout.CENTER);

        timer = new Timer(1000, event -> tickTimer());
        answerTimer = new Timer(ANSWER_TICK_MS, event -> tickAnswer());
        opponentMoveTimer = new Timer(battleEngine.getOpponentMoveIntervalMillis(),
                event -> tickOpponentMove());
        moveCooldownTimer = new Timer(MOVE_COOLDOWN_REFRESH_MS, event -> refreshMoveButtons());
        opponentMoveTimer.setInitialDelay(FIRST_OPPONENT_MOVE_DELAY_MS);
        clearQuestion();
        refreshBattleView();
        appendLog("Battle started against " + opponentName + ".");
        timer.start();
        opponentMoveTimer.start();
        moveCooldownTimer.start();
    }

    // ------------------------------------------------------------------
    // Public API
    // ------------------------------------------------------------------

    /** Sets the texts in the two scroll labels at the top (e.g. "Level 5: Apprentice Boss"). */
    public void setLevelInfo(String level, String difficulty) {
        if (level != null && !level.trim().isEmpty()) {
            levelLabel.setText(level.trim());
            levelBanner.fitLabelFont();
        }
        boolean hasDifficulty = difficulty != null && !difficulty.trim().isEmpty();
        difficultyLabel.setText(hasDifficulty ? difficulty.trim() : "");
        difficultyBanner.setVisible(hasDifficulty);
        if (hasDifficulty) {
            difficultyBanner.fitLabelFont();
        }
    }

    /** Shows remaining attack uses for an effect under the player's HP bar. */
    public void setPlayerEffect(Effect effect, int remainingAttacks) {
        applyEffect(playerBuff, playerDebuff, effect, remainingAttacks);
    }

    /** Shows remaining attack uses for an effect under the opponent's HP bar. */
    public void setOpponentEffect(Effect effect, int remainingAttacks) {
        applyEffect(opponentBuff, opponentDebuff, effect, remainingAttacks);
    }

    public void refreshBattleView() {
        int clampedSeconds = Math.max(0, secondsRemaining);
        int pHp = Math.max(0, battleEngine.getPlayer().getHealth());
        int pMaxHp = Math.max(1, battleEngine.getPlayer().getMaxHealth());
        int oHp = Math.max(0, battleEngine.getOpponent().getHealth());
        int oMaxHp = Math.max(1, battleEngine.getOpponent().getMaxHealth());

        playerHealth.setMaximum(pMaxHp);
        playerHealth.setValue(Math.min(pHp, pMaxHp));
        playerHealth.setString(pHp + "/" + pMaxHp + " HP");

        opponentHealth.setMaximum(oMaxHp);
        opponentHealth.setValue(Math.min(oHp, oMaxHp));
        opponentHealth.setString(oHp + "/" + oMaxHp + " HP");

        updateShieldChip(playerShield, battleEngine.getPlayer().getShieldPoints());
        updateShieldChip(opponentShield, battleEngine.getOpponent().getShieldPoints());
        setPlayerEffect(Effect.BUFF, battleEngine.getPlayerBuffTurns());
        setPlayerEffect(Effect.DEBUFF, battleEngine.getPlayerDebuffTurns());
        setOpponentEffect(Effect.BUFF, battleEngine.getOpponentBuffTurns());
        setOpponentEffect(Effect.DEBUFF, battleEngine.getOpponentDebuffTurns());

        timerLabel.setText("Time left: " + formatTime(clampedSeconds));
        battleBar.setProgress((double) clampedSeconds / BATTLE_SECONDS, "", TIME_BAR_FILL);
    }

    // ------------------------------------------------------------------
    // Scene Layout & Tatami Painting
    // ------------------------------------------------------------------

    private void layoutBattleScene(int w, int h) {
        if (w <= 0 || h <= 0) {
            return;
        }
        int arenaH = (int) Math.round(h * 0.70);
        int rackH = Math.max(76, Math.min(92, (int) Math.round(h * 0.145)));
        int tatamiY = arenaH + rackH;
        int tatamiH = Math.max(64, h - tatamiY);

        arena.setBounds(0, 0, w, arenaH);

        // 1. Top header row: Level scroll (left), compact Timer crest (center), Difficulty scroll (right)
        int timerW = Math.max(230, Math.min(290, (int) Math.round(w * 0.26)));
        int timerH = 62;
        int timerX = (w - timerW) / 2;
        int topY = 12;
        timerPlaque.setBounds(timerX, topY, timerW, timerH);

        int sideAvailable = Math.max(165, timerX - 24);
        int leftScrollW = Math.min(250, sideAvailable);
        int rightScrollW = Math.min(215, sideAvailable);
        int scrollH = 52;
        levelBanner.setBounds(14, topY + 4, leftScrollW, scrollH);
        difficultyBanner.setBounds(w - rightScrollW - 14, topY + 4, rightScrollW, scrollH);
        levelBanner.fitLabelFont();
        difficultyBanner.fitLabelFont();

        // 2. Compact hanging question scroll in the upper-center wall (keeps lower dojo floor open)
        int qScrollW = Math.max(296, Math.min(352, (int) Math.round(w * 0.32)));
        int qScrollH = Math.max(146, Math.min(166, (int) Math.round(arenaH * 0.35)));
        int qScrollX = (w - qScrollW) / 2;
        int qScrollY = topY + timerH + 6;
        questionScroll.setBounds(qScrollX, qScrollY, qScrollW, qScrollH);

        // Keep the dojo backdrop clear around the upper-center question scroll.
        int centerClearW = Math.max(140, Math.min(200, qScrollW - 120));
        arena.setCenterObstructionBounds((w - centerClearW) / 2, centerClearW);

        // 3. Fighter HUDs tucked cleanly under the side scrolls
        int hudY = topY + scrollH + 10;
        int hudH = 112;
        int hudW = Math.min(245, sideAvailable);
        playerHud.setBounds(18, hudY, hudW, hudH);
        opponentHud.setBounds(w - hudW - 18, hudY, hudW, hudH);

        // 4. Move rack & bottom tatami log
        moveRack.setBounds(0, arenaH, w, rackH);

        int logW = Math.max(320, Math.min(460, (int) Math.round(w * 0.43)));
        int logH = Math.max(54, tatamiH - 14);
        int logX = (w - logW) / 2;
        int logY = tatamiY + (tatamiH - logH) / 2;
        logScrollBanner.setBounds(logX, logY, logW, logH);

        int btnW = 94;
        int btnH = 34;
        int btnY = tatamiY + (tatamiH - btnH) / 2;
        menuButton.setBounds(16, btnY, btnW, btnH);
        forfeitButton.setBounds(w - btnW - 16, btnY, btnW, btnH);

        fitQuestionFont(qScrollW - 56);
    }

    private void paintTatamiFooter(Graphics g, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int arenaH = (int) Math.round(h * 0.70);
        int rackH = Math.max(76, Math.min(92, (int) Math.round(h * 0.145)));
        int tatamiY = arenaH + rackH;

        g2.setPaint(new GradientPaint(0, tatamiY, TATAMI_TOP, 0, h, TATAMI_BOTTOM));
        g2.fillRect(0, tatamiY, w, h - tatamiY);

        g2.setColor(TATAMI_SEAM);
        g2.setStroke(new BasicStroke(3.2f));
        g2.drawLine(0, tatamiY, w, tatamiY);

        int topLeftSeamX = (int) Math.round(w * 0.28);
        int botLeftSeamX = (int) Math.round(w * 0.17);
        int topRightSeamX = (int) Math.round(w * 0.72);
        int botRightSeamX = (int) Math.round(w * 0.83);
        g2.drawLine(topLeftSeamX, tatamiY, botLeftSeamX, h);
        g2.drawLine(topRightSeamX, tatamiY, botRightSeamX, h);

        g2.dispose();
    }

    // ------------------------------------------------------------------
    // Component Construction
    // ------------------------------------------------------------------

    private void configureTopCenterHud() {
        timerLabel.setForeground(INK_COLOR);
        timerLabel.setFont(ThemeManager.headingFont(21));

        battleBar.setPreferredSize(new Dimension(0, 12));
        battleBar.setColors(TIME_BAR_FILL, BAR_DARK);

        JPanel timerInner = new JPanel(new BorderLayout(0, 4));
        timerInner.setOpaque(false);
        timerInner.setBorder(BorderFactory.createEmptyBorder(7, 16, 8, 16));
        timerInner.add(timerLabel, BorderLayout.CENTER);
        timerInner.add(battleBar, BorderLayout.SOUTH);
        timerPlaque.setContent(timerInner);

        questionLabel.setForeground(INK_COLOR);
        questionLabel.setFont(ThemeManager.headingFont(28));

        answerBar.setColors(ANSWER_YELLOW, ANSWER_TRACK);
        answerBar.setPreferredSize(new Dimension(0, 22));
        answerBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        answerField.setFont(ThemeManager.bodyFont(14));
        answerField.setForeground(PLACEHOLDER_GRAY);
        answerField.setCaretColor(INK_COLOR);
        answerField.setBackground(new Color(253, 250, 244));
        answerField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WOOD_DARK, 2, true),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        answerField.addActionListener(event -> submitInline());
        answerField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (answerField.isEnabled() && ANSWER_PLACEHOLDER.equals(answerField.getText())) {
                    answerField.setText("");
                    answerField.setForeground(INK_COLOR);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (answerField.getText().trim().isEmpty()) {
                    showAnswerPlaceholder();
                }
            }
        });

        submitButton.addActionListener(event -> submitInline());

        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setOpaque(false);
        inputRow.add(answerField, BorderLayout.CENTER);
        inputRow.add(submitButton, BorderLayout.EAST);

        JPanel answerControls = new JPanel();
        answerControls.setOpaque(false);
        answerControls.setLayout(new BoxLayout(answerControls, BoxLayout.Y_AXIS));
        answerControls.add(answerBar);
        answerControls.add(Box.createVerticalStrut(6));
        answerControls.add(inputRow);

        JPanel scrollInner = new JPanel(new BorderLayout(0, 4));
        scrollInner.setOpaque(false);
        scrollInner.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        scrollInner.add(questionLabel, BorderLayout.CENTER);
        scrollInner.add(answerControls, BorderLayout.SOUTH);

        questionScroll.setContent(scrollInner);
    }

    private JButton createSubmitButton() {
        JButton button = new JButton("Submit") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                Color fill;
                if (!isEnabled()) {
                    fill = SUBMIT_DISABLED_BG;
                } else if (getModel().isPressed()) {
                    fill = ATTACK_RED.darker();
                } else if (getModel().isRollover()) {
                    fill = ATTACK_RED.brighter();
                } else {
                    fill = ATTACK_RED;
                }

                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 8, 8));
                g2.setColor(INK_COLOR);
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 8, 8));

                g2.setFont(ThemeManager.headingFont(14));
                g2.setColor(isEnabled() ? Color.WHITE : SCROLL_LIGHT);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                        (h + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        button.setPreferredSize(new Dimension(84, 30));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JPanel createFighterHud(String name, int maximumHealth, JProgressBar healthBar,
                                    Color healthColor, StatusChip shield,
                                    StatusChip buff, StatusChip debuff, boolean rightAligned) {
        JPanel hud = new JPanel(new BorderLayout(0, 4));
        hud.setOpaque(false);

        JLabel nameLabel = new JLabel(name, rightAligned ? SwingConstants.RIGHT : SwingConstants.LEFT);
        nameLabel.setForeground(INK_COLOR);
        nameLabel.setFont(ThemeManager.headingFont(18));
        hud.add(nameLabel, BorderLayout.NORTH);

        configureHealthBar(healthBar, maximumHealth, healthColor);
        hud.add(healthBar, BorderLayout.CENTER);

        JPanel chips = new JPanel(new FlowLayout(
                rightAligned ? FlowLayout.RIGHT : FlowLayout.LEFT, 8, 2));
        chips.setOpaque(false);
        chips.setPreferredSize(new Dimension(0, 36));
        chips.add(shield);
        chips.add(buff);
        chips.add(debuff);
        hud.add(chips, BorderLayout.SOUTH);
        return hud;
    }

    private void configureMoveRack() {
        moveRack.setLayout(new GridLayout(1, Math.max(1, moves.size()), 12, 0));
        moveRack.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        for (int index = 0; index < moves.size(); index++) {
            final Move move = moves.get(index);
            MoveActionButton button = new MoveActionButton(move);
            button.addActionListener(event -> selectMove(move));
            moveButtons[index] = button;
            moveRack.add(button);
        }
        refreshMoveButtons();
    }

    private void configureBottomArea() {
        battleLog.setEditable(false);
        battleLog.setLineWrap(true);
        battleLog.setWrapStyleWord(true);
        battleLog.setForeground(INK_COLOR);
        battleLog.setOpaque(false);
        battleLog.setFont(ThemeManager.boldBodyFont(13));

        JScrollPane logScroll = new JScrollPane(battleLog);
        logScroll.setBorder(BorderFactory.createEmptyBorder());
        logScroll.setOpaque(false);
        logScroll.getViewport().setOpaque(false);
        logScrollBanner.setContent(logScroll);

        menuButton.addActionListener(event -> confirmLeave());
        forfeitButton.addActionListener(event -> confirmForfeit());
    }

    // ------------------------------------------------------------------
    // Question Flow
    // ------------------------------------------------------------------

    /** Each move click replaces any unanswered problem and restarts its countdown. */
    private void selectMove(Move move) {
        if (finished || move == null) {
            return;
        }
        if (!battleEngine.isMoveReady(move)) {
            refreshMoveButtons();
            return;
        }
        MathProblem problem = battleEngine.requestNewProblem();
        pendingProblem = problem;
        pendingMove = move;
        setQuestionText(problem.getPrompt());
        answerRemainingMs = ANSWER_SECONDS * 1000L;
        answerStartedAt = System.nanoTime();
        answerField.setEnabled(true);
        answerField.setText("");
        answerField.setForeground(INK_COLOR);
        submitButton.setEnabled(true);
        updateAnswerBar();
        answerTimer.restart();
        refreshMoveButtons();
        answerField.requestFocusInWindow();
    }

    private void submitInline() {
        if (finished || pendingProblem == null || pendingMove == null) {
            return;
        }
        String answer = answerField.getText().trim();
        if (answer.isEmpty() || ANSWER_PLACEHOLDER.equals(answer)) {
            answerField.requestFocusInWindow();
            return;
        }

        long answerTimeMillis = Math.max(0L, (System.nanoTime() - answerStartedAt) / 1_000_000L);
        boolean answerWasCorrect = pendingProblem.isCorrect(answer);

        Move move = pendingMove;
        boolean accepted = submitAnswer(answer, move, answerWasCorrect, answerTimeMillis);
        if (accepted) {
            clearQuestion();
        } else {
            answerField.selectAll();
            answerField.requestFocusInWindow();
        }
    }

    private void tickAnswer() {
        answerRemainingMs -= ANSWER_TICK_MS;
        if (answerRemainingMs <= 0) {
            expireAnswer();
        } else {
            updateAnswerBar();
        }
    }

    private void expireAnswer() {
        Move move = pendingMove;
        clearQuestion();
        if (finished || move == null) {
            return;
        }
        arena.playPlayerHurt();
        appendLog("Time ran out; " + move.getName() + " was not used.");
    }

    private void clearQuestion() {
        answerTimer.stop();
        pendingProblem = null;
        pendingMove = null;
        setQuestionText("Choose a move");
        answerField.setEnabled(false);
        showAnswerPlaceholder();
        submitButton.setEnabled(false);
        answerBar.setProgress(0, "Pick a move to begin", ANSWER_YELLOW);
        refreshMoveButtons();
    }

    private void showAnswerPlaceholder() {
        answerField.setText(ANSWER_PLACEHOLDER);
        answerField.setForeground(PLACEHOLDER_GRAY);
    }

    private void setQuestionText(String text) {
        questionLabel.setText(text == null ? "" : text);
        int availableW = questionScroll.getWidth() > 0 ? questionScroll.getWidth() - 56 : 260;
        fitQuestionFont(availableW);
    }

    private void fitQuestionFont(int availableWidth) {
        String text = questionLabel.getText();
        if (text == null || text.isEmpty() || availableWidth <= 40) {
            return;
        }
        for (int size = 28; size >= 18; size -= 2) {
            questionLabel.setFont(ThemeManager.headingFont(size));
            FontMetrics fm = questionLabel.getFontMetrics(questionLabel.getFont());
            if (fm.stringWidth(text) <= availableWidth) {
                return;
            }
        }
    }

    private void updateAnswerBar() {
        int seconds = (int) Math.ceil(answerRemainingMs / 1000.0);
        answerBar.setProgress((double) answerRemainingMs / (ANSWER_SECONDS * 1000L),
                "Answer in " + seconds + " s",
                seconds <= 2 ? ANSWER_URGENT : ANSWER_YELLOW);
    }

    /** @return true if the engine accepted the answer (a turn was taken or the battle ended). */
    private boolean submitAnswer(String answer, Move move, boolean answerWasCorrect,
                                 long answerTimeMillis) {
        if (finished) {
            return true;
        }
        try {
            BattleOutcome outcome = battleEngine.submitAnswer(answer, move);
            recordAnswer(answerWasCorrect, answerTimeMillis);
            if (answerWasCorrect) {
                arena.playPlayerMove(move);
                appendLog("You answered correctly with " + answer + " in "
                        + formatSeconds(answerTimeMillis) + ".");
                appendLog(move.getName() + " used.");
            } else {
                appendLog("Incorrect answer.");
            }
            refreshBattleView();
            if (outcome != BattleOutcome.IN_PROGRESS) {
                finish(outcome);
            }
            return true;
        } catch (InvalidAnswerException exception) {
            arena.playPlayerHurt();
            appendLog(exception.getMessage() + " No turn was taken.");
            return false;
        } catch (IllegalStateException exception) {
            BattleOutcome current = battleEngine.getOutcome();
            if (current == BattleOutcome.IN_PROGRESS) {
                appendLog(exception.getMessage());
                refreshMoveButtons();
                return false;
            }
            finish(current != null ? current : BattleOutcome.OPPONENT_WON);
            return true;
        }
    }

    // ------------------------------------------------------------------
    // Battle Lifecycle
    // ------------------------------------------------------------------

    private void tickTimer() {
        if (finished) {
            timer.stop();
            return;
        }
        secondsRemaining = Math.max(0, secondsRemaining - 1);
        refreshBattleView();
        if (secondsRemaining <= 0) {
            appendLog("Time expired.");
            finish(battleEngine.endBattleByTimeout());
        }
    }

    private void tickOpponentMove() {
        if (finished) {
            opponentMoveTimer.stop();
            return;
        }
        Move move = battleEngine.performOpponentMove();
        opponentMoveHasActed = true;
        arena.playOpponentMove(move);
        appendLog(battleEngine.getOpponent().getName() + " used " + move.getName() + ".");
        refreshBattleView();
        if (battleEngine.getOutcome() != BattleOutcome.IN_PROGRESS) {
            finish(battleEngine.getOutcome());
        }
    }

    private void finish(BattleOutcome outcome) {
        if (finished) {
            return;
        }
        dispose();
        clearQuestion();
        refreshBattleView();
        appendLog(outcome == BattleOutcome.PLAYER_WON ? "Victory!" : "Defeat.");

        BattleResultMetrics metrics = new BattleResultMetrics(
                secondsRemaining,
                answeredTurns,
                correctAnswers,
                totalAnswerTimeMillis,
                longestCorrectStreak
        );

        SwingUtilities.invokeLater(() -> onFinished.accept(outcome, metrics));
    }

    public void dispose() {
        finished = true;
        timer.stop();
        answerTimer.stop();
        opponentMoveTimer.stop();
        moveCooldownTimer.stop();
        pendingMove = null;
        pendingProblem = null;
        arena.stopAnimations();
    }

    private void recordAnswer(boolean correct, long answerTimeMillis) {
        answeredTurns++;
        totalAnswerTimeMillis += answerTimeMillis;
        if (correct) {
            correctAnswers++;
            currentCorrectStreak++;
            longestCorrectStreak = Math.max(longestCorrectStreak, currentCorrectStreak);
        } else {
            currentCorrectStreak = 0;
        }
    }

    private void pauseTimers() {
        timer.stop();
        answerWasRunning = answerTimer.isRunning();
        answerTimer.stop();
        opponentMoveWasRunning = opponentMoveTimer.isRunning();
        opponentMoveTimer.stop();
    }

    private void resumeTimers() {
        if (finished) {
            return;
        }
        timer.start();
        if (answerWasRunning && pendingProblem != null) {
            answerTimer.start();
        }
        if (opponentMoveWasRunning) {
            opponentMoveTimer.setInitialDelay(opponentMoveHasActed
                    ? opponentMoveTimer.getDelay()
                    : FIRST_OPPONENT_MOVE_DELAY_MS);
            opponentMoveTimer.restart();
            opponentMoveWasRunning = false;
        }
    }

    private void confirmForfeit() {
        if (finished) {
            return;
        }
        pauseTimers();
        int choice = ThemeManager.showConfirmDialog(this,
                "Forfeit this battle?", "Forfeit", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION && !finished) {
            appendLog("You forfeited the battle.");
            finish(battleEngine.endBattleByForfeit());
        } else {
            resumeTimers();
        }
    }

    private void confirmLeave() {
        if (finished) {
            return;
        }
        pauseTimers();
        int choice = ThemeManager.showConfirmDialog(this,
                "Leave the battle and return Home? This battle will not be recorded.",
                "Return Home", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION && !finished) {
            dispose();
            clearQuestion();
            onMenu.run();
        } else {
            resumeTimers();
        }
    }

    // ------------------------------------------------------------------
    // View Helpers
    // ------------------------------------------------------------------

    private void refreshMoveButtons() {
        for (int index = 0; index < moveButtons.length; index++) {
            MoveActionButton button = moveButtons[index];
            if (button == null) {
                continue;
            }
            Move move = moves.get(index);
            long cooldownMillis = finished
                    ? 0L
                    : battleEngine.getMoveCooldownRemainingMillis(move);
            int cooldownSeconds = (int) Math.min(Integer.MAX_VALUE,
                    (cooldownMillis + 999L) / 1000L);
            boolean waitingForEffect = !finished
                    && cooldownMillis == 0L
                    && !battleEngine.isMoveReady(move);
            button.updateState(cooldownSeconds, waitingForEffect,
                    move == pendingMove, !finished);
        }
    }

    private void updateShieldChip(StatusChip chip, int shieldPoints) {
        if (shieldPoints > 0) {
            chip.showStatus("Shield", shieldPoints + " pt");
        } else {
            chip.hideChip();
        }
    }

    private void applyEffect(StatusChip buff, StatusChip debuff, Effect effect,
                             int remainingAttacks) {
        StatusChip chip = effect == Effect.BUFF ? buff : debuff;
        if (remainingAttacks > 0) {
            String attackLabel = remainingAttacks == 1
                    ? "1 attack"
                    : remainingAttacks + " attacks";
            chip.showStatus(effect == Effect.BUFF ? "Buff" : "Debuff", attackLabel);
        } else {
            chip.hideChip();
        }
    }

    private void appendLog(String message) {
        battleLog.append(formatTime(Math.max(0, secondsRemaining)) + "  " + message + "\n");
        battleLog.setCaretPosition(battleLog.getDocument().getLength());
    }

    private static String formatTime(int totalSeconds) {
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    private static String formatSeconds(long millis) {
        return String.format("%.1f s", millis / 1000.0);
    }

    private static JButton createCornerButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Color fill = getModel().isRollover() ? WOOD_MID : WOOD_DARK;
                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 8, 8));
                g2.setColor(INK_COLOR);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 8, 8));

                g2.setFont(ThemeManager.boldBodyFont(13));
                g2.setColor(SCROLL_LIGHT);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                        (h + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void configureHealthBar(JProgressBar progressBar, int maximum, Color fill) {
        progressBar.setMinimum(0);
        progressBar.setMaximum(Math.max(1, maximum));
        progressBar.setStringPainted(true);
        progressBar.setFont(ThemeManager.boldBodyFont(13));
        progressBar.setForeground(fill);
        progressBar.setBackground(BAR_DARK);
        progressBar.setBorder(BorderFactory.createLineBorder(WOOD_DARK, 2));
        progressBar.setUI(new BasicProgressBarUI() {
            @Override
            protected Color getSelectionBackground() {
                return Color.WHITE;
            }

            @Override
            protected Color getSelectionForeground() {
                return Color.WHITE;
            }
        });
        progressBar.setPreferredSize(new Dimension(220, 24));
    }

    // ------------------------------------------------------------------
    // Custom Dojo UI Components
    // ------------------------------------------------------------------

    /** Compact top-center timber-framed timer crest aligned with the side scrolls. */
    private static final class TimerPlaquePanel extends JPanel {
        private TimerPlaquePanel() {
            super(new BorderLayout());
            setOpaque(false);
        }

        private void setContent(JComponent content) {
            removeAll();
            add(content, BorderLayout.CENTER);
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Subtle drop shadow
            g2.setColor(new Color(30, 20, 12, 50));
            g2.fill(new RoundRectangle2D.Double(4, 5, w - 6, h - 6, 10, 10));

            // Outer timber frame
            g2.setPaint(new GradientPaint(0, 0, WOOD_LIGHT, 0, h, WOOD_DARK));
            g2.fill(new RoundRectangle2D.Double(2, 1, w - 4, h - 3, 10, 10));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.0f));
            g2.draw(new RoundRectangle2D.Double(2, 1, w - 4, h - 3, 10, 10));

            // Inner parchment plaque
            int px = 9;
            int py = 6;
            int pw = w - 18;
            int ph = h - 13;
            g2.setPaint(new GradientPaint(0, py, SCROLL_LIGHT, 0, py + ph, SCROLL_DARK));
            g2.fill(new RoundRectangle2D.Double(px, py, pw, ph, 6, 6));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(new RoundRectangle2D.Double(px, py, pw, ph, 6, 6));

            g2.dispose();
        }
    }

    /**
     * Compact hanging parchment scroll for the math question & answer input.
     * Stays cleanly in the upper wall so the dojo floor and fighters are never covered.
     */
    private static final class QuestionScrollPanel extends JPanel {
        private QuestionScrollPanel() {
            super(new BorderLayout());
            setOpaque(false);
        }

        private void setContent(JComponent content) {
            removeAll();
            add(content, BorderLayout.CENTER);
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int rodH = 10;
            int scrollX = 12;
            int scrollW = w - 24;
            int scrollTop = rodH - 2;
            int scrollBot = h - rodH + 2;
            int scrollH = Math.max(80, scrollBot - scrollTop);

            // Subtle shadow behind parchment
            g2.setColor(new Color(30, 20, 12, 45));
            g2.fillRect(scrollX + 3, scrollTop + 3, scrollW, scrollH);

            // Gently scalloped parchment edges
            GeneralPath sheet = new GeneralPath();
            sheet.moveTo(scrollX, scrollTop);
            sheet.lineTo(scrollX + scrollW, scrollTop);
            int waves = 3;
            double segH = scrollH / (double) waves;
            for (int i = 0; i < waves; i++) {
                double y1 = scrollTop + i * segH;
                double yMid = y1 + segH * 0.5;
                double y2 = y1 + segH;
                double dx = (i % 2 == 0) ? 3.5 : -2.5;
                sheet.quadTo(scrollX + scrollW + dx, yMid, scrollX + scrollW, y2);
            }
            sheet.lineTo(scrollX, scrollBot);
            for (int i = waves - 1; i >= 0; i--) {
                double y1 = scrollTop + (i + 1) * segH;
                double yMid = y1 - segH * 0.5;
                double y2 = scrollTop + i * segH;
                double dx = (i % 2 == 0) ? -3.5 : 2.5;
                sheet.quadTo(scrollX + dx, yMid, scrollX, y2);
            }
            sheet.closePath();

            g2.setPaint(new GradientPaint(0, scrollTop, SCROLL_LIGHT, 0, scrollBot, SCROLL_DARK));
            g2.fill(sheet);
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.0f));
            g2.draw(sheet);

            // Top & bottom horizontal wooden scroll rollers
            drawRoller(g2, 4, 1, w - 8, rodH);
            drawRoller(g2, 4, h - rodH - 1, w - 8, rodH);

            g2.dispose();
        }

        private void drawRoller(Graphics2D g2, int x, int y, int width, int height) {
            g2.setPaint(new GradientPaint(x, y, WOOD_LIGHT, x, y + height, WOOD_DARK));
            g2.fill(new RoundRectangle2D.Double(x, y, width, height, 6, 6));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(1.8f));
            g2.draw(new RoundRectangle2D.Double(x, y, width, height, 6, 6));
        }
    }

    /** Full-width wooden rack holding the 6 move buttons. */
    private static final class MoveRackPanel extends JPanel {
        private MoveRackPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new GradientPaint(0, 0, RACK_OUTER, 0, h, WOOD_DARK));
            g2.fillRect(0, 0, w, h);

            g2.setColor(RACK_INNER);
            g2.fillRect(12, 6, w - 24, h - 12);

            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.4f));
            g2.drawLine(0, 0, w, 0);
            g2.drawLine(0, h - 1, w, h - 1);
            g2.drawRect(12, 6, w - 24, h - 12);

            g2.dispose();
        }
    }

    /** Move button with custom pixel/vector emblem on the left and stacked title + status text. */
    private static final class MoveActionButton extends JButton {
        private final Move move;
        private int cooldownSeconds;
        private boolean waitingForEffect;
        private boolean selected;

        private MoveActionButton(Move move) {
            this.move = move;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        private void updateState(int cooldownSeconds, boolean waitingForEffect,
                                 boolean selected, boolean battleActive) {
            this.cooldownSeconds = Math.max(0, cooldownSeconds);
            this.waitingForEffect = waitingForEffect;
            this.selected = selected;
            setEnabled(battleActive && this.cooldownSeconds == 0 && !waitingForEffect);
            repaint();
        }

        private String shortTitle() {
            String raw = move.getName().trim();
            if ("Basic Attack".equalsIgnoreCase(raw)) {
                return "Attack";
            }
            if ("Special Attack".equalsIgnoreCase(raw)) {
                return "Special";
            }
            return raw;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            boolean cooling = cooldownSeconds > 0 || waitingForEffect;
            String title = shortTitle();
            boolean isAttack = "Attack".equalsIgnoreCase(title);

            Color fill = cooling ? COOLDOWN_GREY : (isAttack ? ATTACK_RED : READY_GOLD);
            if (!cooling && getModel().isRollover()) {
                fill = fill.brighter();
            }
            Color textColor = (!cooling && isAttack) ? Color.WHITE : INK_COLOR;

            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 12, 12));

            g2.setColor(selected ? Color.WHITE : INK_COLOR);
            g2.setStroke(new BasicStroke(selected ? 3.2f : 2.2f));
            g2.draw(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 12, 12));

            int iconSize = Math.min(32, h - 22);
            int iconX = 10;
            int iconY = (h - iconSize) / 2;
            drawMoveIcon(g2, title.toLowerCase(Locale.ROOT), iconX, iconY, iconSize);

            int textAreaX = iconX + iconSize + 4;
            int textAreaW = Math.max(36, w - textAreaX - 6);

            FontMetrics titleFm = g2.getFontMetrics(ThemeManager.headingFont(16));
            for (int size = 16; size >= 12; size--) {
                g2.setFont(ThemeManager.headingFont(size));
                titleFm = g2.getFontMetrics();
                if (titleFm.stringWidth(title) <= textAreaW) {
                    break;
                }
            }
            int titleX = textAreaX + (textAreaW - titleFm.stringWidth(title)) / 2;
            int titleY = h / 2 - 2;
            g2.setColor(textColor);
            g2.drawString(title, Math.max(textAreaX, titleX), titleY);

            String statusText = waitingForEffect
                    ? "effect"
                    : cooldownSeconds > 0 ? (cooldownSeconds + " s") : "ready";
            g2.setFont(ThemeManager.boldBodyFont(13));
            FontMetrics statusFm = g2.getFontMetrics();
            int statusX = textAreaX + (textAreaW - statusFm.stringWidth(statusText)) / 2;
            int statusY = h / 2 + statusFm.getAscent() + 2;
            g2.drawString(statusText, Math.max(textAreaX, statusX), statusY);

            g2.dispose();
        }

        private void drawMoveIcon(Graphics2D g2, String key, int x, int y, int size) {
            int cx = x + size / 2;
            int cy = y + size / 2;
            g2.setStroke(new BasicStroke(2f));

            if (key.contains("attack") && !key.contains("special")) {
                Polygon blade = new Polygon(
                        new int[]{x + size - 4, x + size - 1, x + 12, x + 9},
                        new int[]{y + 2, y + 6, y + size - 10, y + size - 13},
                        4
                );
                g2.setColor(new Color(235, 240, 245));
                g2.fill(blade);
                g2.setColor(INK_COLOR);
                g2.draw(blade);
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(x + 7, y + size - 14, x + 15, y + size - 6);
                g2.setColor(new Color(92, 54, 34));
                g2.drawLine(x + 10, y + size - 10, x + 3, y + size - 3);
            } else if (key.contains("special")) {
                g2.setColor(SCROLL_LIGHT);
                g2.fillRect(x + 6, y + 6, size - 12, size - 12);
                g2.setColor(INK_COLOR);
                g2.drawRect(x + 6, y + 6, size - 12, size - 12);
                g2.setColor(WOOD_LIGHT);
                g2.fillRoundRect(x + 3, y + 3, size - 6, 5, 3, 3);
                g2.fillRoundRect(x + 3, y + size - 8, size - 6, 5, 3, 3);
                g2.setColor(INK_COLOR);
                g2.drawRoundRect(x + 3, y + 3, size - 6, 5, 3, 3);
                g2.drawRoundRect(x + 3, y + size - 8, size - 6, 5, 3, 3);
                g2.drawLine(x + 10, y + 13, x + size - 10, y + 13);
                g2.drawLine(x + 10, y + 18, x + size - 10, y + 18);
            } else if (key.contains("shield")) {
                Polygon shield = new Polygon(
                        new int[]{cx - 11, cx + 11, cx + 11, cx, cx - 11},
                        new int[]{y + 4, y + 4, cy + 2, y + size - 3, cy + 2},
                        5
                );
                g2.setColor(SCROLL_LIGHT);
                g2.fill(shield);
                g2.setColor(INK_COLOR);
                g2.draw(shield);
                Polygon inner = new Polygon(
                        new int[]{cx - 7, cx + 7, cx + 7, cx, cx - 7},
                        new int[]{y + 8, y + 8, cy + 1, y + size - 7, cy + 1},
                        5
                );
                g2.setColor(new Color(204, 178, 130));
                g2.fill(inner);
                g2.setColor(INK_COLOR);
                g2.draw(inner);
            } else if (key.contains("heal")) {
                GeneralPath heart = new GeneralPath();
                heart.moveTo(cx, y + size - 5);
                heart.curveTo(x + 2, cy + 2, x + 2, y + 4, cx, y + 11);
                heart.curveTo(x + size - 2, y + 4, x + size - 2, cy + 2, cx, y + size - 5);
                g2.setColor(new Color(188, 36, 46));
                g2.fill(heart);
                g2.setColor(INK_COLOR);
                g2.draw(heart);
            } else if (key.contains("buff")) {
                g2.setColor(new Color(184, 38, 42));
                g2.fillRect(x + 3, y + 5, size - 6, 4);
                g2.fillRect(x + 6, y + 12, size - 12, 3);
                g2.fillRect(x + 8, y + 9, 4, size - 12);
                g2.fillRect(x + size - 12, y + 9, 4, size - 12);
                g2.setColor(INK_COLOR);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRect(x + 3, y + 5, size - 6, 4);
                g2.drawRect(x + 8, y + 9, 4, size - 12);
                g2.drawRect(x + size - 12, y + 9, 4, size - 12);
            } else {
                g2.setColor(new Color(188, 38, 44));
                g2.fillRoundRect(x + 6, y + 7, size - 12, size - 11, 8, 8);
                g2.setColor(INK_COLOR);
                g2.drawRoundRect(x + 6, y + 7, size - 12, size - 11, 8, 8);
                g2.setColor(SCROLL_LIGHT);
                g2.fillPolygon(new int[]{x + 8, x + 12, x + 9}, new int[]{y + 8, y + 8, y + 2}, 3);
                g2.fillPolygon(new int[]{x + size - 12, x + size - 8, x + size - 9},
                        new int[]{y + 8, y + 8, y + 2}, 3);
                g2.setColor(ANSWER_YELLOW);
                g2.fillRect(x + 10, y + 13, 4, 3);
                g2.fillRect(x + size - 14, y + 13, 4, 3);
                g2.setColor(INK_COLOR);
                g2.drawLine(x + 10, y + 22, x + size - 10, y + 22);
            }
        }
    }

    /** Parchment scroll container with vertical wooden rollers on left & right ends. */
    private static final class ScrollBanner extends JPanel {
        private final int rodWidth;
        private final JLabel titleLabel;
        private final int maxFontSize;

        private ScrollBanner(JComponent content, int rodWidth, int maxFontSize) {
            super(new BorderLayout());
            this.rodWidth = rodWidth;
            this.maxFontSize = maxFontSize;
            this.titleLabel = content instanceof JLabel ? (JLabel) content : null;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(6, rodWidth + 6, 6, rodWidth + 6));
            if (content != null) {
                if (titleLabel != null) {
                    titleLabel.setForeground(INK_COLOR);
                    titleLabel.setFont(ThemeManager.headingFont(maxFontSize));
                }
                add(content, BorderLayout.CENTER);
            }
        }

        private void setContent(JComponent component) {
            removeAll();
            add(component, BorderLayout.CENTER);
            revalidate();
            repaint();
        }

        private void fitLabelFont() {
            if (titleLabel == null) {
                return;
            }
            String text = titleLabel.getText();
            int availW = getWidth() - (rodWidth + 8) * 2;
            if (text == null || text.isEmpty() || availW <= 20) {
                return;
            }
            for (int size = maxFontSize; size >= 11; size--) {
                titleLabel.setFont(ThemeManager.headingFont(size));
                FontMetrics fm = titleLabel.getFontMetrics(titleLabel.getFont());
                if (fm.stringWidth(text) <= availW) {
                    return;
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int bodyX = rodWidth / 2 + 2;
            int bodyW = Math.max(20, w - (rodWidth + 4));
            int bodyY = 5;
            int bodyH = Math.max(12, h - 10);

            g2.setColor(new Color(30, 20, 12, 55));
            g2.fillRect(bodyX + 2, bodyY + 3, bodyW, bodyH);

            g2.setPaint(new GradientPaint(0, bodyY, SCROLL_LIGHT, 0, bodyY + bodyH, SCROLL_DARK));
            g2.fillRect(bodyX, bodyY, bodyW, bodyH);

            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawRect(bodyX, bodyY, bodyW, bodyH);

            drawRoller(g2, 2, 1, rodWidth, h - 2);
            drawRoller(g2, w - rodWidth - 2, 1, rodWidth, h - 2);

            g2.dispose();
        }

        private void drawRoller(Graphics2D g2, int x, int y, int width, int height) {
            g2.setPaint(new GradientPaint(x, y, WOOD_LIGHT, x + width, y, WOOD_DARK));
            g2.fill(new RoundRectangle2D.Double(x, y, width, height, 6, 6));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(1.8f));
            g2.draw(new RoundRectangle2D.Double(x, y, width, height, 6, 6));
        }
    }

    /** Rounded progress bar with centered text (used for time left and "Answer in N s"). */
    private static final class CountdownBar extends JComponent {
        private double fraction;
        private String text = "";
        private Color fill = ANSWER_YELLOW;
        private Color track = BAR_DARK;

        private void setColors(Color fill, Color track) {
            if (fill != null) {
                this.fill = fill;
            }
            if (track != null) {
                this.track = track;
            }
            repaint();
        }

        private void setProgress(double fraction, String text, Color fill) {
            this.fraction = Math.max(0.0, Math.min(1.0, fraction));
            this.text = text != null ? text : "";
            if (fill != null) {
                this.fill = fill;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int arc = Math.min(h, 12);

            g2.setColor(track);
            g2.fill(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, arc, arc));

            int fillW = (int) Math.round((w - 4) * fraction);
            if (fillW > 0) {
                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Double(2, 2, fillW, h - 4,
                        Math.max(4, arc - 2), Math.max(4, arc - 2)));
            }

            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(1.8f));
            g2.draw(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, arc, arc));

            if (!text.isEmpty()) {
                g2.setFont(ThemeManager.boldBodyFont(Math.max(11, h - 8)));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(text)) / 2;
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                g2.setColor(INK_COLOR);
                g2.drawString(text, tx, ty);
            }

            g2.dispose();
        }
    }

    private enum StatusIconType { SHIELD, BUFF, DEBUFF }

    /** Two-line status indicator with a square icon badge (Shield / Buff / Debuff). */
    private static final class StatusChip extends JComponent {
        private final StatusIconType iconType;
        private final Color badgeColor;
        private String title = "";
        private String detail = "";

        private StatusChip(StatusIconType iconType, Color badgeColor) {
            this.iconType = iconType;
            this.badgeColor = badgeColor;
            setVisible(false);
            setPreferredSize(new Dimension(74, 30));
        }

        private void showStatus(String title, String detail) {
            this.title = title;
            this.detail = detail;
            setVisible(true);
            repaint();
        }

        private void hideChip() {
            this.title = "";
            this.            detail = "";
            setVisible(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (title.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int badgeSize = 24;
            int badgeY = (getHeight() - badgeSize) / 2;
            g2.setColor(badgeColor);
            g2.fill(new RoundRectangle2D.Double(1, badgeY, badgeSize, badgeSize, 5, 5));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(1, badgeY, badgeSize, badgeSize, 5, 5));

            int cx = 1 + badgeSize / 2;
            int cy = badgeY + badgeSize / 2;
            if (iconType == StatusIconType.SHIELD) {
                Polygon miniShield = new Polygon(
                        new int[]{cx - 6, cx + 6, cx + 6, cx, cx - 6},
                        new int[]{cy - 7, cy - 7, cy + 1, cy + 8, cy + 1},
                        5
                );
                g2.setColor(SCROLL_LIGHT);
                g2.fill(miniShield);
                g2.setColor(INK_COLOR);
                g2.draw(miniShield);
            } else if (iconType == StatusIconType.BUFF) {
                Polygon upArrow = new Polygon(
                        new int[]{cx, cx + 7, cx + 3, cx + 3, cx - 3, cx - 3, cx - 7},
                        new int[]{cy - 8, cy - 1, cy - 1, cy + 7, cy + 7, cy - 1, cy - 1},
                        7
                );
                g2.setColor(new Color(164, 232, 148));
                g2.fill(upArrow);
                g2.setColor(INK_COLOR);
                g2.draw(upArrow);
            } else {
                Polygon downArrow = new Polygon(
                        new int[]{cx, cx + 7, cx + 3, cx + 3, cx - 3, cx - 3, cx - 7},
                        new int[]{cy + 8, cy + 1, cy + 1, cy - 7, cy - 7, cy + 1, cy + 1},
                        7
                );
                g2.setColor(new Color(120, 22, 26));
                g2.fill(downArrow);
                g2.setColor(INK_COLOR);
                g2.draw(downArrow);
            }

            g2.setFont(ThemeManager.boldBodyFont(11));
            g2.setColor(INK_COLOR);
            int textX = badgeSize + 6;
            g2.drawString(title, textX, badgeY + 10);
            g2.drawString(detail, textX, badgeY + 22);

            g2.dispose();
        }
    }
}