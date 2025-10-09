package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class config {
    
    private static final String DB_NAME = "vrs_database.db";

    /**
     * Establishes a connection to the SQLite database file.
     */
    public static Connection connectDB() {
        Connection con = null;
        try {
            // Load the SQLite JDBC driver
            Class.forName("org.sqlite.JDBC"); 
            // The DB file will be created in the root of the project if it doesn't exist
            con = DriverManager.getConnection("jdbc:sqlite:" + DB_NAME); 
            System.out.println("Connection Successful to: " + DB_NAME);
        } catch (ClassNotFoundException e) {
            System.err.println("FATAL ERROR: SQLite JDBC driver not found. Please add the library to your project dependencies.");
            return null;
        } catch (SQLException e) {
            System.err.println("Database Connection Failed. Error: " + e.getMessage());
            return null;
        }
        return con;
    }

    /**
     * Executes INSERT, UPDATE, and DELETE queries.
     */
    public void executeUpdate(String sql, Object... params) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) return; // Exit if connection failed

            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Operation Successful: " + rowsAffected + " record(s) added/updated/deleted.");
            } else {
                System.out.println("Operation Failed: No records were affected.");
            }
        } catch (SQLException e) {
            // This is where "no such table" errors occur if db.sql wasn't run.
            System.err.println("SQL Operation Error: The database structure may be incorrect or missing tables (e.g., tbl_registration). Ensure you have run db.sql! Details: " + e.getMessage());
        }
    }
    
    /**
     * Prints records in a formatted table view.
     */
    public void viewRecords(String qry, String[] hdrs, String[] clms) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(qry);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (conn == null) return; // Exit if connection failed

            List<String[]> results = new ArrayList<>();
            int numCols = hdrs.length;
            int[] colWidths = new int[numCols];
            
            // 1. Determine minimum column widths based on headers
            for (int i = 0; i < numCols; i++) {
                colWidths[i] = hdrs[i].length();
            }

            // 2. Extract results and adjust column widths based on data
            while (rs.next()) {
                String[] row = new String[numCols];
                for (int i = 0; i < numCols; i++) {
                    String value = rs.getString(clms[i]);
                    row[i] = value == null ? "" : value;
                    if (row[i].length() > colWidths[i]) {
                        colWidths[i] = row[i].length();
                    }
                }
                results.add(row);
            }
            
            if (results.isEmpty()) {
                System.out.println("--- No Records Found ---");
                return;
            }

            // 3. Print Header and Separator
            StringBuilder separator = new StringBuilder("+");
            StringBuilder headerLine = new StringBuilder("|");
            for (int i = 0; i < numCols; i++) {
                colWidths[i] = Math.max(colWidths[i], hdrs[i].length());
                // Create separator line segments based on maximum width
                separator.append("-").append(new String(new char[colWidths[i] + 2]).replace('\0', '-')).append("+");
                
                String format = " %-" + (colWidths[i]) + "s |";
                headerLine.append(String.format(format, hdrs[i]));
            }
            System.out.println(separator);
            System.out.println(headerLine);
            System.out.println(separator);

            // 4. Print Data Rows
            for (String[] row : results) {
                StringBuilder dataLine = new StringBuilder("|");
                for (int i = 0; i < numCols; i++) {
                    String format = " %-" + (colWidths[i]) + "s |";
                    dataLine.append(String.format(format, row[i]));
                }
                System.out.println(dataLine);
            }
            System.out.println(separator);

        } catch (SQLException e) {
            System.err.println("SQL View Records Error: The database structure may be incorrect or missing tables (e.g., tbl_registration). Ensure you have run db.sql! Details: " + e.getMessage());
        }
    }
}