// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import com.sumurai.engine.BattleEngine;
import com.sumurai.engine.ProblemGenerator;
import com.sumurai.model.BattleOutcome;
import com.sumurai.model.Opponent;
import com.sumurai.model.Player;
import com.sumurai.model.UserProfile;
import com.sumurai.storage.BattleHistoryRepository;
import com.sumurai.storage.UserRepository;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

public final class GameWindow extends JFrame {
    private static final String LOGIN = "login";
    private static final String HOME = "home";
    private static final String BATTLE = "battle";
    private static final String RESULT = "result";
    private static final String DASHBOARD = "dashboard";
    private static final String LEADERBOARD = "leaderboard";
    private static final String HISTORY = "history";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel screens = new JPanel(cardLayout);
    private final Map<String, JPanel> screenByName = new HashMap<String, JPanel>();
    private final List<String> guestBattleHistory = new ArrayList<String>();
    private final BackgroundMusicPlayer backgroundMusic;
    private final UserRepository userRepository;
    private final BattleHistoryRepository historyRepository;
    private UserProfile currentProfile;
    private BattleEngine currentBattle;
    private int currentBattleLevel = 1;
    private boolean currentBattleProgression;
    private boolean currentBattleLevelScaled;
    private boolean completedBattleSaved;

    public GameWindow(UserRepository users, BattleHistoryRepository history) {
        super("SUMURAI");
        setUndecorated(true);
        this.userRepository = Objects.requireNonNull(users, "users");
        this.historyRepository = Objects.requireNonNull(history, "history");
        this.backgroundMusic = new BackgroundMusicPlayer(message -> ThemeManager.showMessageDialog(
                this, message, "Background music error", JOptionPane.ERROR_MESSAGE));
        ThemeManager.applyApplicationTheme();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(850, 620));
        setSize(950, 700);
        setLocationRelativeTo(null);
        getContentPane().setBackground(ThemeManager.backgroundColor());
        screens.setBackground(ThemeManager.backgroundColor());
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(screens, BorderLayout.CENTER);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                backgroundMusic.close();
            }
        });
        showLogin();
    }

    public void showLogin() {
        backgroundMusic.playSystemMusic();
        showCard(LOGIN, new LoginPanel(userRepository, this::showHome));
    }

    public void showHome(UserProfile profile) {
        backgroundMusic.playSystemMusic();
        UserProfile selectedProfile = Objects.requireNonNull(profile, "profile");
        if (selectedProfile.isGuest() && selectedProfile != currentProfile) {
            guestBattleHistory.clear();
        }
        this.currentProfile = selectedProfile;
        showCard(HOME, new HomePanel(profile,
                level -> startJourneyBattle(level, false),
                () -> startJourneyBattle(profile.getHighestUnlockedStage(), true),
                this::showDashboard,
                this::showLeaderboard,
                this::showBattleHistory,
                this::exitApplication));
    }

    public void showBattle(UserProfile profile, Opponent opponent) {
        this.currentProfile = Objects.requireNonNull(profile, "profile");
        startBattle(Objects.requireNonNull(opponent, "opponent"));
    }

    public void showResults(BattleOutcome outcome) {
        showResults(outcome, new BattleResultMetrics(0, 0, 0, 0, 0));
    }

    private void showResults(BattleOutcome outcome, BattleResultMetrics metrics) {
        if (currentProfile == null || currentBattle == null || outcome == BattleOutcome.IN_PROGRESS
                || currentBattle.getOutcome() != outcome) {
            throw new IllegalStateException("A completed battle is required to show results.");
        }
        if (!completedBattleSaved) {
            saveCompletedBattle(outcome);
        }
        int nextLevel = currentBattleLevel + 1;
        boolean canAdvance = outcome == BattleOutcome.PLAYER_WON
                && currentBattleLevel < UserProfile.MAX_JOURNEY_STAGE
                && currentProfile.getHighestUnlockedStage() > currentBattleLevel;
        showCard(RESULT, new ResultPanel(outcome, currentProfile.getStats(), metrics,
                () -> {
                    if (canAdvance) {
                        startJourneyBattle(nextLevel, false);
                    } else if (outcome == BattleOutcome.OPPONENT_WON
                            || outcome == BattleOutcome.DRAW) {
                        launchBattle(currentBattle.getOpponent(), currentBattleLevel,
                                currentBattleProgression, currentBattleLevelScaled);
                    }
                },
                () -> launchBattle(currentBattle.getOpponent(), currentBattleLevel,
                        currentBattleProgression, currentBattleLevelScaled),
                () -> showHome(currentProfile),
                canAdvance));
    }

    private void startBattle(Opponent opponent) {
        if (currentProfile == null) {
            throw new IllegalStateException("Choose a player before starting a battle.");
        }
        launchBattle(opponent, 1, false, false);
    }

    private void startJourneyBattle(int level, boolean practice) {
        if (currentProfile == null) {
            throw new IllegalStateException("Choose a player before starting a battle.");
        }
        if (level < 1 || level > UserProfile.MAX_JOURNEY_STAGE
                || level > currentProfile.getHighestUnlockedStage()) {
            throw new IllegalArgumentException("That stage is locked.");
        }
        launchBattle(BattleEngine.createOpponentForLevel(level), level, !practice, true);
    }

    private void launchBattle(Opponent opponent, int level, boolean progression,
                              boolean levelScaledQuestions) {
        if (currentProfile == null) {
            throw new IllegalStateException("Choose a player before starting a battle.");
        }
        completedBattleSaved = false;
        currentBattleLevel = level;
        currentBattleProgression = progression;
        currentBattleLevelScaled = levelScaledQuestions;
        Player player = new Player(currentProfile, 100);
        currentBattle = new BattleEngine(new ProblemGenerator());
        if (!levelScaledQuestions) {
            currentBattle.startBattle(player, opponent);
        } else if (progression) {
            currentBattle.startBattle(player, opponent, level);
        } else {
            currentBattle.startPracticeBattle(player, opponent, level);
        }
        BattlePanel battlePanel = new BattlePanel(currentBattle,
                (outcome, metrics) -> showResults(outcome, metrics),
                () -> showHome(currentProfile));
        battlePanel.setLevelInfo(
                "Level " + level + ": " + opponent.getName(),
                "Difficulty: " + difficultyForLevel(level)
        );
        backgroundMusic.playBattleMusic();
        showCard(BATTLE, battlePanel);
    }

    private static String difficultyForLevel(int level) {
        if (level <= 5) {
            return "Easy";
        }
        if (level <= 10) {
            return "Medium";
        }
        return "Hard";
    }

    private void showDashboard() {
        showCard(DASHBOARD, new DashboardPanel(currentProfile, () -> showHome(currentProfile)));
    }

    private void exitApplication() {
        dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING));
    }

    private void showLeaderboard() {
        JPanel loading = new JPanel(new BorderLayout());
        loading.setBackground(ThemeManager.backgroundColor());
        JLabel label = new JLabel("Loading leaderboard...");
        label.setForeground(ThemeManager.textColor());
        loading.add(label, BorderLayout.CENTER);
        showCard(LEADERBOARD, loading);

        SwingWorker<List<UserProfile>, Void> worker = new SwingWorker<List<UserProfile>, Void>() {
            @Override
            protected List<UserProfile> doInBackground() throws Exception {
                return userRepository.findAllProfiles();
            }

            @Override
            protected void done() {
                try {
                    showCard(LEADERBOARD,
                            new LeaderboardPanel(get(), currentProfile.getUsername(),
                                    () -> showHome(currentProfile)));
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError("Loading the leaderboard was interrupted.");
                } catch (ExecutionException exception) {
                    showError(messageFor(exception));
                }
            }
        };
        worker.execute();
    }

    private void showBattleHistory() {
        if (currentProfile == null) {
            throw new IllegalStateException("Choose a player before viewing battle history.");
        }
        if (currentProfile.isGuest()) {
            showCard(HISTORY, new HistoryPanel(
                    new ArrayList<String>(guestBattleHistory),
                    () -> showHome(currentProfile)));
            return;
        }
        JPanel loading = new JPanel(new BorderLayout());
        loading.setBackground(ThemeManager.backgroundColor());
        JLabel label = new JLabel("Loading battle history...");
        label.setForeground(ThemeManager.textColor());
        loading.add(label, BorderLayout.CENTER);
        showCard(HISTORY, loading);

        String username = currentProfile.getUsername();
        SwingWorker<List<String>, Void> worker = new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() throws Exception {
                return historyRepository.findRecent(username, 10);
            }

            @Override
            protected void done() {
                try {
                    List<String> history = get();
                    showCard(HISTORY, new HistoryPanel(history,
                            () -> showHome(currentProfile)));
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError("Loading battle history was interrupted.");
                } catch (ExecutionException exception) {
                    showError(messageFor(exception));
                }
            }
        };
        worker.execute();
    }

    private void saveCompletedBattle(BattleOutcome outcome) {
        completedBattleSaved = true;
        UserProfile completedProfile = currentProfile;
        int completedTurns = currentBattle.getTurns();
        Instant completedAt = Instant.now();
        if (completedProfile.isGuest()) {
            guestBattleHistory.add(outcome.name() + " — " + completedTurns
                    + " turns — " + completedAt);
            return;
        }
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                userRepository.save(completedProfile);
                historyRepository.appendResult(completedProfile.getUsername(), outcome,
                        completedTurns, completedAt);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError("Saving battle results was interrupted.");
                } catch (ExecutionException exception) {
                    showError(messageFor(exception));
                }
            }
        };
        worker.execute();
    }

    private void showCard(String name, JPanel panel) {
        JPanel currentBattlePanel = screenByName.get(BATTLE);
        if (!BATTLE.equals(name) && currentBattlePanel instanceof BattlePanel) {
            ((BattlePanel) currentBattlePanel).dispose();
        }

        JPanel previous = screenByName.put(name, panel);
        if (previous != null) {
            if (previous instanceof BattlePanel && previous != panel) {
                ((BattlePanel) previous).dispose();
            }
            screens.remove(previous);
        }
        screens.add(panel, name);
        cardLayout.show(screens, name);
        screens.revalidate();
        screens.repaint();
    }

    private String messageFor(ExecutionException exception) {
        Throwable cause = exception.getCause();
        return cause == null ? exception.getMessage() : cause.getMessage();
    }

    private void showError(String message) {
        ThemeManager.showMessageDialog(this, message, "Sumurai error", JOptionPane.ERROR_MESSAGE);
    }
}