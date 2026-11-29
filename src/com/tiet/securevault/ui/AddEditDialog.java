package com.tiet.securevault.ui;

import com.tiet.securevault.crypto.EntropyCalculator;
import com.tiet.securevault.crypto.PasswordGenerator;
import com.tiet.securevault.model.AccountRecord;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.UUID;

/**
 * Apple-Themed Add / Edit Credential Dialog with Real-Time Entropy Telemetry.
 */
public class AddEditDialog extends JDialog {

    private final AccountRecord record;
    private boolean saved = false;

    private JTextField serviceField;
    private JTextField usernameField;
    private JTextField urlField;
    private JComboBox<String> categoryCombo;
    private JPasswordField passwordField;
    private JCheckBox revealCheck;

    private JProgressBar entropyBar;
    private JLabel entropyLabel;

    private JSlider lengthSlider;
    private JLabel lengthLabel;
    private JCheckBox upperCheck;
    private JCheckBox lowerCheck;
    private JCheckBox digitCheck;
    private JCheckBox symbolCheck;

    public AddEditDialog(Frame parent, AccountRecord existingRecord) {
        super(parent, existingRecord == null ? "Add Credential Asset" : "Edit Asset Details", true);
        this.record = existingRecord != null ? existingRecord : new AccountRecord();
        if (existingRecord == null) {
            this.record.setId(UUID.randomUUID().toString().substring(0, 8));
        }

        initComponents();
        setSize(580, 740);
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

        // Title
        JLabel titleLabel = new JLabel(record.getServiceName() == null || record.getServiceName().isEmpty() ? "New Vault Credential" : "Edit: " + record.getServiceName());
        titleLabel.setFont(ModernTheme.FONT_TITLE);
        titleLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(titleLabel);
        root.add(Box.createVerticalStrut(14));

        // Form Fields Card (Apple Frosted Glass)
        JPanel formCard = ModernTheme.createGlassCard();
        formCard.setLayout(new GridLayout(4, 2, 12, 12));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblService = new JLabel("Service / Domain Name:");
        lblService.setForeground(ModernTheme.TEXT_MUTED);
        lblService.setFont(ModernTheme.FONT_BODY);
        serviceField = ModernTheme.createAppleTextField(15);
        serviceField.setText(record.getServiceName());

        JLabel lblUser = new JLabel("Username / Identity:");
        lblUser.setForeground(ModernTheme.TEXT_MUTED);
        lblUser.setFont(ModernTheme.FONT_BODY);
        usernameField = ModernTheme.createAppleTextField(15);
        usernameField.setText(record.getUsername());

        JLabel lblUrl = new JLabel("Endpoint URL:");
        lblUrl.setForeground(ModernTheme.TEXT_MUTED);
        lblUrl.setFont(ModernTheme.FONT_BODY);
        urlField = ModernTheme.createAppleTextField(15);
        urlField.setText(record.getUrl());

        JLabel lblCat = new JLabel("Security Category:");
        lblCat.setForeground(ModernTheme.TEXT_MUTED);
        lblCat.setFont(ModernTheme.FONT_BODY);
        categoryCombo = new JComboBox<>(new String[]{"Academic", "Enterprise", "Finance", "Personal"});
        categoryCombo.setBackground(ModernTheme.APPLE_SURFACE);
        categoryCombo.setForeground(ModernTheme.TEXT_PRIMARY);
        categoryCombo.setFont(ModernTheme.FONT_BODY);
        if (record.getCategory() != null) categoryCombo.setSelectedItem(record.getCategory());

        formCard.add(lblService);
        formCard.add(serviceField);
        formCard.add(lblUser);
        formCard.add(usernameField);
        formCard.add(lblUrl);
        formCard.add(urlField);
        formCard.add(lblCat);
        formCard.add(categoryCombo);

        root.add(formCard);
        root.add(Box.createVerticalStrut(14));

        // Password & Entropy Telemetry Card
        JPanel pwdCard = ModernTheme.createGlassCard();
        pwdCard.setLayout(new BoxLayout(pwdCard, BoxLayout.Y_AXIS));
        pwdCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPwd = new JLabel("Confidential Passphrase:");
        lblPwd.setFont(ModernTheme.FONT_BODY_BOLD);
        lblPwd.setForeground(ModernTheme.TEXT_PRIMARY);
        pwdCard.add(lblPwd);
        pwdCard.add(Box.createVerticalStrut(6));

        JPanel pwdRow = new JPanel(new BorderLayout(8, 0));
        pwdRow.setOpaque(false);

        passwordField = ModernTheme.createApplePasswordField(20);
        passwordField.setText(record.getPassword() != null ? record.getPassword() : "");
        pwdRow.add(passwordField, BorderLayout.CENTER);

        revealCheck = new JCheckBox("Show");
        revealCheck.setForeground(ModernTheme.TEXT_MUTED);
        revealCheck.setOpaque(false);
        revealCheck.setFocusPainted(false);
        revealCheck.setCursor(new Cursor(Cursor.HAND_CURSOR));
        revealCheck.addActionListener(e -> {
            passwordField.setEchoChar(revealCheck.isSelected() ? (char) 0 : '•');
        });
        pwdRow.add(revealCheck, BorderLayout.EAST);
        pwdCard.add(pwdRow);
        pwdCard.add(Box.createVerticalStrut(10));

        // Real-Time Shannon Entropy Telemetry
        JPanel entropyHeader = new JPanel(new BorderLayout());
        entropyHeader.setOpaque(false);
        JLabel lblEntropyTitle = new JLabel("Shannon Information Entropy:");
        lblEntropyTitle.setFont(ModernTheme.FONT_MICRO);
        lblEntropyTitle.setForeground(ModernTheme.TEXT_MUTED);

        entropyLabel = new JLabel("0.0 bits (Empty)");
        entropyLabel.setFont(ModernTheme.FONT_MICRO);
        entropyLabel.setForeground(ModernTheme.APPLE_AMBER);

        entropyHeader.add(lblEntropyTitle, BorderLayout.WEST);
        entropyHeader.add(entropyLabel, BorderLayout.EAST);
        pwdCard.add(entropyHeader);
        pwdCard.add(Box.createVerticalStrut(4));

        entropyBar = new JProgressBar(0, 100);
        entropyBar.setValue(0);
        entropyBar.setForeground(ModernTheme.APPLE_GREEN);
        entropyBar.setBackground(ModernTheme.APPLE_BG);
        entropyBar.setBorder(BorderFactory.createLineBorder(ModernTheme.APPLE_BORDER, 1));
        entropyBar.setPreferredSize(new Dimension(100, 8));
        pwdCard.add(entropyBar);

        passwordField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateEntropy(); }
            public void removeUpdate(DocumentEvent e) { updateEntropy(); }
            public void changedUpdate(DocumentEvent e) { updateEntropy(); }
        });

        root.add(pwdCard);
        root.add(Box.createVerticalStrut(14));

        // CSPRNG Generator Card (Lando Norris Motorsport Precision)
        JPanel genCard = ModernTheme.createGlassCard();
        genCard.setLayout(new BoxLayout(genCard, BoxLayout.Y_AXIS));
        genCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblGen = new JLabel("CSPRNG Key Synthesizer (java.security.SecureRandom):");
        lblGen.setFont(ModernTheme.FONT_BODY_BOLD);
        lblGen.setForeground(ModernTheme.TEXT_PRIMARY);
        genCard.add(lblGen);
        genCard.add(Box.createVerticalStrut(8));

        JPanel sliderPanel = new JPanel(new BorderLayout(8, 0));
        sliderPanel.setOpaque(false);
        JLabel lblLen = new JLabel("Bit Length:");
        lblLen.setForeground(ModernTheme.TEXT_MUTED);
        lblLen.setFont(ModernTheme.FONT_BODY);

        lengthSlider = new JSlider(8, 64, 20);
        lengthSlider.setOpaque(false);
        lengthSlider.setBackground(ModernTheme.APPLE_SURFACE);
        lengthSlider.setForeground(ModernTheme.APPLE_BLUE_BRIGHT);

        lengthLabel = new JLabel("20 chars");
        lengthLabel.setFont(ModernTheme.FONT_MONO_BOLD);
        lengthLabel.setForeground(ModernTheme.TEXT_PRIMARY);

        lengthSlider.addChangeListener(e -> {
            lengthLabel.setText(lengthSlider.getValue() + " chars");
        });

        sliderPanel.add(lblLen, BorderLayout.WEST);
        sliderPanel.add(lengthSlider, BorderLayout.CENTER);
        sliderPanel.add(lengthLabel, BorderLayout.EAST);
        genCard.add(sliderPanel);
        genCard.add(Box.createVerticalStrut(8));

        JPanel checksPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        checksPanel.setOpaque(false);

        upperCheck = new JCheckBox("A-Z", true);
        lowerCheck = new JCheckBox("a-z", true);
        digitCheck = new JCheckBox("0-9", true);
        symbolCheck = new JCheckBox("#$!%", true);

        for (JCheckBox cb : new JCheckBox[]{upperCheck, lowerCheck, digitCheck, symbolCheck}) {
            cb.setOpaque(false);
            cb.setForeground(ModernTheme.TEXT_PRIMARY);
            cb.setFont(ModernTheme.FONT_BODY);
            cb.setFocusPainted(false);
            checksPanel.add(cb);
        }
        genCard.add(checksPanel);
        genCard.add(Box.createVerticalStrut(10));

        JButton btnGenerate = ModernTheme.createAnimatedButton(
            "⚡ Synthesize Secure Random Key",
            ModernTheme.APPLE_SURFACE_LIGHT,
            new Color(42, 42, 56),
            ModernTheme.TEXT_PRIMARY,
            8
        );
        btnGenerate.setFont(ModernTheme.FONT_SMALL);
        btnGenerate.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGenerate.addActionListener(e -> {
            String gen = PasswordGenerator.generate(
                lengthSlider.getValue(),
                upperCheck.isSelected(),
                lowerCheck.isSelected(),
                digitCheck.isSelected(),
                symbolCheck.isSelected()
            );
            passwordField.setText(gen);
        });
        genCard.add(btnGenerate);

        root.add(genCard);
        root.add(Box.createVerticalStrut(16));

        // Bottom Action Buttons
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton cancelBtn = ModernTheme.createAnimatedButton("Cancel", ModernTheme.APPLE_SURFACE, ModernTheme.APPLE_SURFACE_LIGHT, ModernTheme.TEXT_MUTED, 8);
        cancelBtn.addActionListener(e -> dispose());

        JButton saveBtn = ModernTheme.createAnimatedButton(
            "Save Asset",
            ModernTheme.APPLE_BLUE,
            ModernTheme.APPLE_BLUE_BRIGHT,
            Color.WHITE,
            8
        );
        saveBtn.addActionListener(e -> {
            if (serviceField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a service name.", "Validation Alert", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (new String(passwordField.getPassword()).isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter or synthesize a password.", "Validation Alert", JOptionPane.WARNING_MESSAGE);
                return;
            }

            record.setServiceName(serviceField.getText().trim());
            record.setUsername(usernameField.getText().trim());
            record.setUrl(urlField.getText().trim());
            record.setCategory((String) categoryCombo.getSelectedItem());
            record.setPassword(new String(passwordField.getPassword()));
            record.setLastModifiedAt(System.currentTimeMillis());

            saved = true;
            dispose();
        });

        actionsPanel.add(cancelBtn);
        actionsPanel.add(saveBtn);
        root.add(actionsPanel);

        add(root);
        updateEntropy();
    }

    private void updateEntropy() {
        String pwd = new String(passwordField.getPassword());
        EntropyCalculator.StrengthResult res = EntropyCalculator.evaluate(pwd);

        entropyLabel.setText(res.entropyBits + " bits (" + res.rating + ")");
        entropyBar.setValue(res.scorePercent);

        if (res.entropyBits < 40) {
            entropyBar.setForeground(ModernTheme.APPLE_RED);
            entropyLabel.setForeground(ModernTheme.APPLE_RED);
        } else if (res.entropyBits < 70) {
            entropyBar.setForeground(ModernTheme.APPLE_AMBER);
            entropyLabel.setForeground(ModernTheme.APPLE_AMBER);
        } else {
            entropyBar.setForeground(ModernTheme.APPLE_GREEN);
            entropyLabel.setForeground(ModernTheme.APPLE_GREEN);
        }
    }

    public boolean isSaved() { return saved; }
    public AccountRecord getRecord() { return record; }
}
