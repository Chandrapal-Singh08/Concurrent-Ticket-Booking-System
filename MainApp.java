import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        // Use system look where possible, fallback to cross-platform
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            DatabaseManager db = new DatabaseManager();
            new LoginRegisterUI(db);
        });
    }
}
