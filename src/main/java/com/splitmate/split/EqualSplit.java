package com.splitmate.split;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EqualSplit implements SplitStrategy {

    @Override
    public Map<Integer, BigDecimal> calculateShares(
            BigDecimal totalAmount,
            List<Integer> memberIds,
            Map<Integer, BigDecimal> values) {

        if (totalAmount == null ||
                totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero!");
        }

        if (memberIds == null || memberIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "No group members found!");
        }

        long totalPaise = totalAmount
                .movePointRight(2)
                .longValueExact();

        long eachShare = totalPaise / memberIds.size();
        long remaining = totalPaise % memberIds.size();

        Map<Integer, BigDecimal> shares = new LinkedHashMap<>();

        for (int i = 0; i < memberIds.size(); i++) {
            long amount = eachShare;

            if (i < remaining) {
                amount++;
            }

            shares.put(
                    memberIds.get(i),
                    BigDecimal.valueOf(amount, 2)
            );
        }

        return shares;
    }

    // Display equal expense shares
    public void displayShares(
            BigDecimal totalAmount,
            List<Integer> memberIds) {

        Map<Integer, BigDecimal> shares =
                calculateShares(totalAmount, memberIds, null);

        System.out.println("\n----- Equal Expense Split -----");
        System.out.println("Total Amount: Rs. " + totalAmount);

        for (Map.Entry<Integer, BigDecimal> entry : shares.entrySet()) {
            System.out.println(
                    "User ID " + entry.getKey()
                    + " : Rs. " + entry.getValue()
            );
        }
    }
}