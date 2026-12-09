package com.splitmate.service;

import com.splitmate.dao.GroupMemberDAO;
import com.splitmate.dao.SettlementDAO;
import com.splitmate.model.Settlement;
import com.splitmate.exception.InvalidSettlementException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class SettlementService {

    private final SettlementDAO settlementDAO;
    private final GroupMemberDAO groupMemberDAO;
    private final String dbPassword;

    public SettlementService(String dbPassword) {
        this.dbPassword = dbPassword;
        this.settlementDAO = new SettlementDAO();
        this.groupMemberDAO = new GroupMemberDAO(dbPassword);
    }

    public int recordSettlement(int groupId, int fromUserId,
                                int toUserId, BigDecimal amount)
            throws SQLException, InvalidSettlementException {

        if (groupId <= 0 || fromUserId <= 0 || toUserId <= 0) {
            throw new InvalidSettlementException("Invalid group or user ID.");
        }

        if (fromUserId == toUserId) {
            throw new InvalidSettlementException(
                    "Sender and receiver cannot be the same.");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidSettlementException(
                    "Settlement amount must be greater than zero.");
        }

        if (!groupMemberDAO.isMember(groupId, fromUserId)) {
            throw new InvalidSettlementException(
                    "Sender is not a member of this group.");
        }

        if (!groupMemberDAO.isMember(groupId, toUserId)) {
            throw new InvalidSettlementException(
                    "Receiver is not a member of this group.");
        }

        Settlement settlement = new Settlement(
                0, groupId, fromUserId, toUserId, amount, null);

        int settlementId =
                settlementDAO.addSettlement(settlement, dbPassword);

        if (settlementId <= 0) {
            throw new SQLException("Settlement could not be recorded.");
        }

        return settlementId;
    }

    public List<Settlement> getSettlementHistory(int groupId)
            throws SQLException, InvalidSettlementException {

        if (groupId <= 0) {
            throw new InvalidSettlementException("Invalid group ID.");
        }

        return settlementDAO.getSettlementHistory(groupId, dbPassword);
    }
}