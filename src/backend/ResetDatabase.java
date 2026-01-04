package backend;

import java.sql.Connection;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ResetDatabase {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            String content = new String(Files.readAllBytes(Paths.get("sql/schema.sql")));
            String[] commands = content.split(";");

            for (String cmd : commands) {
                if (!cmd.trim().isEmpty()) {
                    stmt.execute(cmd);
                    System.out.println("Executed: " + cmd.substring(0, Math.min(cmd.length(), 50)) + "...");
                }
            }
            System.out.println("Database reset successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
