
package com.splitmate.service;

import com.splitmate.db.DBConnection;

import java.io.*;
import java.sql.*;

 /*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Budget tracking and reports
 * Developed By : Gitanshi
 * Date         : 9-12-2026
 */     

public class FinancialReportExporter {

    public void exportReport(int groupId, String password) {

        String fileName = "FinancialReport_Group_" + groupId + ".csv";

        String sql = """
            SELECT e.expense_id, u.name, e.description,
                   e.category, e.amount, e.expense_date
            FROM expenses e
            INNER JOIN users u
            ON e.paid_by_user_id = u.user_id
            WHERE e.group_id = ?
            ORDER BY e.expense_date
            """;

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery();
                 FileWriter writer = new FileWriter(fileName)) {

                writer.write("Expense ID,Member,Description,Category,Amount,Date\n");

                while (rs.next()) {

                    writer.write(
                            rs.getInt("expense_id") + ","
                            + escape(rs.getString("name")) + ","
                            + escape(rs.getString("description")) + ","
                            + escape(rs.getString("category")) + ","
                            + rs.getBigDecimal("amount") + ","
                            + rs.getDate("expense_date") + "\n"
                    );
                }

                System.out.println("Report exported successfully!");
                System.out.println("File: " + fileName);
            }

            // Read exported CSV file
            try (FileReader reader = new FileReader(fileName);
                 BufferedReader br = new BufferedReader(reader)) {

                System.out.println("\n--- Exported CSV Content ---");

                String line;

                while ((line = br.readLine()) != null) {
                    System.out.println(line);
                }
            }

        } catch (SQLException | IOException e) {
            System.out.println("Export error: " + e.getMessage());
        }
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
