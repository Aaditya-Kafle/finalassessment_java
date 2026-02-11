package quizassessment.gui;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import quizassessment.db.DBConnection;
import java.sql.*;

/**
 * Question management screen for administrators.
 * Provides full CRUD operations (Create, Read, Update, Delete) for quiz questions.
 * Admin enters a Question ID to edit or delete questions.
 * 
 * @author AK
 * @version 2.0
 */
public class QuestionManagerScreen extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTable table;
	private DefaultTableModel tableModel;
	private JTextField idField;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					QuestionManagerScreen frame = new QuestionManagerScreen(null);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public QuestionManagerScreen(JFrame parent) {
		setTitle("FinalAssessment - Manage Questions");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 960, 560);
		setLocationRelativeTo(null);

		contentPane = new JPanel();
		contentPane.setBackground(Color.WHITE);
		contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		JLabel lblTitle = new JLabel("Manage Questions");
		lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
		lblTitle.setForeground(new Color(17, 24, 39));
		lblTitle.setBounds(20, 15, 200, 28);
		contentPane.add(lblTitle);

		// ID input
		JLabel lblId = new JLabel("Enter ID:");
		lblId.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblId.setForeground(new Color(107, 114, 128));
		lblId.setBounds(580, 18, 60, 25);
		contentPane.add(lblId);

		idField = new JTextField();
		idField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		idField.setBackground(new Color(249, 250, 251));
		idField.setBounds(645, 16, 70, 30);
		contentPane.add(idField);

		// Table
		String[] cols = {"ID", "Question", "A", "B", "C", "D", "Ans", "Level"};
		tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
		table = new JTable(tableModel);
		table.setRowHeight(30);
		table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
		table.getTableHeader().setBackground(new Color(249, 250, 251));
		table.getColumnModel().getColumn(0).setMaxWidth(50);
		table.getColumnModel().getColumn(6).setMaxWidth(50);

		loadQuestions();

		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBounds(20, 50, 905, 400);
		contentPane.add(scrollPane);

		// Buttons
		JButton btnAdd = createBtn("ADD", new Color(22, 163, 74), Color.WHITE);
		btnAdd.setBounds(20, 465, 100, 38);
		contentPane.add(btnAdd);

		JButton btnEdit = createBtn("EDIT", new Color(37, 99, 235), Color.WHITE);
		btnEdit.setBounds(130, 465, 100, 38);
		contentPane.add(btnEdit);

		JButton btnDelete = createBtn("DELETE", new Color(220, 38, 38), Color.WHITE);
		btnDelete.setBounds(240, 465, 100, 38);
		contentPane.add(btnDelete);

		JButton btnClose = createBtn("CLOSE", new Color(229, 231, 235), new Color(17, 24, 39));
		btnClose.setBounds(815, 465, 110, 38);
		contentPane.add(btnClose);

		btnAdd.addActionListener(e -> showAddDialog());
		btnEdit.addActionListener(e -> editByID());
		btnDelete.addActionListener(e -> deleteByID());
		btnClose.addActionListener(e -> dispose());
		setVisible(true);
	}

	private JButton createBtn(String text, Color bg, Color fg) {
		JButton btn = new JButton(text);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
		btn.setBackground(bg);
		btn.setForeground(fg);
		btn.setFocusPainted(false);
		btn.setBorderPainted(false);
		btn.setOpaque(true);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return btn;
	}

	private void loadQuestions() {
		tableModel.setRowCount(0);
		try (Connection conn = DBConnection.getConnection()) {
			ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM Questions ORDER BY questionID");
			while (rs.next()) {
				tableModel.addRow(new Object[]{rs.getInt("questionID"), rs.getString("questionText"),
					rs.getString("optionA"), rs.getString("optionB"), rs.getString("optionC"),
					rs.getString("optionD"), rs.getString("correctOption"), rs.getString("difficulty")});
			}
		} catch (SQLException e) { e.printStackTrace(); }
	}

	private int getEnteredID() {
		String text = idField.getText().trim();
		if (text.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Please enter a Question ID.", "Error", JOptionPane.WARNING_MESSAGE);
			return -1;
		}
		try {
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(this, "Enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
			return -1;
		}
	}

	private Object[] fetchQuestion(int id) {
		try (Connection conn = DBConnection.getConnection()) {
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM Questions WHERE questionID = ?");
			ps.setInt(1, id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return new Object[]{rs.getInt("questionID"), rs.getString("questionText"),
					rs.getString("optionA"), rs.getString("optionB"),
					rs.getString("optionC"), rs.getString("optionD"),
					rs.getString("correctOption"), rs.getString("difficulty")};
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return null;
	}

	/**
	 * Shows a dialog for adding a new question to the database.
	 */
	private void showAddDialog() {
		JPanel form = createForm(null);
		if (JOptionPane.showConfirmDialog(this, form, "Add Question", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION)
			saveQuestion(form, -1);
	}

	/**
	 * Reads ID from input field, fetches the question, opens edit dialog.
	 */
	private void editByID() {
		int id = getEnteredID();
		if (id == -1) return;
		Object[] data = fetchQuestion(id);
		if (data == null) { JOptionPane.showMessageDialog(this, "Question ID " + id + " not found.", "Not Found", JOptionPane.WARNING_MESSAGE); return; }
		JPanel form = createForm(data);
		if (JOptionPane.showConfirmDialog(this, form, "Edit Question #" + id, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION)
			saveQuestion(form, id);
	}

	private void deleteByID() {
		int id = getEnteredID();
		if (id == -1) return;
		Object[] data = fetchQuestion(id);
		if (data == null) { JOptionPane.showMessageDialog(this, "Question ID " + id + " not found.", "Not Found", JOptionPane.WARNING_MESSAGE); return; }
		if (JOptionPane.showConfirmDialog(this, "Delete question " + id + "?\n" + data[1], "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
			try (Connection conn = DBConnection.getConnection()) {
				PreparedStatement ps = conn.prepareStatement("DELETE FROM Questions WHERE questionID=?");
				ps.setInt(1, id); ps.executeUpdate(); loadQuestions(); idField.setText("");
			} catch (SQLException e) { e.printStackTrace(); }
		}
	}

	private JPanel createForm(Object[] data) {
		JPanel p = new JPanel(new GridLayout(7, 2, 8, 8));
		JTextArea qText = new JTextArea(data != null ? (String) data[1] : "", 2, 20);
		JTextField optA = new JTextField(data != null ? (String) data[2] : "");
		JTextField optB = new JTextField(data != null ? (String) data[3] : "");
		JTextField optC = new JTextField(data != null ? (String) data[4] : "");
		JTextField optD = new JTextField(data != null ? (String) data[5] : "");
		JComboBox<String> ans = new JComboBox<>(new String[]{"A", "B", "C", "D"});
		JComboBox<String> lvl = new JComboBox<>(new String[]{"Beginner", "Intermediate", "Advanced"});
		if (data != null) { ans.setSelectedItem(data[6]); lvl.setSelectedItem(data[7]); }
		p.add(new JLabel("Question:")); p.add(new JScrollPane(qText));
		p.add(new JLabel("Option A:")); p.add(optA);
		p.add(new JLabel("Option B:")); p.add(optB);
		p.add(new JLabel("Option C:")); p.add(optC);
		p.add(new JLabel("Option D:")); p.add(optD);
		p.add(new JLabel("Answer:"));   p.add(ans);
		p.add(new JLabel("Level:"));    p.add(lvl);
		p.putClientProperty("qText", qText); p.putClientProperty("optA", optA);
		p.putClientProperty("optB", optB); p.putClientProperty("optC", optC);
		p.putClientProperty("optD", optD); p.putClientProperty("ans", ans); p.putClientProperty("lvl", lvl);
		return p;
	}

	@SuppressWarnings("unchecked")
	private void saveQuestion(JPanel form, int id) {
		JTextArea qText = (JTextArea) form.getClientProperty("qText");
		JTextField optA = (JTextField) form.getClientProperty("optA");
		JTextField optB = (JTextField) form.getClientProperty("optB");
		JTextField optC = (JTextField) form.getClientProperty("optC");
		JTextField optD = (JTextField) form.getClientProperty("optD");
		JComboBox<String> ans = (JComboBox<String>) form.getClientProperty("ans");
		JComboBox<String> lvl = (JComboBox<String>) form.getClientProperty("lvl");
		try (Connection conn = DBConnection.getConnection()) {
			if (id == -1) {
				PreparedStatement ps = conn.prepareStatement("INSERT INTO Questions (questionText,optionA,optionB,optionC,optionD,correctOption,difficulty) VALUES (?,?,?,?,?,?,?)");
				ps.setString(1, qText.getText()); ps.setString(2, optA.getText()); ps.setString(3, optB.getText());
				ps.setString(4, optC.getText()); ps.setString(5, optD.getText());
				ps.setString(6, (String) ans.getSelectedItem()); ps.setString(7, (String) lvl.getSelectedItem());
				ps.executeUpdate();
			} else {
				PreparedStatement ps = conn.prepareStatement("UPDATE Questions SET questionText=?,optionA=?,optionB=?,optionC=?,optionD=?,correctOption=?,difficulty=? WHERE questionID=?");
				ps.setString(1, qText.getText()); ps.setString(2, optA.getText()); ps.setString(3, optB.getText());
				ps.setString(4, optC.getText()); ps.setString(5, optD.getText());
				ps.setString(6, (String) ans.getSelectedItem()); ps.setString(7, (String) lvl.getSelectedItem()); ps.setInt(8, id);
				ps.executeUpdate();
			}
			loadQuestions();
		} catch (SQLException e) { e.printStackTrace(); }
	}
}