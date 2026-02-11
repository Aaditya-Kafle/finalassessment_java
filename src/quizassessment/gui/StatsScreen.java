package quizassessment.gui;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Color;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import quizassessment.util.CompetitorList;

/**
 * Statistics screen displaying a summary of competition data.
 * Shows total players, highest scorer overall, highest scorer per level,
 * and score frequency table.
 * Uses {@link quizassessment.util.CompetitorList#getStatisticalSummaryText()}.
 * 
 * @author AK
 * @version 2.0
 */
public class StatsScreen extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					StatsScreen frame = new StatsScreen();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public StatsScreen() {
		setTitle("FinalAssessment - Statistics");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 560, 440);
		setLocationRelativeTo(null);

		contentPane = new JPanel();
		contentPane.setBackground(Color.WHITE);
		contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		JLabel lblTitle = new JLabel("Statistical Summary");
		lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
		lblTitle.setForeground(new Color(17, 24, 39));
		lblTitle.setBounds(20, 15, 300, 28);
		contentPane.add(lblTitle);

		JTextArea textArea = new JTextArea(CompetitorList.getStatisticalSummaryText());
		textArea.setFont(new Font("Consolas", Font.PLAIN, 13));
		textArea.setBackground(new Color(249, 250, 251));
		textArea.setForeground(new Color(17, 24, 39));
		textArea.setEditable(false);

		JScrollPane scrollPane = new JScrollPane(textArea);
		scrollPane.setBounds(20, 50, 505, 300);
		contentPane.add(scrollPane);

		JButton btnClose = new JButton("CLOSE");
		btnClose.setFont(new Font("Segoe UI", Font.BOLD, 12));
		btnClose.setBackground(new Color(229, 231, 235));
		btnClose.setFocusPainted(false);
		btnClose.setBorderPainted(false);
		btnClose.setOpaque(true);
		btnClose.setBounds(410, 360, 115, 35);
		btnClose.addActionListener(e -> dispose());
		contentPane.add(btnClose);
		setVisible(true);
	}
}