
package com.splitmate.split;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Expense Management and Splitting
 * Developed By : Dhani
 * Updated on : 9-12-2026
 */

public class PercentageSplit implements SplitStrategy {

    @Override
    public Map<Integer, BigDecimal> calculateShares(
            BigDecimal totalAmount,
            List<Integer> memberIds,
            Map<Integer, BigDecimal> values) {

        if (values == null || values.size() != memberIds.size()) {
            throw new IllegalArgumentException(
                    "Enter percentage for every member!");
        }

        BigDecimal totalPercentage = BigDecimal.ZERO;

        for (int memberId : memberIds) {

            BigDecimal percentage = values.get(memberId);

            if (percentage == null ||
                    percentage.compareTo(BigDecimal.ZERO) < 0 ||
                    percentage.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException(
                        "Percentage must be between 0 and 100!");
            }

            totalPercentage = totalPercentage.add(percentage);
        }

        if (totalPercentage.compareTo(new BigDecimal("100")) != 0) {
            throw new IllegalArgumentException(
                    "Total percentage must be exactly 100!");
        }

        Map<Integer, BigDecimal> shares = new LinkedHashMap<>();

        BigDecimal assignedAmount = BigDecimal.ZERO;

        for (int i = 0; i < memberIds.size(); i++) {

            int memberId = memberIds.get(i);

            BigDecimal share;

            if (i == memberIds.size() - 1) {

                share = totalAmount.subtract(assignedAmount);

            } else {

                BigDecimal percentage = values.get(memberId);

                share = totalAmount.multiply(percentage)
                        .divide(new BigDecimal("100"), 2,
                                RoundingMode.HALF_UP);

                assignedAmount = assignedAmount.add(share);
            }

            shares.put(memberId, share);
        }

        return shares;
    }
}
