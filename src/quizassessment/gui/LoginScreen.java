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
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import quizassessment.db.DBConnection;
import quizassessment.model.User;
import quizassessment.model.AKCompetitor;
import quizassessment.util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Login screen for the FinalAssessment application.
 * Provides email and password fields for user authentication.
 * Routes to {@link AdminScreen} or {@link PlayerScreen} based on user role.
 * 
 * @author AK
 * @version 2.0
 */
public class LoginScreen extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField emailField;
	private JPasswordField passwordField;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					LoginScreen frame = new LoginScreen();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public LoginScreen() {
		setTitle("FinalAssessment - Login");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1200, 700);
		setLocationRelativeTo(null);

		contentPane = new JPanel();
		contentPane.setBackground(new Color(245, 247, 250));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		// Card Panel (centered)
		JPanel cardPanel = new JPanel();
		cardPanel.setBackground(Color.WHITE);
		cardPanel.setBounds(390, 80, 420, 500);
		cardPanel.setLayout(null);
		contentPane.add(cardPanel);

		// Title
		JLabel lblTitle = new JLabel("FinalAssessment", SwingConstants.CENTER);
		lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
		lblTitle.setForeground(new Color(17, 24, 39));
		lblTitle.setBounds(0, 90, 420, 35);
		cardPanel.add(lblTitle);

		// Subtitle
		JLabel lblSubtitle = new JLabel("Test Your Knowledge", SwingConstants.CENTER);
		lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		lblSubtitle.setForeground(new Color(107, 114, 128));
		lblSubtitle.setBounds(0, 125, 420, 20);
		cardPanel.add(lblSubtitle);

		// Email Label
		JLabel lblEmail = new JLabel("Email Address");
		lblEmail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblEmail.setForeground(new Color(107, 114, 128));
		lblEmail.setBounds(50, 175, 320, 20);
		cardPanel.add(lblEmail);

		// Email Field
		emailField = new JTextField();
		emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		emailField.setBackground(new Color(249, 250, 251));
		emailField.setBounds(50, 197, 320, 40);
		cardPanel.add(emailField);

		// Password Label
		JLabel lblPassword = new JLabel("Password");
		lblPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblPassword.setForeground(new Color(107, 114, 128));
		lblPassword.setBounds(50, 250, 320, 20);
		cardPanel.add(lblPassword);

		// Password Field
		passwordField = new JPasswordField();
		passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		passwordField.setBackground(new Color(249, 250, 251));
		passwordField.setBounds(50, 272, 320, 40);
		cardPanel.add(passwordField);

		// Login Button
		JButton btnLogin = new JButton("LOGIN");
		btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
		btnLogin.setBackground(new Color(37, 99, 235));
		btnLogin.setForeground(Color.WHITE);
		btnLogin.setFocusPainted(false);
		btnLogin.setBorderPainted(false);
		btnLogin.setOpaque(true);
		btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnLogin.setBounds(50, 340, 150, 42);
		cardPanel.add(btnLogin);

		// Register Button
		JButton btnRegister = new JButton("REGISTER");
		btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 13));
		btnRegister.setBackground(new Color(229, 231, 235));
		btnRegister.setForeground(new Color(17, 24, 39));
		btnRegister.setFocusPainted(false);
		btnRegister.setBorderPainted(false);
		btnRegister.setOpaque(true);
		btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnRegister.setBounds(220, 340, 150, 42);
		cardPanel.add(btnRegister);

		// Footer
		JLabel lblFooter = new JLabel("\u00A9 2025 FinalAssessment by AK", SwingConstants.CENTER);
		lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblFooter.setForeground(new Color(156, 163, 175));
		lblFooter.setBounds(0, 450, 420, 20);
		cardPanel.add(lblFooter);

		// Actions
		btnLogin.addActionListener(e -> performLogin());
		btnRegister.addActionListener(e -> {
			dispose();
			new RegisterScreen();
		});
		passwordField.addActionListener(e -> performLogin());
		setVisible(true);
	}

	private void performLogin() {
		String email = emailField.getText().trim();
		String password = new String(passwordField.getPassword());

		if (!ValidationUtil.isNotEmpty(email) || !ValidationUtil.isNotEmpty(password)) {
			JOptionPane.showMessageDialog(this, "Please enter email and password.", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		try (Connection conn = DBConnection.getConnection()) {
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM Users WHERE email = ? AND password = ?");
			ps.setString(1, email);
			ps.setString(2, password);
			ResultSet rs = ps.executeQuery();

			if (!rs.next()) {
				JOptionPane.showMessageDialog(this, "Invalid email or password!", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}

			int userId = rs.getInt("userID");
			String firstName = rs.getString("firstName");
			String lastName = rs.getString("lastName");
			String role = rs.getString("role");
			String level = rs.getString("level");
			dispose();

			if (role.equalsIgnoreCase("Admin")) {
				new AdminScreen(new User(userId, firstName, lastName, email, password, role)).setVisible(true);
			} else {
				new PlayerScreen(new AKCompetitor(userId, firstName, lastName, email, password, level)).setVisible(true);
			}
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}
}