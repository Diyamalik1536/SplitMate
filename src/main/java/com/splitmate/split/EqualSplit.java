
package com.splitmate.split;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

public class EqualSplit implements SplitStrategy {

    @Override
    public Map<Integer, BigDecimal> calculateShares(
            BigDecimal totalAmount,
            List<Integer> memberIds,
            Map<Integer, BigDecimal> values) {

        // Validate total amount
        if (totalAmount == null ||
                totalAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero!");
        }

        if (totalAmount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than 2 decimal places!");
        }

        // Validate members
        if (memberIds == null || memberIds.isEmpty()) {

            throw new IllegalArgumentException(
                    "No group members found!");
        }

        Set<Integer> uniqueIds = new HashSet<>();

        for (Integer memberId : memberIds) {

            if (memberId == null || memberId <= 0) {
                throw new IllegalArgumentException(
                        "Invalid member ID!");
            }

            if (!uniqueIds.add(memberId)) {
                throw new IllegalArgumentException(
                        "Duplicate member IDs are not allowed!");
            }
        }

        // Convert amount into paise
        long totalPaise = totalAmount
                .movePointRight(2)
                .longValueExact();

        // Calculate equal shares
        long eachShare = totalPaise / memberIds.size();

        long remaining = totalPaise % memberIds.size();

        Map<Integer, BigDecimal> shares =
                new LinkedHashMap<>();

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

    // Static method for ConsoleMenu
    public static void displayShares(
            BigDecimal totalAmount,
            List<Integer> memberIds) {

        EqualSplit equalSplit = new EqualSplit();

        Map<Integer, BigDecimal> shares =
                equalSplit.calculateShares(
                        totalAmount,
                        memberIds,
                        null
                );

        System.out.println("\n----- Equal Expense Split -----");

        System.out.println(
                "Total Amount: Rs. " + totalAmount
        );

        for (Map.Entry<Integer, BigDecimal> entry
                : shares.entrySet()) {

            System.out.println(
                    "User ID " + entry.getKey()
                    + " : Rs. " + entry.getValue()
            );
        }

        System.out.println("-------------------------------");
    }
}
