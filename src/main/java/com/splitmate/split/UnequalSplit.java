
package com.splitmate.split;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Expense Management and Splitting
 * Developed By : Dhani
 * Updated on : 9-12-2026
 */

public class UnequalSplit implements SplitStrategy {

    @Override
    public Map<Integer, BigDecimal> calculateShares(
            BigDecimal totalAmount,
            List<Integer> memberIds,
            Map<Integer, BigDecimal> values) {

        if (values == null || values.size() != memberIds.size()) {
            throw new IllegalArgumentException(
                    "Enter amount for every member!");
        }

        Map<Integer, BigDecimal> shares = new LinkedHashMap<>();
        BigDecimal sum = BigDecimal.ZERO;

        for (int memberId : memberIds) {

            BigDecimal amount = values.get(memberId);

            if (amount == null ||
                    amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Invalid member amount!");
            }

            if (amount.scale() > 2) {
                throw new IllegalArgumentException(
                        "Amount can have maximum 2 decimal places!");
            }

            shares.put(memberId, amount);
            sum = sum.add(amount);
        }

        if (sum.compareTo(totalAmount) != 0) {
            throw new IllegalArgumentException(
                    "Total member shares must equal expense amount!");
        }

        return shares;
    }
}

