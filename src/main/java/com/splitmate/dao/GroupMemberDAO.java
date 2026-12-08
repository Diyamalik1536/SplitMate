
package com.splitmate.dao;

import com.splitmate.db.DBConnection;
import com.splitmate.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Group Membership DAO
 * Developed By : Diya
 * Date         : 08-12-2026
 * Evaluation   : 2
 */

public class GroupMemberDAO {

    private final String dbPassword;

    public GroupMemberDAO(String dbPassword) {
        this.dbPassword = dbPassword;
    }

    // Add a user to a group
    public boolean addMember(int groupId, int userId)
            throws SQLException {

        String sql = "INSERT INTO group_members "
                + "(group_id, user_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection(dbPassword);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }

    // Safely remove a member from a group
    public boolean removeMember(int groupId, int userId)
            throws SQLException {

        String sql = """
                DELETE FROM group_members
                WHERE group_id = ?
                AND user_id = ?
                AND NOT EXISTS (
                    SELECT 1 FROM expenses
                    WHERE expenses.group_id =
                          group_members.group_id
                )
                """;

        try (Connection con = DBConnection.getConnection(dbPassword);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }

    // Check whether a user belongs to a group
    public boolean isMember(int groupId, int userId)
            throws SQLException {

        String sql = "SELECT 1 FROM group_members "
                + "WHERE group_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection(dbPassword);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Retrieve all members of a group
    public List<User> viewGroupMembers(int groupId)
            throws SQLException {

        List<User> members = new ArrayList<>();

        String sql = """
                SELECT u.user_id, u.name, u.email
                FROM users u
                INNER JOIN group_members gm
                ON u.user_id = gm.user_id
                WHERE gm.group_id = ?
                ORDER BY u.user_id
                """;

        try (Connection con = DBConnection.getConnection(dbPassword);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    User user = new User(
                            rs.getInt("user_id"),
                            rs.getString("name"),
                            rs.getString("email")
                    );

                    members.add(user);
                }
            }
        }

        return members;
    }

    // Check whether a group exists
    public boolean groupExists(int groupId)
            throws SQLException {

        String sql = "SELECT 1 FROM `groups` WHERE group_id = ?";

        try (Connection con = DBConnection.getConnection(dbPassword);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Check whether a user exists
    public boolean userExists(int userId)
            throws SQLException {

        String sql = "SELECT 1 FROM users WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection(dbPassword);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Check whether a group has existing expenses
    public boolean hasExpenses(int groupId)
            throws SQLException {

        String sql = "SELECT 1 FROM expenses "
                + "WHERE group_id = ? LIMIT 1";

        try (Connection con = DBConnection.getConnection(dbPassword);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
