// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Font;
import java.net.URL;

public final class ThemeManager {

    // ===== CORE SUMURAI PALETTE =====
    private static final Color BACKGROUND = new Color(246, 235, 213);
    private static final Color ACCENT = new Color(145, 35, 35);
    private static final Color TEXT = new Color(48, 36, 26);

    // ===== EXTENDED DOJO PALETTE =====
    private static final Color PARCHMENT_LIGHT = new Color(252, 246, 232);
    private static final Color CARD_SURFACE = new Color(251, 245, 233);
    private static final Color NAVY = new Color(27, 42, 65);
    private static final Color GOLD = new Color(212, 168, 79);
    private static final Color MUTED_TEXT = new Color(104, 86, 66);
    private static final Color SECONDARY_BUTTON = new Color(224, 193, 134);
    private static final Color SCROLL_BORDER = new Color(72, 46, 32);

    private ThemeManager() {
    }

    public static Color backgroundColor() {
        return BACKGROUND;
    }

    public static Color accentColor() {
        return ACCENT;
    }

    public static Color textColor() {
        return TEXT;
    }

    public static Color parchmentLightColor() {
        return PARCHMENT_LIGHT;
    }

    public static Color cardSurfaceColor() {
        return CARD_SURFACE;
    }

    public static Color navyColor() {
        return NAVY;
    }

    public static Color goldColor() {
        return GOLD;
    }

    public static Color mutedTextColor() {
        return MUTED_TEXT;
    }

    public static Color secondaryButtonColor() {
        return SECONDARY_BUTTON;
    }

    public static Color scrollBorderColor() {
        return SCROLL_BORDER;
    }

    public static Font headingFont(float size) {
        return new Font("Serif", Font.BOLD, Math.max(12, Math.round(size)));
    }

    public static Font bodyFont(float size) {
        return new Font("SansSerif", Font.PLAIN, Math.max(11, Math.round(size)));
    }

    public static Font boldBodyFont(float size) {
        return new Font("SansSerif", Font.BOLD, Math.max(11, Math.round(size)));
    }

    public static ImageIcon loadIcon(String resourcePath) {
        if (resourcePath == null || resourcePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Resource path is required.");
        }
        URL resource = ThemeManager.class.getResource(resourcePath.startsWith("/")
                ? resourcePath
                : "/" + resourcePath);
        return resource == null ? new ImageIcon() : new ImageIcon(resource);
    }
}