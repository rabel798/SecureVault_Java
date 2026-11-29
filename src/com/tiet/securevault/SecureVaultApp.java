package com.tiet.securevault;

import com.tiet.securevault.storage.FileStorageHandler;
import com.tiet.securevault.ui.DashboardFrame;
import com.tiet.securevault.ui.LoginDialog;

import javax.swing.*;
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
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            File vaultFile = DEFAULT_VAULT_FILE;
            if (args.length > 0) {
                vaultFile = new File(args[0]);
            }

            // Launch Master Login Dialog
            LoginDialog loginDlg = new LoginDialog(null, vaultFile);
            loginDlg.setVisible(true);

            FileStorageHandler.VaultSession session = loginDlg.getAuthenticatedSession();
            if (session != null) {
                // Open Main Dashboard on successful unlock
                DashboardFrame dashboard = new DashboardFrame(vaultFile, session);
                dashboard.setVisible(true);
            } else {
                // User closed login dialog without authenticating
                System.exit(0);
            }
        });
    }
}
