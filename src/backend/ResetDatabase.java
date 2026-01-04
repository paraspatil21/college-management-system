package backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ResetDatabase {
    public static void main(String[] args) {
        String rawUrl = "jdbc:mysql://localhost:3306/";
        String user = "root";
        String password = "@paraspatil7777777";

        try (Connection conn = DriverManager.getConnection(rawUrl, user, password);
                Statement stmt = conn.createStatement()) {

            String content = new String(Files.readAllBytes(Paths.get("sql/schema.sql")));
            // Remove comments and multi-line comments for better splitting
            content = content.replaceAll("--.*", "");

            String[] commands = content.split(";");

            for (String cmd : commands) {
                if (!cmd.trim().isEmpty()) {
                    try {
                        stmt.execute(cmd.trim());
                        System.out.println("Executed successfully.");
                    } catch (Exception e) {
                        System.err.println("Failed Command: " + cmd.trim());
                        System.err.println("Reason: " + e.getMessage());
                    }
                }
            }
            System.out.println("Modular Database System Initialized!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
