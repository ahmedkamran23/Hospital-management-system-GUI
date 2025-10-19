import javax.swing.*;

public class MainProgram {
    public static void main(String[] args) {
        // Initialize the file system first
        FileManager.initializeFiles();

        // Initialize the hospital system singleton
        HospitalSystem.getInstance();

        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Start with the login screen
        SwingUtilities.invokeLater(() -> {
            LoginGUI loginGUI = new LoginGUI();
            loginGUI.setVisible(true);
        });
    }
}