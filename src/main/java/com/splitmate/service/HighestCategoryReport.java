
package com.splitmate.service;

import com.splitmate.db.DBConnection;

import java.math.BigDecimal;
import java.sql.*;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Budget tracking and reports
 * Developed By : Gitanshi
 * Date         : 9-12-2026
 */  

public class HighestCategoryReport {

    public void displayReport(int groupId, String password) {

        String sql = """
            SELECT category, SUM(amount) AS total_expense
            FROM expenses
            WHERE group_id = ?
            GROUP BY category
            ORDER BY total_expense DESC
            LIMIT 1
            """;

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n--- Highest Expense Category ---");

                if (rs.next()) {

                    String category = rs.getString("category");
                    BigDecimal total =
                            rs.getBigDecimal("total_expense");

                    System.out.println("Highest Category: " + category);
                    System.out.println("Total Expenditure: Rs. " + total);

                } else {
                    System.out.println("No expenses found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding highest category: "
                    + e.getMessage());
        }
    }
}
