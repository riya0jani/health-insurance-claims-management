import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/insurance_db"; 
        String user = "root"; 
        String password = "123456789"; // <-- PUT YOUR PASSWORD HERE

        try {
            Connection connection = DriverManager.getConnection(url, user, password);
            Scanner scanner = new Scanner(System.in);
            boolean running = true; 

            while (running) {
                // --- A CLEAN, PROFESSIONAL MENU ---
                System.out.println("\n=== Health Insurance Claims Manager ===");
                System.out.println("1. Add a New Claim");
                System.out.println("2. View All Claims");
                System.out.println("3. Update Claim Status");
                System.out.println("4. Delete a Claim");
                System.out.println("5. View Analytics Dashboard");
                System.out.println("6. Exit");
                
                int choice = getValidInt(scanner, "Choose an option: ");
                
                if (choice == 1) {
                    System.out.print("Enter Patient Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Policy Number: ");
                    String policy = scanner.nextLine();
                    double amount = getValidDouble(scanner, "Enter Claim Amount: ");

                    String sql = "INSERT INTO claims (patient_name, policy_number, claim_amount) VALUES (?, ?, ?)";
                    PreparedStatement pstmt = connection.prepareStatement(sql);
                    pstmt.setString(1, name);
                    pstmt.setString(2, policy);
                    pstmt.setDouble(3, amount);
                    pstmt.executeUpdate();
                    System.out.println("SUCCESS: Claim added!");

                } else if (choice == 2) {
                    String sql = "SELECT * FROM claims";
                    Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery(sql);

                    System.out.println("\n--- All Claim Records ---");
                    while (rs.next()) {
                        System.out.println("ID: " + rs.getInt("claim_id") + 
                                           " | Name: " + rs.getString("patient_name") + 
                                           " | Amount: $" + rs.getDouble("claim_amount") +
                                           " | Status: " + rs.getString("status"));
                    }
                    System.out.println("-------------------------");

                } else if (choice == 3) {
                    int id = getValidInt(scanner, "Enter the Claim ID to update: ");
                    System.out.print("Enter new status (e.g., Approved, Rejected): ");
                    String status = scanner.nextLine();

                    String sql = "UPDATE claims SET status = ? WHERE claim_id = ?";
                    PreparedStatement pstmt = connection.prepareStatement(sql);
                    pstmt.setString(1, status);
                    pstmt.setInt(2, id);
                    pstmt.executeUpdate();
                    System.out.println("SUCCESS: Status updated!");

                } else if (choice == 4) {
                    int id = getValidInt(scanner, "Enter the Claim ID to delete: ");

                    String sql = "DELETE FROM claims WHERE claim_id = ?";
                    PreparedStatement pstmt = connection.prepareStatement(sql);
                    pstmt.setInt(1, id);
                    pstmt.executeUpdate();
                    System.out.println("SUCCESS: Claim deleted!");

                } else if (choice == 5) {
                    System.out.println("\n=== ANALYTICS DASHBOARD ===");
                    Statement stmt = connection.createStatement();
                    
                    ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) AS total FROM claims");
                    if (rs1.next()) System.out.println("Total Claims in System: " + rs1.getInt("total"));

                    ResultSet rs2 = stmt.executeQuery("SELECT AVG(claim_amount) AS avg_cost FROM claims");
                    if (rs2.next()) System.out.println("Average Claim Cost: $" + String.format("%.2f", rs2.getDouble("avg_cost")));

                    ResultSet rs3 = stmt.executeQuery("SELECT SUM(claim_amount) AS total_payout FROM claims WHERE status = 'Approved'");
                    if (rs3.next()) System.out.println("Total Approved Payout: $" + String.format("%.2f", rs3.getDouble("total_payout")));
                    System.out.println("===========================");

                } else if (choice == 6) {
                    running = false; 
                    System.out.println("Goodbye!");
                } else {
                    System.out.println("Invalid choice. Please try again.");
                }
            }

        } catch (SQLException e) {
            System.out.println("ERROR: Something went wrong.");
            e.printStackTrace();
        }
    }

    private static int getValidInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("  [!] INVALID INPUT: Please type a whole number.");
            }
        }
    }

    private static double getValidDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("  [!] INVALID INPUT: Please type a valid number or decimal.");
            }
        }
    }
}