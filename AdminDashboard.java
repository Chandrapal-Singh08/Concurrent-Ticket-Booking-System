import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private DatabaseManager db;
    private String adminUser;
    private JTable eventsTable;
    private DefaultTableModel eventsModel;
    private JTable usersTable;
    private DefaultTableModel usersModel;

    public AdminDashboard(DatabaseManager db, String adminUser) {
        this.db = db;
        this.adminUser = adminUser;
        setTitle("Ticket Geu — Admin Dashboard");
        setSize(900, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_CARD);
        bar.setBorder(new EmptyBorder(14, 24, 14, 24));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setBackground(UITheme.BG_CARD);
        JLabel logo = UITheme.label(" Ticket Geu", UITheme.FONT_HEADING, UITheme.ACCENT);
        JLabel badge = UITheme.label("  ADMIN", UITheme.FONT_SMALL, UITheme.ACCENT2);
        left.add(logo);
        left.add(badge);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setBackground(UITheme.BG_CARD);
        right.add(UITheme.label("👤 " + adminUser, UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        JButton logout = UITheme.ghostButton("Logout");
        logout.addActionListener(e -> { dispose(); new LoginRegisterUI(db); });
        right.add(logout);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(UITheme.BG_DARK);
        tabs.setForeground(UITheme.TEXT_PRIMARY);
        tabs.setFont(UITheme.FONT_BUTTON);
        tabs.addTab(" Events", buildEventsTab());
        tabs.addTab(" Users", buildUsersTab());
        return tabs;
    }

    // ─── Events Tab ───────────────────────────────────────────────
    private JPanel buildEventsTab() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(new EmptyBorder(16, 20, 16, 20));

        // Top action bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionBar.setBackground(UITheme.BG_DARK);
        JButton addBtn = UITheme.primaryButton(" Create Event");
        JButton delBtn = UITheme.dangerButton(" Delete Selected");
        JButton refreshBtn = UITheme.ghostButton("↻ Refresh");
        addBtn.addActionListener(e -> showCreateEventDialog());
        delBtn.addActionListener(e -> deleteSelectedEvent());
        refreshBtn.addActionListener(e -> refreshEvents());
        actionBar.add(addBtn);
        actionBar.add(delBtn);
        actionBar.add(refreshBtn);

        // Table
        String[] cols = {"ID", "Event Name", "Type", "Duration", "Price (₹)", "Total Seats", "Available"};
        eventsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        eventsTable = styledTable(eventsModel);
        eventsTable.getColumnModel().getColumn(0).setMaxWidth(40);
        eventsTable.getColumnModel().getColumn(3).setPreferredWidth(100);

        p.add(actionBar, BorderLayout.NORTH);
        p.add(UITheme.styledScroll(eventsTable), BorderLayout.CENTER);
        refreshEvents();
        return p;
    }

    private void refreshEvents() {
        eventsModel.setRowCount(0);
        for (String[] row : db.getAllEvents()) {
            eventsModel.addRow(new Object[]{
                row[0], row[1], row[2],
                row[3] + " min", "₹" + row[4], row[5], row[6]
            });
        }
    }

    private void showCreateEventDialog() {
        JDialog dlg = new JDialog(this, "Create New Event", true);
        dlg.setSize(420, 460);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(UITheme.BG_DARK);
        dlg.setLayout(new BorderLayout());

        JPanel form = UITheme.card();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = UITheme.label("New Event", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JTextField nameF = UITheme.styledField(20); nameF.setAlignmentX(LEFT_ALIGNMENT); nameF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        String[] types = {"Concert", "Sports", "Theater", "Conference", "Comedy", "Festival", "Other"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        styleCombo(typeBox);
        typeBox.setAlignmentX(LEFT_ALIGNMENT); typeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JTextField durationF = UITheme.styledField(10); durationF.setAlignmentX(LEFT_ALIGNMENT); durationF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JTextField priceF = UITheme.styledField(10); priceF.setAlignmentX(LEFT_ALIGNMENT); priceF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JTextField seatsF = UITheme.styledField(10); seatsF.setAlignmentX(LEFT_ALIGNMENT); seatsF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel status = UITheme.label("", UITheme.FONT_SMALL, UITheme.DANGER);
        status.setAlignmentX(LEFT_ALIGNMENT);

        JButton save = UITheme.primaryButton("Create Event");
        save.setAlignmentX(LEFT_ALIGNMENT); save.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        save.addActionListener(e -> {
            try {
                String name = nameF.getText().trim();
                String type = (String) typeBox.getSelectedItem();
                int dur = Integer.parseInt(durationF.getText().trim());
                double price = Double.parseDouble(priceF.getText().trim());
                int seats = Integer.parseInt(seatsF.getText().trim());
                if (name.isEmpty()) { status.setText("Event name required."); return; }
                if (seats < 1 || seats > 500) { status.setText("Seats must be 1–500."); return; }
                if (db.addEvent(name, type, dur, price, seats)) {
                    refreshEvents();
                    dlg.dispose();
                } else {
                    status.setText("Failed to create event.");
                }
            } catch (NumberFormatException ex) {
                status.setText("Enter valid numbers for duration, price, seats.");
            }
        });

        form.add(title); form.add(Box.createVerticalStrut(16));
        addFormRow(form, "Event Name", nameF);
        addFormRow(form, "Event Type", typeBox);
        addFormRow(form, "Duration (minutes)", durationF);
        addFormRow(form, "Price per Seat (₹)", priceF);
        addFormRow(form, "Total Seats", seatsF);
        form.add(Box.createVerticalStrut(4));
        form.add(status);
        form.add(Box.createVerticalStrut(14));
        form.add(save);

        dlg.add(new JScrollPane(form), BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private void addFormRow(JPanel panel, String labelText, JComponent field) {
        JLabel lbl = UITheme.label(labelText, UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(4));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    private void deleteSelectedEvent() {
        int row = eventsTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an event to delete."); return; }
        int id = Integer.parseInt(eventsModel.getValueAt(row, 0).toString());
        String name = eventsModel.getValueAt(row, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete event \"" + name + "\" and all its seats?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (db.deleteEvent(id)) refreshEvents();
        }
    }

    // ─── Users Tab ────────────────────────────────────────────────
    private JPanel buildUsersTab() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionBar.setBackground(UITheme.BG_DARK);
        JButton refreshBtn = UITheme.ghostButton("↻ Refresh");
        refreshBtn.addActionListener(e -> refreshUsers());
        actionBar.add(refreshBtn);

        String[] cols = {"Username", "Role", "Registered At"};
        usersModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        usersTable = styledTable(usersModel);

        p.add(actionBar, BorderLayout.NORTH);
        p.add(UITheme.styledScroll(usersTable), BorderLayout.CENTER);
        refreshUsers();
        return p;
    }

    private void refreshUsers() {
        usersModel.setRowCount(0);
        for (String[] row : db.getAllUsers()) {
            usersModel.addRow(new Object[]{row[0], row[1].toUpperCase(), row[2]});
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────
    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(UITheme.BG_CARD);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setFont(UITheme.FONT_BODY);
        table.setGridColor(UITheme.BORDER);
        table.setRowHeight(32);
        table.setSelectionBackground(UITheme.BG_INPUT);
        table.setSelectionForeground(UITheme.ACCENT);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        JTableHeader header = table.getTableHeader();
        header.setBackground(UITheme.BG_INPUT);
        header.setForeground(UITheme.TEXT_MUTED);
        header.setFont(UITheme.FONT_SMALL);
        header.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        return table;
    }

    private void styleCombo(JComboBox<?> box) {
        box.setBackground(UITheme.BG_INPUT);
        box.setForeground(UITheme.TEXT_PRIMARY);
        box.setFont(UITheme.FONT_BODY);
    }
}
