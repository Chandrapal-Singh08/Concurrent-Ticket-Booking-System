import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class UserDashboard extends JFrame {
    private DatabaseManager db;
    private String username;
    private JTable eventsTable;
    private DefaultTableModel eventsModel;

    public UserDashboard(DatabaseManager db, String username) {
        this.db = db;
        this.username = username;

        setTitle("Ticket Geu — Welcome, " + username);
        setSize(860, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);

        // Auto-refresh every 15 seconds: release expired locks + refresh seat grid
        javax.swing.Timer autoRefresh = new javax.swing.Timer(15000, e -> {
            db.releaseExpiredLocks();
            if (eventsTable.getSelectedRow() >= 0) {
                loadSeatsForSelected();
            }
        });
        autoRefresh.start();

        setVisible(true);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_CARD);
        bar.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel logo = UITheme.label(" Ticket Geu", UITheme.FONT_HEADING, UITheme.ACCENT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setBackground(UITheme.BG_CARD);
        right.add(UITheme.label("👤 " + username, UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        JButton logout = UITheme.ghostButton("Logout");
        logout.addActionListener(e -> { dispose(); new LoginRegisterUI(db); });
        right.add(logout);

        bar.add(logo, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JSplitPane buildContent() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildEventsPanel(), buildSeatPanel());
        split.setDividerLocation(480);
        split.setBackground(UITheme.BG_DARK);
        split.setBorder(null);
        split.setDividerSize(6);
        return split;
    }

    private JPanel buildEventsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(new EmptyBorder(16, 20, 16, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_DARK);
        header.add(UITheme.label("Available Events", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
        JButton refresh = UITheme.ghostButton("↻");
        refresh.addActionListener(e -> refreshEvents());
        header.add(refresh, BorderLayout.EAST);

        String[] cols = {"ID", "Name", "Type", "Duration", "Price", "Seats"};
        eventsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        eventsTable = styledTable(eventsModel);
        eventsTable.getColumnModel().getColumn(0).setMaxWidth(35);
        eventsTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        eventsTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        eventsTable.getColumnModel().getColumn(4).setPreferredWidth(70);
        eventsTable.getColumnModel().getColumn(5).setPreferredWidth(55);

        eventsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSeatsForSelected();
        });

        p.add(header, BorderLayout.NORTH);
        p.add(UITheme.styledScroll(eventsTable), BorderLayout.CENTER);

        JLabel hint = UITheme.label("← Select an event to view & book seats", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        p.add(hint, BorderLayout.SOUTH);

        refreshEvents();
        return p;
    }

    private void refreshEvents() {
        eventsModel.setRowCount(0);
        for (String[] row : db.getAllEvents()) {
            eventsModel.addRow(new Object[]{
                row[0], row[1], row[2],
                row[3] + " min", "₹" + row[4], row[6] + "/" + row[5]
            });
        }
    }

    private JPanel seatContainer;
    private JPanel buildSeatPanel() {
        seatContainer = new JPanel(new BorderLayout());
        seatContainer.setBackground(UITheme.BG_DARK);
        seatContainer.setBorder(new EmptyBorder(16, 10, 16, 20));

        JLabel placeholder = UITheme.label("Select an event to view seats", UITheme.FONT_BODY, UITheme.TEXT_MUTED);
        placeholder.setHorizontalAlignment(JLabel.CENTER);
        seatContainer.add(placeholder, BorderLayout.CENTER);
        return seatContainer;
    }

    private void loadSeatsForSelected() {
        int row = eventsTable.getSelectedRow();
        if (row < 0) return;
        int eventId = Integer.parseInt(eventsModel.getValueAt(row, 0).toString());
        String eventName = eventsModel.getValueAt(row, 1).toString();
        String price = eventsModel.getValueAt(row, 4).toString();
        String type = eventsModel.getValueAt(row, 2).toString();
        String duration = eventsModel.getValueAt(row, 3).toString();

        seatContainer.removeAll();
        seatContainer.setLayout(new BorderLayout(0, 10));

        // Event info card
        JPanel info = UITheme.card();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(UITheme.label(eventName, UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY));
        info.add(Box.createVerticalStrut(4));
        JPanel tags = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tags.setBackground(UITheme.BG_CARD);
        tags.add(tag(type, UITheme.ACCENT));
        tags.add(tag(duration, UITheme.TEXT_MUTED));
        tags.add(tag(price + "/seat", UITheme.ACCENT2));
        info.add(tags);
        seatContainer.add(info, BorderLayout.NORTH);

        // Seat grid
        List<String[]> seats = db.getSeatsForEvent(eventId);
        int cols = Math.min(5, seats.size());
        int rows = (int) Math.ceil((double) seats.size() / cols);
        JPanel grid = new JPanel(new GridLayout(rows, cols, 8, 8));
        grid.setBackground(UITheme.BG_DARK);
        grid.setBorder(new EmptyBorder(8, 0, 8, 0));

        for (String[] seat : seats) {
            int seatId = Integer.parseInt(seat[0]);
            int seatNum = Integer.parseInt(seat[1]);
            String status = seat[2];
            String lockedBy = seat[3];
            String bookedBy = seat[4];

            JButton btn = new JButton("S" + seatNum);
            btn.setFont(UITheme.FONT_SMALL);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setPreferredSize(new Dimension(60, 48));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            if ("BOOKED".equals(status)) {
                btn.setBackground(UITheme.DANGER);
                btn.setForeground(Color.WHITE);
                btn.setToolTipText("Booked by: " + bookedBy);
                btn.setEnabled(false);
            } else if ("LOCKED".equals(status) && !username.equals(lockedBy)) {
                btn.setBackground(UITheme.WARNING);
                btn.setForeground(UITheme.BG_DARK);
                btn.setToolTipText("Locked by another user");
                btn.setEnabled(false);
            } else if ("LOCKED".equals(status) && username.equals(lockedBy)) {
                btn.setBackground(UITheme.ACCENT);
                btn.setForeground(UITheme.BG_DARK);
                btn.setText("S" + seatNum + "✓");
                btn.setToolTipText("Locked by you — click to confirm booking");
                btn.addActionListener(e -> confirmBooking(seatId, eventId, seatNum, price, eventName));
            } else {
                btn.setBackground(UITheme.SUCCESS);
                btn.setForeground(UITheme.BG_DARK);
                btn.setToolTipText("Available — click to lock");
                btn.addActionListener(e -> lockSeat(btn, seatId, eventId, seatNum, price, eventName));
            }
            grid.add(btn);
        }

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        legend.setBackground(UITheme.BG_DARK);
        legend.add(legendDot(UITheme.SUCCESS, "Available"));
        legend.add(legendDot(UITheme.ACCENT, "Your Lock"));
        legend.add(legendDot(UITheme.WARNING, "Locked"));
        legend.add(legendDot(UITheme.DANGER, "Booked"));

        JScrollPane scroll = UITheme.styledScroll(grid);
        seatContainer.add(scroll, BorderLayout.CENTER);
        seatContainer.add(legend, BorderLayout.SOUTH);
        seatContainer.revalidate();
        seatContainer.repaint();
    }

    private void lockSeat(JButton btn, int seatId, int eventId, int seatNum, String price, String eventName) {
        if (db.tryLock(seatId, username)) {
            btn.setBackground(UITheme.ACCENT);
            btn.setForeground(UITheme.BG_DARK);
            btn.setText("S" + seatNum + "✓");
            btn.setToolTipText("Locked by you — click to confirm booking");
            btn.removeActionListener(btn.getActionListeners()[0]);
            btn.addActionListener(e2 -> confirmBooking(seatId, eventId, seatNum, price, eventName));

            new Thread(() -> {
                try { Thread.sleep(60000); } catch (Exception ex) {}
                SwingUtilities.invokeLater(() -> {
                    db.releaseExpiredLocks();
                    loadSeatsForSelected();
                });
            }).start();

            JOptionPane.showMessageDialog(this,
                "Seat S" + seatNum + " locked for 60 seconds!\nClick it again to confirm your booking.",
                "Seat Locked", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Seat is no longer available.", "Unavailable", JOptionPane.WARNING_MESSAGE);
            loadSeatsForSelected();
        }
    }

    private void confirmBooking(int seatId, int eventId, int seatNum, String price, String eventName) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Confirm booking for:\n\nEvent: " + eventName + "\nSeat: S" + seatNum + "\nPrice: " + price,
            "Confirm Booking", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (db.confirmBooking(seatId, eventId, username)) {
                JOptionPane.showMessageDialog(this,
                    " Booking confirmed!\nEvent: " + eventName + "\nSeat: S" + seatNum,
                    "Booking Successful", JOptionPane.INFORMATION_MESSAGE);
                loadSeatsForSelected();
                refreshEvents();
            } else {
                JOptionPane.showMessageDialog(this, "Booking failed. Seat may have expired.", "Error", JOptionPane.ERROR_MESSAGE);
                loadSeatsForSelected();
            }
        }
    }

    private JLabel legendDot(Color color, String text) {
        JPanel dot = new JPanel();
        dot.setBackground(color);
        dot.setPreferredSize(new Dimension(12, 12));
        JLabel lbl = new JLabel("  " + text);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_MUTED);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        row.setBackground(UITheme.BG_DARK);
        row.add(dot);
        row.add(lbl);
        row.setPreferredSize(new Dimension(100, 20));
        return new JLabel() {{ setLayout(new BorderLayout()); add(row); }};
    }

    private JLabel tag(String text, Color color) {
        JLabel l = new JLabel(" " + text + " ");
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(color);
        l.setBorder(BorderFactory.createLineBorder(color, 1));
        l.setOpaque(false);
        return l;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(UITheme.BG_CARD);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setFont(UITheme.FONT_BODY);
        table.setGridColor(UITheme.BORDER);
        table.setRowHeight(30);
        table.setSelectionBackground(UITheme.BG_INPUT);
        table.setSelectionForeground(UITheme.ACCENT);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        JTableHeader header = table.getTableHeader();
        header.setBackground(UITheme.BG_INPUT);
        header.setForeground(UITheme.TEXT_MUTED);
        header.setFont(UITheme.FONT_SMALL);
        return table;
    }
}