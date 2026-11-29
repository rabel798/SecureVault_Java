package com.tiet.securevault.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;

final class ModernTheme {
    static final Color BG = new Color(16, 24, 35);
    static final Color SIDEBAR = new Color(20, 30, 43);
    static final Color SURFACE = new Color(26, 38, 53);
    static final Color HOVER = new Color(36, 53, 70);
    static final Color BORDER = new Color(53, 71, 88);
    static final Color TEXT = new Color(238, 244, 249);
    static final Color MUTED = new Color(167, 184, 201);
    static final Color ACCENT = new Color(126, 231, 195);
    static final Color ACCENT_HOVER = new Color(166, 244, 215);
    static final Color ACCENT_BG = new Color(33, 66, 66);
    static final Color INK = new Color(12, 43, 37);
    static final Color DANGER = new Color(255, 156, 160);

    static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    static final Font SMALL = BODY.deriveFont(12f);
    static final Font BOLD = BODY.deriveFont(Font.BOLD);
    static final Font HEADING = BOLD.deriveFont(19f);
    static final Font TITLE = BOLD.deriveFont(32f);

    static void installDialogColors() {
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", BG);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel();
        label.putClientProperty("html.disable", Boolean.TRUE);
        label.setText(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    static JPanel panel(Color color) {
        JPanel panel = new JPanel();
        panel.setBackground(color);
        return panel;
    }

    static JScrollPane scrollPane(JComponent content, Color background) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(background);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(9, 0));
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void paintTrack(Graphics graphics, JComponent component, Rectangle bounds) {
                graphics.setColor(background);
                graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            protected void paintThumb(Graphics graphics, JComponent component, Rectangle bounds) {
                if (!bounds.isEmpty()) {
                    graphics.setColor(BORDER.brighter());
                    graphics.fillRoundRect(bounds.x + 2, bounds.y, bounds.width - 4, bounds.height, 5, 5);
                }
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createScrollSpacer();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createScrollSpacer();
            }

            private JButton createScrollSpacer() {
                JButton spacer = new JButton();
                spacer.setPreferredSize(new Dimension(0, 0));
                return spacer;
            }
        });
        return scroll;
    }

    static JPanel card() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                paintBox(graphics, getWidth(), getHeight(), SURFACE, BORDER, 16);
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    static JButton button(String text, VaultIcon.Shape icon, boolean primary) {
        return button(text, icon, primary ? INK : TEXT,
                primary ? ACCENT : SURFACE, primary ? ACCENT_HOVER : HOVER);
    }

    static JButton button(String text, VaultIcon.Shape icon, Color foreground, Color background, Color hover) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Color fill = getModel().isPressed() ? hover.darker()
                        : getModel().isRollover() ? hover : background;
                paintBox(graphics, getWidth(), getHeight(), fill, isFocusOwner() ? ACCENT : fill, 11);
                super.paintComponent(graphics);
            }
        };
        button.setForeground(foreground);
        button.setFont(BOLD);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 13, 10, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (icon != null) {
            button.setIcon(new VaultIcon(icon, foreground, 18));
            button.setIconTextGap(8);
        }
        return button;
    }

    static JButton iconButton(VaultIcon.Shape icon, String label, Color color) {
        JButton button = button("", icon, color, SURFACE, HOVER);
        button.setBorder(new EmptyBorder(8, 8, 8, 8));
        button.setToolTipText(label);
        button.getAccessibleContext().setAccessibleName(label);
        return button;
    }

    static JLabel iconBadge(VaultIcon.Shape icon, int badgeSize, int iconSize) {
        JLabel badge = new JLabel(new VaultIcon(icon, ACCENT, iconSize), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics graphics) {
                paintBox(graphics, getWidth(), getHeight(), ACCENT_BG, ACCENT_BG, 12);
                super.paintComponent(graphics);
            }
        };
        Dimension size = new Dimension(badgeSize, badgeSize);
        badge.setPreferredSize(size);
        badge.setMaximumSize(size);
        return badge;
    }

    static void styleField(JTextField field) {
        field.setFont(BODY);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setCaretColor(ACCENT);
        field.setSelectionColor(ACCENT_BG);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(9, 11, 9, 11)));
    }

    static JButton revealButton(JPasswordField field) {
        char mask = field.getEchoChar();
        JButton button = iconButton(VaultIcon.Shape.EYE, "Show password", MUTED);
        button.addActionListener(event -> {
            boolean show = field.getEchoChar() != 0;
            field.setEchoChar(show ? (char) 0 : mask);
            button.setIcon(new VaultIcon(show ? VaultIcon.Shape.EYE_OFF : VaultIcon.Shape.EYE, MUTED, 18));
            String label = show ? "Hide password" : "Show password";
            button.setToolTipText(label);
            button.getAccessibleContext().setAccessibleName(label);
        });
        return button;
    }

    static void alignLeft(JComponent component) {
        component.setAlignmentX(JComponent.LEFT_ALIGNMENT);
    }

    private static void paintBox(Graphics graphics, int width, int height, Color fill, Color stroke, int radius) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(fill);
        g.fillRoundRect(0, 0, width, height, radius, radius);
        g.setColor(stroke);
        g.drawRoundRect(0, 0, width - 1, height - 1, radius, radius);
        g.dispose();
    }

    private ModernTheme() {}
}
