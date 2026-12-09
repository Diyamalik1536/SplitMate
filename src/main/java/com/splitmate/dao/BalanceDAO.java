
package com.splitmate.dao;

import com.splitmate.model.Expense;
import com.splitmate.model.MemberBalance;
import com.splitmate.model.User;
import com.splitmate.split.EqualSplit;

import java.math.BigDecimal;
import java.util.*;

public class BalanceDAO {

    private final ExpenseDAO expenseDAO;
    private final GroupMemberDAO groupMemberDAO;
    private final String dbPassword;

    public BalanceDAO(String dbPassword) {
        this.dbPassword = dbPassword;
        this.expenseDAO = new ExpenseDAO();
        this.groupMemberDAO = new GroupMemberDAO(dbPassword);
    }

    public List<MemberBalance> calculateBalances(int groupId)
            throws Exception {

        List<User> members = groupMemberDAO.viewGroupMembers(groupId);

        if (members.isEmpty()) {
            throw new IllegalArgumentException(
                    "No members found in this group.");
        }

        List<Integer> memberIds = new ArrayList<>();
        Map<Integer, BigDecimal> totalPaid = new HashMap<>();
        Map<Integer, BigDecimal> totalShare = new HashMap<>();

        for (User member : members) {
            int userId = member.getUserId();

            memberIds.add(userId);
            totalPaid.put(userId, BigDecimal.ZERO);
            totalShare.put(userId, BigDecimal.ZERO);
        }

        List<Expense> expenses =
                expenseDAO.getExpensesByGroup(groupId, dbPassword);

        for (Expense expense : expenses) {

            int payerId = expense.getPaidByUserId();

            if (!totalPaid.containsKey(payerId)) {
                throw new IllegalStateException(
                        "Expense payer is not a current group member.");
            }

            totalPaid.put(
                    payerId,
                    totalPaid.get(payerId).add(expense.getAmount())
            );

            EqualSplit equalSplit = new EqualSplit();
            Map<Integer, BigDecimal> shares =
                    equalSplit.calculateShares(
                            expense.getAmount(), memberIds, new HashMap<>());

            for (Map.Entry<Integer, BigDecimal> entry
                    : shares.entrySet()) {

                int userId = entry.getKey();

                totalShare.put(
                        userId,
                        totalShare.get(userId).add(entry.getValue())
                );
            }
        }

        List<MemberBalance> balances = new ArrayList<>();

        for (User member : members) {

            int userId = member.getUserId();

            BigDecimal paid = totalPaid.get(userId);
            BigDecimal share = totalShare.get(userId);
            BigDecimal net = paid.subtract(share);

            balances.add(new MemberBalance(
                    userId,
                    member.getName(),
                    paid,
                    share,
                    net
            ));
        }

        return balances;
    }
}

