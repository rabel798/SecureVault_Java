package com.tiet.securevault.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.Timer;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;

final class ModernTheme {
    static final Color BG = new Color(0x0B1020);
    static final Color SIDEBAR = new Color(0x10162A);
    static final Color SURFACE = new Color(0x151D34);
    static final Color HOVER = new Color(0x222E4C);
    static final Color BORDER = new Color(0x2B3858);
    static final Color TEXT = new Color(0xF1F4FF);
    static final Color MUTED = new Color(0xA1ADCB);
    static final Color ACCENT = new Color(0xBEAEFF);
    static final Color ACCENT_BG = new Color(0x282450);
    static final Color CYAN = new Color(0x82E4FA);
    static final Color DANGER = new Color(0xFFA8BE);
    private static final Color PRIMARY_START = new Color(0xC1ACFF);
    private static final Color PRIMARY_END = new Color(0x93C5FF);
    private static final Color INK = new Color(0x13172D);
    private static final Color INPUT = new Color(0x10172B);
    private static final Color HALO = new Color(0x24224D);

    static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    static final Font SMALL = BODY.deriveFont(12f);
    static final Font BOLD = BODY.deriveFont(Font.BOLD);
    static final Font HEADING = BOLD.deriveFont(19f);
    static final Font TITLE = BOLD.deriveFont(36f);

    static void installDialogColors() {
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", BG);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("ToolTip.background", SURFACE);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 8, 5, 8)));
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

    static JPanel transparentPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        return panel;
    }

    static JPanel backdrop() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                float radius = Math.max(1, Math.max(getWidth() * 0.8f, getHeight() * 0.65f));
                g.setPaint(new RadialGradientPaint(getWidth() * 0.83f, 0, radius,
                        new float[]{0f, 1f}, new Color[]{HALO, BG}));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.dispose();
            }
        };
    }

    static JPanel fieldGroup(JComponent field) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                paintBox(graphics, getWidth(), getHeight(), INPUT, INPUT,
                        field.isFocusOwner() ? ACCENT : BORDER, 12);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(1, 12, 1, 1));
        repaintOnFocus(field, panel);
        return panel;
    }

    static JScrollPane scrollPane(JComponent content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(9, 0));
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void paintTrack(Graphics graphics, JComponent component, Rectangle bounds) {
                // Let the surrounding surface show through.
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
                paintBox(graphics, getWidth(), getHeight(), SURFACE, new Color(0x131A30), BORDER, 15);
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    static JButton button(String text, VaultIcon.Shape icon, boolean primary) {
        Color from = primary ? PRIMARY_START : SURFACE;
        Color to = primary ? PRIMARY_END : SURFACE;
        return button(text, icon, primary ? INK : TEXT, from, to, primary);
    }

    private static JButton button(String text, VaultIcon.Shape icon, Color foreground,
                                  Color from, Color to, boolean primary) {
        JButton button = new JButton(text) {
            private float hover;
            private final Timer transition = new Timer(15, event -> updateHover());

            {
                setRolloverEnabled(true);
                addChangeListener(event -> {
                    if (isShowing() && hover != hoverTarget()) {
                        transition.start();
                    }
                });
            }

            private float hoverTarget() {
                return isEnabled() && getModel().isRollover() ? 1f : 0f;
            }

            private void updateHover() {
                float target = hoverTarget();
                hover = target > hover ? Math.min(target, hover + 0.16f) : Math.max(target, hover - 0.16f);
                if (hover == target) {
                    transition.stop();
                }
                repaint();
            }

            @Override
            public void removeNotify() {
                transition.stop();
                hover = 0;
                super.removeNotify();
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                boolean pressed = isEnabled() && getModel().isPressed();
                Color hoverColor = primary ? TEXT : HOVER;
                Color start = blend(from, hoverColor, hover * (primary ? 0.32f : 1f));
                Color end = blend(to, hoverColor, hover * (primary ? 0.32f : 1f));
                if (pressed) {
                    start = start.darker();
                    end = end.darker();
                }
                paintBox(graphics, getWidth(), getHeight(), start, end,
                        isFocusOwner() ? CYAN : start, 12);
                super.paintComponent(graphics);
            }
        };
        button.setForeground(foreground);
        button.setFont(BOLD);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 15, 11, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        repaintOnFocus(button, button);
        if (icon != null) {
            button.setIcon(new VaultIcon(icon, foreground, 18));
            button.setDisabledIcon(new VaultIcon(icon, new Color(0x657395), 18));
            button.setIconTextGap(8);
        }
        return button;
    }

    static JButton iconButton(VaultIcon.Shape icon, String label, Color color) {
        JButton button = button("", icon, color, SURFACE, SURFACE, false);
        button.setBorder(new EmptyBorder(8, 8, 8, 8));
        button.setToolTipText(label);
        button.getAccessibleContext().setAccessibleName(label);
        return button;
    }

    static JToggleButton navigationButton() {
        JToggleButton button = new JToggleButton() {
            @Override
            protected void paintComponent(Graphics graphics) {
                if (isSelected() || getModel().isRollover() || isFocusOwner()) {
                    Color fill = isSelected() ? ACCENT_BG : HOVER;
                    Color outline = isFocusOwner() ? CYAN : isSelected() ? new Color(0x443969) : fill;
                    paintBox(graphics, getWidth(), getHeight(), fill, fill, outline, 11);
                }
                super.paintComponent(graphics);
            }
        };
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        repaintOnFocus(button, button);
        return button;
    }

    static JLabel iconBadge(VaultIcon.Shape icon, int badgeSize, int iconSize) {
        Color tint = switch (icon) {
            case SCHOOL, LOCK -> CYAN;
            case WALLET -> new Color(0x9EBFFF);
            default -> ACCENT;
        };
        Color fill = blend(SURFACE, tint, 0.13f);
        JLabel badge = new JLabel(new VaultIcon(icon, tint, iconSize), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics graphics) {
                paintBox(graphics, getWidth(), getHeight(), fill, SURFACE, blend(fill, tint, 0.2f), 12);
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
        field.setOpaque(false);
        field.setCaretColor(CYAN);
        field.setSelectionColor(ACCENT_BG);
        field.setSelectedTextColor(TEXT);
        field.setBorder(inputBorder());
        repaintOnFocus(field, field);
    }

    static AbstractBorder inputBorder() {
        return new AbstractBorder() {
            @Override
            public Insets getBorderInsets(Component component, Insets insets) {
                insets.set(10, 12, 10, 12);
                return insets;
            }

            @Override
            public void paintBorder(Component component, Graphics graphics, int x, int y, int width, int height) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(component.isFocusOwner() ? CYAN : BORDER);
                g.drawRoundRect(x, y, width - 1, height - 1, 11, 11);
                g.dispose();
            }
        };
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

    private static void repaintOnFocus(JComponent source, JComponent target) {
        source.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                target.repaint();
            }

            @Override
            public void focusLost(FocusEvent event) {
                target.repaint();
            }
        });
    }

    private static Color blend(Color start, Color end, float amount) {
        return new Color(
                Math.round(start.getRed() + (end.getRed() - start.getRed()) * amount),
                Math.round(start.getGreen() + (end.getGreen() - start.getGreen()) * amount),
                Math.round(start.getBlue() + (end.getBlue() - start.getBlue()) * amount));
    }

    private static void paintBox(Graphics graphics, int width, int height,
                                 Color start, Color end, Color stroke, int radius) {
        if (width < 2 || height < 2) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D box = new RoundRectangle2D.Float(0.5f, 0.5f, width - 1f, height - 1f, radius, radius);
        g.setPaint(start.equals(end) ? start : new GradientPaint(0, 0, start, width, height, end));
        g.fill(box);
        g.setColor(stroke);
        g.draw(box);
        g.dispose();
    }

    private ModernTheme() {}
}
