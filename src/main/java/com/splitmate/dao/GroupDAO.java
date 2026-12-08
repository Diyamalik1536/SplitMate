
package com.splitmate.dao;

import com.splitmate.db.DBConnection;
import com.splitmate.model.Group;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Group Management DAO
 * Developed By : Diya
 * Date         : 17-11-2026
 * Evaluation   : 1 and 2
 * Last Updated : 08-12-2026
 */

public class GroupDAO {

    // Evaluation 1: Add a new group
    public boolean addGroup(Group group, String password) {

        String sql = "INSERT INTO `groups` "
                + "(group_name, total_budget) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, group.getGroupName());
            ps.setBigDecimal(2, group.getTotalBudget());

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error adding group: "
                    + e.getMessage());
            return false;
        }
    }

    // Evaluation 1: View all groups
    public void viewGroups(String password) {

        String sql = "SELECT * FROM `groups`";

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("--------------------");
                System.out.println("Group ID: "
                        + rs.getInt("group_id"));
                System.out.println("Group Name: "
                        + rs.getString("group_name"));
                System.out.println("Budget: Rs. "
                        + rs.getBigDecimal("total_budget"));
            }

            if (!found) {
                System.out.println("No groups found.");
            }

        } catch (SQLException e) {
            System.out.println("Error viewing groups: "
                    + e.getMessage());
        }
    }

    // Evaluation 1: Update group budget
    public boolean updateBudget(int groupId,
                                BigDecimal newBudget,
                                String password) {

        String sql = "UPDATE `groups` "
                + "SET total_budget = ? WHERE group_id = ?";

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, newBudget);
            ps.setInt(2, groupId);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error updating budget: "
                    + e.getMessage());
            return false;
        }
    }

    /*
     * New Feature  : View Complete Group Details
     * Developed By : Diya
     * Date         : 08-12-2026
     * Evaluation   : 2
     */

    public void viewGroupDetails(int groupId, String password) {

        String sql = """
                SELECT g.group_id,
                       g.group_name,
                       g.total_budget,

                       (SELECT COUNT(*)
                        FROM group_members gm
                        WHERE gm.group_id = g.group_id)
                        AS total_members,

                       (SELECT COUNT(*)
                        FROM expenses e
                        WHERE e.group_id = g.group_id)
                        AS expense_count,

                       (SELECT COALESCE(SUM(e.amount), 0)
                        FROM expenses e
                        WHERE e.group_id = g.group_id)
                        AS total_expenses

                FROM `groups` g
                WHERE g.group_id = ?
                """;

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    System.out.println("Group not found!");
                    return;
                }

                BigDecimal budget =
                        rs.getBigDecimal("total_budget");

                BigDecimal expenses =
                        rs.getBigDecimal("total_expenses");

                BigDecimal remaining =
                        budget.subtract(expenses);

                System.out.println("\n--- Complete Group Details ---");

                System.out.println("Group ID: "
                        + rs.getInt("group_id"));

                System.out.println("Group Name: "
                        + rs.getString("group_name"));

                System.out.println("Total Members: "
                        + rs.getInt("total_members"));

                System.out.println("Total Expense Records: "
                        + rs.getInt("expense_count"));

                System.out.println("Total Budget: Rs. "
                        + budget);

                System.out.println("Total Expenses: Rs. "
                        + expenses);

                System.out.println("Remaining Budget: Rs. "
                        + remaining);

                if (remaining.compareTo(BigDecimal.ZERO) < 0) {

                    System.out.println("Budget Status: Exceeded!");

                } else if (remaining.compareTo(BigDecimal.ZERO) == 0) {

                    System.out.println("Budget Status: Fully Utilized");

                } else {

                    System.out.println("Budget Status: Within Budget");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error viewing group details: "
                    + e.getMessage());
        }
    }
}
