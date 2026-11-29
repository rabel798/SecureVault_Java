package com.tiet.securevault.ui;

import com.tiet.securevault.crypto.CryptoEngine;
import com.tiet.securevault.model.AccountRecord;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.util.UUID;

import static com.tiet.securevault.ui.ModernTheme.*;
import static com.tiet.securevault.ui.VaultIcon.Shape.*;

public class AddEditDialog extends JDialog {
    static final String[] CATEGORIES = {"Academic", "Enterprise", "Finance", "Personal"};

    private final JTextField service = new JTextField(24);
    private final JTextField username = new JTextField(24);
    private final JTextField website = new JTextField(24);
    private final JPasswordField password = new JPasswordField(24);
    private final JComboBox<String> category = new JComboBox<>(CATEGORIES);
    private final JLabel validation = label(" ", SMALL, DANGER);
    private AccountRecord savedRecord;

    public AddEditDialog(Frame parent, AccountRecord existing) {
        super(parent, existing == null ? "Add account" : "Edit account", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        JPanel root = backdrop();
        root.setLayout(new BorderLayout(0, 16));
        root.setBorder(new EmptyBorder(24, 26, 20, 26));

        JPanel header = transparentPanel();
        header.setLayout(new BorderLayout(12, 0));
        header.add(iconBadge(existing == null ? PLUS : EDIT, 40, 21), BorderLayout.WEST);
        header.add(label(getTitle(), BOLD.deriveFont(24f), TEXT), BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel form = card();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(16, 18, 16, 18));

        for (JTextField field : new JTextField[]{service, username, website, password}) {
            styleField(field);
        }
        category.setFont(BODY);
        category.setForeground(TEXT);
        category.setBackground(SURFACE);
        category.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton(new VaultIcon(CHEVRON_DOWN, MUTED, 14));
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setContentAreaFilled(false);
                arrow.setPreferredSize(new Dimension(24, 24));
                return arrow;
            }

            @Override
            protected ComboPopup createPopup() {
                ComboPopup popup = super.createPopup();
                popup.getList().setBackground(SURFACE);
                popup.getList().setForeground(TEXT);
                popup.getList().setSelectionBackground(ACCENT_BG);
                popup.getList().setSelectionForeground(TEXT);
                return popup;
            }
        });
        category.setOpaque(false);
        category.setBorder(inputBorder());
        category.setMaximumRowCount(CATEGORIES.length + 1);
        category.setSelectedItem("Personal");

        if (existing != null) {
            service.setText(existing.getServiceName());
            username.setText(existing.getUsername());
            website.setText(existing.getUrl());
            password.setText(existing.getPassword());
            String current = existing.getCategory();
            if (current != null && !current.isBlank()) {
                DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) category.getModel();
                if (model.getIndexOf(current) < 0) {
                    category.addItem(current);
                }
                category.setSelectedItem(current);
            }
        }

        addField(form, "Service name", service, service);
        addField(form, "Username", username, username);
        password.setBorder(new EmptyBorder(10, 0, 10, 0));
        JPanel passwordRow = fieldGroup(password);
        passwordRow.setLayout(new BorderLayout(6, 0));
        passwordRow.add(password, BorderLayout.CENTER);
        passwordRow.add(revealButton(password), BorderLayout.EAST);
        addField(form, "Password", passwordRow, password);
        addField(form, "Website", website, website);
        addField(form, "Category", category, category);
        alignLeft(validation);
        form.add(validation);
        root.add(form, BorderLayout.CENTER);

        JPanel buttons = transparentPanel();
        buttons.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton cancel = button("Cancel", null, false);
        cancel.addActionListener(event -> dispose());
        JButton save = button("Save account", null, true);
        save.addActionListener(event -> saveRecord(existing));
        buttons.add(cancel);
        buttons.add(save);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(event -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setLocationRelativeTo(parent);
    }

    private void addField(JPanel form, String name, JComponent row, JComponent input) {
        JLabel label = label(name, BOLD, TEXT);
        label.setLabelFor(input);
        alignLeft(label);
        alignLeft(row);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        form.add(label);
        form.add(Box.createVerticalStrut(5));
        form.add(row);
        form.add(Box.createVerticalStrut(10));
    }

    private void saveRecord(AccountRecord existing) {
        if (service.getText().isBlank()) {
            validation.setText("Enter a service name.");
            service.requestFocusInWindow();
            return;
        }
        char[] value = password.getPassword();
        try {
            if (value.length == 0) {
                validation.setText("Enter a password.");
                password.requestFocusInWindow();
                return;
            }
            AccountRecord record = existing == null ? new AccountRecord() : new AccountRecord(existing);
            if (existing == null) {
                record.setId(UUID.randomUUID().toString());
            }
            record.setServiceName(service.getText().strip());
            record.setUsername(username.getText().strip());
            record.setPassword(new String(value));
            record.setUrl(website.getText().strip());
            record.setCategory((String) category.getSelectedItem());
            record.setLastModifiedAt(System.currentTimeMillis());
            savedRecord = record;
            dispose();
        } finally {
            CryptoEngine.wipeMemory(value);
        }
    }

    @Override
    public void dispose() {
        password.setText("");
        super.dispose();
    }

    public AccountRecord getRecord() {
        return savedRecord;
    }
}
