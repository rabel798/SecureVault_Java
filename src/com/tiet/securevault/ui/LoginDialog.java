package com.tiet.securevault.ui;

import com.tiet.securevault.crypto.CryptoEngine;
import com.tiet.securevault.storage.FileStorageHandler;

import javax.crypto.AEADBadTagException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;

/**
 * Apple-Themed Master Vault Unlock Screen with Kinetic Animations.
 * Inspired by Apple Keychain & Lando Norris motorsport telemetry styling.
 */
public class LoginDialog extends JDialog {

    private final File vaultFile;
    private JPasswordField passwordField;
    private JCheckBox revealCheck;
    private JLabel statusLabel;
    private FileStorageHandler.VaultSession authenticatedSession;

    public LoginDialog(Frame parent, File vaultFile) {
        super(parent, "SecureVault — Master Authentication", true);
        this.vaultFile = vaultFile;

        initComponents();
        setSize(500, 560);
        setLocationRelativeTo(parent);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void initComponents() {
        getContentPane().setBackground(ModernTheme.APPLE_BG);
        setLayout(new BorderLayout());

        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(ModernTheme.APPLE_BG);
        rootPanel.setBorder(new EmptyBorder(24, 32, 24, 32));

        // Top Header with Animated Padlock & Telemetry Badge
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        // Animated Glowing Lock Icon
        JPanel iconPanel = new JPanel() {
            {
                Timer t = new Timer(30, e -> repaint());
                t.start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int cx = w / 2;
                int cy = h / 2;

                float pulse = ModernTheme.getGlobalPulse();

                // Outer pulsing aura
                int auraR = (int) (48 + 10 * pulse);
                g2.setColor(new Color(0, 113, 227, (int) (40 * (1.0f - pulse))));
                g2.fillOval(cx - auraR, cy - auraR, auraR * 2, auraR * 2);

                // Core Apple Gradient Circle
                GradientPaint gp = new GradientPaint(
                    cx, cy - 32, new Color(10, 132, 255),
                    cx, cy + 32, new Color(0, 80, 180)
                );
                g2.setPaint(gp);
                g2.fillOval(cx - 30, cy - 30, 60, 60);

                // Specular Border
                g2.setColor(new Color(255, 255, 255, 60));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawOval(cx - 30, cy - 30, 60, 60);

                // Padlock Glyph (Apple Vector Style)
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                // Shackle
                g2.drawArc(cx - 10, cy - 18, 20, 20, 0, 180);
                // Body
                g2.fillRoundRect(cx - 13, cy - 6, 26, 20, 6, 6);
                // Keyhole
                g2.setColor(new Color(0, 80, 180));
                g2.fillOval(cx - 2, cy + 1, 5, 5);
                g2.drawLine(cx, cy + 4, cx, cy + 8);

                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(200, 75);
            }
        };
        iconPanel.setOpaque(false);
        iconPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(iconPanel);

        // App Title
        JLabel titleLabel = new JLabel("SecureVault", SwingConstants.CENTER);
        titleLabel.setFont(ModernTheme.FONT_BRAND);
        titleLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(4));

        // Subtitle
        JLabel subLabel = new JLabel("Zero-Knowledge Cryptographic Keychain", SwingConstants.CENTER);
        subLabel.setFont(ModernTheme.FONT_SUBTITLE);
        subLabel.setForeground(ModernTheme.TEXT_MUTED);
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(subLabel);
        headerPanel.add(Box.createVerticalStrut(10));

        // Pulsing Telemetry Badge
        JComponent telemetryBadge = ModernTheme.createPulsingStatusBadge("AEAD ENGINE ACTIVE • AES-256-GCM", ModernTheme.APPLE_GREEN);
        telemetryBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(telemetryBadge);
        headerPanel.add(Box.createVerticalStrut(12));

        rootPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Frosted Glass Card
        JPanel card = ModernTheme.createGlassCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Security Telemetry Strip
        JPanel specPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        specPanel.setOpaque(false);
        specPanel.setBorder(new EmptyBorder(0, 0, 14, 0));

        JLabel fileInfo = new JLabel("CONTAINER: " + vaultFile.getName() + " (" + (vaultFile.exists() ? vaultFile.length() + " B" : "Uninitialized") + ")");
        fileInfo.setFont(ModernTheme.FONT_MICRO);
        fileInfo.setForeground(ModernTheme.APPLE_CYAN);

        JLabel kdfInfo = new JLabel("KDF: PBKDF2WithHmacSHA256 • 600,000 Rounds • 16B Salt");
        kdfInfo.setFont(ModernTheme.FONT_MICRO);
        kdfInfo.setForeground(ModernTheme.TEXT_MUTED);

        specPanel.add(fileInfo);
        specPanel.add(kdfInfo);
        card.add(specPanel);

        // Input Label
        JLabel pwdLabel = new JLabel("Master Passphrase:");
        pwdLabel.setFont(ModernTheme.FONT_BODY_BOLD);
        pwdLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        pwdLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(pwdLabel);
        card.add(Box.createVerticalStrut(6));

        // Password Input Field
        passwordField = ModernTheme.createApplePasswordField(20);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setText("Thapar#2026!Vault");
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performUnlock();
                }
            }
        });
        card.add(passwordField);
        card.add(Box.createVerticalStrut(8));

        // Reveal Toggle
        revealCheck = new JCheckBox("Reveal Passphrase");
        revealCheck.setFont(ModernTheme.FONT_SMALL);
        revealCheck.setForeground(ModernTheme.TEXT_MUTED);
        revealCheck.setOpaque(false);
        revealCheck.setFocusPainted(false);
        revealCheck.setCursor(new Cursor(Cursor.HAND_CURSOR));
        revealCheck.setAlignmentX(Component.LEFT_ALIGNMENT);
        revealCheck.addActionListener(e -> {
            passwordField.setEchoChar(revealCheck.isSelected() ? (char) 0 : '•');
        });
        card.add(revealCheck);
        card.add(Box.createVerticalStrut(14));

        // Animated Unlock Button (Apple Blue Gradient)
        JButton unlockBtn = ModernTheme.createAnimatedButton(
            "Unlock Vault",
            ModernTheme.APPLE_BLUE,
            ModernTheme.APPLE_BLUE_BRIGHT,
            Color.WHITE,
            10
        );
        unlockBtn.setFont(ModernTheme.FONT_BODY_BOLD);
        unlockBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        unlockBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        unlockBtn.addActionListener(e -> performUnlock());
        card.add(unlockBtn);
        card.add(Box.createVerticalStrut(8));

        // Create New Container Button
        JButton initBtn = ModernTheme.createAnimatedButton(
            "Initialize Fresh Vault Container",
            ModernTheme.APPLE_SURFACE_LIGHT,
            new Color(42, 42, 56),
            ModernTheme.TEXT_PRIMARY,
            8
        );
        initBtn.setFont(ModernTheme.FONT_SMALL);
        initBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        initBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        initBtn.addActionListener(e -> performInit());
        card.add(initBtn);

        // Status Feedback
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(ModernTheme.FONT_SMALL);
        statusLabel.setForeground(ModernTheme.APPLE_AMBER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(Box.createVerticalStrut(8));
        card.add(statusLabel);

        rootPanel.add(card, BorderLayout.CENTER);

        // Footer Institutional Info
        JLabel footerLabel = new JLabel("Thapar Institute of Engineering & Technology | Patiala", SwingConstants.CENTER);
        footerLabel.setFont(ModernTheme.FONT_MICRO);
        footerLabel.setForeground(ModernTheme.TEXT_DIM);
        footerLabel.setBorder(new EmptyBorder(12, 0, 0, 0));
        rootPanel.add(footerLabel, BorderLayout.SOUTH);

        add(rootPanel);
    }

    private void performUnlock() {
        char[] password = passwordField.getPassword();
        if (password.length == 0) {
            statusLabel.setText("Please enter the master password.");
            statusLabel.setForeground(ModernTheme.APPLE_AMBER);
            return;
        }

        try {
            statusLabel.setText("Deriving 256-bit AES Key (600,000 PBKDF2 Rounds)...");
            statusLabel.setForeground(ModernTheme.APPLE_CYAN);

            authenticatedSession = FileStorageHandler.unlockVault(vaultFile, password);
            CryptoEngine.wipeMemory(password);

            dispose();
        } catch (AEADBadTagException e) {
            statusLabel.setText("Security Alert: Invalid Password or Bit-Tampered File!");
            statusLabel.setForeground(ModernTheme.APPLE_RED);
            JOptionPane.showMessageDialog(this,
                "AEADBadTagException Caught!\n\n" +
                "Cause: Incorrect master password OR binary container bytes were modified.\n" +
                "AES-256-GCM authentication tag check failed.",
                "Cryptographic Integrity Alert",
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setForeground(ModernTheme.APPLE_RED);
        } finally {
            CryptoEngine.wipeMemory(password);
        }
    }

    private void performInit() {
        char[] password = passwordField.getPassword();
        if (password.length == 0) {
            statusLabel.setText("Please enter a master password to initialize.");
            statusLabel.setForeground(ModernTheme.APPLE_AMBER);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to initialize a new encrypted vault?\n" +
            "If an existing vault.dat is present, it will be replaced.",
            "Confirm Initialization",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                authenticatedSession = FileStorageHandler.createNewVault(vaultFile, password);
                CryptoEngine.wipeMemory(password);
                dispose();
            } catch (Exception e) {
                statusLabel.setText("Initialization Error: " + e.getMessage());
                statusLabel.setForeground(ModernTheme.APPLE_RED);
            }
        }
    }

    public FileStorageHandler.VaultSession getAuthenticatedSession() {
        return authenticatedSession;
    }
}
