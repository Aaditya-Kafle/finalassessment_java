package quizassessment.gui;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Color;
import java.awt.Cursor;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import quizassessment.db.DBConnection;
import quizassessment.util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Registration screen for new player accounts.
 * Validates input using the {@link quizassessment.util.ValidationUtil} class
 * and inserts new users into the database.
 * 
 * @author AK
 * @version 2.0
 */
public class RegisterScreen extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField firstNameField;
	private JTextField lastNameField;
	private JTextField emailField;
	private JPasswordField passwordField;
	private JPasswordField confirmField;
	private JComboBox<String> levelCombo;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					RegisterScreen frame = new RegisterScreen();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public RegisterScreen() {
		setTitle("FinalAssessment - Register");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1200, 750);
		setLocationRelativeTo(null);

		contentPane = new JPanel();
		contentPane.setBackground(new Color(245, 247, 250));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		JPanel cardPanel = new JPanel();
		cardPanel.setBackground(Color.WHITE);
		cardPanel.setBounds(380, 40, 440, 620);
		cardPanel.setLayout(null);
		contentPane.add(cardPanel);

		JLabel lblTitle = new JLabel("Create Account", SwingConstants.CENTER);
		lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
		lblTitle.setForeground(new Color(17, 24, 39));
		lblTitle.setBounds(0, 20, 440, 35);
		cardPanel.add(lblTitle);

		JLabel lblSubtitle = new JLabel("Join and start taking quizzes", SwingConstants.CENTER);
		lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblSubtitle.setForeground(new Color(107, 114, 128));
		lblSubtitle.setBounds(0, 55, 440, 20);
		cardPanel.add(lblSubtitle);

		int x = 50;
		int w = 340;
		int y = 95;

		// First Name
		JLabel lblFirst = new JLabel("First Name");
		lblFirst.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblFirst.setForeground(new Color(107, 114, 128));
		lblFirst.setBounds(x, y, w, 18);
		cardPanel.add(lblFirst);
		firstNameField = new JTextField();
		firstNameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		firstNameField.setBackground(new Color(249, 250, 251));
		firstNameField.setBounds(x, y + 20, w, 38);
		cardPanel.add(firstNameField);
		y += 68;

		// Last Name
		JLabel lblLast = new JLabel("Last Name");
		lblLast.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblLast.setForeground(new Color(107, 114, 128));
		lblLast.setBounds(x, y, w, 18);
		cardPanel.add(lblLast);
		lastNameField = new JTextField();
		lastNameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		lastNameField.setBackground(new Color(249, 250, 251));
		lastNameField.setBounds(x, y + 20, w, 38);
		cardPanel.add(lastNameField);
		y += 68;

		// Email
		JLabel lblEmail = new JLabel("Email");
		lblEmail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblEmail.setForeground(new Color(107, 114, 128));
		lblEmail.setBounds(x, y, w, 18);
		cardPanel.add(lblEmail);
		emailField = new JTextField();
		emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		emailField.setBackground(new Color(249, 250, 251));
		emailField.setBounds(x, y + 20, w, 38);
		cardPanel.add(emailField);
		y += 68;

		// Password
		JLabel lblPass = new JLabel("Password");
		lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblPass.setForeground(new Color(107, 114, 128));
		lblPass.setBounds(x, y, w, 18);
		cardPanel.add(lblPass);
		passwordField = new JPasswordField();
		passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		passwordField.setBackground(new Color(249, 250, 251));
		passwordField.setBounds(x, y + 20, w, 38);
		cardPanel.add(passwordField);
		y += 68;

		// Confirm Password
		JLabel lblConfirm = new JLabel("Confirm Password");
		lblConfirm.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblConfirm.setForeground(new Color(107, 114, 128));
		lblConfirm.setBounds(x, y, w, 18);
		cardPanel.add(lblConfirm);
		confirmField = new JPasswordField();
		confirmField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		confirmField.setBackground(new Color(249, 250, 251));
		confirmField.setBounds(x, y + 20, w, 38);
		cardPanel.add(confirmField);
		y += 68;

		// Level
		JLabel lblLevel = new JLabel("Difficulty Level");
		lblLevel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblLevel.setForeground(new Color(107, 114, 128));
		lblLevel.setBounds(x, y, w, 18);
		cardPanel.add(lblLevel);
		levelCombo = new JComboBox<>(new String[]{"Beginner", "Intermediate", "Advanced"});
		levelCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		levelCombo.setBounds(x, y + 20, w, 38);
		cardPanel.add(levelCombo);
		y += 68;

		// Buttons
		JButton btnRegister = new JButton("REGISTER");
		btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 13));
		btnRegister.setBackground(new Color(37, 99, 235));
		btnRegister.setForeground(Color.WHITE);
		btnRegister.setFocusPainted(false);
		btnRegister.setBorderPainted(false);
		btnRegister.setOpaque(true);
		btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnRegister.setBounds(x, y, 160, 42);
		cardPanel.add(btnRegister);

		JButton btnBack = new JButton("BACK TO LOGIN");
		btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
		btnBack.setBackground(new Color(229, 231, 235));
		btnBack.setForeground(new Color(17, 24, 39));
		btnBack.setFocusPainted(false);
		btnBack.setBorderPainted(false);
		btnBack.setOpaque(true);
		btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnBack.setBounds(x + 180, y, 160, 42);
		cardPanel.add(btnBack);

		btnRegister.addActionListener(e -> performRegister());
		btnBack.addActionListener(e -> { dispose(); new LoginScreen();});
		setVisible(true);
	}

	private void performRegister() {
		String firstName = firstNameField.getText().trim();
		String lastName = lastNameField.getText().trim();
		String email = emailField.getText().trim();
		String password = new String(passwordField.getPassword());
		String confirm = new String(confirmField.getPassword());
		String level = (String) levelCombo.getSelectedItem();

		if (!ValidationUtil.isValidName(firstName)) { showError(ValidationUtil.getNameErrorMessage()); return; }
		if (!ValidationUtil.isValidName(lastName)) { showError(ValidationUtil.getNameErrorMessage()); return; }
		if (!ValidationUtil.isValidEmail(email)) { showError(ValidationUtil.getEmailErrorMessage()); return; }
		if (!ValidationUtil.isValidPassword(password)) { showError(ValidationUtil.getPasswordErrorMessage()); return; }
		if (!password.equals(confirm)) { showError("Passwords do not match."); return; }

		try (Connection conn = DBConnection.getConnection()) {
			PreparedStatement check = conn.prepareStatement("SELECT * FROM Users WHERE email = ?");
			check.setString(1, email);
			if (check.executeQuery().next()) { showError("Email already registered."); return; }

			// Insert into Users table and get the generated userID
			PreparedStatement ps = conn.prepareStatement(
				"INSERT INTO Users (firstName, lastName, email, password, role, level) VALUES (?, ?, ?, ?, 'Player', ?)",
				PreparedStatement.RETURN_GENERATED_KEYS);
			ps.setString(1, firstName); ps.setString(2, lastName); ps.setString(3, email);
			ps.setString(4, password); ps.setString(5, level);
			ps.executeUpdate();

			// Get the auto-generated userID
			ResultSet generatedKeys = ps.getGeneratedKeys();
			if (generatedKeys.next()) {
				int newUserID = generatedKeys.getInt(1);

				// Insert into Competitors table
				PreparedStatement compPs = conn.prepareStatement(
					"INSERT INTO Competitors (competitorID, firstName, lastName, email, level, overallScore, roundsPlayed) VALUES (?, ?, ?, ?, ?, 0.0, 0)");
				compPs.setInt(1, newUserID);
				compPs.setString(2, firstName);
				compPs.setString(3, lastName);
				compPs.setString(4, email);
				compPs.setString(5, level);
				compPs.executeUpdate();

				// Insert initial CompetitorScores row for the player's registered level
				PreparedStatement scorePs = conn.prepareStatement(
					"INSERT INTO CompetitorScores (competitorID, level, roundsPlayed) VALUES (?, ?, 0)");
				scorePs.setInt(1, newUserID);
				scorePs.setString(2, level);
				scorePs.executeUpdate();
			}

			JOptionPane.showMessageDialog(this, "Registration successful! Please login.");
			dispose();
			new LoginScreen();
		} catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
	}

	private void showError(String msg) {
		JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
	}
}