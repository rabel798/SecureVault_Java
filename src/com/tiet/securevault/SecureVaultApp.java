package com.tiet.securevault;

import com.tiet.securevault.storage.FileStorageHandler;
import com.tiet.securevault.ui.DashboardFrame;
import com.tiet.securevault.ui.LoginDialog;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.io.File;

/**
 * UCS553: Enterprise Web Application - Java Mini Project
 * SecureVault: File-Based Encrypted Password Manager
 * 
 * Team Members:
 *  - Rahul Singh (1024170067)
 *  - Krrish Dhaneja (1024170080)
 *  - Rhythmpreet Singh (1024170301)
 * 
 * Under the Guidance of: Divij Mishra, Assistant Professor
 * Thapar Institute of Engineering & Technology, Patiala
 */
public class SecureVaultApp {

    public static final String APP_NAME = "SecureVault";
    public static final String VERSION = "1.0.0";
    public static final File DEFAULT_VAULT_FILE = new File("vault.dat");

    public static void main(String[] args) {
        // Configure Swing Anti-Aliasing and High-DPI system properties
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
            // Swing can use its default look and feel.
        }

        File vaultFile = args.length == 0 ? DEFAULT_VAULT_FILE : new File(args[0]);
        SwingUtilities.invokeLater(() -> showLogin(vaultFile));
    }

    private static void showLogin(File vaultFile) {
        LoginDialog login = new LoginDialog(null, vaultFile);
        login.setVisible(true);
        FileStorageHandler.VaultSession session = login.getAuthenticatedSession();
        if (session != null) {
            DashboardFrame dashboard = new DashboardFrame(vaultFile, session);
            dashboard.setVisible(true);
        }
    }
}
