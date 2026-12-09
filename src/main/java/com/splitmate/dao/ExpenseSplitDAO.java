
package com.splitmate.dao;

import com.splitmate.db.DBConnection;
import com.splitmate.model.ExpenseSplit;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Advanced Expense Splitting
 * Developed By : Dhani
 * Updated On   : 09-12-2026
 */

public class ExpenseSplitDAO {

    // 1. Fetch all group member IDs

    public List<Integer> getMemberIds(
            int groupId, String password) throws SQLException {

        List<Integer> memberIds = new ArrayList<>();

        String sql = "SELECT user_id FROM group_members "
                + "WHERE group_id = ? ORDER BY user_id";

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    memberIds.add(rs.getInt("user_id"));
                }
            }
        }

        return memberIds;
    }


    // 2. Save expense split details

    public void saveSplits(
            int expenseId,
            int groupId,
            String splitType,
            Map<Integer, BigDecimal> shares,
            Map<Integer, BigDecimal> percentages,
            String password) throws SQLException {

        if (shares == null || shares.isEmpty()) {
            throw new IllegalArgumentException(
                    "No expense shares provided!");
        }

        String checkSql =
                "SELECT amount FROM expenses "
                + "WHERE expense_id = ? AND group_id = ?";

        String memberSql =
                "SELECT user_id FROM group_members "
                + "WHERE group_id = ?";

        String deleteSql =
                "DELETE FROM expense_splits WHERE expense_id = ?";

        String insertSql =
                "INSERT INTO expense_splits "
                + "(expense_id, user_id, split_type, percentage, share_amount) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection(password)) {

            con.setAutoCommit(false);

            try {

                // Check whether expense exists

                BigDecimal totalAmount;

                try (PreparedStatement ps =
                             con.prepareStatement(checkSql)) {

                    ps.setInt(1, expenseId);
                    ps.setInt(2, groupId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Expense not found in this group!");
                        }

                        totalAmount = rs.getBigDecimal("amount");
                    }
                }


                // Fetch group members

                List<Integer> memberIds = new ArrayList<>();

                try (PreparedStatement ps =
                             con.prepareStatement(memberSql)) {

                    ps.setInt(1, groupId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {
                            memberIds.add(rs.getInt("user_id"));
                        }
                    }
                }

                if (memberIds.isEmpty()) {
                    throw new SQLException(
                            "No group members found!");
                }


                // Check whether all members have a share

                if (shares.size() != memberIds.size()
                        || !memberIds.containsAll(shares.keySet())) {

                    throw new SQLException(
                            "Split details do not match group members!");
                }


                // Validate share amounts

                BigDecimal sum = BigDecimal.ZERO;

                for (int memberId : memberIds) {

                    BigDecimal amount = shares.get(memberId);

                    if (amount == null ||
                            amount.compareTo(BigDecimal.ZERO) < 0 ||
                            amount.scale() > 2) {

                        throw new SQLException(
                                "Invalid share amount for member "
                                        + memberId);
                    }

                    sum = sum.add(amount);
                }


                // Total shares must match expense amount

                if (sum.compareTo(totalAmount) != 0) {

                    throw new SQLException(
                            "Total shares must equal expense amount!");
                }


                // Validate percentage split

                if ("PERCENTAGE".equalsIgnoreCase(splitType)) {

                    if (percentages == null ||
                            percentages.size() != memberIds.size()) {

                        throw new SQLException(
                                "Percentage details are missing!");
                    }

                    BigDecimal percentageTotal = BigDecimal.ZERO;

                    for (int memberId : memberIds) {

                        BigDecimal percentage = percentages.get(memberId);

                        if (percentage == null ||
                                percentage.compareTo(BigDecimal.ZERO) < 0 ||
                                percentage.compareTo(
                                        new BigDecimal("100")) > 0) {

                            throw new SQLException(
                                    "Invalid percentage for member "
                                            + memberId);
                        }

                        percentageTotal =
                                percentageTotal.add(percentage);
                    }

                    if (percentageTotal.compareTo(
                            new BigDecimal("100")) != 0) {

                        throw new SQLException(
                                "Total percentage must be 100!");
                    }
                }


                // Delete previous split details

                try (PreparedStatement ps =
                             con.prepareStatement(deleteSql)) {

                    ps.setInt(1, expenseId);
                    ps.executeUpdate();
                }


                // Insert new split details

                try (PreparedStatement ps =
                             con.prepareStatement(insertSql)) {

                    for (int memberId : memberIds) {

                        ps.setInt(1, expenseId);
                        ps.setInt(2, memberId);
                        ps.setString(3, splitType.toUpperCase());

                        BigDecimal percentage =
                                percentages == null
                                        ? null
                                        : percentages.get(memberId);

                        if (percentage == null) {
                            ps.setNull(4, Types.DECIMAL);
                        } else {
                            ps.setBigDecimal(4, percentage);
                        }

                        ps.setBigDecimal(5, shares.get(memberId));

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }


                // Save all changes

                con.commit();

                System.out.println(
                        "Expense split saved successfully!");

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }


    // 3. Retrieve saved expense split details

    public List<ExpenseSplit> getSplitDetails(
            int expenseId, String password) throws SQLException {

        List<ExpenseSplit> splits = new ArrayList<>();

        String sql =
                "SELECT es.*, u.name "
                + "FROM expense_splits es "
                + "JOIN users u ON es.user_id = u.user_id "
                + "WHERE es.expense_id = ? "
                + "ORDER BY es.user_id";

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, expenseId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    ExpenseSplit split = new ExpenseSplit(
                            rs.getInt("expense_id"),
                            rs.getInt("user_id"),
                            rs.getString("split_type"),
                            rs.getBigDecimal("percentage"),
                            rs.getBigDecimal("share_amount")
                    );

                    split.setUserName(rs.getString("name"));

                    splits.add(split);
                }
            }
        }

        return splits;
    }
}
