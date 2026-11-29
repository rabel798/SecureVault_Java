package com.tiet.securevault.ui;

import com.tiet.securevault.crypto.EntropyCalculator;
import com.tiet.securevault.model.AccountRecord;
import com.tiet.securevault.model.VaultData;
import com.tiet.securevault.storage.FileStorageHandler;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern Vault Dashboard matching the Bitwarden / Mobile Vault specification.
 * Features:
 *  - "Vault" title with item count indicator
 *  - Rounded search bar with slider filter action
 *  - Collapsible Favorites and All Items sections
 *  - Clean item cards with brand icons, external link trigger, copy action, and 3-dots popup menu
 *  - Floating Action Button (FAB) for adding new credentials
 */
public class DashboardFrame extends JFrame {

    private final File vaultFile;
    private final FileStorageHandler.VaultSession session;
    private final VaultData vaultData;

    private JLabel itemCountLabel;
    private JTextField searchField;
    private JPanel cardsContainer;
    private JScrollPane scrollPane;

    private String currentCategoryFilter = "All";
    private boolean favoritesExpanded = true;
    private String searchQuery = "";

    public DashboardFrame(File vaultFile, FileStorageHandler.VaultSession session) {
        super("Vault — SecureVault Mobile Edition");
        this.vaultFile = vaultFile;
        this.session = session;
        this.vaultData = session.vaultData;

        initComponents();
        setSize(460, 780);
        setMinimumSize(new Dimension(380, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                performLockAndExit();
            }
        });
    }

    private void initComponents() {
        // Deep Obsidian Navy matching user's image: #0B111D
        final Color BG_COLOR = new Color(11, 17, 29);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout());

        // Master layered pane to support the floating action button (FAB)
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setLayout(null);

        // Main content container
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BG_COLOR);
        contentPanel.setBounds(0, 0, 444, 740);

        // ---------------- HEADER & SEARCH BAR ----------------
        JPanel topHeader = new JPanel();
        topHeader.setLayout(new BoxLayout(topHeader, BoxLayout.Y_AXIS));
        topHeader.setBackground(BG_COLOR);
        topHeader.setBorder(new EmptyBorder(18, 20, 10, 20));

        // Top Row: "Vault" + "X items"
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JLabel titleLabel = new JLabel("Vault");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        int totalCount = vaultData.getRecords().size();
        itemCountLabel = new JLabel(totalCount + " items");
        itemCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        itemCountLabel.setForeground(new Color(139, 155, 180));

        titleRow.add(titleLabel, BorderLayout.WEST);
        titleRow.add(itemCountLabel, BorderLayout.EAST);
        topHeader.add(titleRow);
        topHeader.add(Box.createVerticalStrut(14));

        // Search + Filter Row
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);

        // Custom Search Input Box
        JPanel searchBox = new JPanel(new BorderLayout(8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(18, 26, 42)); // Search background
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(new Color(30, 42, 62)); // Border
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        searchBox.setOpaque(false);
        searchBox.setBorder(new EmptyBorder(8, 12, 8, 12));
        searchBox.setPreferredSize(new Dimension(320, 42));

        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        searchIcon.setForeground(new Color(139, 155, 180));

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(new Color(96, 165, 250));
        searchField.setOpaque(false);
        searchField.setBorder(null);
        searchField.setToolTipText("Search credentials...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateSearch(); }
            public void removeUpdate(DocumentEvent e) { updateSearch(); }
            public void changedUpdate(DocumentEvent e) { updateSearch(); }
        });

        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBox, BorderLayout.CENTER);

        // Sliders Filter Button on the right (Icon: 🎛️)
        JButton filterBtn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                // Sliders Glyph
                g2.setColor(new Color(170, 185, 205));
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Slider 1
                g2.drawLine(10, 12, 30, 12);
                g2.drawLine(16, 8, 16, 16);

                // Slider 2
                g2.drawLine(10, 20, 30, 20);
                g2.drawLine(24, 16, 24, 24);

                // Slider 3
                g2.drawLine(10, 28, 30, 28);
                g2.drawLine(14, 24, 14, 32);

                g2.dispose();
            }
        };
        filterBtn.setPreferredSize(new Dimension(40, 40));
        filterBtn.setOpaque(false);
        filterBtn.setContentAreaFilled(false);
        filterBtn.setBorderPainted(false);
        filterBtn.setFocusPainted(false);
        filterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        filterBtn.addActionListener(e -> showFilterMenu(filterBtn));
        searchRow.add(filterBtn, BorderLayout.EAST);

        topHeader.add(searchRow);
        contentPanel.add(topHeader, BorderLayout.NORTH);

        // ---------------- SCROLLABLE CARDS LIST ----------------
        cardsContainer = new JPanel();
        cardsContainer.setLayout(new BoxLayout(cardsContainer, BoxLayout.Y_AXIS));
        cardsContainer.setBackground(BG_COLOR);
        cardsContainer.setBorder(new EmptyBorder(4, 20, 80, 20)); // Extra bottom space for FAB

        scrollPane = new JScrollPane(cardsContainer);
        scrollPane.setBackground(BG_COLOR);
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        contentPanel.add(scrollPane, BorderLayout.CENTER);
        layeredPane.add(contentPanel, Integer.valueOf(0));

        // ---------------- FLOATING ACTION BUTTON (FAB) ----------------
        // Light blue circular + button matching bottom right in screenshot
        JButton fabButton = new JButton("+") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = Math.min(getWidth(), getHeight());

                // Sky blue fill (#70B5F9)
                Color fabColor = getModel().isPressed() ? new Color(74, 144, 226) : (getModel().isRollover() ? new Color(130, 190, 255) : new Color(112, 181, 249));
                g2.setColor(fabColor);
                g2.fillOval(0, 0, size, size);

                // Black + icon
                g2.setColor(new Color(15, 23, 42));
                g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = size / 2;
                int cy = size / 2;
                int arm = 11;
                g2.drawLine(cx - arm, cy, cx + arm, cy);
                g2.drawLine(cx, cy - arm, cx, cy + arm);
                g2.dispose();
            }
        };
        fabButton.setBounds(345, 620, 56, 56);
        fabButton.setOpaque(false);
        fabButton.setContentAreaFilled(false);
        fabButton.setBorderPainted(false);
        fabButton.setFocusPainted(false);
        fabButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        fabButton.addActionListener(e -> openAddDialog());
        layeredPane.add(fabButton, Integer.valueOf(1));

        // Window resize listener to keep contentPanel and FAB pinned
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = getContentPane().getWidth();
                int h = getContentPane().getHeight();
                contentPanel.setBounds(0, 0, w, h);
                fabButton.setBounds(w - 76, h - 84, 56, 56);
            }
        });

        add(layeredPane, BorderLayout.CENTER);

        // Initial render
        renderCards();
    }

    private void updateSearch() {
        searchQuery = searchField.getText().trim().toLowerCase();
        renderCards();
    }

    private void renderCards() {
        cardsContainer.removeAll();

        List<AccountRecord> allRecords = vaultData.getRecords();
        List<AccountRecord> favorites = new ArrayList<>();
        List<AccountRecord> others = new ArrayList<>();

        for (AccountRecord r : allRecords) {
            boolean matchesCat = "All".equals(currentCategoryFilter) || currentCategoryFilter.equalsIgnoreCase(r.getCategory());
            boolean matchesSearch = searchQuery.isEmpty() ||
                (r.getServiceName() != null && r.getServiceName().toLowerCase().contains(searchQuery)) ||
                (r.getUsername() != null && r.getUsername().toLowerCase().contains(searchQuery)) ||
                (r.getUrl() != null && r.getUrl().toLowerCase().contains(searchQuery));

            if (matchesCat && matchesSearch) {
                if (r.isFavorite()) {
                    favorites.add(r);
                } else {
                    others.add(r);
                }
            }
        }

        itemCountLabel.setText(allRecords.size() + " items");

        // Favorites Section Header (only if favorites exist)
        if (!favorites.isEmpty()) {
            JPanel favHeader = createSectionHeader("Favorites", favorites.size(), favoritesExpanded, () -> {
                favoritesExpanded = !favoritesExpanded;
                renderCards();
            });
            cardsContainer.add(favHeader);
            cardsContainer.add(Box.createVerticalStrut(8));

            if (favoritesExpanded) {
                for (AccountRecord r : favorites) {
                    cardsContainer.add(createItemCard(r));
                    cardsContainer.add(Box.createVerticalStrut(10));
                }
            }
            cardsContainer.add(Box.createVerticalStrut(12));
        }

        // Other Items Section Header
        if (!others.isEmpty()) {
            if (!favorites.isEmpty()) {
                JPanel otherHeader = createSectionHeader("All Items", others.size(), true, null);
                cardsContainer.add(otherHeader);
                cardsContainer.add(Box.createVerticalStrut(8));
            }
            for (AccountRecord r : others) {
                cardsContainer.add(createItemCard(r));
                cardsContainer.add(Box.createVerticalStrut(10));
            }
        }

        if (favorites.isEmpty() && others.isEmpty()) {
            JPanel emptyPanel = new JPanel();
            emptyPanel.setOpaque(false);
            JLabel emptyLabel = new JLabel("No matching credentials found in vault.");
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            emptyLabel.setForeground(new Color(139, 155, 180));
            emptyPanel.add(emptyLabel);
            cardsContainer.add(Box.createVerticalStrut(40));
            cardsContainer.add(emptyPanel);
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    /**
     * Creates a section header matching "Favorites  9  ^" in the screenshot.
     */
    private JPanel createSectionHeader(String title, int count, boolean expanded, Runnable onToggle) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLbl.setForeground(new Color(230, 238, 248));

        JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightSide.setOpaque(false);

        JLabel countLbl = new JLabel(String.valueOf(count));
        countLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        countLbl.setForeground(new Color(139, 155, 180));

        JLabel chevronLbl = new JLabel(expanded ? "^" : "v");
        chevronLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chevronLbl.setForeground(new Color(139, 155, 180));

        rightSide.add(countLbl);
        rightSide.add(chevronLbl);

        p.add(titleLbl, BorderLayout.WEST);
        p.add(rightSide, BorderLayout.EAST);

        if (onToggle != null) {
            p.setCursor(new Cursor(Cursor.HAND_CURSOR));
            p.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onToggle.run();
                }
            });
        }
        return p;
    }

    /**
     * Creates a single item card matching the screenshot:
     * [Icon] Service Name / Username     [Link] [Copy] [3-Dots]
     */
    private JPanel createItemCard(AccountRecord record) {
        final Color CARD_BG = new Color(17, 26, 41);
        final Color CARD_HOVER = new Color(24, 35, 54);
        final Color BORDER_COLOR = new Color(28, 39, 58);

        JPanel card = new JPanel(new BorderLayout(14, 0)) {
            private boolean hover = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                g2.setColor(hover ? CARD_HOVER : CARD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));

                g2.setColor(hover ? new Color(42, 58, 82) : BORDER_COLOR);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 14, 14));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(12, 14, 12, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        card.setPreferredSize(new Dimension(380, 66));

        // 1. Left Icon Container
        JComponent iconComp = createServiceIcon(record);
        card.add(iconComp, BorderLayout.WEST);

        // 2. Middle Text (Service Name + Username)
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);

        JLabel nameLabel = new JLabel(record.getServiceName() != null ? record.getServiceName() : "Untitled");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(Color.WHITE);

        String userDisplay = record.getUsername() != null && !record.getUsername().isEmpty() ? record.getUsername() : record.getUrl();
        JLabel userLabel = new JLabel(userDisplay);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(new Color(139, 155, 180));

        textPanel.add(nameLabel);
        textPanel.add(userLabel);
        card.add(textPanel, BorderLayout.CENTER);

        // 3. Right Action Icons: [Link] [Copy] [3-Dots]
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        actions.setOpaque(false);

        // External Link Button (only if URL exists)
        if (record.getUrl() != null && !record.getUrl().trim().isEmpty()) {
            JButton linkBtn = createIconButton("↗", "Open URL in Browser");
            linkBtn.addActionListener(e -> openUrlInBrowser(record.getUrl()));
            actions.add(linkBtn);
        }

        // Copy Password Button (Overlapping squares icon ⧉)
        JButton copyBtn = createIconButton("⧉", "Copy Password");
        copyBtn.addActionListener(e -> copyToClipboard(record.getPassword()));
        actions.add(copyBtn);

        // Three Vertical Dots Menu Button (⋮)
        JButton dotsBtn = createIconButton("⋮", "More Actions");
        dotsBtn.addActionListener(e -> showContextMenu(dotsBtn, record));
        actions.add(dotsBtn);

        card.add(actions, BorderLayout.EAST);
        return card;
    }

    /**
     * Renders a brand or category icon badge on the left side of each card.
     */
    private JComponent createServiceIcon(AccountRecord record) {
        String name = record.getServiceName() != null ? record.getServiceName().toLowerCase() : "";
        final boolean isGithub = name.contains("github");
        final boolean isAnnas = name.contains("anna");
        final boolean isWifi = name.contains("wifi");
        final boolean isLockwise = name.contains("lockwise") || name.contains("web");

        return new JComponent() {
            {
                setPreferredSize(new Dimension(36, 36));
                setMaximumSize(new Dimension(36, 36));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int size = 36;
                if (isGithub) {
                    // White rounded square with black GitHub cat
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(0, 0, size, size, 8, 8);
                    g2.setColor(Color.BLACK);
                    g2.fillOval(8, 10, 20, 18);
                    g2.setColor(Color.WHITE);
                    g2.fillOval(12, 18, 5, 5);
                    g2.fillOval(19, 18, 5, 5);
                } else if (isAnnas) {
                    // Black square with bold white 'A'
                    g2.setColor(new Color(20, 20, 24));
                    g2.fillRoundRect(0, 0, size, size, 8, 8);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                    g2.drawString("A", 10, 26);
                } else {
                    // Modern dark slate glyph box with symbol
                    g2.setColor(new Color(24, 34, 52));
                    g2.fillRoundRect(0, 0, size, size, 8, 8);
                    g2.setColor(new Color(139, 155, 180));

                    if (isWifi) {
                        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
                        g2.drawString("📶", 8, 25);
                    } else if (isLockwise) {
                        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
                        g2.drawString("🌐", 8, 25);
                    } else {
                        // Generic Document / Key symbol
                        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
                        g2.drawString("📄", 8, 25);
                    }
                }
                g2.dispose();
            }
        };
    }

    /**
     * Creates a clean flat icon button with hover feedback.
     */
    private JButton createIconButton(String symbol, String tooltip) {
        JButton btn = new JButton(symbol) {
            private boolean hover = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                if (hover) {
                    g2.setColor(new Color(255, 255, 255, 20));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                }

                g2.setFont(getFont());
                g2.setColor(hover ? Color.WHITE : new Color(170, 185, 205));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 17));
        btn.setPreferredSize(new Dimension(28, 28));
        btn.setToolTipText(tooltip);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Opens the 3-dots popup menu (Edit, Delete, Copy Username, Toggle Favorite).
     */
    private void showContextMenu(Component invoker, AccountRecord record) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(new Color(20, 28, 44));
        menu.setBorder(BorderFactory.createLineBorder(new Color(38, 52, 78), 1));

        JMenuItem editItem = createMenuItem("✏  Edit Account");
        editItem.addActionListener(e -> openEditDialog(record));

        JMenuItem deleteItem = createMenuItem("🗑  Delete Account");
        deleteItem.setForeground(new Color(248, 113, 113)); // Red text
        deleteItem.addActionListener(e -> deleteRecord(record));

        JMenuItem copyUserItem = createMenuItem("📋  Copy Username");
        copyUserItem.addActionListener(e -> copyToClipboard(record.getUsername()));

        JMenuItem favItem = createMenuItem(record.isFavorite() ? "★  Remove from Favorites" : "☆  Add to Favorites");
        favItem.addActionListener(e -> {
            record.setFavorite(!record.isFavorite());
            persistVaultChanges();
            renderCards();
        });

        menu.add(editItem);
        menu.add(copyUserItem);
        menu.add(favItem);
        menu.addSeparator();
        menu.add(deleteItem);

        menu.show(invoker, 0, invoker.getHeight() + 4);
    }

    private JMenuItem createMenuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setForeground(Color.WHITE);
        item.setBackground(new Color(20, 28, 44));
        item.setBorder(new EmptyBorder(8, 16, 8, 16));
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return item;
    }

    /**
     * Opens the sliders filter popup menu.
     */
    private void showFilterMenu(Component invoker) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(new Color(20, 28, 44));
        menu.setBorder(BorderFactory.createLineBorder(new Color(38, 52, 78), 1));

        String[] categories = {"All", "Academic", "Enterprise", "Finance", "Personal"};
        for (String cat : categories) {
            String check = cat.equals(currentCategoryFilter) ? "✓  " : "    ";
            JMenuItem item = createMenuItem(check + cat);
            item.addActionListener(e -> {
                currentCategoryFilter = cat;
                renderCards();
            });
            menu.add(item);
        }

        menu.addSeparator();

        JMenuItem auditItem = createMenuItem("🛡️  Security Health Audit");
        auditItem.addActionListener(e -> new SecurityAuditDialog(this, vaultData).setVisible(true));
        menu.add(auditItem);

        JMenuItem tamperItem = createMenuItem("⚠  Test Bit Tampering (AEAD)");
        tamperItem.addActionListener(e -> new TamperTestDialog(this, vaultFile, session).setVisible(true));
        menu.add(tamperItem);

        JMenuItem lockItem = createMenuItem("🔒  Lock Vault Session");
        lockItem.addActionListener(e -> performLockAndExit());
        menu.add(lockItem);

        menu.show(invoker, invoker.getWidth() - 180, invoker.getHeight() + 4);
    }

    private void openAddDialog() {
        AddEditDialog dlg = new AddEditDialog(this, null);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            vaultData.addRecord(dlg.getRecord());
            persistVaultChanges();
            renderCards();
        }
    }

    private void openEditDialog(AccountRecord record) {
        AddEditDialog dlg = new AddEditDialog(this, record);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            persistVaultChanges();
            renderCards();
        }
    }

    private void deleteRecord(AccountRecord record) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to permanently delete: " + record.getServiceName() + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            vaultData.removeRecord(record.getId());
            persistVaultChanges();
            renderCards();
        }
    }

    private void openUrlInBrowser(String url) {
        try {
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
            }
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not open URL: " + e.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void copyToClipboard(String text) {
        if (text == null) text = "";
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        JOptionPane.showMessageDialog(this, "Copied to clipboard securely!", "Clipboard", JOptionPane.INFORMATION_MESSAGE);
    }

    private void persistVaultChanges() {
        try {
            FileStorageHandler.saveVault(vaultFile, vaultData, session.sessionKey, session.salt, session.iterations);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving vault to disk: " + e.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performLockAndExit() {
        persistVaultChanges();
        dispose();
        System.exit(0);
    }
}
