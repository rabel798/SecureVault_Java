package com.tiet.securevault.ui;

import com.tiet.securevault.model.AccountRecord;
import com.tiet.securevault.storage.FileStorageHandler;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Utility to capture pixel-perfect, native Java Swing window screenshots
 * matching the user's mobile-card layout specification.
 */
public class CaptureScreenshots {

    public static void main(String[] args) throws Exception {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        File vaultFile = new File("vault.dat");
        FileStorageHandler.VaultSession session = FileStorageHandler.unlockVault(vaultFile, "Thapar#2026!Vault".toCharArray());

        // 1. Capture Login Window
        LoginDialog loginDlg = new LoginDialog(null, vaultFile);
        loginDlg.pack();
        loginDlg.setSize(480, 560);
        saveComponentImage(loginDlg.getContentPane(), "app_screen_login.png", 480, 560);
        loginDlg.dispose();
        System.out.println("Captured app_screen_login.png");

        // 2. Capture Dashboard Window (Mobile-Card Layout)
        DashboardFrame dashboard = new DashboardFrame(vaultFile, session);
        dashboard.pack();
        dashboard.setSize(460, 780);
        saveComponentImage(dashboard.getContentPane(), "app_screen_dashboard.png", 460, 780);
        System.out.println("Captured app_screen_dashboard.png");

        // 3. Capture Add / CSPRNG Modal
        AccountRecord sampleRecord = session.vaultData.getRecords().get(0);
        AddEditDialog addDlg = new AddEditDialog(null, sampleRecord);
        addDlg.pack();
        addDlg.setSize(540, 720);
        saveComponentImage(addDlg.getContentPane(), "app_screen_add_modal.png", 540, 720);
        addDlg.dispose();
        System.out.println("Captured app_screen_add_modal.png");

        // 4. Capture Tamper / Security Dialog
        TamperTestDialog tamperDlg = new TamperTestDialog(null, vaultFile, session);
        tamperDlg.pack();
        tamperDlg.setSize(580, 500);
        saveComponentImage(tamperDlg.getContentPane(), "app_screen_error_dialog.png", 580, 500);
        tamperDlg.dispose();
        System.out.println("Captured app_screen_error_dialog.png");

        dashboard.dispose();
        System.out.println("All native Java GUI screenshots captured successfully!");
        System.exit(0);
    }

    private static void saveComponentImage(Container comp, String filename, int w, int h) throws Exception {
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        comp.setSize(w, h);
        comp.doLayout();
        comp.validate();
        comp.paint(g2);
        g2.dispose();

        ImageIO.write(image, "png", new File(filename));
    }
}
