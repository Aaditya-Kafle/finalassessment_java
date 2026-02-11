package quizassessment;

import quizassessment.gui.LoginScreen;
import javax.swing.*;

/**
 * Main entry point for the Quiz Assessment Application.
 * Launches the GUI directly.
 * 
 * For console-based competitor lookup, run ConsoleManager class instead.
 * 
 * @author AK
 * @version 1.0
 */
public class Main {
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new LoginScreen();
        });
    }
}
