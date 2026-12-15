package com.splitmate.service;

import com.splitmate.db.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class MemberExpenseReport {

    public void displayReport(int groupId, String password) {

        String sql = """
            SELECT u.user_id, u.name, e.amount
            FROM expenses e
            INNER JOIN users u
            ON e.paid_by_user_id = u.user_id
            WHERE e.group_id = ?
            """;

        Map<Integer, BigDecimal> memberExpenses = new HashMap<>();
        Map<Integer, String> memberNames = new HashMap<>();

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int userId = rs.getInt("user_id");
                    String name = rs.getString("name");
                    BigDecimal amount = rs.getBigDecimal("amount");

                    memberExpenses.merge(userId, amount, BigDecimal::add);
                    memberNames.put(userId, name);
                }
            }

            System.out.println("\n--- Member Wise Expense Report ---");

            if (memberExpenses.isEmpty()) {
                System.out.println("No expenses found.");
                return;
            }

            memberExpenses.entrySet().stream()
                    .sorted(Map.Entry.<Integer, BigDecimal>comparingByValue()
                            .reversed()
                            .thenComparing(Map.Entry::getKey))
                    .forEach(entry ->
                            System.out.println(memberNames.get(entry.getKey())
                                    + " : Rs. " + entry.getValue()));

            BigDecimal total = memberExpenses.values().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            System.out.println("--------------------------------");
            System.out.println("Total Expense: Rs. " + total);

        } catch (SQLException e) {
            System.out.println("Error generating member report: " + e.getMessage());
        }
    }
}
