package GUI;
//importing classses from packages 
import Model.Admin;
import Model.User;
import Transactions.Transaction;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;                  // for colour font etc
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

public class WalletApp extends JFrame {

    // ─── Palette ───────────────────────────────────────────────────────────────
    static final Color BG_DARK       = new Color(10,  14,  27);
    static final Color BG_CARD       = new Color(18,  24,  44);
    static final Color BG_CARD2      = new Color(25,  33,  58);
    static final Color ACCENT_BLUE   = new Color(64,  156, 255);
    static final Color ACCENT_PURPLE = new Color(130,  80, 255);
    static final Color ACCENT_GREEN  = new Color( 52, 211, 153);
    static final Color ACCENT_RED    = new Color(255,  85, 100);
    static final Color ACCENT_ORANGE = new Color(255, 165,  60);
    static final Color TEXT_PRIMARY  = new Color(230, 235, 255);
    static final Color TEXT_MUTED    = new Color(140, 155, 195);
    static final Color BORDER_COLOR  = new Color( 40,  52,  90);

    // ─── Fonts (all bumped up) ─────────────────────────────────────────────────
    static final int FONT_XL    = 32;   // splash title, welcome headings
    static final int FONT_LG    = 22;   // card titles, dashboard headings
    static final int FONT_MD    = 17;   // labels, button text, field hints
    static final int FONT_SM    = 15;   // secondary labels, table text
    static final int FONT_XS    = 13;   // dates, muted footnotes

    // ─── State ────────────────────────────────────────────────────────────────
    private final ArrayList<User>  users  = new ArrayList<>();
    private final ArrayList<Admin> admins = new ArrayList<>();
    private User  currentUser  = null;
    private Admin currentAdmin = null;

    // ─── Layout ───────────────────────────────────────────────────────────────
    private JLayeredPane layered;           // host for transition overlay
    private JPanel       rootPanel;
    private CardLayout   cardLayout;

    // ─── Transition state ─────────────────────────────────────────────────────
    private boolean transitioning = false;

    public WalletApp() {
        // creating the admin pre-load (default)
        admins.add(new Admin("admin01", "Haris", "admin333"));

        setTitle("Digital Wallet");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 660);
        setMinimumSize(new Dimension(860, 600));
        setLocationRelativeTo(null);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0)); // allow shaped window on some platforms

        // Use a standard content pane with BorderLayout so it auto-fills on resize/maximize.
        // The glasspane is used as the transition overlay layer (always on top, no manual bounds).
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

        // Simple BorderLayout content pane — fills 100% automatically on any resize/maximize
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(BG_DARK);
        contentPane.add(rootPanel, BorderLayout.CENTER);
        setContentPane(contentPane);

        // GlassPane is the overlay layer for transitions — it always matches the frame size
        layered = getLayeredPane();

        setVisible(true);

        // Ensure rootPanel always fills the entire content pane, including after maximize/restore
        addWindowStateListener(e -> SwingUtilities.invokeLater(() -> {
            rootPanel.revalidate();
            rootPanel.repaint();
        }));

        // ── Opening animation: window slides down from above ──────────────────
        Point target = getLocation();
        setLocation(target.x, target.y - 60);
        setOpacity(0f);
        animateWindowOpen(target);

        // Show splash, then transition to HOME after 2.4s
        cardLayout.show(rootPanel, "SPLASH");
        new Timer().schedule(new TimerTask() {
            public void run() { SwingUtilities.invokeLater(() -> animateTransition("HOME", Dir.FADE)); }
        }, 2400);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WINDOW OPEN ANIMATION
    // ═══════════════════════════════════════════════════════════════════════════
    private void animateWindowOpen(Point finalPos) {
        final int STEPS = 30;
        final int startY = finalPos.y - 60;
        final Timer t = new Timer();
        t.scheduleAtFixedRate(new TimerTask() {
            int step = 0;
            public void run() {
                step++;
                float progress = (float) step / STEPS;
                float ease = easeOutCubic(progress);
                int y = (int)(startY + 60 * ease);
                float opacity = Math.min(1f, ease * 1.2f);
                SwingUtilities.invokeLater(() -> {
                    try { setOpacity(opacity); } catch (Exception ignored) {}
                    setLocation(finalPos.x, y);
                });
                if (step >= STEPS) {
                    t.cancel();
                    SwingUtilities.invokeLater(() -> {
                        try { setOpacity(1f); } catch (Exception ignored) {}
                        setLocation(finalPos);
                    });
                }
            }
        }, 10, 16); // ~60fps
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SPLASH
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildSplashPanel() {
        JPanel p = new GradientPanel(BG_DARK, new Color(15, 20, 55));
        p.setLayout(new GridBagLayout());

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel("💳", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 88));
        icon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = styledLabel("Digital Wallet", FONT_XL, Font.BOLD, TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = styledLabel("Secure  ·  Fast  ·  Simple", FONT_MD, Font.PLAIN, TEXT_MUTED);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        // Animated shimmer progress bar
        JProgressBar bar = new JProgressBar(0, 100) {
            int shimmerX = -100;
            { new Timer().scheduleAtFixedRate(new TimerTask() {
                public void run() {
                    shimmerX += 6;
                    if (shimmerX > getWidth() + 100) shimmerX = -100;
                    SwingUtilities.invokeLater(WalletApp.this::repaint);
                }
            }, 0, 30); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = (int)(getWidth() * getValue() / 100.0);
                // Track
                g2.setColor(BORDER_COLOR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                // Fill
                g2.setColor(ACCENT_BLUE);
                g2.fillRoundRect(0, 0, w, getHeight(), getHeight(), getHeight());
                // Shimmer
                if (w > 0) {
                    GradientPaint sh = new GradientPaint(shimmerX, 0, new Color(255,255,255,0),
                            shimmerX + 80, 0, new Color(255,255,255,80));
                    g2.setPaint(sh);
                    g2.fillRoundRect(0, 0, w, getHeight(), getHeight(), getHeight());
                }
                g2.dispose();
            }
        };
        bar.setPreferredSize(new Dimension(300, 6));
        bar.setMaximumSize(new Dimension(300, 6));
        bar.setBorderPainted(false);
        bar.setOpaque(false);
        bar.setAlignmentX(CENTER_ALIGNMENT);

        inner.add(icon);
        inner.add(Box.createVerticalStrut(20));
        inner.add(title);
        inner.add(Box.createVerticalStrut(10));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(36));
        inner.add(bar);

        p.add(inner);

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
                }, 0, 22);
            }
        });
        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HOME
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildHomePanel() {
        JPanel root = new GradientPanel(BG_DARK, new Color(12, 18, 44));
        root.setLayout(new BorderLayout());
        root.add(buildTitleBar(null), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(16, 16, 16, 16);
        g.fill = GridBagConstraints.BOTH;

        JPanel hero = roundedCard(BG_CARD, 24);
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(48, 60, 48, 60));

        JLabel emoji = new JLabel("💰", SwingConstants.CENTER);
        emoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        emoji.setAlignmentX(CENTER_ALIGNMENT);

        JLabel h1 = styledLabel("Welcome Back", FONT_XL, Font.BOLD, TEXT_PRIMARY);
        h1.setAlignmentX(CENTER_ALIGNMENT);
        JLabel h2 = styledLabel("Your money, your control.", FONT_MD, Font.PLAIN, TEXT_MUTED);
        h2.setAlignmentX(CENTER_ALIGNMENT);

        hero.add(emoji);
        hero.add(Box.createVerticalStrut(16));
        hero.add(h1);
        hero.add(Box.createVerticalStrut(10));
        hero.add(h2);
        hero.add(Box.createVerticalStrut(40));

        JPanel btns = new JPanel(new GridLayout(1, 3, 16, 0));
        btns.setOpaque(false);
        btns.add(accentButton("📝  Register",   ACCENT_BLUE,   () -> animateTransition("REGISTER",   Dir.SLIDE_UP)));
        btns.add(accentButton("🔑  User Login",  ACCENT_PURPLE, () -> animateTransition("USER_LOGIN", Dir.SLIDE_UP)));
        btns.add(accentButton("🛡  Admin Login", ACCENT_GREEN,  () -> animateTransition("ADMIN_LOGIN",Dir.SLIDE_UP)));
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
        JPanel root = new GradientPanel(BG_DARK, new Color(12, 18, 44));
        root.setLayout(new BorderLayout());
        root.add(buildTitleBar("Create Account"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        JPanel card = roundedCard(BG_CARD, 22);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 52, 40, 52));
        card.setPreferredSize(new Dimension(440, 430));

        JLabel title = styledLabel("New Account", FONT_LG, Font.BOLD, TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JTextField idField   = styledTextField("User ID");
        JTextField nameField = styledTextField("Full Name");
        JPasswordField passField = styledPasswordField("Password");

        JLabel msg = styledLabel("", FONT_SM, Font.PLAIN, ACCENT_RED);
        msg.setAlignmentX(CENTER_ALIGNMENT);

        JButton btn = accentButton("Create Account", ACCENT_BLUE, () -> {
            String id   = idField.getText().trim();
            String name = nameField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            if (id.isEmpty() || name.isEmpty() || pass.isEmpty()) {
                msg.setForeground(ACCENT_RED); msg.setText("All fields are required."); return;
            }
            for (User u : users) {
                if (u.getId().equals(id)) {
                    msg.setForeground(ACCENT_RED); msg.setText("User ID already exists!"); return;
                }
            }
            users.add(new User(id, name, pass));
            msg.setForeground(ACCENT_GREEN); msg.setText("✓ Registered successfully!");
            idField.setText(""); nameField.setText(""); passField.setText("");
            new Timer().schedule(new TimerTask() {
                public void run() { SwingUtilities.invokeLater(() -> animateTransition("HOME", Dir.SLIDE_DOWN)); }
            }, 1000);
        });

        JButton back = ghostButton("← Back to Home", () -> animateTransition("HOME", Dir.SLIDE_DOWN));

        card.add(title);
        card.add(Box.createVerticalStrut(28));
        card.add(idField);   card.add(Box.createVerticalStrut(14));
        card.add(nameField); card.add(Box.createVerticalStrut(14));
        card.add(passField); card.add(Box.createVerticalStrut(24));
        card.add(btn);       card.add(Box.createVerticalStrut(10));
        card.add(msg);       card.add(Box.createVerticalStrut(10));
        card.add(back);

        center.add(card);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  USER LOGIN
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildUserLoginPanel() {
        JPanel root = new GradientPanel(BG_DARK, new Color(12, 18, 44));
        root.setLayout(new BorderLayout());
        root.add(buildTitleBar("User Login"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        JPanel card = roundedCard(BG_CARD, 22);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 52, 40, 52));
        card.setPreferredSize(new Dimension(420, 380));

        JLabel title = styledLabel("🔑  Sign In", FONT_LG, Font.BOLD, TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JTextField idField = styledTextField("User ID");
        JPasswordField passField = styledPasswordField("Password");

        JLabel msg = styledLabel("", FONT_SM, Font.PLAIN, ACCENT_RED);
        msg.setAlignmentX(CENTER_ALIGNMENT);

        JButton btn = accentButton("Login", ACCENT_PURPLE, () -> {
            String id   = idField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            for (User u : users) {
                if (u.getId().equals(id) && u.getPassword().equals(pass)) {
                    currentUser = u;
                    idField.setText(""); passField.setText("");
                    refreshUserDash();
                    animateTransition("USER_DASH", Dir.SLIDE_LEFT);
                    return;
                }
            }
            msg.setText("✗ Invalid credentials!");
            shakeComponent(card);
        });

        JButton back = ghostButton("← Back to Home", () -> animateTransition("HOME", Dir.SLIDE_DOWN));

        card.add(title);
        card.add(Box.createVerticalStrut(28));
        card.add(idField);   card.add(Box.createVerticalStrut(14));
        card.add(passField); card.add(Box.createVerticalStrut(24));
        card.add(btn);       card.add(Box.createVerticalStrut(10));
        card.add(msg);       card.add(Box.createVerticalStrut(10));
        card.add(back);

        center.add(card);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN LOGIN
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildAdminLoginPanel() {
        JPanel root = new GradientPanel(BG_DARK, new Color(12, 18, 44));
        root.setLayout(new BorderLayout());
        root.add(buildTitleBar("Admin Login"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        JPanel card = roundedCard(BG_CARD, 22);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 52, 40, 52));
        card.setPreferredSize(new Dimension(420, 380));

        JLabel title = styledLabel("🛡  Admin Portal", FONT_LG, Font.BOLD, TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JTextField idField = styledTextField("Admin ID");
        JPasswordField passField = styledPasswordField("Password");

        JLabel msg = styledLabel("", FONT_SM, Font.PLAIN, ACCENT_RED);
        msg.setAlignmentX(CENTER_ALIGNMENT);

        JButton btn = accentButton("Admin Login", ACCENT_GREEN, () -> {
            String id   = idField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            for (Admin a : admins) {
                if (a.getId().equals(id) && a.getPassword().equals(pass)) {
                    currentAdmin = a;
                    idField.setText(""); passField.setText("");
                    refreshAdminDash();
                    animateTransition("ADMIN_DASH", Dir.SLIDE_LEFT);
                    return;
                }
            }
            msg.setText("✗ Invalid admin credentials!");
            shakeComponent(card);
        });

        JButton back = ghostButton("← Back to Home", () -> animateTransition("HOME", Dir.SLIDE_DOWN));

        card.add(title);
        card.add(Box.createVerticalStrut(28));
        card.add(idField);   card.add(Box.createVerticalStrut(14));
        card.add(passField); card.add(Box.createVerticalStrut(24));
        card.add(btn);       card.add(Box.createVerticalStrut(10));
        card.add(msg);       card.add(Box.createVerticalStrut(10));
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
        topBar.setBorder(new EmptyBorder(18, 28, 10, 28));

        userNameLabel    = styledLabel("Welcome!", FONT_LG, Font.BOLD, TEXT_PRIMARY);
        userBalanceLabel = styledLabel("Balance: $0.00", FONT_MD, Font.PLAIN, ACCENT_GREEN);

        JPanel nameBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        nameBlock.setOpaque(false);
        nameBlock.add(userNameLabel);
        nameBlock.add(userBalanceLabel);

        JButton logout = dangerButton("Logout", () -> {
            currentUser = null;
            animateTransition("HOME", Dir.SLIDE_RIGHT);
        });
        topBar.add(nameBlock, BorderLayout.WEST);
        topBar.add(logout,    BorderLayout.EAST);

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COLOR); sep.setBackground(BORDER_COLOR);

        // Main content
        JPanel content = new JPanel(new GridLayout(1, 2, 18, 0));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(14, 28, 28, 28));

        // Left: action cards
        JPanel leftCol = new JPanel();
        leftCol.setOpaque(false);
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));

        userMsgLabel = styledLabel("", FONT_SM, Font.PLAIN, ACCENT_GREEN);
        userMsgLabel.setAlignmentX(LEFT_ALIGNMENT);
        leftCol.add(userMsgLabel);
        leftCol.add(Box.createVerticalStrut(10));

        // Deposit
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
        depCard.add(depField); depCard.add(Box.createVerticalStrut(10)); depCard.add(depBtn);

        // Withdraw
        JPanel wdCard = actionCard("💸  Withdraw", ACCENT_ORANGE);
        JTextField wdField = miniField("Amount");
        JButton wdBtn = accentButton("Withdraw", ACCENT_ORANGE, () -> {
            try {
                double amt = Double.parseDouble(wdField.getText().trim());
                if (amt <= 0) throw new NumberFormatException();
                if (!currentUser.getWallet().withdraw(amt))
                    flashMsg(userMsgLabel, "✗ Insufficient balance!", ACCENT_RED);
                else {
                    wdField.setText(""); refreshUserDash();
                    flashMsg(userMsgLabel, "✓ Withdrew $" + String.format("%.2f", amt), ACCENT_ORANGE);
                }
            } catch (NumberFormatException ex) {
                flashMsg(userMsgLabel, "✗ Enter a valid positive amount.", ACCENT_RED);
            }
        });
        wdCard.add(wdField); wdCard.add(Box.createVerticalStrut(10)); wdCard.add(wdBtn);

        // Transfer
        JPanel trCard = actionCard("🔄  Transfer", ACCENT_PURPLE);
        JTextField trIdField  = miniField("Receiver ID");
        JTextField trAmtField = miniField("Amount");
        JButton trBtn = accentButton("Transfer", ACCENT_PURPLE, () -> {
            String rid = trIdField.getText().trim();
            if (rid.equals(currentUser.getId())) {
                flashMsg(userMsgLabel, "✗ Cannot transfer to yourself!", ACCENT_RED); return;
            }
            User receiver = null;
            for (User u : users) { if (u.getId().equals(rid)) { receiver = u; break; } }
            if (receiver == null) { flashMsg(userMsgLabel, "✗ Receiver not found!", ACCENT_RED); return; }
            try {
                double amt = Double.parseDouble(trAmtField.getText().trim());
                if (amt <= 0) throw new NumberFormatException();
                if (currentUser.getWallet().transfer(receiver.getWallet(), amt, rid)) {
                    trIdField.setText(""); trAmtField.setText(""); refreshUserDash();
                    flashMsg(userMsgLabel, "✓ Transferred $" + String.format("%.2f", amt) + " → " + rid, ACCENT_PURPLE);
                } else {
                    flashMsg(userMsgLabel, "✗ Insufficient balance!", ACCENT_RED);
                }
            } catch (NumberFormatException ex) {
                flashMsg(userMsgLabel, "✗ Enter a valid positive amount.", ACCENT_RED);
            }
        });
        trCard.add(trIdField); trCard.add(Box.createVerticalStrut(8));
        trCard.add(trAmtField); trCard.add(Box.createVerticalStrut(10)); trCard.add(trBtn);

        leftCol.add(depCard); leftCol.add(Box.createVerticalStrut(14));
        leftCol.add(wdCard);  leftCol.add(Box.createVerticalStrut(14));
        leftCol.add(trCard);

        // Right: history
        JPanel rightCol = new JPanel(new BorderLayout());
        rightCol.setOpaque(false);

        JLabel txTitle = styledLabel("Transaction History", FONT_MD, Font.BOLD, TEXT_PRIMARY);
        txTitle.setBorder(new EmptyBorder(0, 0, 12, 0));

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

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(sep,     BorderLayout.NORTH);
        wrapper.add(content, BorderLayout.CENTER);

        root.add(topBar,  BorderLayout.NORTH);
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
            JLabel empty = styledLabel("No transactions yet", FONT_SM, Font.ITALIC, TEXT_MUTED);
            empty.setBorder(new EmptyBorder(24, 24, 24, 24));
            empty.setAlignmentX(CENTER_ALIGNMENT);
            userTxPanel.add(empty);
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd  HH:mm");
            for (int i = txs.size() - 1; i >= 0; i--) {
                Transaction t = txs.get(i);
                userTxPanel.add(txRow(t.getType(), t.getAmount(), sdf.format(t.getDate())));
            }
        }
        userTxPanel.revalidate();
        userTxPanel.repaint();
    }

    private JPanel txRow(String type, double amount, String date) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(BG_CARD);
        row.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
            new EmptyBorder(12, 16, 12, 16)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        Color c = type.startsWith("Deposit") ? ACCENT_GREEN
                : type.startsWith("Withdraw") ? ACCENT_RED
                : ACCENT_PURPLE;

        JLabel lType = styledLabel(type,   FONT_SM, Font.BOLD,  c);
        JLabel lDate = styledLabel(date,   FONT_XS, Font.PLAIN, TEXT_MUTED);
        JLabel lAmt  = styledLabel("$" + String.format("%.2f", amount), FONT_SM, Font.BOLD, c);

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(lType);
        left.add(lDate);

        row.add(left, BorderLayout.WEST);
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

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(18, 28, 10, 28));
        JLabel title = styledLabel("🛡  Admin Dashboard", FONT_LG, Font.BOLD, TEXT_PRIMARY);
        JButton logout = dangerButton("Logout", () -> {
            currentAdmin = null;
            animateTransition("HOME", Dir.SLIDE_RIGHT);
        });
        topBar.add(title,  BorderLayout.WEST);
        topBar.add(logout, BorderLayout.EAST);

        adminMsgLabel = styledLabel("", FONT_SM, Font.PLAIN, ACCENT_GREEN);
        adminMsgLabel.setBorder(new EmptyBorder(0, 28, 0, 28));

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        actionBar.setOpaque(false);
        actionBar.setBorder(new EmptyBorder(10, 18, 10, 18));

        JTextField delField = styledTextField("User ID to delete");
        delField.setPreferredSize(new Dimension(200, 42));

        JButton delBtn = accentButton("🗑  Delete User", ACCENT_RED, () -> {
            String id = delField.getText().trim();
            if (id.isEmpty()) { flashMsg(adminMsgLabel, "Enter a User ID.", ACCENT_RED); return; }
            boolean removed = currentAdmin.deleteUser(users, id);
            if (removed) {
                delField.setText(""); refreshAdminDash();
                flashMsg(adminMsgLabel, "✓ User " + id + " deleted.", ACCENT_GREEN);
            } else {
                flashMsg(adminMsgLabel, "✗ User not found.", ACCENT_RED);
            }
        });

        JTextField txUserField = styledTextField("User ID");
        txUserField.setPreferredSize(new Dimension(180, 42));

        JButton txBtn = accentButton("📋  View Transactions", ACCENT_BLUE, () -> {
            String id = txUserField.getText().trim();
            User found = null;
            for (User u : users) { if (u.getId().equals(id)) { found = u; break; } }
            if (found == null) { flashMsg(adminMsgLabel, "✗ User not found.", ACCENT_RED); return; }
            showUserTransactionsDialog(found);
        });

        actionBar.add(delField); actionBar.add(delBtn);
        actionBar.add(Box.createHorizontalStrut(20));
        actionBar.add(txUserField); actionBar.add(txBtn);

        adminTableContainer = new JPanel(new BorderLayout());
        adminTableContainer.setOpaque(false);
        adminTableContainer.setBorder(new EmptyBorder(4, 28, 28, 28));

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(topBar,        BorderLayout.NORTH);
        north.add(adminMsgLabel, BorderLayout.CENTER);
        north.add(actionBar,     BorderLayout.SOUTH);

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
        table.setFont(new Font("Segoe UI", Font.PLAIN, FONT_SM));
        table.setRowHeight(46);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(64, 156, 255, 55));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.getTableHeader().setBackground(BG_CARD2);
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, FONT_SM));
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader().setBorder(new MatteBorder(0, 0, 1, 0, BORDER_COLOR));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBackground(sel ? new Color(64, 156, 255, 55)
                                  : row % 2 == 0 ? BG_CARD : BG_CARD2);
                setForeground(TEXT_PRIMARY);
                setBorder(new EmptyBorder(0, 16, 0, 16));
                setFont(new Font("Segoe UI", Font.PLAIN, FONT_SM));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        scroll.getViewport().setBackground(BG_CARD);

        if (users.isEmpty()) {
            JLabel empty = styledLabel("No users registered.", FONT_MD, Font.ITALIC, TEXT_MUTED);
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
        dlg.setSize(540, 460);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(BG_DARK);
        dlg.setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(20, 24, 10, 24));
        header.add(styledLabel("📋  Transactions for " + u.getName(), FONT_MD, Font.BOLD, TEXT_PRIMARY), BorderLayout.WEST);
        header.add(styledLabel("Balance: $" + String.format("%.2f", u.getWallet().getBalance()), FONT_SM, Font.PLAIN, ACCENT_GREEN), BorderLayout.EAST);

        JPanel txList = new JPanel();
        txList.setLayout(new BoxLayout(txList, BoxLayout.Y_AXIS));
        txList.setBackground(BG_CARD);

        ArrayList<Transaction> txs = u.getWallet().getTransactions();
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy  HH:mm");
        if (txs.isEmpty()) {
            JLabel e = styledLabel("No transactions.", FONT_MD, Font.ITALIC, TEXT_MUTED);
            e.setBorder(new EmptyBorder(24, 24, 24, 24));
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

        JButton close = accentButton("Close", ACCENT_BLUE, dlg::dispose);
        JPanel foot = new JPanel(); foot.setOpaque(false);
        foot.setBorder(new EmptyBorder(10, 0, 16, 0));
        foot.add(close);

        dlg.add(header, BorderLayout.NORTH);
        dlg.add(scroll,  BorderLayout.CENTER);
        dlg.add(foot,   BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  TITLE BAR
    // ═══════════════════════════════════════════════════════════════════════════
    private final int[] dragOrigin = new int[2];

    private JPanel buildTitleBar(String subtitle) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(12, 18, 40));
        bar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
            new EmptyBorder(12, 20, 12, 20)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(styledLabel("💳 Digital Wallet", FONT_SM, Font.BOLD, TEXT_PRIMARY));
        if (subtitle != null) {
            left.add(styledLabel("›", FONT_SM, Font.PLAIN, TEXT_MUTED));
            left.add(styledLabel(subtitle, FONT_SM, Font.PLAIN, ACCENT_BLUE));
        }

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(windowBtn("─", new Color(255, 190, 50), () -> setState(ICONIFIED)));
        right.add(windowBtn("□", new Color(50, 200, 100), () ->
            setExtendedState(getExtendedState() == MAXIMIZED_BOTH ? NORMAL : MAXIMIZED_BOTH)));
        right.add(windowBtn("✕", new Color(255, 80, 80), () -> System.exit(0)));

        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        bar.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { dragOrigin[0] = e.getX(); dragOrigin[1] = e.getY(); }
        });
        bar.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                setLocation(getX() + e.getX() - dragOrigin[0], getY() + e.getY() - dragOrigin[1]);
            }
        });
        return bar;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  TRANSITION ENGINE
    // ═══════════════════════════════════════════════════════════════════════════
    enum Dir { FADE, SLIDE_LEFT, SLIDE_RIGHT, SLIDE_UP, SLIDE_DOWN }

    /**
     * Captures current panel as an image, switches to target, then animates
     * the captured screenshot sliding/fading out while the new panel slides in.
     */
    private void animateTransition(String target, Dir dir) {
        if (transitioning) return;
        transitioning = true;

        // Snapshot the current screen at actual current size
        int w = getContentPane().getWidth(), h = getContentPane().getHeight();
        if (w <= 0 || h <= 0) { transitioning = false; cardLayout.show(rootPanel, target); return; }
        BufferedImage snapshot = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        getContentPane().paint(snapshot.getGraphics());

        // Switch underlying card immediately
        cardLayout.show(rootPanel, target);
        rootPanel.revalidate();
        rootPanel.repaint();

        // Add overlay to the frame's layered pane (always sits above content pane).
        // Bounds: layered pane origin is the frame's top-left including insets.
        // We want to cover only the content pane area (below the title bar insets).
        Insets ins = getInsets();
        TransitionOverlay overlay = new TransitionOverlay(snapshot);
        overlay.setBounds(ins.left, ins.top, w, h);
        layered.add(overlay, JLayeredPane.POPUP_LAYER);

        final int STEPS = 28;
        final Timer t = new Timer();
        t.scheduleAtFixedRate(new TimerTask() {
            int step = 0;
            public void run() {
                step++;
                float progress = (float) step / STEPS;
                float ease = easeInCubic(progress);

                float alpha = 1f - ease;
                int ox = 0, oy = 0;
                switch (dir) {
                    case SLIDE_LEFT:  ox = (int)(-w * ease); break;
                    case SLIDE_RIGHT: ox = (int)( w * ease); break;
                    case SLIDE_UP:    oy = (int)(-h * ease); break;
                    case SLIDE_DOWN:  oy = (int)( h * ease); break;
                    case FADE: default: break;
                }

                final float fa = alpha; final int fox = ox, foy = oy;
                SwingUtilities.invokeLater(() -> overlay.setParams(fa, fox, foy));

                if (step >= STEPS) {
                    t.cancel();
                    SwingUtilities.invokeLater(() -> {
                        layered.remove(overlay);
                        layered.repaint();
                        transitioning = false;
                    });
                }
            }
        }, 0, 16);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  EASING FUNCTIONS
    // ═══════════════════════════════════════════════════════════════════════════
    private float easeOutCubic(float t) {
        float f = t - 1f;
        return f * f * f + 1f;
    }
    private float easeInCubic(float t) {
        return t * t * t;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SHAKE & FLASH
    // ═══════════════════════════════════════════════════════════════════════════
    private void shakeComponent(JComponent c) {
        Point origin = c.getLocation();
        int[] offsets = {-10, 10, -8, 8, -5, 5, -3, 3, 0};
        Timer t = new Timer();
        final int[] idx = {0};
        t.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    if (idx[0] < offsets.length)
                        c.setLocation(origin.x + offsets[idx[0]++], origin.y);
                    else { c.setLocation(origin); t.cancel(); }
                });
            }
        }, 0, 36);
    }

    private void flashMsg(JLabel lbl, String msg, Color color) {
        lbl.setForeground(color);
        lbl.setText(msg);
        new Timer().schedule(new TimerTask() {
            public void run() { SwingUtilities.invokeLater(() -> lbl.setText("")); }
        }, 3200);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WIDGET FACTORIES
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
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 12, getHeight() / 2 + 6);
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
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 12, getHeight() / 2 + 6);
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
        f.setFont(new Font("Segoe UI", Font.PLAIN, FONT_MD));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        f.setPreferredSize(new Dimension(300, 46));
        f.setBorder(new CompoundBorder(
            new LineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(6, 12, 6, 12)
        ));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(new CompoundBorder(new LineBorder(ACCENT_BLUE, 2, true), new EmptyBorder(5, 11, 5, 11)));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(new CompoundBorder(new LineBorder(BORDER_COLOR, 1, true), new EmptyBorder(6, 12, 6, 12)));
            }
        });
    }

    private JTextField miniField(String placeholder) {
        JTextField f = styledTextField(placeholder);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        f.setPreferredSize(new Dimension(220, 42));
        f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }

    private JButton accentButton(String text, Color color, Runnable action) {
        JButton b = new JButton(text) {
            boolean hov = false;
            float pressScale = 1f;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                public void mouseExited(MouseEvent e)  { hov = false; repaint(); }
                public void mousePressed(MouseEvent e) { pressScale = 0.96f; repaint(); }
                public void mouseReleased(MouseEvent e){ pressScale = 1f; repaint(); }
            });}
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int pw = (int)(getWidth() * pressScale);
                int ph = (int)(getHeight() * pressScale);
                int px = (getWidth() - pw) / 2;
                int py = (getHeight() - ph) / 2;
                Color base = hov ? color.brighter() : color;
                // Subtle glow when hovered
                if (hov) {
                    g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 40));
                    g2.fillRoundRect(px-4, py-4, pw+8, ph+8, 18, 18);
                }
                g2.setColor(base);
                g2.fillRoundRect(px, py, pw, ph, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, FONT_SM));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(170, 44));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.addActionListener(e -> action.run());
        return b;
    }

    private JButton ghostButton(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setForeground(TEXT_MUTED);
        b.setFont(new Font("Segoe UI", Font.PLAIN, FONT_SM));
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
        b.setPreferredSize(new Dimension(110, 38));
        b.setMaximumSize(new Dimension(110, 38));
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
                g2.fillOval(2, 2, getWidth()-4, getHeight()-4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(new Color(0, 0, 0, 160));
        b.setFont(new Font("Segoe UI", Font.BOLD, 9));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(18, 18));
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
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                // Left accent bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 16, 16);
                g2.dispose();
            }
            public boolean isOpaque() { return false; }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 20, 16, 16));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbl = styledLabel(title, FONT_MD, Font.BOLD, accent);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(lbl);
        card.add(Box.createVerticalStrut(10));
        return card;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  GRADIENT PANEL
    // ═══════════════════════════════════════════════════════════════════════════
    static class GradientPanel extends JPanel {
        private final Color c1, c2;
        GradientPanel(Color c1, Color c2) { this.c1 = c1; this.c2 = c2; setOpaque(false); }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  MAIN
    // ═══════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("ToolTip.background",  BG_CARD2);
            UIManager.put("ToolTip.foreground",  TEXT_PRIMARY);
            UIManager.put("ScrollBar.thumb",     new Color(55, 72, 120));
            UIManager.put("ScrollBar.track",     BG_CARD);
            UIManager.put("ScrollBar.width",     7);
        } catch (Exception ignored) {}
        // Enable anti-aliased text globally
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(WalletApp::new);
    }
    // ─── Named inner class for transition overlay ──────────────────────────────
    static class TransitionOverlay extends JPanel {
        private java.awt.image.BufferedImage snapshot;
        private float alpha = 1f;
        private int offsetX = 0, offsetY = 0;
        TransitionOverlay(java.awt.image.BufferedImage img) { snapshot = img; setOpaque(false); }
        void setParams(float a, int ox, int oy) { alpha = a; offsetX = ox; offsetY = oy; repaint(); }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
            g2.drawImage(snapshot, offsetX, offsetY, null);
            g2.dispose();
        }
    }

}