import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/ticketdb";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "1234"; // <-- change this

    public static Connection getConnection() throws SQLException {
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
    } catch (ClassNotFoundException e) {
        System.out.println("MySQL Driver not found: " + e.getMessage());
    }
    return DriverManager.getConnection(URL, DB_USER, DB_PASS);
}

    // Returns role ("admin"/"user") or null if invalid
    public String login(String username, String password) {
        if (username == null || password == null || username.isEmpty() || password.isEmpty())
            return null;
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT role FROM users WHERE username=? AND password=?");
            ps.setString(1, username.trim());
            ps.setString(2, password.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("role");
        } catch (SQLException e) {
            System.out.println("DB ERROR (login): " + e.getMessage());
        }
        return null;
    }

    // Returns 0=success, 1=username taken, 2=db error
    public int register(String username, String password) {
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password, role) VALUES (?, ?, 'user')");
            ps.setString(1, username.trim());
            ps.setString(2, password.trim());
            ps.executeUpdate();
            return 0;
        } catch (SQLException e) {
            System.out.println("Register error code: " + e.getErrorCode() + " — " + e.getMessage());
            if (e.getErrorCode() == 1062) return 1; // duplicate username
            return 2; // connection or other db error
        }
    }

    public boolean addEvent(String name, String type, int durationMinutes, double price, int totalSeats) {
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO events (name, type, duration_minutes, price, total_seats, available_seats) VALUES (?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, type);
            ps.setInt(3, durationMinutes);
            ps.setDouble(4, price);
            ps.setInt(5, totalSeats);
            ps.setInt(6, totalSeats);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int eventId = rs.getInt(1);
                for (int i = 1; i <= totalSeats; i++) {
                    PreparedStatement ps2 = conn.prepareStatement(
                        "INSERT INTO seats (event_id, seat_number, status) VALUES (?, ?, 'AVAILABLE')");
                    ps2.setInt(1, eventId);
                    ps2.setInt(2, i);
                    ps2.executeUpdate();
                }
            }
            return true;
        } catch (Exception e) {
            System.out.println("DB ERROR (addEvent): " + e.getMessage());
            return false;
        }
    }

    public boolean deleteEvent(int eventId) {
        try (Connection conn = getConnection()) {
            conn.prepareStatement("DELETE FROM seats WHERE event_id=" + eventId).executeUpdate();
            conn.prepareStatement("DELETE FROM events WHERE id=" + eventId).executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("DB ERROR (deleteEvent): " + e.getMessage());
            return false;
        }
    }

    public List<String[]> getAllEvents() {
        List<String[]> list = new ArrayList<>();
        try (Connection conn = getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT id, name, type, duration_minutes, price, total_seats, available_seats FROM events ORDER BY id DESC");
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("type"),
                    rs.getString("duration_minutes"),
                    rs.getString("price"),
                    rs.getString("total_seats"),
                    rs.getString("available_seats")
                });
            }
        } catch (Exception e) {
            System.out.println("DB ERROR (getAllEvents): " + e.getMessage());
        }
        return list;
    }

    public List<String[]> getSeatsForEvent(int eventId) {
        List<String[]> list = new ArrayList<>();
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id, seat_number, status, locked_by, booked_by FROM seats WHERE event_id=? ORDER BY seat_number");
            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("id"),
                    rs.getString("seat_number"),
                    rs.getString("status"),
                    rs.getString("locked_by"),
                    rs.getString("booked_by")
                });
            }
        } catch (Exception e) {
            System.out.println("DB ERROR (getSeatsForEvent): " + e.getMessage());
        }
        return list;
    }

    public boolean tryLock(int seatId, String username) {
        String sql = "UPDATE seats SET status='LOCKED', locked_by=?, locked_at=NOW() " +
                     "WHERE id=? AND (status='AVAILABLE' OR " +
                     "(status='LOCKED' AND locked_at < NOW() - INTERVAL 60 SECOND))";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, seatId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("DB ERROR (tryLock): " + e.getMessage());
            return false;
        }
    }

    public boolean confirmBooking(int seatId, int eventId, String username) {
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE seats SET status='BOOKED', booked_by=?, locked_by=NULL, locked_at=NULL WHERE id=? AND locked_by=?");
            ps.setString(1, username);
            ps.setInt(2, seatId);
            ps.setString(3, username);
            int updated = ps.executeUpdate();
            if (updated > 0) {
                conn.prepareStatement(
                    "UPDATE events SET available_seats = available_seats - 1 WHERE id=" + eventId)
                    .executeUpdate();
                return true;
            }
        } catch (Exception e) {
            System.out.println("DB ERROR (confirmBooking): " + e.getMessage());
        }
        return false;
    }

    public List<String[]> getAllUsers() {
        List<String[]> list = new ArrayList<>();
        try (Connection conn = getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT username, role, created_at FROM users ORDER BY created_at DESC");
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getString("created_at")
                });
            }
        } catch (Exception e) {
            System.out.println("DB ERROR (getAllUsers): " + e.getMessage());
        }
        return list;
    }
    public void releaseExpiredLocks() {
    try (Connection conn = getConnection()) {
        int updated = conn.prepareStatement(
            "UPDATE seats SET status='AVAILABLE', locked_by=NULL, locked_at=NULL " +
            "WHERE status='LOCKED' AND locked_at < NOW() - INTERVAL 60 SECOND"
        ).executeUpdate();
        System.out.println("Released " + updated + " expired locks.");
    } catch (Exception e) {
        System.out.println("DB ERROR (releaseExpiredLocks): " + e.getMessage());
    }
}
}
