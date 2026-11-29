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

        JPanel root = backdrop();
        root.setLayout(new BorderLayout(0, 21));
        root.setBorder(new EmptyBorder(30, 32, 22, 32));

        JPanel header = transparentPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel mark = iconBadge(LOCK, 56, 30);
        mark.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(mark);
        header.add(Box.createVerticalStrut(12));
        JLabel title = label("SecureVault", TITLE, TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        JLabel intro = label(create ? "Create your local password vault." : "Unlock your local password vault.",
                BODY, MUTED);
        intro.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(intro);
        root.add(header, BorderLayout.NORTH);

        JPanel form = card();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(20, 20, 12, 20));
        JLabel fieldLabel = label("Master password", BOLD, TEXT);
        fieldLabel.setLabelFor(password);
        alignLeft(fieldLabel);
        form.add(fieldLabel);
        form.add(Box.createVerticalStrut(6));

        styleField(password);
        password.setBorder(new EmptyBorder(10, 0, 10, 0));
        JPanel passwordRow = fieldGroup(password);
        passwordRow.setLayout(new BorderLayout(6, 0));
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
        fileLabel.setHorizontalAlignment(SwingConstants.CENTER);
        fileLabel.setIcon(new VaultIcon(LOCK, CYAN, 14));
        fileLabel.setIconTextGap(6);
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
