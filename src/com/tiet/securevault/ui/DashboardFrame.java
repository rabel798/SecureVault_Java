package com.tiet.securevault.ui;

import com.tiet.securevault.crypto.EntropyCalculator;
import com.tiet.securevault.model.AccountRecord;
import com.tiet.securevault.model.VaultData;
import com.tiet.securevault.storage.FileStorageHandler;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Apple-Themed Operational Dashboard with Lando Norris Kinetic Telemetry.
 */
public class DashboardFrame extends JFrame {

    private final File vaultFile;
    private final FileStorageHandler.VaultSession session;
    private final VaultData vaultData;

    private JTextField searchField;
    private JTable table;
    private VaultTableModel tableModel;

    private JLabel statTotal;
    private JLabel statEntropy;
    private JLabel statHealth;
    private JLabel statSize;

    private String currentCategoryFilter = "All";
    private final SetRevealed revealedPasswords = new SetRevealed();

    private static class SetRevealed {
        private final java.util.Set<String> set = new java.util.HashSet<>();
        public boolean isRevealed(String id) { return set.contains(id); }
        public void toggle(String id) {
            if (set.contains(id)) set.remove(id);
            else set.add(id);
        }
    }

    public DashboardFrame(File vaultFile, FileStorageHandler.VaultSession session) {
        super("SecureVault — Apple Keychain Edition (UCS553 Mini Project)");
        this.vaultFile = vaultFile;
        this.session = session;
        this.vaultData = session.vaultData;

        initComponents();
        setSize(1140, 720);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                performLockAndExit();
            }
        });
    }

    private void initComponents() {
        getContentPane().setBackground(ModernTheme.APPLE_BG);
        setLayout(new BorderLayout());

        // ---------------- TOP APP BAR (Frosted macOS Header) ----------------
        JPanel topBar = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ModernTheme.APPLE_SURFACE);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Bottom 1px Apple border line
                g2.setColor(ModernTheme.APPLE_BORDER);
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(12, 24, 12, 24));

        // Brand + Pulsing Telemetry Badge
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);

        JLabel brandTitle = new JLabel("SecureVault");
        brandTitle.setFont(ModernTheme.FONT_BRAND);
        brandTitle.setForeground(ModernTheme.TEXT_PRIMARY);

        JComponent statusBadge = ModernTheme.createPulsingStatusBadge("AEAD ENCRYPTED • AES-256-GCM", ModernTheme.APPLE_GREEN);

        brandPanel.add(brandTitle);
        brandPanel.add(statusBadge);
        topBar.add(brandPanel, BorderLayout.WEST);

        // Center Search Bar (Apple macOS Spotlight Style)
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(new EmptyBorder(2, 20, 2, 20));

        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(ModernTheme.FONT_BODY);
        searchIcon.setForeground(ModernTheme.TEXT_MUTED);

        searchField = ModernTheme.createAppleTextField(18);
        searchField.setToolTipText("Filter credentials in real time...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilters(); }
            public void removeUpdate(DocumentEvent e) { applyFilters(); }
            public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });

        searchPanel.add(searchIcon, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        topBar.add(searchPanel, BorderLayout.CENTER);

        // Top Right Action Buttons (Apple Animated Buttons)
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsPanel.setOpaque(false);

        JButton addBtn = ModernTheme.createAnimatedButton(
            "+ Add Account",
            ModernTheme.APPLE_BLUE,
            ModernTheme.APPLE_BLUE_BRIGHT,
            Color.WHITE,
            8
        );
        addBtn.addActionListener(e -> openAddDialog());

        JButton auditBtn = ModernTheme.createAnimatedButton(
            "Security Audit",
            ModernTheme.APPLE_SURFACE_LIGHT,
            new Color(40, 40, 52),
            ModernTheme.TEXT_PRIMARY,
            8
        );
        auditBtn.addActionListener(e -> new SecurityAuditDialog(this, vaultData).setVisible(true));

        JButton tamperBtn = ModernTheme.createAnimatedButton(
            "Test Bit Tampering",
            ModernTheme.APPLE_SURFACE_LIGHT,
            new Color(40, 40, 52),
            ModernTheme.APPLE_AMBER,
            8
        );
        tamperBtn.addActionListener(e -> new TamperTestDialog(this, vaultFile, session).setVisible(true));

        JButton lockBtn = ModernTheme.createAnimatedButton(
            "Lock",
            ModernTheme.APPLE_SURFACE_LIGHT,
            new Color(40, 40, 52),
            ModernTheme.TEXT_MUTED,
            8
        );
        lockBtn.addActionListener(e -> performLockAndExit());

        actionsPanel.add(addBtn);
        actionsPanel.add(auditBtn);
        actionsPanel.add(tamperBtn);
        actionsPanel.add(lockBtn);
        topBar.add(actionsPanel, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // ---------------- MAIN CONTENT ----------------
        JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(18, 24, 18, 24));

        // Telemetry Metrics Grid (Lando Norris Motorsport Telemetry Card Style)
        JPanel metricsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        metricsPanel.setOpaque(false);

        statTotal = new JLabel("0");
        statEntropy = new JLabel("0.0 b");
        statHealth = new JLabel("100%");
        statSize = new JLabel(formatFileSize(vaultFile.length()));

        metricsPanel.add(createTelemetryCard("TOTAL VAULT ASSETS", statTotal, ModernTheme.TEXT_PRIMARY, "Active monitored records"));
        metricsPanel.add(createTelemetryCard("CRYPTOGRAPHIC ENTROPY", statEntropy, ModernTheme.APPLE_CYAN, "Mean Shannon strength"));
        metricsPanel.add(createTelemetryCard("INTEGRITY HEALTH SCORE", statHealth, ModernTheme.APPLE_GREEN, "AEAD verified status"));
        metricsPanel.add(createTelemetryCard("CONTAINER ON DISK", statSize, ModernTheme.TEXT_MUTED, "vault.dat binary size"));

        centerPanel.add(metricsPanel, BorderLayout.NORTH);

        // Apple Segmented Category Control
        JPanel catPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        catPanel.setOpaque(false);

        String[] categories = new String[]{"All", "Academic", "Enterprise", "Finance", "Personal"};
        ButtonGroup catGroup = new ButtonGroup();
        for (String cat : categories) {
            JToggleButton btn = new JToggleButton(cat, "All".equals(cat)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    int w = getWidth();
                    int h = getHeight();

                    if (isSelected()) {
                        // Apple Active Pill (Signature Blue Gradient)
                        GradientPaint gp = new GradientPaint(0, 0, ModernTheme.APPLE_BLUE_BRIGHT, 0, h, ModernTheme.APPLE_BLUE);
                        g2.setPaint(gp);
                        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));
                        g2.setColor(new Color(255, 255, 255, 60));
                        g2.setStroke(new BasicStroke(1.0f));
                        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 14, 14));
                    } else {
                        // Inactive Glass Pill
                        g2.setColor(ModernTheme.APPLE_SURFACE);
                        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));
                        g2.setColor(ModernTheme.APPLE_BORDER);
                        g2.setStroke(new BasicStroke(1.0f));
                        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 14, 14));
                    }

                    g2.setFont(ModernTheme.FONT_BODY_BOLD);
                    g2.setColor(isSelected() ? Color.WHITE : ModernTheme.TEXT_MUTED);
                    FontMetrics fm = g2.getFontMetrics();
                    int tx = (w - fm.stringWidth(getText())) / 2;
                    int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(getText(), tx, ty);
                    g2.dispose();
                }
            };
            btn.setFont(ModernTheme.FONT_BODY_BOLD);
            btn.setFocusPainted(false);
            btn.setBorder(new EmptyBorder(7, 16, 7, 16));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                currentCategoryFilter = cat;
                applyFilters();
            });
            catGroup.add(btn);
            catPanel.add(btn);
        }

        // Table Setup
        tableModel = new VaultTableModel();
        table = new JTable(tableModel);
        table.setBackground(ModernTheme.APPLE_SURFACE);
        table.setForeground(ModernTheme.TEXT_PRIMARY);
        table.setFont(ModernTheme.FONT_BODY);
        table.setRowHeight(46);
        table.setGridColor(ModernTheme.APPLE_BORDER);
        table.setShowGrid(true);
        table.setSelectionBackground(ModernTheme.APPLE_SURFACE_LIGHT);
        table.setSelectionForeground(ModernTheme.TEXT_PRIMARY);

        table.getTableHeader().setBackground(ModernTheme.APPLE_SURFACE_LIGHT);
        table.getTableHeader().setForeground(ModernTheme.TEXT_MUTED);
        table.getTableHeader().setFont(ModernTheme.FONT_MICRO);
        table.getTableHeader().setPreferredSize(new Dimension(100, 36));

        // Column Widths
        table.getColumnModel().getColumn(0).setPreferredWidth(190); // Service
        table.getColumnModel().getColumn(1).setPreferredWidth(190); // Username
        table.getColumnModel().getColumn(2).setPreferredWidth(110); // Category
        table.getColumnModel().getColumn(3).setPreferredWidth(210); // Password
        table.getColumnModel().getColumn(4).setPreferredWidth(140); // Entropy
        table.getColumnModel().getColumn(5).setPreferredWidth(130); // Actions

        table.getColumnModel().getColumn(0).setCellRenderer(new ServiceCellRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(new CategoryCellRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new PasswordCellRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new EntropyCellRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new ActionsCellRenderer());

        // Mouse Action Handler
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row >= 0 && row < tableModel.getFilteredList().size()) {
                    AccountRecord rec = tableModel.getFilteredList().get(row);

                    if (col == 3) {
                        int xInCol = e.getX() - table.getCellRect(row, col, false).x;
                        if (xInCol > 140) {
                            revealedPasswords.toggle(rec.getId());
                            tableModel.fireTableRowsUpdated(row, row);
                        } else if (xInCol > 80) {
                            copyToClipboard(rec.getPassword());
                        }
                    } else if (col == 5) {
                        int xInCol = e.getX() - table.getCellRect(row, col, false).x;
                        if (xInCol < 60) {
                            openEditDialog(rec);
                        } else {
                            deleteRecord(rec);
                        }
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(ModernTheme.APPLE_SURFACE);
        scrollPane.setBorder(BorderFactory.createLineBorder(ModernTheme.APPLE_BORDER, 1));

        JPanel tableContainer = new JPanel(new BorderLayout(0, 10));
        tableContainer.setOpaque(false);
        tableContainer.add(catPanel, BorderLayout.NORTH);
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(tableContainer, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // ---------------- STATUS BAR (Bottom Telemetry Strip) ----------------
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(ModernTheme.APPLE_BG);
        statusBar.setBorder(new EmptyBorder(8, 24, 8, 24));

        JLabel statusLeft = new JLabel("⚡ Zero-Knowledge Architecture | PBKDF2 (600,000 rounds) | AES-256-GCM AEAD | Atomic Two-Phase Commit");
        statusLeft.setFont(ModernTheme.FONT_MICRO);
        statusLeft.setForeground(ModernTheme.TEXT_MUTED);

        JLabel statusRight = new JLabel("Thapar Institute of Engineering & Technology");
        statusRight.setFont(ModernTheme.FONT_MICRO);
        statusRight.setForeground(ModernTheme.TEXT_DIM);

        statusBar.add(statusLeft, BorderLayout.WEST);
        statusBar.add(statusRight, BorderLayout.EAST);
        add(statusBar, BorderLayout.SOUTH);

        applyFilters();
    }

    private JPanel createTelemetryCard(String title, JLabel valueLabel, Color valColor, String subtitle) {
        JPanel card = ModernTheme.createGlassCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(ModernTheme.FONT_MICRO);
        lblTitle.setForeground(ModernTheme.TEXT_MUTED);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(valColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(ModernTheme.FONT_MICRO);
        lblSub.setForeground(ModernTheme.TEXT_DIM);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(4));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(lblSub);
        return card;
    }

    private void applyFilters() {
        String query = searchField.getText().trim().toLowerCase();
        List<AccountRecord> filtered = new ArrayList<>();

        for (AccountRecord r : vaultData.getRecords()) {
            boolean catMatch = "All".equals(currentCategoryFilter) || currentCategoryFilter.equalsIgnoreCase(r.getCategory());
            boolean searchMatch = query.isEmpty() ||
                (r.getServiceName() != null && r.getServiceName().toLowerCase().contains(query)) ||
                (r.getUsername() != null && r.getUsername().toLowerCase().contains(query)) ||
                (r.getUrl() != null && r.getUrl().toLowerCase().contains(query));

            if (catMatch && searchMatch) {
                filtered.add(r);
            }
        }

        tableModel.setFilteredList(filtered);
        updateMetrics();
    }

    private void updateMetrics() {
        List<AccountRecord> records = vaultData.getRecords();
        int total = records.size();
        statTotal.setText(String.valueOf(total));
        statSize.setText(formatFileSize(vaultFile.length()));

        if (total == 0) {
            statEntropy.setText("0.0 b");
            statHealth.setText("100%");
            return;
        }

        double sumEntropy = 0;
        int weakCount = 0;
        java.util.Set<String> seen = new java.util.HashSet<>();
        int reusedCount = 0;

        for (AccountRecord r : records) {
            double ent = EntropyCalculator.calculateEntropy(r.getPassword());
            sumEntropy += ent;
            if (ent < 60) weakCount++;
            if (seen.contains(r.getPassword())) reusedCount++;
            seen.add(r.getPassword());
        }

        double meanEntropy = sumEntropy / total;
        statEntropy.setText(String.format("%.1f b", meanEntropy));

        int health = Math.max(10, Math.min(100, 100 - (weakCount * 20) - (reusedCount * 15)));
        statHealth.setText(health + "%");
        if (health >= 80) statHealth.setForeground(ModernTheme.APPLE_GREEN);
        else if (health >= 50) statHealth.setForeground(ModernTheme.APPLE_AMBER);
        else statHealth.setForeground(ModernTheme.APPLE_RED);
    }

    private void openAddDialog() {
        AddEditDialog dlg = new AddEditDialog(this, null);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            vaultData.addRecord(dlg.getRecord());
            persistVaultChanges();
            applyFilters();
        }
    }

    private void openEditDialog(AccountRecord record) {
        AddEditDialog dlg = new AddEditDialog(this, record);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            persistVaultChanges();
            applyFilters();
        }
    }

    private void deleteRecord(AccountRecord record) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to permanently delete credential for: " + record.getServiceName() + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            vaultData.removeRecord(record.getId());
            persistVaultChanges();
            applyFilters();
        }
    }

    private void persistVaultChanges() {
        try {
            FileStorageHandler.saveVault(vaultFile, vaultData, session.sessionKey, session.salt, session.iterations);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving vault to disk: " + e.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void copyToClipboard(String text) {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        JOptionPane.showMessageDialog(this, "Password copied to clipboard securely!", "Clipboard", JOptionPane.INFORMATION_MESSAGE);
    }

    private void performLockAndExit() {
        persistVaultChanges();
        dispose();
        System.exit(0);
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        return String.format("%.1f KB", bytes / 1024.0);
    }

    // ---------------- TABLE MODEL & RENDERERS ----------------
    private class VaultTableModel extends AbstractTableModel {
        private final String[] columns = {"SERVICE", "USERNAME / IDENTITY", "CATEGORY", "PASSPHRASE", "SHANNON ENTROPY", "ACTIONS"};
        private List<AccountRecord> filteredList = new ArrayList<>();

        public void setFilteredList(List<AccountRecord> list) {
            this.filteredList = list;
            fireTableDataChanged();
        }

        public List<AccountRecord> getFilteredList() { return filteredList; }

        public int getRowCount() { return filteredList.size(); }
        public int getColumnCount() { return columns.length; }
        public String getColumnName(int col) { return columns[col]; }

        public Object getValueAt(int row, int col) {
            AccountRecord r = filteredList.get(row);
            switch (col) {
                case 0: return r.getServiceName();
                case 1: return r.getUsername();
                case 2: return r.getCategory();
                case 3: return r;
                case 4: return r.getPassword();
                case 5: return "Edit  |  Delete";
                default: return "";
            }
        }
    }

    private static class ServiceCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, "  🔑  " + value, isSelected, hasFocus, row, column);
            lbl.setFont(ModernTheme.FONT_BODY_BOLD);
            lbl.setForeground(ModernTheme.TEXT_PRIMARY);
            return lbl;
        }
    }

    private static class CategoryCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(ModernTheme.FONT_MICRO);

            String cat = String.valueOf(value);
            if ("Academic".equalsIgnoreCase(cat)) {
                lbl.setForeground(ModernTheme.APPLE_BLUE_BRIGHT);
            } else if ("Enterprise".equalsIgnoreCase(cat)) {
                lbl.setForeground(ModernTheme.APPLE_PURPLE);
            } else if ("Finance".equalsIgnoreCase(cat)) {
                lbl.setForeground(ModernTheme.APPLE_GREEN);
            } else {
                lbl.setForeground(ModernTheme.APPLE_AMBER);
            }
            return lbl;
        }
    }

    private class PasswordCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof AccountRecord) {
                AccountRecord r = (AccountRecord) value;
                boolean rev = revealedPasswords.isRevealed(r.getId());

                String display = rev ? r.getPassword() : "••••••••••••";
                String actionIcons = "   [📋 Copy]  " + (rev ? "[Hide]" : "[👁 Reveal]");

                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, display + actionIcons, isSelected, hasFocus, row, column);
                lbl.setFont(ModernTheme.FONT_MONO);
                lbl.setForeground(rev ? ModernTheme.TEXT_PRIMARY : ModernTheme.TEXT_MUTED);
                return lbl;
            }
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }

    private static class EntropyCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String pwd = String.valueOf(value);
            EntropyCalculator.StrengthResult res = EntropyCalculator.evaluate(pwd);

            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, String.format("%.1f b • %s", res.entropyBits, res.rating), isSelected, hasFocus, row, column);
            lbl.setFont(ModernTheme.FONT_MICRO);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);

            if (res.entropyBits >= 80) lbl.setForeground(ModernTheme.APPLE_GREEN);
            else if (res.entropyBits >= 50) lbl.setForeground(ModernTheme.APPLE_AMBER);
            else lbl.setForeground(ModernTheme.APPLE_RED);

            return lbl;
        }
    }

    private static class ActionsCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, "[ ✏ Edit ]   [ 🗑 Delete ]", isSelected, hasFocus, row, column);
            lbl.setFont(ModernTheme.FONT_MICRO);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setForeground(ModernTheme.APPLE_BLUE_BRIGHT);
            return lbl;
        }
    }
}
