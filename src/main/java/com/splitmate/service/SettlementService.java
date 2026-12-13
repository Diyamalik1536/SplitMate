package com.splitmate.service;

import com.splitmate.dao.GroupMemberDAO;
import com.splitmate.dao.SettlementDAO;
import com.splitmate.model.Settlement;
import com.splitmate.model.MemberBalance;
import com.splitmate.exception.InvalidSettlementException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class SettlementService {

    private final SettlementDAO settlementDAO;
    private final GroupMemberDAO groupMemberDAO;
    private final BalanceService balanceService;
    private final String dbPassword;

    public SettlementService(String dbPassword) {

        this.dbPassword = dbPassword;
        this.settlementDAO = new SettlementDAO();
        this.groupMemberDAO = new GroupMemberDAO(dbPassword);
        this.balanceService = new BalanceService(dbPassword);
    }

    public int recordSettlement(int groupId, int fromUserId,
                                int toUserId, BigDecimal amount)
            throws SQLException, InvalidSettlementException {

        // Validate group and user IDs

        if (groupId <= 0 || fromUserId <= 0 || toUserId <= 0) {

            throw new InvalidSettlementException(
                    "Invalid group or user ID.");
        }

        // Prevent self-payment

        if (fromUserId == toUserId) {

            throw new InvalidSettlementException(
                    "Sender and receiver cannot be the same.");
        }

        // Validate settlement amount

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new InvalidSettlementException(
                    "Settlement amount must be greater than zero.");
        }

        if (amount.stripTrailingZeros().scale() > 2) {

            throw new InvalidSettlementException(
                    "Amount cannot have more than two decimal places.");
        }

        // Validate group membership

        if (!groupMemberDAO.isMember(groupId, fromUserId)) {

            throw new InvalidSettlementException(
                    "Sender is not a member of this group.");
        }

        if (!groupMemberDAO.isMember(groupId, toUserId)) {

            throw new InvalidSettlementException(
                    "Receiver is not a member of this group.");
        }

        // Retrieve current outstanding balances

        List<MemberBalance> balances;

        try {

            balances = balanceService.calculateBalances(groupId);

        } catch (SQLException e) {

            throw e;

        } catch (Exception e) {

            throw new InvalidSettlementException(
                    "Unable to calculate outstanding balances: "
                            + e.getMessage());
        }

        BigDecimal senderBalance = null;
        BigDecimal receiverBalance = null;

        for (MemberBalance balance : balances) {

            if (balance.getUserId() == fromUserId) {

                senderBalance = balance.getNetBalance();
            }

            if (balance.getUserId() == toUserId) {

                receiverBalance = balance.getNetBalance();
            }
        }

        if (senderBalance == null || receiverBalance == null) {

            throw new InvalidSettlementException(
                    "Member balance could not be found.");
        }

        // Sender must have an outstanding debt

        if (senderBalance.compareTo(BigDecimal.ZERO) >= 0) {

            throw new InvalidSettlementException(
                    "Sender has no outstanding amount to pay.");
        }

        // Receiver must have an outstanding credit

        if (receiverBalance.compareTo(BigDecimal.ZERO) <= 0) {

            throw new InvalidSettlementException(
                    "Receiver has no outstanding amount to receive.");
        }

        // Calculate maximum allowed settlement

        BigDecimal maximumAmount =
                senderBalance.abs().min(receiverBalance);

        if (amount.compareTo(maximumAmount) > 0) {

            throw new InvalidSettlementException(
                    "Settlement amount exceeds outstanding balance. "
                            + "Maximum allowed: Rs. "
                            + maximumAmount.toPlainString());
        }

        // Record validated settlement

        Settlement settlement = new Settlement(
                0,
                groupId,
                fromUserId,
                toUserId,
                amount,
                null
        );

        int settlementId =
                settlementDAO.addSettlement(
                        settlement, dbPassword);

        if (settlementId <= 0) {

            throw new SQLException(
                    "Settlement could not be recorded.");
        }

        return settlementId;
    }

    public List<Settlement> getSettlementHistory(int groupId)
            throws SQLException, InvalidSettlementException {

        if (groupId <= 0) {

            throw new InvalidSettlementException(
                    "Invalid group ID.");
        }

        return settlementDAO.getSettlementHistory(
                groupId, dbPassword);
    }
}