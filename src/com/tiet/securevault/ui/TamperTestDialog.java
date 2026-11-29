package com.tiet.securevault.ui;

import com.tiet.securevault.crypto.CryptoEngine;
import com.tiet.securevault.storage.FileStorageHandler;

import javax.crypto.AEADBadTagException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;

/**
 * Apple-Themed Live Cryptographic AEAD Tamper Verification Dialog.
 */
public class TamperTestDialog extends JDialog {

    private final File vaultFile;
    private final FileStorageHandler.VaultSession session;
    private JTextArea logArea;
    private byte[] backupBytes;

    public TamperTestDialog(Frame parent, File vaultFile, FileStorageHandler.VaultSession session) {
        super(parent, "AEAD Cryptographic Integrity Verification", true);
        this.vaultFile = vaultFile;
        this.session = session;

        try {
            if (vaultFile.exists()) {
                backupBytes = Files.readAllBytes(vaultFile.toPath());
            }
        } catch (Exception ignored) {}

        initComponents();
        setSize(620, 520);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initComponents() {
        getContentPane().setBackground(ModernTheme.APPLE_BG);
        setLayout(new BorderLayout());

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(ModernTheme.APPLE_BG);
        root.setBorder(new EmptyBorder(22, 28, 22, 28));

        JLabel title = new JLabel("AEAD Authentication Tag Verification");
        title.setFont(ModernTheme.FONT_TITLE);
        title.setForeground(ModernTheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(title);

        JLabel desc = new JLabel("Simulate a bit-flipping attack on vault.dat to demonstrate AEADBadTagException live.");
        desc.setFont(ModernTheme.FONT_SUBTITLE);
        desc.setForeground(ModernTheme.TEXT_MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(desc);
        root.add(Box.createVerticalStrut(14));

        logArea = new JTextArea();
        logArea.setFont(ModernTheme.FONT_MONO);
        logArea.setBackground(ModernTheme.APPLE_SURFACE);
        logArea.setForeground(ModernTheme.TEXT_PRIMARY);
        logArea.setEditable(false);
        logArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createLineBorder(ModernTheme.APPLE_BORDER, 1));
        scroll.setPreferredSize(new Dimension(560, 240));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(scroll);
        root.add(Box.createVerticalStrut(16));

        appendLog("Security Engine Ready. Container size: " + vaultFile.length() + " bytes.");
        appendLog("Cipher Mode: AES-256-GCM with 128-bit authentication tag.");
        appendLog("Click 'Flip 1 Ciphertext Bit' to simulate adversary byte tampering on disk.\n");

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton tamperBtn = ModernTheme.createAnimatedButton(
            "⚠ Flip 1 Ciphertext Bit on Disk",
            ModernTheme.APPLE_RED,
            new Color(255, 90, 80),
            Color.WHITE,
            8
        );
        tamperBtn.addActionListener(e -> runTamperTest());

        JButton restoreBtn = ModernTheme.createAnimatedButton(
            "↺ Restore Valid Vault",
            ModernTheme.APPLE_SURFACE_LIGHT,
            new Color(42, 42, 56),
            ModernTheme.TEXT_PRIMARY,
            8
        );
        restoreBtn.addActionListener(e -> restoreVault());

        JButton closeBtn = ModernTheme.createAnimatedButton(
            "Close",
            ModernTheme.APPLE_SURFACE,
            ModernTheme.APPLE_SURFACE_LIGHT,
            ModernTheme.TEXT_MUTED,
            8
        );
        closeBtn.addActionListener(e -> dispose());

        btnRow.add(tamperBtn);
        btnRow.add(restoreBtn);
        btnRow.add(closeBtn);
        root.add(btnRow);

        add(root);
    }

    private void runTamperTest() {
        try {
            appendLog("--------------------------------------------------");
            appendLog("[ACTION] Injecting bit flip into offset 0x2D in vault.dat...");
            FileStorageHandler.tamperBitInFile(vaultFile);
            appendLog("[SUCCESS] 1 bit flipped on disk. Attempting AES-256-GCM decrypt...");

            FileStorageHandler.unlockVault(vaultFile, "Thapar#2026!Vault".toCharArray());
            appendLog("[UNEXPECTED] Decryption succeeded without error!");
        } catch (AEADBadTagException e) {
            appendLog("\n[VERIFICATION CONFIRMED] javax.crypto.AEADBadTagException caught!");
            appendLog("Tag Mismatch: GCM authentication tag computation failed.");
            appendLog("Result: Tampered payload rejected! Ephemeral keys zeroized.");
            appendLog("Security Rule: Integrity verified before any plaintext is released.");
        } catch (Exception e) {
            appendLog("[EXCEPTION] " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private void restoreVault() {
        try {
            if (backupBytes != null) {
                Files.write(vaultFile.toPath(), backupBytes);
                appendLog("\n[RESTORE] Valid vault.dat restored successfully from memory backup.");
            } else {
                FileStorageHandler.saveVault(vaultFile, session.vaultData, session.sessionKey, session.salt, session.iterations);
                appendLog("\n[RESTORE] Valid vault.dat re-saved from active session.");
            }
        } catch (Exception e) {
            appendLog("[ERROR RESTORING] " + e.getMessage());
        }
    }

    private void appendLog(String text) {
        logArea.append(text + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }
}
