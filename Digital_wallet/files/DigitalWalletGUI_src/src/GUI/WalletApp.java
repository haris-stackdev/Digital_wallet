package GUI;

import Model.Admin;
import Model.User;
import Transactions.Transaction;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

public class WalletApp extends JFrame {

    // ─── Palette ───────────────────────────────────────────────────────────────
    static final Color BG_DARK       = new Color(10,  14,  27);
    static final Color BG_CARD       = new Color(18,  24,  44);
    static final Color BG_CARD2      = new Color(25,  33,  58);
    static final Color ACCENT_BLUE   = new Color(64, 156, 255);
    static final Color ACCENT_PURPLE = new Color(130,  80, 255);
    static final Color ACCENT_GREEN  = new Color( 52, 211, 153);
    static final Color ACCENT_RED    = new Color(255,  85, 100);
    static final Color ACCENT_ORANGE = new Color(255, 165,  60);
    static final Color TEXT_PRIMARY  = new Color(230, 235, 255);
    static final Color TEXT_MUTED    = new Color(120, 135, 175);
    static final Color BORDER_COLOR  = new Color( 40,  52,  90);

    // ─── State (original logic preserved) ──────────────────────────────────────
    private final ArrayList<User>  users  = new ArrayList<>();
    private final ArrayList<Admin> admins = new ArrayList<>();
    private User  currentUser  = null;
    private Admin currentAdmin = null;

    // ─── Layout ────────────────────────────────────────────────────────────────
    private JPanel rootPanel;
    private CardLayout cardLayout;

    public WalletApp() {
        admins.add(new Admin("admin01", "Super Admin", "admin123"));

        setTitle("Digital Wallet");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 620);
        setMinimumSize(new Dimension(800, 560));
        setLocationRelativeTo(null);
        setUndecorated(true);   // custom title bar

        cardLayout = new CardLayout();
        rootPanel  = new JPanel(cardLayout);
        rootPanel.setBackground(BG_DARK);

        rootPanel.add(buildSplashPanel(),    "SPLASH");
        rootPanel.add(buildHomePanel(),      "HOME");
        rootPanel.add(buildRegisterPanel(),  "REGISTER");
        rootPanel.add(buildUserLoginPanel(), "USER_LOGIN");
        rootPanel.add(buildAdminLoginPanel(),"ADMIN_LOGIN");
        rootPanel.add(buildUserDashPanel(),  "USER_DASH");
        rootPanel.add(buildAdminDashPanel(), "ADMIN_DASH");

        add(rootPanel);
        setVisible(true);

        // Show splash then home
        cardLayout.show(rootPanel, "SPLASH");
        new Timer().schedule(new TimerTask() {
            public void run() {
                SwingUtilities.invokeLater(() -> fadeTransition("HOME"));
            }
        }, 2200);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SPLASH
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildSplashPanel() {
        JPanel p = new GradientPanel(BG_DARK, new Color(15, 20, 50));
        p.setLayout(new GridBagLayout());

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        // Animated wallet icon label
        JLabel icon = new JLabel("💳", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        icon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = styledLabel("Digital Wallet", 34, Font.BOLD, TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = styledLabel("Secure · Fast · Simple", 14, Font.PLAIN, TEXT_MUTED);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        // Loading bar
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setPreferredSize(new Dimension(260, 4));
        bar.setMaximumSize(new Dimension(260, 4));
        bar.setBorderPainted(false);
        bar.setBackground(BORDER_COLOR);
        bar.setForeground(ACCENT_BLUE);
        bar.setAlignmentX(CENTER_ALIGNMENT);

        inner.add(icon);
        inner.add(Box.createVerticalStrut(16));
        inner.add(title);
        inner.add(Box.createVerticalStrut(8));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(28));
        inner.add(bar);

        p.add(inner);

        // Animate bar on show
        p.addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) {
                bar.setValue(0);
                new Timer().scheduleAtFixedRate(new TimerTask() {
                    int v = 0;
                    public void run() {
                        v += 2;
                        SwingUtilities.invokeLater(() -> bar.setValue(v));
                        if (v >= 100) cancel();
                    }
                }, 0, 20);
            }
        });
        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HOME
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildHomePanel() {
        JPanel root = new GradientPanel(BG_DARK, new Color(12, 18, 40));
        root.setLayout(new BorderLayout());
        root.add(buildTitleBar(null), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(12, 12, 12, 12);
        g.fill = GridBagConstraints.BOTH;

        // Hero card
        JPanel hero = roundedCard(BG_CARD, 20);
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(40, 50, 40, 50));

        JLabel emoji = new JLabel("💰", SwingConstants.CENTER);
        emoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 56));
        emoji.setAlignmentX(CENTER_ALIGNMENT);

        JLabel h1 = styledLabel("Welcome Back", 28, Font.BOLD, TEXT_PRIMARY);
        h1.setAlignmentX(CENTER_ALIGNMENT);
        JLabel h2 = styledLabel("Your money, your control.", 14, Font.PLAIN, TEXT_MUTED);
        h2.setAlignmentX(CENTER_ALIGNMENT);

        hero.add(emoji);
        hero.add(Box.createVerticalStrut(12));
        hero.add(h1);
        hero.add(Box.createVerticalStrut(6));
        hero.add(h2);
        hero.add(Box.createVerticalStrut(32));

        JPanel btns = new JPanel(new GridLayout(1, 3, 12, 0));
        btns.setOpaque(false);
        btns.add(accentButton("📝  Register",  ACCENT_BLUE,   () -> fadeTransition("REGISTER")));
        btns.add(accentButton("🔑  User Login", ACCENT_PURPLE, () -> fadeTransition("USER_LOGIN")));
        btns.add(accentButton("🛡  Admin Login", ACCENT_GREEN,  () -> fadeTransition("ADMIN_LOGIN")));
        hero.add(btns);

        g.gridx = 0; g.gridy = 0; g.weightx = 1; g.weighty = 1;
        center.add(hero, g);

        root.add(center, BorderLayout.CENTER);
        return root;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  REGISTER
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildRegisterPanel() {
        JPanel root = new GradientPanel(BG_DARK, new Color(12, 18, 40));
        root.setLayout(new BorderLayout());
        root.add(buildTitleBar("Create Account"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        JPanel card = roundedCard(BG_CARD, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(36, 48, 36, 48));
        card.setPreferredSize(new Dimension(400, 380));

        JLabel title = styledLabel("New Account", 22, Font.BOLD, TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JTextField idField   = styledTextField("User ID");
        JTextField nameField = styledTextField("Full Name");
        JPasswordField passField = styledPasswordField("Password");

        JLabel msg = styledLabel("", 13, Font.PLAIN, ACCENT_RED);
        msg.setAlignmentX(CENTER_ALIGNMENT);

        JButton btn = accentButton("Create Account", ACCENT_BLUE, () -> {
            String id   = idField.getText().trim();
            String name = nameField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            if (id.isEmpty() || name.isEmpty() || pass.isEmpty()) {
                msg.setForeground(ACCENT_RED);
                msg.setText("All fields are required.");
                return;
            }
            for (User u : users) {
                if (u.getId().equals(id)) {
                    msg.setForeground(ACCENT_RED);
                    msg.setText("User ID already exists!");
                    return;
                }
            }
            users.add(new User(id, name, pass));
            msg.setForeground(ACCENT_GREEN);
            msg.setText("✓ Registered successfully!");
            idField.setText(""); nameField.setText(""); passField.setText("");
            new Timer().schedule(new TimerTask() {
                public void run() { SwingUtilities.invokeLater(() -> fadeTransition("HOME")); }
            }, 1000);
        });

        JButton back = ghostButton("← Back", () -> fadeTransition("HOME"));

        card.add(title);
        card.add(Box.createVerticalStrut(24));
        card.add(idField);
        card.add(Box.createVerticalStrut(12));
        card.add(nameField);
        card.add(Box.createVerticalStrut(12));
        card.add(passField);
        card.add(Box.createVerticalStrut(20));
        card.add(btn);
        card.add(Box.createVerticalStrut(8));
        card.add(msg);
        card.add(Box.createVerticalStrut(8));
        card.add(back);

        center.add(card);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  USER LOGIN
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildUserLoginPanel() {
        JPanel root = new GradientPanel(BG_DARK, new Color(12, 18, 40));
        root.setLayout(new BorderLayout());
        root.add(buildTitleBar("User Login"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        JPanel card = roundedCard(BG_CARD, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(36, 48, 36, 48));
        card.setPreferredSize(new Dimension(380, 320));

        JLabel title = styledLabel("🔑  Sign In", 22, Font.BOLD, TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JTextField idField = styledTextField("User ID");
        JPasswordField passField = styledPasswordField("Password");

        JLabel msg = styledLabel("", 13, Font.PLAIN, ACCENT_RED);
        msg.setAlignmentX(CENTER_ALIGNMENT);

        JButton btn = accentButton("Login", ACCENT_PURPLE, () -> {
            String id   = idField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            for (User u : users) {
                if (u.getId().equals(id) && u.getPassword().equals(pass)) {
                    currentUser = u;
                    idField.setText(""); passField.setText("");
                    refreshUserDash();
                    fadeTransition("USER_DASH");
                    return;
                }
            }
            msg.setText("✗ Invalid credentials!");
            shakeComponent(card);
        });

        JButton back = ghostButton("← Back", () -> fadeTransition("HOME"));

        card.add(title);
        card.add(Box.createVerticalStrut(24));
        card.add(idField);
        card.add(Box.createVerticalStrut(12));
        card.add(passField);
        card.add(Box.createVerticalStrut(20));
        card.add(btn);
        card.add(Box.createVerticalStrut(8));
        card.add(msg);
        card.add(Box.createVerticalStrut(8));
        card.add(back);

        center.add(card);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN LOGIN
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildAdminLoginPanel() {
        JPanel root = new GradientPanel(BG_DARK, new Color(12, 18, 40));
        root.setLayout(new BorderLayout());
        root.add(buildTitleBar("Admin Login"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        JPanel card = roundedCard(BG_CARD, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(36, 48, 36, 48));
        card.setPreferredSize(new Dimension(380, 320));

        JLabel title = styledLabel("🛡  Admin Portal", 22, Font.BOLD, TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JTextField idField = styledTextField("Admin ID");
        JPasswordField passField = styledPasswordField("Password");

        JLabel msg = styledLabel("", 13, Font.PLAIN, ACCENT_RED);
        msg.setAlignmentX(CENTER_ALIGNMENT);

        JButton btn = accentButton("Admin Login", ACCENT_GREEN, () -> {
            String id   = idField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            for (Admin a : admins) {
                if (a.getId().equals(id) && a.getPassword().equals(pass)) {
                    currentAdmin = a;
                    idField.setText(""); passField.setText("");
                    refreshAdminDash();
                    fadeTransition("ADMIN_DASH");
                    return;
                }
            }
            msg.setText("✗ Invalid admin credentials!");
            shakeComponent(card);
        });

        JButton back = ghostButton("← Back", () -> fadeTransition("HOME"));

        card.add(title);
        card.add(Box.createVerticalStrut(24));
        card.add(idField);
        card.add(Box.createVerticalStrut(12));
        card.add(passField);
        card.add(Box.createVerticalStrut(20));
        card.add(btn);
        card.add(Box.createVerticalStrut(8));
        card.add(msg);
        card.add(Box.createVerticalStrut(8));
        card.add(back);

        center.add(card);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  USER DASHBOARD
    // ═══════════════════════════════════════════════════════════════════════════
    private JLabel userNameLabel;
    private JLabel userBalanceLabel;
    private JPanel userTxPanel;
    private JLabel userMsgLabel;

    private JPanel buildUserDashPanel() {
        JPanel root = new GradientPanel(BG_DARK, new Color(10, 16, 38));
        root.setLayout(new BorderLayout(0, 0));

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(16, 24, 8, 24));

        userNameLabel = styledLabel("Welcome!", 20, Font.BOLD, TEXT_PRIMARY);
        userBalanceLabel = styledLabel("Balance: $0.00", 16, Font.PLAIN, ACCENT_GREEN);

        JPanel nameBlock = new JPanel(new GridLayout(2, 1, 0, 2));
        nameBlock.setOpaque(false);
        nameBlock.add(userNameLabel);
        nameBlock.add(userBalanceLabel);

        JButton logout = dangerButton("Logout", () -> {
            currentUser = null;
            fadeTransition("HOME");
        });

        topBar.add(nameBlock, BorderLayout.WEST);
        topBar.add(logout, BorderLayout.EAST);

        // Divider
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COLOR);
        sep.setBackground(BORDER_COLOR);

        // Main content
        JPanel content = new JPanel(new GridLayout(1, 2, 16, 0));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(12, 24, 24, 24));

        // Left: action cards
        JPanel leftCol = new JPanel();
        leftCol.setOpaque(false);
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));

        userMsgLabel = styledLabel("", 13, Font.PLAIN, ACCENT_GREEN);
        userMsgLabel.setAlignmentX(LEFT_ALIGNMENT);

        leftCol.add(userMsgLabel);
        leftCol.add(Box.createVerticalStrut(8));

        // ─── Deposit card ───────────────────────────────────────────────────
        JPanel depCard = actionCard("💵  Deposit", ACCENT_GREEN);
        JTextField depField = miniField("Amount");
        JButton depBtn = accentButton("Deposit", ACCENT_GREEN, () -> {
            try {
                double amt = Double.parseDouble(depField.getText().trim());
                if (amt <= 0) throw new NumberFormatException();
                currentUser.getWallet().deposit(amt);
                depField.setText("");
                refreshUserDash();
                flashMsg(userMsgLabel, "✓ Deposited $" + String.format("%.2f", amt), ACCENT_GREEN);
            } catch (NumberFormatException ex) {
                flashMsg(userMsgLabel, "✗ Enter a valid positive amount.", ACCENT_RED);
            }
        });
        depCard.add(depField);
        depCard.add(Box.createVerticalStrut(8));
        depCard.add(depBtn);

        // ─── Withdraw card ──────────────────────────────────────────────────
        JPanel wdCard = actionCard("💸  Withdraw", ACCENT_ORANGE);
        JTextField wdField = miniField("Amount");
        JButton wdBtn = accentButton("Withdraw", ACCENT_ORANGE, () -> {
            try {
                double amt = Double.parseDouble(wdField.getText().trim());
                if (amt <= 0) throw new NumberFormatException();
                if (!currentUser.getWallet().withdraw(amt))
                    flashMsg(userMsgLabel, "✗ Insufficient balance!", ACCENT_RED);
                else {
                    wdField.setText("");
                    refreshUserDash();
                    flashMsg(userMsgLabel, "✓ Withdrew $" + String.format("%.2f", amt), ACCENT_ORANGE);
                }
            } catch (NumberFormatException ex) {
                flashMsg(userMsgLabel, "✗ Enter a valid positive amount.", ACCENT_RED);
            }
        });
        wdCard.add(wdField);
        wdCard.add(Box.createVerticalStrut(8));
        wdCard.add(wdBtn);

        // ─── Transfer card ──────────────────────────────────────────────────
        JPanel trCard = actionCard("🔄  Transfer", ACCENT_PURPLE);
        JTextField trIdField = miniField("Receiver ID");
        JTextField trAmtField = miniField("Amount");
        JButton trBtn = accentButton("Transfer", ACCENT_PURPLE, () -> {
            String rid = trIdField.getText().trim();
            if (rid.equals(currentUser.getId())) {
                flashMsg(userMsgLabel, "✗ Cannot transfer to yourself!", ACCENT_RED);
                return;
            }
            User receiver = null;
            for (User u : users) { if (u.getId().equals(rid)) { receiver = u; break; } }
            if (receiver == null) { flashMsg(userMsgLabel, "✗ Receiver not found!", ACCENT_RED); return; }
            try {
                double amt = Double.parseDouble(trAmtField.getText().trim());
                if (amt <= 0) throw new NumberFormatException();
                if (currentUser.getWallet().transfer(receiver.getWallet(), amt, rid)) {
                    trIdField.setText(""); trAmtField.setText("");
                    refreshUserDash();
                    flashMsg(userMsgLabel, "✓ Transferred $" + String.format("%.2f", amt) + " to " + rid, ACCENT_PURPLE);
                } else {
                    flashMsg(userMsgLabel, "✗ Insufficient balance!", ACCENT_RED);
                }
            } catch (NumberFormatException ex) {
                flashMsg(userMsgLabel, "✗ Enter a valid positive amount.", ACCENT_RED);
            }
        });
        trCard.add(trIdField);
        trCard.add(Box.createVerticalStrut(6));
        trCard.add(trAmtField);
        trCard.add(Box.createVerticalStrut(8));
        trCard.add(trBtn);

        leftCol.add(depCard);
        leftCol.add(Box.createVerticalStrut(12));
        leftCol.add(wdCard);
        leftCol.add(Box.createVerticalStrut(12));
        leftCol.add(trCard);

        // Right: transaction history
        JPanel rightCol = new JPanel(new BorderLayout());
        rightCol.setOpaque(false);

        JLabel txTitle = styledLabel("Transaction History", 16, Font.BOLD, TEXT_PRIMARY);
        txTitle.setBorder(new EmptyBorder(0, 0, 10, 0));

        userTxPanel = new JPanel();
        userTxPanel.setLayout(new BoxLayout(userTxPanel, BoxLayout.Y_AXIS));
        userTxPanel.setBackground(BG_CARD);

        JScrollPane scroll = new JScrollPane(userTxPanel);
        scroll.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        rightCol.add(txTitle, BorderLayout.NORTH);
        rightCol.add(scroll,  BorderLayout.CENTER);

        content.add(leftCol);
        content.add(rightCol);

        root.add(topBar,   BorderLayout.NORTH);
        root.add(sep,      BorderLayout.CENTER);
        root.add(content,  BorderLayout.SOUTH);

        // Fix layout so content fills available space
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(sep, BorderLayout.NORTH);
        wrapper.add(content, BorderLayout.CENTER);
        root.add(wrapper, BorderLayout.CENTER);

        return root;
    }

    private void refreshUserDash() {
        if (currentUser == null) return;
        userNameLabel.setText("👤  " + currentUser.getName());
        userBalanceLabel.setText("Balance: $" + String.format("%.2f", currentUser.getWallet().getBalance()));

        userTxPanel.removeAll();
        ArrayList<Transaction> txs = currentUser.getWallet().getTransactions();
        if (txs.isEmpty()) {
            JLabel empty = styledLabel("No transactions yet", 13, Font.ITALIC, TEXT_MUTED);
            empty.setBorder(new EmptyBorder(20, 20, 20, 20));
            empty.setAlignmentX(CENTER_ALIGNMENT);
            userTxPanel.add(empty);
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd HH:mm");
            for (int i = txs.size() - 1; i >= 0; i--) {
                Transaction t = txs.get(i);
                userTxPanel.add(txRow(t.getType(), t.getAmount(), sdf.format(t.getDate())));
            }
        }
        userTxPanel.revalidate();
        userTxPanel.repaint();
    }

    private JPanel txRow(String type, double amount, String date) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(BG_CARD);
        row.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
            new EmptyBorder(10, 14, 10, 14)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        Color c = type.startsWith("Deposit") ? ACCENT_GREEN
                : type.startsWith("Withdraw") ? ACCENT_RED
                : ACCENT_PURPLE;

        JLabel lType  = styledLabel(type, 13, Font.BOLD, c);
        JLabel lAmt   = styledLabel("$" + String.format("%.2f", amount), 13, Font.BOLD, c);
        JLabel lDate  = styledLabel(date, 11, Font.PLAIN, TEXT_MUTED);

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);
        left.add(lType);
        left.add(lDate);

        row.add(left,  BorderLayout.WEST);
        row.add(lAmt,  BorderLayout.EAST);
        return row;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN DASHBOARD
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel adminTableContainer;
    private JLabel adminMsgLabel;

    private JPanel buildAdminDashPanel() {
        JPanel root = new GradientPanel(BG_DARK, new Color(10, 16, 38));
        root.setLayout(new BorderLayout());

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(16, 24, 8, 24));
        JLabel title = styledLabel("🛡  Admin Dashboard", 20, Font.BOLD, TEXT_PRIMARY);
        JButton logout = dangerButton("Logout", () -> {
            currentAdmin = null;
            fadeTransition("HOME");
        });
        topBar.add(title,  BorderLayout.WEST);
        topBar.add(logout, BorderLayout.EAST);

        // Message bar
        adminMsgLabel = styledLabel("", 13, Font.PLAIN, ACCENT_GREEN);
        adminMsgLabel.setBorder(new EmptyBorder(0, 24, 0, 24));

        // Action bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actionBar.setOpaque(false);
        actionBar.setBorder(new EmptyBorder(8, 16, 8, 16));

        JTextField delField = styledTextField("User ID to delete");
        delField.setPreferredSize(new Dimension(180, 36));

        JButton delBtn = accentButton("🗑  Delete User", ACCENT_RED, () -> {
            String id = delField.getText().trim();
            if (id.isEmpty()) { flashMsg(adminMsgLabel, "Enter a User ID.", ACCENT_RED); return; }
            boolean removed = currentAdmin.deleteUser(users, id);
            if (removed) {
                delField.setText("");
                refreshAdminDash();
                flashMsg(adminMsgLabel, "✓ User " + id + " deleted.", ACCENT_GREEN);
            } else {
                flashMsg(adminMsgLabel, "✗ User not found.", ACCENT_RED);
            }
        });

        JTextField txUserField = styledTextField("User ID");
        txUserField.setPreferredSize(new Dimension(160, 36));

        JButton txBtn = accentButton("📋  View Transactions", ACCENT_BLUE, () -> {
            String id = txUserField.getText().trim();
            User found = null;
            for (User u : users) { if (u.getId().equals(id)) { found = u; break; } }
            if (found == null) { flashMsg(adminMsgLabel, "✗ User not found.", ACCENT_RED); return; }
            showUserTransactionsDialog(found);
        });

        actionBar.add(delField);
        actionBar.add(delBtn);
        actionBar.add(Box.createHorizontalStrut(16));
        actionBar.add(txUserField);
        actionBar.add(txBtn);

        // Table
        adminTableContainer = new JPanel(new BorderLayout());
        adminTableContainer.setOpaque(false);
        adminTableContainer.setBorder(new EmptyBorder(4, 24, 24, 24));

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(topBar,    BorderLayout.NORTH);
        north.add(adminMsgLabel, BorderLayout.CENTER);
        north.add(actionBar, BorderLayout.SOUTH);

        root.add(north,               BorderLayout.NORTH);
        root.add(adminTableContainer, BorderLayout.CENTER);
        return root;
    }

    private void refreshAdminDash() {
        adminTableContainer.removeAll();

        String[] cols = {"User ID", "Name", "Balance", "Transactions"};
        Object[][] data = new Object[users.size()][4];
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            data[i][0] = u.getId();
            data[i][1] = u.getName();
            data[i][2] = "$" + String.format("%.2f", u.getWallet().getBalance());
            data[i][3] = u.getWallet().getTransactions().size();
        }

        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(40);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(64, 156, 255, 60));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.getTableHeader().setBackground(BG_CARD2);
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBorder(new MatteBorder(0, 0, 1, 0, BORDER_COLOR));

        // Alternate row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBackground(sel ? new Color(64, 156, 255, 60)
                                  : row % 2 == 0 ? BG_CARD : BG_CARD2);
                setForeground(TEXT_PRIMARY);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBackground(BG_DARK);

        if (users.isEmpty()) {
            JLabel empty = styledLabel("No users registered.", 15, Font.ITALIC, TEXT_MUTED);
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            adminTableContainer.add(empty, BorderLayout.CENTER);
        } else {
            adminTableContainer.add(scroll, BorderLayout.CENTER);
        }

        adminTableContainer.revalidate();
        adminTableContainer.repaint();
    }

    private void showUserTransactionsDialog(User u) {
        JDialog dlg = new JDialog(this, "Transactions — " + u.getName(), true);
        dlg.setSize(500, 400);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(BG_DARK);
        dlg.setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(16, 20, 8, 20));
        header.add(styledLabel("📋  Transactions for " + u.getName(), 16, Font.BOLD, TEXT_PRIMARY), BorderLayout.WEST);
        header.add(styledLabel("Balance: $" + String.format("%.2f", u.getWallet().getBalance()), 13, Font.PLAIN, ACCENT_GREEN), BorderLayout.EAST);

        JPanel txList = new JPanel();
        txList.setLayout(new BoxLayout(txList, BoxLayout.Y_AXIS));
        txList.setBackground(BG_CARD);

        ArrayList<Transaction> txs = u.getWallet().getTransactions();
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy HH:mm");
        if (txs.isEmpty()) {
            JLabel e = styledLabel("No transactions.", 14, Font.ITALIC, TEXT_MUTED);
            e.setBorder(new EmptyBorder(20, 20, 20, 20));
            txList.add(e);
        } else {
            for (int i = txs.size()-1; i >= 0; i--) {
                Transaction t = txs.get(i);
                txList.add(txRow(t.getType(), t.getAmount(), sdf.format(t.getDate())));
            }
        }

        JScrollPane scroll = new JScrollPane(txList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_CARD);

        dlg.add(header, BorderLayout.NORTH);
        dlg.add(scroll,  BorderLayout.CENTER);

        JButton close = accentButton("Close", ACCENT_BLUE, dlg::dispose);
        JPanel foot = new JPanel(); foot.setOpaque(false);
        foot.setBorder(new EmptyBorder(8, 0, 14, 0));
        foot.add(close);
        dlg.add(foot, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  TITLE BAR (draggable custom)
    // ═══════════════════════════════════════════════════════════════════════════
    private final int[] dragOrigin = new int[2];

    private JPanel buildTitleBar(String subtitle) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(14, 20, 42));
        bar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
            new EmptyBorder(10, 16, 10, 16)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JLabel appName = styledLabel("💳 Digital Wallet", 15, Font.BOLD, TEXT_PRIMARY);
        left.add(appName);
        if (subtitle != null) {
            left.add(styledLabel("›", 15, Font.PLAIN, TEXT_MUTED));
            left.add(styledLabel(subtitle, 15, Font.PLAIN, ACCENT_BLUE));
        }

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);

        JButton min = windowBtn("─", new Color(255, 190, 50), () -> setState(ICONIFIED));
        JButton max = windowBtn("□", new Color(50, 200, 100), () ->
            setExtendedState(getExtendedState() == MAXIMIZED_BOTH ? NORMAL : MAXIMIZED_BOTH));
        JButton cls = windowBtn("✕", new Color(255, 80, 80), () -> System.exit(0));

        right.add(min); right.add(max); right.add(cls);

        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        // Drag to move
        bar.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                dragOrigin[0] = e.getX(); dragOrigin[1] = e.getY();
            }
        });
        bar.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                setLocation(getX() + e.getX() - dragOrigin[0],
                            getY() + e.getY() - dragOrigin[1]);
            }
        });
        return bar;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ANIMATIONS
    // ═══════════════════════════════════════════════════════════════════════════
    private void fadeTransition(String target) {
        // Simple card switch — extend with opacity if using Java2D compositing
        cardLayout.show(rootPanel, target);
        rootPanel.repaint();
    }

    private void shakeComponent(JComponent c) {
        Point origin = c.getLocation();
        int[] offsets = {-8, 8, -6, 6, -4, 4, -2, 2, 0};
        Timer t = new Timer();
        final int[] idx = {0};
        t.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    if (idx[0] < offsets.length) {
                        c.setLocation(origin.x + offsets[idx[0]++], origin.y);
                    } else {
                        c.setLocation(origin);
                        t.cancel();
                    }
                });
            }
        }, 0, 40);
    }

    private void flashMsg(JLabel lbl, String msg, Color color) {
        lbl.setForeground(color);
        lbl.setText(msg);
        new Timer().schedule(new TimerTask() {
            public void run() { SwingUtilities.invokeLater(() -> lbl.setText("")); }
        }, 3000);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WIDGET BUILDERS
    // ═══════════════════════════════════════════════════════════════════════════
    private JLabel styledLabel(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color);
        return l;
    }

    private JTextField styledTextField(String placeholder) {
        JTextField f = new JTextField() {
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 10, getHeight() / 2 + 5);
                }
            }
        };
        styleInputField(f);
        return f;
    }

    private JPasswordField styledPasswordField(String placeholder) {
        JPasswordField f = new JPasswordField() {
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0 && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 10, getHeight() / 2 + 5);
                }
            }
        };
        styleInputField(f);
        return f;
    }

    private void styleInputField(JTextField f) {
        f.setBackground(BG_CARD2);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT_BLUE);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setPreferredSize(new Dimension(280, 40));
        f.setBorder(new CompoundBorder(
            new LineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(4, 10, 4, 10)
        ));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                    new LineBorder(ACCENT_BLUE, 1, true),
                    new EmptyBorder(4, 10, 4, 10)));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                    new LineBorder(BORDER_COLOR, 1, true),
                    new EmptyBorder(4, 10, 4, 10)));
            }
        });
    }

    private JTextField miniField(String placeholder) {
        JTextField f = styledTextField(placeholder);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setPreferredSize(new Dimension(200, 36));
        f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }

    private JButton accentButton(String text, Color color, Runnable action) {
        JButton b = new JButton(text) {
            boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });}
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = hovered ? color.brighter() : color;
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(160, 38));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.addActionListener(e -> action.run());
        return b;
    }

    private JButton ghostButton(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setForeground(TEXT_MUTED);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(CENTER_ALIGNMENT);
        b.addActionListener(e -> action.run());
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setForeground(TEXT_PRIMARY); }
            public void mouseExited(MouseEvent e)  { b.setForeground(TEXT_MUTED); }
        });
        return b;
    }

    private JButton dangerButton(String text, Runnable action) {
        JButton b = accentButton(text, ACCENT_RED, action);
        b.setPreferredSize(new Dimension(100, 34));
        b.setMaximumSize(new Dimension(100, 34));
        return b;
    }

    private JButton windowBtn(String sym, Color color, Runnable action) {
        JButton b = new JButton(sym) {
            boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                public void mouseExited(MouseEvent e)  { hov = false; repaint(); }
            });}
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hov ? color : color.darker());
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(new Color(0, 0, 0, 180));
        b.setFont(new Font("Segoe UI", Font.BOLD, 10));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(16, 16));
        b.addActionListener(e -> action.run());
        return b;
    }

    private JPanel roundedCard(Color bg, int radius) {
        return new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.dispose();
            }
            public boolean isOpaque() { return false; }
        };
    }

    private JPanel actionCard(String title, Color accent) {
        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                g2.dispose();
            }
            public boolean isOpaque() { return false; }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbl = styledLabel(title, 14, Font.BOLD, accent);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(lbl);
        card.add(Box.createVerticalStrut(8));
        return card;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  GRADIENT PANEL
    // ═══════════════════════════════════════════════════════════════════════════
    static class GradientPanel extends JPanel {
        private final Color c1, c2;
        GradientPanel(Color c1, Color c2) {
            this.c1 = c1; this.c2 = c2;
            setOpaque(false);
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ENTRY POINT
    // ═══════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // Set look and feel to system default for best font rendering
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("ToolTip.background", BG_CARD2);
            UIManager.put("ToolTip.foreground", TEXT_PRIMARY);
            UIManager.put("ScrollBar.thumb",    new Color(50, 65, 110));
            UIManager.put("ScrollBar.track",    BG_CARD);
            UIManager.put("ScrollBar.width",    6);
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(WalletApp::new);
    }
}
