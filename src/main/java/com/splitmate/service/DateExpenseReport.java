
package com.splitmate.service;

import com.splitmate.db.DBConnection;

import java.sql.*;
import java.time.LocalDate;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Budget tracking and reports
 * Developed By : Gitanshi
 * Date         : 9-12-2026
 */ 

public class DateExpenseReport {

    public void displayReport(int groupId, LocalDate startDate,
                              LocalDate endDate, String password) {

        String sql = """
            SELECT expense_id, description, category,
                   amount, expense_date
            FROM expenses
            WHERE group_id = ?
            AND expense_date BETWEEN ? AND ?
            ORDER BY expense_date
            """;

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setDate(2, Date.valueOf(startDate));
            ps.setDate(3, Date.valueOf(endDate));

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n--- Date Wise Expense Report ---");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println(
                            "Expense ID: " + rs.getInt("expense_id"));

                    System.out.println(
                            "Description: " + rs.getString("description"));

                    System.out.println(
                            "Category: " + rs.getString("category"));

                    System.out.println(
                            "Amount: Rs. " + rs.getBigDecimal("amount"));

                    System.out.println(
                            "Date: " + rs.getDate("expense_date"));

                    System.out.println("---------------------------");
                }

                if (!found) {
                    System.out.println("No expenses found in this date range.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error generating date report: "
                    + e.getMessage());
        }
    }
}
