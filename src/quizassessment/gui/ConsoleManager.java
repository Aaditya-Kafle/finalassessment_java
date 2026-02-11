package quizassessment.gui;

import quizassessment.util.CompetitorList;
import java.util.Scanner;

/**
 * Console-based menu for generating text reports.
 * Provides options to print full details, short details, statistical summary,
 * and all competitor details to the console output.
 * 
 * @author AK
 * @version 1.0
 */
public class ConsoleManager {

	/**
	 * Runs the interactive console menu loop.
	 * Displays options and processes user input until exit is selected.
	 */
	public static void runMenu() {
		Scanner scanner = new Scanner(System.in);
		boolean running = true;
		System.out.println("COMPETITOR REPORT CONSOLE (AK)");
		while (running) {
			System.out.println("MENU");
			System.out.println("1. View Full Details (by ID)");
			System.out.println("2. View Short Details (by ID)");
			System.out.println("3. View All Competitors");
			System.out.println("4. Statistical Summary");
			System.out.println("5. Exit");
			System.out.print("Choice: ");
			String choice = scanner.nextLine().trim();
			switch (choice) {
				case "1":
					System.out.print("Enter Competitor ID: ");
					try { CompetitorList.printFullDetails(Integer.parseInt(scanner.nextLine().trim())); }
					catch (NumberFormatException e) { System.out.println("Invalid ID."); }
					System.out.println(); break;
				case "2":
					System.out.print("Enter Competitor ID: ");
					try { CompetitorList.printShortDetails(Integer.parseInt(scanner.nextLine().trim())); }
					catch (NumberFormatException e) { System.out.println("Invalid ID."); }
					System.out.println(); break;
				case "3": CompetitorList.printAllCompetitorDetails(); break;
				case "4": CompetitorList.printStatisticalSummary(); break;
				case "5": System.out.println("Exiting...\n"); running = false; break;
				default: System.out.println("Invalid choice.\n");
			}
		}
	}

	/**
	 * Main method - runs the console menu standalone.
	 */
	public static void main(String[] args) { runMenu(); }
}