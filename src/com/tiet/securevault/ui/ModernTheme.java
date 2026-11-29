package com.tiet.securevault.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Apple-Themed Design System with Lando Norris Kinetic Animations.
 * Features 60 FPS animation loops, frosted glassmorphism, specular highlights,
 * and motorsport telemetry styling for SecureVault.
 */
public class ModernTheme {

    // Apple macOS Obsidian Dark Palette
    public static final Color APPLE_BG = new Color(8, 8, 12);               // Deep Obsidian (#08080C)
    public static final Color APPLE_SURFACE = new Color(18, 18, 24);         // Frosted Glass Card (#121218)
    public static final Color APPLE_SURFACE_LIGHT = new Color(28, 28, 38);   // Hover Surface (#1C1C26)
    public static final Color APPLE_SURFACE_ACCENT = new Color(38, 38, 52);  // Segmented Bar (#262634)
    public static final Color APPLE_BORDER = new Color(46, 46, 60);          // Subtle Border (#2E2E3C)
    public static final Color APPLE_BORDER_GLOW = new Color(0, 113, 227, 80);// Blue Accent Border Glow

    // Backward-compatibility aliases
    public static final Color BG_DARK = APPLE_BG;
    public static final Color CARD_SURFACE = APPLE_SURFACE;
    public static final Color CARD_SURFACE_LIGHT = APPLE_SURFACE_LIGHT;
    public static final Color BORDER_COLOR = APPLE_BORDER;

    // Apple High-Vibrancy System Accents
    public static final Color APPLE_BLUE = new Color(0, 113, 227);           // Signature Apple Blue (#0071E3)
    public static final Color APPLE_BLUE_BRIGHT = new Color(10, 132, 255);   // Electric Neon Blue (#0A84FF)
    public static final Color APPLE_GREEN = new Color(48, 209, 88);          // Apple Neon Emerald (#30D158)
    public static final Color APPLE_AMBER = new Color(255, 159, 10);         // Apple Amber / Telemetry Gold (#FF9F0A)
    public static final Color APPLE_PURPLE = new Color(191, 90, 242);        // Apple Neon Violet (#BF5AF2)
    public static final Color APPLE_RED = new Color(255, 69, 58);            // Apple High-Alert Coral (#FF453A)
    public static final Color APPLE_CYAN = new Color(100, 210, 255);         // Lando Telemetry Cyan (#64D2FF)

    public static final Color ACCENT_BLUE = APPLE_BLUE;
    public static final Color GREEN_SUCCESS = APPLE_GREEN;
    public static final Color AMBER_WARN = APPLE_AMBER;
    public static final Color RED_DANGER = APPLE_RED;

    // Typography Colors
    public static final Color TEXT_PRIMARY = new Color(245, 245, 247);       // Apple Light Titanium (#F5F5F7)
    public static final Color TEXT_MUTED = new Color(142, 142, 147);         // Apple Muted Silver (#8E8E93)
    public static final Color TEXT_DIM = new Color(99, 99, 102);             // Micro-label Gray (#636366)

    // Fonts: Clean San Francisco / Segoe UI Hierarchy
    public static final Font FONT_BRAND = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_HEADER = FONT_HEADING;
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MICRO = new Font("Segoe UI", Font.BOLD, 10);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);
    public static final Font FONT_MONO_BOLD = new Font("Consolas", Font.BOLD, 13);

    // Global Animation Pulse State (Updated at 60 FPS)
    private static float globalPulse = 0f;
    private static boolean pulseGrowing = true;

    static {
        // Master 60 FPS animation timer (~16ms ticks)
        Timer animTimer = new Timer(16, e -> {
            if (pulseGrowing) {
                globalPulse += 0.035f;
                if (globalPulse >= 1.0f) {
                    globalPulse = 1.0f;
                    pulseGrowing = false;
                }
            } else {
                globalPulse -= 0.035f;
                if (globalPulse <= 0.0f) {
                    globalPulse = 0.0f;
                    pulseGrowing = true;
                }
            }
        });
        animTimer.start();
    }

    public static float getGlobalPulse() {
        return globalPulse;
    }

    /**
     * Creates an animated Apple-style button with hover transitions and specular shine.
     */
    public static JButton createAnimatedButton(String text, Color baseColor, Color hoverColor, Color fgColor, int radius) {
        return new JButton(text) {
            private float hoverProgress = 0f;
            private Timer hoverTimer;

            {
                setFont(FONT_BODY_BOLD);
                setForeground(fgColor);
                setFocusPainted(false);
                setBorderPainted(false);
                setContentAreaFilled(false);
                setOpaque(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setBorder(new EmptyBorder(9, 18, 9, 18));

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        animateHover(true);
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        animateHover(false);
                    }
                });
            }

            private void animateHover(boolean enter) {
                if (hoverTimer != null && hoverTimer.isRunning()) hoverTimer.stop();
                hoverTimer = new Timer(15, ev -> {
                    if (enter) {
                        hoverProgress += 0.15f;
                        if (hoverProgress >= 1f) {
                            hoverProgress = 1f;
                            hoverTimer.stop();
                        }
                    } else {
                        hoverProgress -= 0.15f;
                        if (hoverProgress <= 0f) {
                            hoverProgress = 0f;
                            hoverTimer.stop();
                        }
                    }
                    repaint();
                });
                hoverTimer.start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Interpolated background color
                int r = (int) (baseColor.getRed() + (hoverColor.getRed() - baseColor.getRed()) * hoverProgress);
                int gr = (int) (baseColor.getGreen() + (hoverColor.getGreen() - baseColor.getGreen()) * hoverProgress);
                int b = (int) (baseColor.getBlue() + (hoverColor.getBlue() - baseColor.getBlue()) * hoverProgress);
                Color currentColor = new Color(r, gr, b);

                if (getModel().isPressed()) {
                    currentColor = currentColor.darker();
                }

                // Apple Button Gradient (Subtle top-to-bottom specular highlight)
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(Math.min(255, currentColor.getRed() + 25), Math.min(255, currentColor.getGreen() + 25), Math.min(255, currentColor.getBlue() + 25)),
                    0, h, currentColor
                );
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, radius, radius));

                // Outer Specular Border
                if (hoverProgress > 0) {
                    g2.setColor(new Color(255, 255, 255, (int) (40 * hoverProgress)));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, w - 1.5f, h - 1.5f, radius, radius));
                } else {
                    g2.setColor(new Color(255, 255, 255, 18));
                    g2.setStroke(new BasicStroke(1.0f));
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, radius, radius));
                }

                // Text centered
                FontMetrics fm = g2.getFontMetrics(getFont());
                int textX = (w - fm.stringWidth(getText())) / 2;
                int textY = (h - fm.getHeight()) / 2 + fm.getAscent();

                g2.setFont(getFont());
                g2.setColor(fgColor);
                g2.drawString(getText(), textX, textY);
                g2.dispose();
            }
        };
    }

    public static JButton createButton(String text, Color bgColor, Color fgColor, Font font) {
        JButton btn = createAnimatedButton(text, bgColor, bgColor.brighter(), fgColor, 8);
        if (font != null) btn.setFont(font);
        return btn;
    }

    /**
     * Creates an Apple Frosted Glass Card with a subtle top reflection edge.
     */
    public static JPanel createGlassCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Frosted Glass Dark Fill
                g2.setColor(APPLE_SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));

                // Subtle Top Edge Specular Reflection (Apple style)
                GradientPaint topEdge = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 30),
                    0, 4, new Color(255, 255, 255, 0)
                );
                g2.setPaint(topEdge);
                g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, 4, 14, 14));

                // Clean Sub-Pixel Border
                g2.setColor(APPLE_BORDER);
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 16, 16));

                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        return card;
    }

    public static JPanel createCardPanel() {
        return createGlassCard();
    }

    /**
     * Creates a pulsing telemetry beacon badge (Lando Norris motorsport dashboard style).
     */
    public static JComponent createPulsingStatusBadge(String text, Color accentColor) {
        JPanel p = new JPanel() {
            {
                Timer t = new Timer(30, e -> repaint());
                t.start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Frosted pill background
                g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 25));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 20, 20));

                g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 60));
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 20, 20));

                // Pulsing Green / Cyan Radar Dot
                float pulse = getGlobalPulse();
                int dotSize = 8;
                int dotX = 12;
                int dotY = (h - dotSize) / 2;

                // Outer animated aura
                int auraSize = (int) (dotSize + 6 * pulse);
                int auraX = dotX - (auraSize - dotSize) / 2;
                int auraY = dotY - (auraSize - dotSize) / 2;
                g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), (int) (120 * (1.0f - pulse))));
                g2.fillOval(auraX, auraY, auraSize, auraSize);

                // Core dot
                g2.setColor(accentColor);
                g2.fillOval(dotX, dotY, dotSize, dotSize);

                // Text
                g2.setFont(FONT_MICRO);
                g2.setColor(TEXT_PRIMARY);
                g2.drawString(text, dotX + dotSize + 8, (h - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent());

                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                FontMetrics fm = getFontMetrics(FONT_MICRO);
                int strW = fm.stringWidth(text);
                return new Dimension(strW + 36, 26);
            }
        };
        p.setOpaque(false);
        return p;
    }

    /**
     * Creates an Apple Input Field with glowing focus states.
     */
    public static JTextField createAppleTextField(int cols) {
        JTextField tf = new JTextField(cols) {
            private boolean focused = false;
            {
                addFocusListener(new java.awt.event.FocusAdapter() {
                    public void focusGained(java.awt.event.FocusEvent e) { focused = true; repaint(); }
                    public void focusLost(java.awt.event.FocusEvent e) { focused = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g2.setColor(APPLE_SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));

                if (focused) {
                    g2.setColor(APPLE_BLUE_BRIGHT);
                    g2.setStroke(new BasicStroke(1.8f));
                } else {
                    g2.setColor(APPLE_BORDER);
                    g2.setStroke(new BasicStroke(1.0f));
                }
                g2.draw(new RoundRectangle2D.Float(0.9f, 0.9f, w - 1.8f, h - 1.8f, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setFont(FONT_BODY);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(APPLE_BLUE_BRIGHT);
        tf.setOpaque(false);
        tf.setBorder(new EmptyBorder(8, 12, 8, 12));
        return tf;
    }

    public static JTextField createTextField(int cols) {
        return createAppleTextField(cols);
    }

    /**
     * Creates an Apple Password Field with glowing focus states.
     */
    public static JPasswordField createApplePasswordField(int cols) {
        JPasswordField pf = new JPasswordField(cols) {
            private boolean focused = false;
            {
                addFocusListener(new java.awt.event.FocusAdapter() {
                    public void focusGained(java.awt.event.FocusEvent e) { focused = true; repaint(); }
                    public void focusLost(java.awt.event.FocusEvent e) { focused = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g2.setColor(APPLE_SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));

                if (focused) {
                    g2.setColor(APPLE_BLUE_BRIGHT);
                    g2.setStroke(new BasicStroke(1.8f));
                } else {
                    g2.setColor(APPLE_BORDER);
                    g2.setStroke(new BasicStroke(1.0f));
                }
                g2.draw(new RoundRectangle2D.Float(0.9f, 0.9f, w - 1.8f, h - 1.8f, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pf.setFont(FONT_MONO);
        pf.setForeground(TEXT_PRIMARY);
        pf.setCaretColor(APPLE_BLUE_BRIGHT);
        pf.setOpaque(false);
        pf.setBorder(new EmptyBorder(8, 12, 8, 12));
        return pf;
    }

    public static JPasswordField createPasswordField(int cols) {
        return createApplePasswordField(cols);
    }
}
