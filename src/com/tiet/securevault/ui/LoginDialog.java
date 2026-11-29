package com.tiet.securevault.ui;

import com.tiet.securevault.crypto.CryptoEngine;
import com.tiet.securevault.storage.FileStorageHandler;

import javax.crypto.AEADBadTagException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

import static com.tiet.securevault.ui.ModernTheme.*;
import static com.tiet.securevault.ui.VaultIcon.Shape.LOCK;
import static com.tiet.securevault.ui.VaultIcon.Shape.PLUS;

public class LoginDialog extends JDialog {
    private static final Logger LOGGER = Logger.getLogger(LoginDialog.class.getName());

    private final File vaultFile;
    private final JPasswordField password = new JPasswordField(24);
    private final JLabel status = label(" ", SMALL, DANGER);
    private FileStorageHandler.VaultSession authenticatedSession;

    public LoginDialog(Frame parent, File vaultFile) {
        super(parent, "SecureVault", true);
        this.vaultFile = vaultFile;
        boolean create = !vaultFile.exists();
        installDialogColors();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = panel(BG);
        root.setLayout(new BorderLayout(0, 18));
        root.setBorder(new EmptyBorder(28, 28, 24, 28));

        JPanel header = panel(BG);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel mark = iconBadge(LOCK, 52, 27);
        alignLeft(mark);
        header.add(mark);
        header.add(Box.createVerticalStrut(10));
        JLabel title = label("SecureVault", TITLE, TEXT);
        alignLeft(title);
        header.add(title);
        JLabel intro = label(create ? "Create your local password vault." : "Unlock your local password vault.",
                BODY, MUTED);
        alignLeft(intro);
        header.add(intro);
        root.add(header, BorderLayout.NORTH);

        JPanel form = card();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(18, 18, 13, 18));
        JLabel fieldLabel = label("Master password", BOLD, TEXT);
        fieldLabel.setLabelFor(password);
        alignLeft(fieldLabel);
        form.add(fieldLabel);
        form.add(Box.createVerticalStrut(6));

        styleField(password);
        JPanel passwordRow = new JPanel(new BorderLayout(6, 0));
        passwordRow.setOpaque(false);
        passwordRow.add(password, BorderLayout.CENTER);
        passwordRow.add(revealButton(password), BorderLayout.EAST);
        alignLeft(passwordRow);
        form.add(passwordRow);
        form.add(Box.createVerticalStrut(12));

        JButton submit = button(create ? "Create vault" : "Unlock vault", create ? PLUS : LOCK, true);
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, submit.getPreferredSize().height));
        alignLeft(submit);
        submit.addActionListener(event -> submit(create));
        form.add(submit);
        form.add(Box.createVerticalStrut(8));
        alignLeft(status);
        form.add(status);
        root.add(form, BorderLayout.CENTER);

        JLabel fileLabel = label(vaultFile.getName(), SMALL, MUTED);
        fileLabel.setToolTipText(vaultFile.getAbsolutePath());
        root.add(fileLabel, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(submit);
        getRootPane().registerKeyboardAction(event -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setLocationRelativeTo(parent);
    }

    private void submit(boolean create) {
        char[] value = password.getPassword();
        try {
            if (value.length == 0) {
                status.setText("Enter a master password.");
                password.requestFocusInWindow();
                return;
            }
            if (create && vaultFile.exists()) {
                status.setText("Vault file already exists. Reopen the app to unlock it.");
                return;
            }
            authenticatedSession = create ? FileStorageHandler.createNewVault(vaultFile, value)
                    : FileStorageHandler.unlockVault(vaultFile, value);
            dispose();
        } catch (AEADBadTagException exception) {
            status.setText("Incorrect master password or damaged vault file.");
            password.selectAll();
            password.requestFocusInWindow();
        } catch (Exception exception) {
            LOGGER.log(Level.WARNING, "Vault could not be opened ({0})", exception.getClass().getSimpleName());
            status.setText(create ? "Could not create the vault file." : "Could not read the vault file.");
        } finally {
            CryptoEngine.wipeMemory(value);
        }
    }

    @Override
    public void dispose() {
        password.setText("");
        super.dispose();
    }

    public FileStorageHandler.VaultSession getAuthenticatedSession() {
        return authenticatedSession;
    }
}
