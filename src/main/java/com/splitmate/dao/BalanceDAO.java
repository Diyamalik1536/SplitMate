package com.splitmate.dao;

import com.splitmate.model.Expense;
import com.splitmate.model.ExpenseSplit;
import com.splitmate.model.MemberBalance;
import com.splitmate.model.Settlement;
import com.splitmate.model.User;
import com.splitmate.split.EqualSplit;

import java.math.BigDecimal;
import java.util.*;

public class BalanceDAO {

    private final ExpenseDAO expenseDAO;
    private final GroupMemberDAO groupMemberDAO;
    private final ExpenseSplitDAO expenseSplitDAO;
    private final SettlementDAO settlementDAO;
    private final String dbPassword;

    public BalanceDAO(String dbPassword) {

        this.dbPassword = dbPassword;
        this.expenseDAO = new ExpenseDAO();
        this.groupMemberDAO = new GroupMemberDAO(dbPassword);
        this.expenseSplitDAO = new ExpenseSplitDAO();
        this.settlementDAO = new SettlementDAO();
    }

    public List<MemberBalance> calculateBalances(int groupId)
            throws Exception {

        List<User> members =
                groupMemberDAO.viewGroupMembers(groupId);

        if (members.isEmpty()) {
            throw new IllegalArgumentException(
                    "No members found in this group.");
        }

        List<Integer> memberIds = new ArrayList<>();

        Map<Integer, BigDecimal> totalPaid = new HashMap<>();
        Map<Integer, BigDecimal> totalShare = new HashMap<>();
        Map<Integer, BigDecimal> settlementAdjustment =
                new HashMap<>();

        for (User member : members) {

            int userId = member.getUserId();

            memberIds.add(userId);

            totalPaid.put(userId, BigDecimal.ZERO);
            totalShare.put(userId, BigDecimal.ZERO);
            settlementAdjustment.put(userId, BigDecimal.ZERO);
        }

        List<Expense> expenses =
                expenseDAO.getExpensesByGroup(
                        groupId, dbPassword);

        for (Expense expense : expenses) {

            int payerId = expense.getPaidByUserId();

            if (!totalPaid.containsKey(payerId)) {
                throw new IllegalStateException(
                        "Expense payer is not a current group member.");
            }

            totalPaid.put(
                    payerId,
                    totalPaid.get(payerId)
                            .add(expense.getAmount())
            );

            // Retrieve actual saved expense shares

            List<ExpenseSplit> savedSplits =
                    expenseSplitDAO.getSplitDetails(
                            expense.getExpenseId(),
                            dbPassword);

            Map<Integer, BigDecimal> shares =
                    new HashMap<>();

            if (!savedSplits.isEmpty()) {

                for (ExpenseSplit split : savedSplits) {

                    shares.put(
                            split.getUserId(),
                            split.getShareAmount()
                    );
                }

            } else {

                // Default equal split for expenses
                // without saved split details

                EqualSplit equalSplit = new EqualSplit();

                shares = equalSplit.calculateShares(
                        expense.getAmount(),
                        memberIds,
                        new HashMap<>()
                );
            }

            BigDecimal shareSum = BigDecimal.ZERO;

            for (Map.Entry<Integer, BigDecimal> entry
                    : shares.entrySet()) {

                int userId = entry.getKey();

                if (!totalShare.containsKey(userId)) {
                    throw new IllegalStateException(
                            "Expense share belongs to a non-member.");
                }

                BigDecimal share = entry.getValue();

                if (share == null ||
                        share.compareTo(BigDecimal.ZERO) < 0) {

                    throw new IllegalStateException(
                            "Invalid saved expense share.");
                }

                shareSum = shareSum.add(share);

                totalShare.put(
                        userId,
                        totalShare.get(userId).add(share)
                );
            }

            if (shareSum.compareTo(expense.getAmount()) != 0) {

                throw new IllegalStateException(
                        "Saved shares do not match expense amount.");
            }
        }

        // Apply previously recorded settlement payments

        List<Settlement> settlements =
                settlementDAO.getSettlementHistory(
                        groupId, dbPassword);

        for (Settlement settlement : settlements) {

            int fromUserId = settlement.getFromUserId();
            int toUserId = settlement.getToUserId();

            BigDecimal amount = settlement.getAmount();

            if (!settlementAdjustment.containsKey(fromUserId)
                    || !settlementAdjustment.containsKey(toUserId)) {

                throw new IllegalStateException(
                        "Settlement contains a non-member.");
            }

            settlementAdjustment.put(
                    fromUserId,
                    settlementAdjustment.get(fromUserId)
                            .add(amount)
            );

            settlementAdjustment.put(
                    toUserId,
                    settlementAdjustment.get(toUserId)
                            .subtract(amount)
            );
        }

        // Calculate final outstanding balances

        List<MemberBalance> balances = new ArrayList<>();

        for (User member : members) {

            int userId = member.getUserId();

            BigDecimal paid = totalPaid.get(userId);
            BigDecimal share = totalShare.get(userId);

            BigDecimal net = paid.subtract(share)
                    .add(settlementAdjustment.get(userId));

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