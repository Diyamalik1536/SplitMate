
package com.splitmate.dao;

import com.splitmate.db.DBConnection;
import com.splitmate.model.Settlement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SettlementDAO {

    // Record a settlement payment
    public int addSettlement(Settlement settlement, String password)
            throws SQLException {

        String sql = "INSERT INTO settlements " +
                "(group_id, from_user_id, to_user_id, amount) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, settlement.getGroupId());
            ps.setInt(2, settlement.getFromUserId());
            ps.setInt(3, settlement.getToUserId());
            ps.setBigDecimal(4, settlement.getAmount());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected == 0) {
                return 0;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // Retrieve settlement history for a group
    public List<Settlement> getSettlementHistory(
            int groupId, String password) throws SQLException {

        List<Settlement> settlements = new ArrayList<>();

        String sql = "SELECT * FROM settlements " +
                "WHERE group_id = ? ORDER BY settlement_date DESC";

        try (Connection con = DBConnection.getConnection(password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Settlement settlement = new Settlement(
                            rs.getInt("settlement_id"),
                            rs.getInt("group_id"),
                            rs.getInt("from_user_id"),
                            rs.getInt("to_user_id"),
                            rs.getBigDecimal("amount"),
                            rs.getTimestamp("settlement_date")
                    );

                    settlements.add(settlement);
                }
            }
        }

        return settlements;
    }
}
