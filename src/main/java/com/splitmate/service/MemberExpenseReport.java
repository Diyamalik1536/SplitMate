
package com.splitmate.service;

import com.splitmate.db.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Budget tracking and reports
 * Developed By : Gitanshi
 * Date         : 9-12-2026
 */

public class MemberExpenseReport {

    public void displayReport(int groupId, String password) {

        String sql = """
            SELECT u.user_id, u.name, e.amount
            FROM expenses e
            INNER JOIN users u
            ON e.paid_by_user_id = u.user_id
            WHERE e.group_id = ?
            """;

        Map<String, BigDecimal> memberExpenses = new HashMap<>();
        List<String> memberNames = new ArrayList<>();

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    String name = rs.getString("name");
                    BigDecimal amount = rs.getBigDecimal("amount");

                    memberExpenses.merge(name, amount, BigDecimal::add);

                    if (!memberNames.contains(name)) {
                        memberNames.add(name);
                    }
                }
            }

            System.out.println("\n--- Member Wise Expense Report ---");

            if (memberExpenses.isEmpty()) {
                System.out.println("No expenses found.");
                return;
            }

            memberNames.stream()
                    .sorted(Comparator.comparing(
                            memberExpenses::get).reversed())
                    .forEach(name ->
                            System.out.println(name + " : Rs. "
                                    + memberExpenses.get(name)));

            BigDecimal total = memberExpenses.values()
                    .stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            System.out.println("--------------------------------");
            System.out.println("Total Expense: Rs. " + total);

        } catch (SQLException e) {
            System.out.println("Error generating member report: "
                    + e.getMessage());
        }
    }
}
