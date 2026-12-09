
package com.splitmate.service;

import com.splitmate.dao.ExpenseDAO;
import com.splitmate.dao.ExpenseSplitDAO;

import com.splitmate.model.Expense;
import com.splitmate.model.ExpenseSplit;

import com.splitmate.split.EqualSplit;
import com.splitmate.split.UnequalSplit;
import com.splitmate.split.PercentageSplit;
import com.splitmate.split.SplitStrategy;

import java.math.BigDecimal;
import java.sql.SQLException;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Advanced Expense Splitting
 * Developed By : Dhani
 * Updated On   : 09-12-2026
 */

public class ExpenseSplitService {

    private final ExpenseSplitDAO splitDAO =
            new ExpenseSplitDAO();

    private final ExpenseDAO expenseDAO =
            new ExpenseDAO();


    // 1. Fetch group members

    public List<Integer> getGroupMemberIds(
            int groupId, String password) throws SQLException {

        if (groupId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid group ID!");
        }

        List<Integer> memberIds =
                splitDAO.getMemberIds(groupId, password);

        return memberIds;
    }


    // 2. Create expense split

    public void createSplit(
            int expenseId,
            int groupId,
            String splitType,
            Map<Integer, BigDecimal> values,
            String password) throws SQLException {

        // Validate IDs

        if (expenseId <= 0 || groupId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid expense ID or group ID!");
        }

        // Validate split type

        if (splitType == null || splitType.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Split type cannot be empty!");
        }

        String type = splitType.trim().toUpperCase();


        // Fetch expense details

        List<Expense> expenses =
                expenseDAO.getExpensesByGroup(
                        groupId, password);

        BigDecimal totalAmount = null;

        for (Expense expense : expenses) {

            if (expense.getExpenseId() == expenseId) {

                totalAmount = expense.getAmount();
                break;
            }
        }

        if (totalAmount == null) {
            throw new IllegalArgumentException(
                    "Expense not found in this group!");
        }

        if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Expense amount must be greater than zero!");
        }


        // Fetch group members

        List<Integer> memberIds =
                splitDAO.getMemberIds(
                        groupId, password);

        if (memberIds == null || memberIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "No members found in this group!");
        }


        // Select splitting strategy

        SplitStrategy strategy;

        Map<Integer, BigDecimal> percentages = null;

        switch (type) {

            case "EQUAL":

                strategy = new EqualSplit();

                break;

            case "UNEQUAL":

                strategy = new UnequalSplit();

                if (values == null || values.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Please provide individual amounts!");
                }

                break;

            case "PERCENTAGE":

                strategy = new PercentageSplit();

                if (values == null || values.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Please provide individual percentages!");
                }

                percentages = new HashMap<>(values);

                break;

            default:

                throw new IllegalArgumentException(
                        "Invalid split type! Use EQUAL, UNEQUAL or PERCENTAGE.");
        }


        // Calculate expense shares

        Map<Integer, BigDecimal> shares =
                strategy.calculateShares(
                        totalAmount,
                        memberIds,
                        values
                );

        if (shares == null || shares.isEmpty()) {
            throw new IllegalArgumentException(
                    "Unable to calculate expense shares!");
        }


        // Validate calculated shares

        BigDecimal distributedAmount = BigDecimal.ZERO;

        for (Map.Entry<Integer, BigDecimal> entry
                : shares.entrySet()) {

            if (entry.getValue() == null ||
                    entry.getValue().compareTo(BigDecimal.ZERO) < 0) {

                throw new IllegalArgumentException(
                        "Invalid calculated share!");
            }

            distributedAmount =
                    distributedAmount.add(entry.getValue());
        }

        if (distributedAmount.compareTo(totalAmount) != 0) {
            throw new IllegalArgumentException(
                    "Total shares do not match expense amount!");
        }


        // Save split details in database

        splitDAO.saveSplits(
                expenseId,
                groupId,
                type,
                shares,
                percentages,
                password
        );


        // Display calculated shares

        System.out.println("\nSplit saved successfully!");

        System.out.println("Split Type: " + type);

        System.out.println(
                "Total Expense: Rs. " + totalAmount);

        displayShares(shares);
    }


    // 3. Display calculated shares

    private void displayShares(
            Map<Integer, BigDecimal> shares) {

        System.out.println("\n--- Expense Split Details ---");

        for (Map.Entry<Integer, BigDecimal> entry
                : shares.entrySet()) {

            System.out.println(
                    "Member ID: " + entry.getKey()
                    + " | Share: Rs. " + entry.getValue()
            );
        }

        System.out.println("------------------------------");
    }


    // 4. View saved split details

    public void viewSplitDetails(
            int expenseId, String password) throws SQLException {

        if (expenseId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid expense ID!");
        }

        List<ExpenseSplit> splits =
                splitDAO.getSplitDetails(
                        expenseId, password);

        if (splits == null || splits.isEmpty()) {

            System.out.println(
                    "No split details found for this expense!");

            return;
        }

        System.out.println(
                "\n===== EXPENSE SPLIT DETAILS =====");

        BigDecimal total = BigDecimal.ZERO;

        for (ExpenseSplit split : splits) {

            System.out.println("-------------------------------");

            System.out.println(
                    "Member: " + split.getUserName());

            System.out.println(
                    "User ID: " + split.getUserId());

            System.out.println(
                    "Split Type: " + split.getSplitType());

            if (split.getPercentage() != null) {

                System.out.println(
                        "Percentage: "
                        + split.getPercentage() + "%");
            }

            System.out.println(
                    "Share Amount: Rs. "
                    + split.getShareAmount());

            if (split.getShareAmount() != null) {
                total = total.add(split.getShareAmount());
            }
        }

        System.out.println("-------------------------------");

        System.out.println(
                "Total Distributed: Rs. " + total);

        System.out.println(
                "================================");
    }
}
