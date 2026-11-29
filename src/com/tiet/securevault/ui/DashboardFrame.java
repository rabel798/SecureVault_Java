package com.tiet.securevault.ui;

import com.tiet.securevault.model.AccountRecord;
import com.tiet.securevault.model.VaultData;
import com.tiet.securevault.storage.FileStorageHandler;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.logging.Level;
import java.util.logging.Logger;

import static com.tiet.securevault.ui.ModernTheme.*;
import static com.tiet.securevault.ui.VaultIcon.Shape.*;

public class DashboardFrame extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(DashboardFrame.class.getName());

    private final File vaultFile;
    private final FileStorageHandler.VaultSession session;
    private final ButtonGroup navigation = new ButtonGroup();
    private final JPanel categories = new JPanel();
    private final JPanel rows = panel(BG);
    private final JLabel title = label("All accounts", TITLE, TEXT);
    private final JLabel count = label("", BODY, MUTED);
    private final JLabel status = label("Vault unlocked", SMALL, MUTED);
    private final JTextField search = new JTextField(18);
    private final JToggleButton all = new JToggleButton();
    private final JToggleButton favorites = new JToggleButton();

    private String categoryFilter;
    private boolean favoritesOnly;

    public DashboardFrame(File vaultFile, FileStorageHandler.VaultSession session) {
        super("SecureVault");
        this.vaultFile = vaultFile;
        this.session = session;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        installDialogColors();
        add(createSidebar(), BorderLayout.WEST);
        add(createWorkspace(), BorderLayout.CENTER);
        refreshCategories();
        renderRows();
        setSize(960, 660);
        setMinimumSize(new Dimension(820, 480));
        setLocationRelativeTo(null);
    }

    private JPanel createSidebar() {
        JPanel sidebar = panel(SIDEBAR);
        sidebar.setLayout(new BorderLayout(0, 24));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER), new EmptyBorder(24, 16, 18, 16)));
        sidebar.setPreferredSize(new Dimension(200, 0));

        JPanel brand = new JPanel(new BorderLayout(10, 0));
        brand.setOpaque(false);
        brand.add(iconBadge(LOCK, 38, 21), BorderLayout.WEST);
        brand.add(label("SecureVault", HEADING, TEXT), BorderLayout.CENTER);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel links = new JPanel();
        links.setOpaque(false);
        links.setLayout(new BoxLayout(links, BoxLayout.Y_AXIS));
        configureNavigation(all, "All accounts", GRID, () -> chooseView(null, false));
        configureNavigation(favorites, "Favorites", STAR, () -> chooseView(null, true));
        all.setSelected(true);
        links.add(all);
        links.add(Box.createVerticalStrut(4));
        links.add(favorites);
        links.add(Box.createVerticalStrut(24));
        JLabel categoryTitle = label("Categories", SMALL, MUTED);
        categoryTitle.setBorder(new EmptyBorder(0, 10, 5, 0));
        alignLeft(categoryTitle);
        links.add(categoryTitle);

        categories.setLayout(new BoxLayout(categories, BoxLayout.Y_AXIS));
        categories.setOpaque(false);
        alignLeft(categories);
        links.add(categories);

        JScrollPane sidebarScroll = scrollPane(links, SIDEBAR);
        sidebar.add(sidebarScroll, BorderLayout.CENTER);

        JButton lock = button("Lock and close", LOCK, MUTED, SIDEBAR, HOVER);
        lock.setHorizontalAlignment(SwingConstants.LEFT);
        lock.addActionListener(event -> dispose());
        sidebar.add(lock, BorderLayout.SOUTH);
        return sidebar;
    }

    private void configureNavigation(JToggleButton item, String text, VaultIcon.Shape icon, Runnable action) {
        item.putClientProperty("html.disable", Boolean.TRUE);
        item.setText(text);
        item.setIcon(new VaultIcon(icon, MUTED, 18));
        item.setSelectedIcon(new VaultIcon(icon, ACCENT, 18));
        item.setIconTextGap(10);
        item.setFont(BOLD);
        item.setHorizontalAlignment(SwingConstants.LEFT);
        item.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(SIDEBAR),
                new EmptyBorder(9, 9, 9, 9)));
        item.setFocusPainted(false);
        item.setContentAreaFilled(false);
        item.setOpaque(true);
        item.setBackground(SIDEBAR);
        item.setForeground(MUTED);
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, item.getPreferredSize().height));
        alignLeft(item);
        item.addChangeListener(event -> {
            item.setBackground(item.isSelected() ? ACCENT_BG : item.getModel().isRollover() ? HOVER : SIDEBAR);
            item.setForeground(item.isSelected() ? ACCENT : MUTED);
        });
        item.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent event) {
                item.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ACCENT),
                        new EmptyBorder(9, 9, 9, 9)));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent event) {
                item.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(SIDEBAR),
                        new EmptyBorder(9, 9, 9, 9)));
            }
        });
        navigation.add(item);
        item.addActionListener(event -> action.run());
    }

    private JPanel createWorkspace() {
        JPanel workspace = panel(BG);
        workspace.setLayout(new BorderLayout(0, 14));
        workspace.setBorder(new EmptyBorder(24, 28, 18, 28));

        JPanel header = panel(BG);
        header.setLayout(new BorderLayout(0, 16));
        JPanel titleRow = panel(BG);
        titleRow.setLayout(new BorderLayout(12, 0));
        JPanel heading = panel(BG);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(count);
        titleRow.add(heading, BorderLayout.CENTER);

        JButton add = button("Add account", PLUS, true);
        add.addActionListener(event -> editAccount(null));
        JPanel action = panel(BG);
        action.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 5));
        action.add(add);
        titleRow.add(action, BorderLayout.EAST);
        header.add(titleRow, BorderLayout.NORTH);

        JPanel searchBox = panel(SURFACE);
        searchBox.setLayout(new BorderLayout(9, 0));
        searchBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(1, 11, 1, 1)));
        JLabel searchLabel = new JLabel("Search", new VaultIcon(SEARCH, MUTED, 18), SwingConstants.LEFT);
        searchLabel.setForeground(MUTED);
        searchLabel.setFont(SMALL);
        searchLabel.setLabelFor(search);
        searchBox.add(searchLabel, BorderLayout.WEST);
        styleField(search);
        search.setBorder(new EmptyBorder(9, 4, 9, 10));
        search.setToolTipText("Search by service, username, or website");
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { renderRows(); }
            public void removeUpdate(DocumentEvent event) { renderRows(); }
            public void changedUpdate(DocumentEvent event) { renderRows(); }
        });
        searchBox.add(search, BorderLayout.CENTER);
        header.add(searchBox, BorderLayout.SOUTH);
        workspace.add(header, BorderLayout.NORTH);

        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setBorder(new EmptyBorder(0, 0, 4, 8));
        workspace.add(scrollPane(rows, BG), BorderLayout.CENTER);

        JPanel footer = panel(BG);
        footer.setLayout(new BorderLayout(10, 0));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER), new EmptyBorder(10, 0, 0, 0)));
        footer.add(status, BorderLayout.CENTER);
        JLabel file = label(vaultFile.getName(), SMALL, MUTED);
        file.setToolTipText(vaultFile.getAbsolutePath());
        footer.add(file, BorderLayout.EAST);
        workspace.add(footer, BorderLayout.SOUTH);
        return workspace;
    }

    private void chooseView(String category, boolean favorite) {
        categoryFilter = category;
        favoritesOnly = favorite;
        title.setText(category != null ? category : favorite ? "Favorites" : "All accounts");
        renderRows();
    }

    private void refreshCategories() {
        for (Component component : categories.getComponents()) {
            navigation.remove((AbstractButton) component);
        }
        categories.removeAll();
        TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        names.addAll(List.of(AddEditDialog.CATEGORIES));
        for (AccountRecord record : session.vaultData.getRecords()) {
            if (record.getCategory() != null && !record.getCategory().isBlank()) {
                names.add(record.getCategory());
            }
        }
        if (categoryFilter != null) {
            names.add(categoryFilter);
        }
        for (String name : names) {
            JToggleButton item = new JToggleButton();
            configureNavigation(item, name, categoryIcon(name), () -> chooseView(name, false));
            item.setSelected(name.equalsIgnoreCase(categoryFilter));
            categories.add(item);
        }
        categories.revalidate();
        categories.repaint();
    }

    private VaultIcon.Shape categoryIcon(String category) {
        String name = category == null ? "" : category.toLowerCase(Locale.ROOT);
        return switch (name) {
            case "academic" -> SCHOOL;
            case "enterprise" -> BRIEFCASE;
            case "finance" -> WALLET;
            case "personal" -> USER;
            default -> FOLDER;
        };
    }

    private void renderRows() {
        rows.removeAll();
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        int shown = 0;
        List<AccountRecord> records = session.vaultData.getRecords();
        for (AccountRecord record : records) {
            if ((!favoritesOnly || record.isFavorite())
                    && (categoryFilter == null || categoryFilter.equalsIgnoreCase(record.getCategory()))
                    && (matches(record.getServiceName(), query) || matches(record.getUsername(), query)
                    || matches(record.getUrl(), query))) {
                if (shown > 0) {
                    rows.add(Box.createVerticalStrut(8));
                }
                rows.add(createRow(record));
                shown++;
            }
        }
        count.setText(shown + " of " + records.size() + " accounts");
        if (shown == 0) {
            JPanel empty = card();
            empty.setLayout(new FlowLayout(FlowLayout.LEFT, 18, 18));
            String message = records.isEmpty() ? "Add an account to get started."
                    : favoritesOnly && query.isEmpty() ? "Star an account to add it to Favorites."
                    : "No accounts match this view.";
            empty.add(label(message, BODY, MUTED));
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, empty.getPreferredSize().height));
            alignLeft(empty);
            rows.add(empty);
        }
        rows.revalidate();
        rows.repaint();
    }

    private boolean matches(String value, String query) {
        return query.isEmpty() || (value != null && value.toLowerCase(Locale.ROOT).contains(query));
    }

    private JPanel createRow(AccountRecord record) {
        JPanel row = card();
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(10, 12, 10, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        alignLeft(row);
        row.add(iconBadge(categoryIcon(record.getCategory()), 38, 20), BorderLayout.WEST);

        JPanel details = new JPanel(new GridLayout(2, 1, 0, 2));
        details.setOpaque(false);
        String name = record.getServiceName();
        JLabel service = label(name, BOLD, TEXT);
        service.setToolTipText("Service: " + name);
        details.add(service);
        String username = record.getUsername();
        String description = username == null || username.isBlank() ? record.getUrl() : username;
        JLabel account = label(description, SMALL, MUTED);
        account.setToolTipText("Account: " + description);
        details.add(account);
        row.add(details, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
        actions.setOpaque(false);
        boolean starred = record.isFavorite();
        JButton favorite = iconButton(starred ? STAR_FILLED : STAR,
                starred ? "Remove from Favorites" : "Add to Favorites", starred ? ACCENT : MUTED);
        favorite.addActionListener(event -> toggleFavorite(record));
        actions.add(favorite);

        JButton link = iconButton(LINK, "Open website", MUTED);
        link.setEnabled(record.getUrl() != null && !record.getUrl().isBlank());
        link.addActionListener(event -> openWebsite(record.getUrl()));
        actions.add(link);

        JButton copy = iconButton(COPY, "Copy password", MUTED);
        copy.addActionListener(event -> copyValue(record.getPassword(), "Password copied to clipboard"));
        actions.add(copy);

        JButton copyUser = iconButton(USER, "Copy username", MUTED);
        copyUser.setEnabled(username != null && !username.isBlank());
        copyUser.addActionListener(event -> copyValue(username, "Username copied to clipboard"));
        actions.add(copyUser);

        JButton edit = iconButton(EDIT, "Edit account", MUTED);
        edit.addActionListener(event -> editAccount(record));
        actions.add(edit);

        JButton delete = iconButton(DELETE, "Delete account", DANGER);
        delete.addActionListener(event -> deleteAccount(record));
        actions.add(delete);
        row.add(actions, BorderLayout.EAST);
        return row;
    }

    private void editAccount(AccountRecord record) {
        AddEditDialog dialog = new AddEditDialog(this, record);
        dialog.setVisible(true);
        AccountRecord edited = dialog.getRecord();
        if (edited == null) {
            return;
        }
        List<AccountRecord> records = new ArrayList<>(session.vaultData.getRecords());
        if (record == null) {
            records.add(edited);
        } else {
            records.set(records.indexOf(record), edited);
        }
        if (save(records, record == null ? "Account added" : "Account updated") && record == null) {
            all.setSelected(true);
            search.setText("");
            chooseView(null, false);
        }
    }

    private void toggleFavorite(AccountRecord record) {
        List<AccountRecord> records = new ArrayList<>(session.vaultData.getRecords());
        AccountRecord updated = new AccountRecord(record);
        updated.setFavorite(!record.isFavorite());
        updated.setLastModifiedAt(System.currentTimeMillis());
        records.set(records.indexOf(record), updated);
        save(records, updated.isFavorite() ? "Added to Favorites" : "Removed from Favorites");
    }

    private void deleteAccount(AccountRecord record) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete the account for " + record.getServiceName() + "?",
                "Delete account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            List<AccountRecord> records = new ArrayList<>(session.vaultData.getRecords());
            records.remove(record);
            save(records, "Account deleted");
        }
    }

    private boolean save(List<AccountRecord> records, String message) {
        VaultData updated = new VaultData();
        updated.setVersion(session.vaultData.getVersion());
        updated.setRecords(records);
        try {
            FileStorageHandler.saveVault(vaultFile, updated, session.sessionKey, session.salt, session.iterations);
        } catch (Exception exception) {
            LOGGER.log(Level.WARNING, "Vault save failed ({0})", exception.getClass().getSimpleName());
            JOptionPane.showMessageDialog(this, "The vault file could not be saved. Your changes were discarded.",
                    "Save failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        session.vaultData.setRecords(records);
        session.vaultData.setLastModified(updated.getLastModified());
        status.setText(message);
        refreshCategories();
        renderRows();
        return true;
    }

    private void openWebsite(String value) {
        try {
            String address = value.strip();
            URI url = new URI(address.contains("://") ? address : "https://" + address);
            if (!"https".equalsIgnoreCase(url.getScheme()) && !"http".equalsIgnoreCase(url.getScheme())) {
                throw new IllegalArgumentException("Expected an HTTP or HTTPS address.");
            }
            if (url.getHost() == null) {
                throw new IllegalArgumentException("Expected a website host.");
            }
            Desktop.getDesktop().browse(url);
        } catch (Exception exception) {
            status.setText("Could not open website");
        }
    }

    private void copyValue(String value, String message) {
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                    new StringSelection(value == null ? "" : value), null);
            status.setText(message);
        } catch (IllegalStateException exception) {
            status.setText("Clipboard unavailable. Try again.");
        }
    }
}
