import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

public class LoginRegisterUI extends JFrame {
    private DatabaseManager db;
    private JTextField userField;
    private JPasswordField passField;
    private JLabel statusLabel;
    private JPanel loginPanel, registerPanel;
    private boolean showingLogin = true;

    // Register fields
    private JTextField regUserField;
    private JPasswordField regPassField;
    private JPasswordField regConfirmField;

    public LoginRegisterUI(DatabaseManager db) {
        this.db = db;
        UITheme.applyGlobal();
        setTitle("Ticket GEU — Sign In");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setSize(420, 580);
        setLocationRelativeTo(null);

        // Background image panel with dark overlay
        JPanel bg = new JPanel(new BorderLayout()) {
            java.awt.image.BufferedImage img;
            { try { img = javax.imageio.ImageIO.read(new java.io.File("bg.jpg")); } catch (Exception ignored) {} }
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (img != null) g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                g.setColor(new Color(0, 0, 0, 155));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        setContentPane(bg);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new CardLayout());
        content.setOpaque(false);
        loginPanel = buildLoginPanel();
        registerPanel = buildRegisterPanel();
        content.add(loginPanel, "login");
        content.add(registerPanel, "register");
        add(content, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(40, 0, 10, 0));

        JLabel logo = new JLabel(" Ticket GEU", JLabel.CENTER);
        logo.setFont(UITheme.FONT_TITLE);
        logo.setForeground(UITheme.ACCENT);
        logo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Concurrent Seat Booking System", JLabel.CENTER);
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        p.add(logo);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(24));

        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.BORDER);
        p.add(sep);
        return p;
    }

    private JPanel buildLoginPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(false);

        JPanel card = UITheme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(340, 320));

        JLabel title = UITheme.label("Welcome Back", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = UITheme.label("Sign in to your account", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        userField = UITheme.styledField(20);
        userField.setAlignmentX(LEFT_ALIGNMENT);
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        passField = UITheme.styledPassword(20);
        passField.setAlignmentX(LEFT_ALIGNMENT);
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        statusLabel = UITheme.label("", UITheme.FONT_SMALL, UITheme.DANGER);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);

        JButton loginBtn = UITheme.primaryButton("Sign In");
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.addActionListener(e -> doLogin());

        passField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin(); }
        });

        JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        switchRow.setBackground(UITheme.BG_CARD);
        switchRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel switchLabel = UITheme.label("Don't have an account? ", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JButton switchBtn = new JButton("Register");
        switchBtn.setFont(UITheme.FONT_SMALL);
        switchBtn.setForeground(UITheme.ACCENT);
        switchBtn.setBorderPainted(false);
        switchBtn.setContentAreaFilled(false);
        switchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        switchBtn.addActionListener(e -> switchToRegister());
        switchRow.add(switchLabel);
        switchRow.add(switchBtn);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));
        card.add(UITheme.label("Username", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        card.add(Box.createVerticalStrut(4));
        card.add(userField);
        card.add(Box.createVerticalStrut(14));
        card.add(UITheme.label("Password", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        card.add(Box.createVerticalStrut(4));
        card.add(passField);
        card.add(Box.createVerticalStrut(8));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(16));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(14));
        card.add(switchRow);

        outer.add(card);
        return outer;
    }

    private JPanel buildRegisterPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(false);

        JPanel card = UITheme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(340, 360));

        JLabel title = UITheme.label("Create Account", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = UITheme.label("Register as a new user", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        regUserField = UITheme.styledField(20);
        regUserField.setAlignmentX(LEFT_ALIGNMENT);
        regUserField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        regPassField = UITheme.styledPassword(20);
        regPassField.setAlignmentX(LEFT_ALIGNMENT);
        regPassField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        regConfirmField = UITheme.styledPassword(20);
        regConfirmField.setAlignmentX(LEFT_ALIGNMENT);
        regConfirmField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel regStatus = UITheme.label("", UITheme.FONT_SMALL, UITheme.DANGER);
        regStatus.setAlignmentX(LEFT_ALIGNMENT);

        JButton regBtn = UITheme.primaryButton("Create Account");
        regBtn.setAlignmentX(LEFT_ALIGNMENT);
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        regBtn.addActionListener(e -> {
            String u = regUserField.getText().trim();
            String p = new String(regPassField.getPassword()).trim();
            String c = new String(regConfirmField.getPassword()).trim();

            if (u.isEmpty() || p.isEmpty()) {
                regStatus.setForeground(UITheme.DANGER);
                regStatus.setText("All fields required.");
                return;
            }
            if (!p.equals(c)) {
                regStatus.setForeground(UITheme.DANGER);
                regStatus.setText("Passwords do not match.");
                return;
            }
            if (p.length() < 4) {
                regStatus.setForeground(UITheme.DANGER);
                regStatus.setText("Password must be 4+ characters.");
                return;
            }

            int result = db.register(u, p);
            if (result == 0) {
                regStatus.setForeground(UITheme.SUCCESS);
                regStatus.setText("Registered! Please sign in.");
                regUserField.setText("");
                regPassField.setText("");
                regConfirmField.setText("");
                switchToLogin();
            } else if (result == 1) {
                regStatus.setForeground(UITheme.DANGER);
                regStatus.setText("Username already taken.");
            } else {
                regStatus.setForeground(UITheme.DANGER);
                regStatus.setText("DB error — check console output.");
            }
        });

        JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        switchRow.setBackground(UITheme.BG_CARD);
        switchRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel switchLabel = UITheme.label("Already have an account? ", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JButton switchBtn = new JButton("Sign In");
        switchBtn.setFont(UITheme.FONT_SMALL);
        switchBtn.setForeground(UITheme.ACCENT);
        switchBtn.setBorderPainted(false);
        switchBtn.setContentAreaFilled(false);
        switchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        switchBtn.addActionListener(e -> switchToLogin());
        switchRow.add(switchLabel);
        switchRow.add(switchBtn);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));
        card.add(UITheme.label("Username", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        card.add(Box.createVerticalStrut(4));
        card.add(regUserField);
        card.add(Box.createVerticalStrut(12));
        card.add(UITheme.label("Password", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        card.add(Box.createVerticalStrut(4));
        card.add(regPassField);
        card.add(Box.createVerticalStrut(12));
        card.add(UITheme.label("Confirm Password", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        card.add(Box.createVerticalStrut(4));
        card.add(regConfirmField);
        card.add(Box.createVerticalStrut(8));
        card.add(regStatus);
        card.add(Box.createVerticalStrut(14));
        card.add(regBtn);
        card.add(Box.createVerticalStrut(14));
        card.add(switchRow);

        outer.add(card);
        return outer;
    }

    private void doLogin() {
        String u = userField.getText().trim();
        String p = new String(passField.getPassword()).trim();
        String role = db.login(u, p);
        if (role != null) {
            dispose();
            if ("admin".equals(role)) {
                new AdminDashboard(db, u);
            } else {
                new UserDashboard(db, u);
            }
        } else {
            statusLabel.setText("Invalid username or password.");
        }
    }

    private void switchToRegister() {
        showingLogin = false;
        setTitle("Ticket GEU — Create Account");
        CardLayout cl = (CardLayout) loginPanel.getParent().getLayout();
        cl.show(loginPanel.getParent(), "register");
    }

    private void switchToLogin() {
        showingLogin = true;
        setTitle("Ticket GEU — Sign In");
        CardLayout cl = (CardLayout) loginPanel.getParent().getLayout();
        cl.show(loginPanel.getParent(), "login");
    }
}
