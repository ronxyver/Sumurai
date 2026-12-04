// OWNER: Franchesca Denise B. Manila
package com.sumurai;

import com.sumurai.gui.GameWindow;
import com.sumurai.storage.BattleHistoryRepository;
import com.sumurai.storage.UserRepository;
import com.sumurai.gui.ThemeManager;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Paths;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        try {
            UserRepository users = new UserRepository(Paths.get("data", "users.txt"));
            String adminPassword = System.getenv("SUMURAI_ADMIN_PASSWORD");
            if (adminPassword != null && !adminPassword.isEmpty()) {
                users.ensureAdminAccount("admin", adminPassword.toCharArray());
            }
            BattleHistoryRepository history = new BattleHistoryRepository(Paths.get("data", "history.txt"));
            SwingUtilities.invokeLater(() -> {
                ThemeManager.applyApplicationTheme();
                GameWindow window = new GameWindow(users, history);
                window.setVisible(true);
            });
        } catch (IOException | IllegalArgumentException exception) {
            SwingUtilities.invokeLater(() -> ThemeManager.showMessageDialog(
                    null,
                    "Unable to initialize game data: " + exception.getMessage(),
                    "Sumurai startup error",
                    JOptionPane.ERROR_MESSAGE));
        }
    }
}