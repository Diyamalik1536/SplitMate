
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

    private final ExpenseSplitDAO splitDAO = new ExpenseSplitDAO();
    private final ExpenseDAO expenseDAO = new ExpenseDAO();


    // 1. Fetch group members

    public List<Integer> getGroupMemberIds(
            int groupId, String password) throws SQLException {

        if (groupId <= 0) {
            throw new IllegalArgumentException("Invalid group ID!");
        }

        return splitDAO.getMemberIds(groupId, password);
    }


    // 2. Create expense split

    public void createSplit(
            int expenseId,
            int groupId,
            String splitType,
            Map<Integer, BigDecimal> values,
            String password) throws SQLException {

        if (expenseId <= 0 || groupId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid expense ID or group ID!");
        }

        if (splitType == null || splitType.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Split type cannot be empty!");
        }

        // Fetch expense amount

        List<Expense> expenses =
                expenseDAO.getExpensesByGroup(groupId, password);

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
                splitDAO.getMemberIds(groupId, password);

        if (memberIds == null || memberIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "No members found in this group!");
        }


        // Select splitting strategy

        SplitStrategy strategy;

        Map<Integer, BigDecimal> percentages = null;

        if (splitType.equalsIgnoreCase("EQUAL")) {

            strategy = new EqualSplit();

        } else if (splitType.equalsIgnoreCase("UNEQUAL")) {

            strategy = new UnequalSplit();

            if (values == null || values.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please provide individual amounts!");
            }

        } else if (splitType.equalsIgnoreCase("PERCENTAGE")) {

            strategy = new PercentageSplit();

            if (values == null || values.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please provide individual percentages!");
            }

            percentages = values;

        } else {

            throw new IllegalArgumentException(
                    "Invalid split type! Use EQUAL, UNEQUAL or PERCENTAGE.");
        }


        // Calculate shares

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


        // Save split details

        splitDAO.saveSplits(
                expenseId,
                groupId,
                splitType.toUpperCase(),
                shares,
                percentages,
                password
        );


        // Display calculated shares

        System.out.println("\nSplit saved successfully!");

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
                splitDAO.getSplitDetails(expenseId, password);

        if (splits == null || splits.isEmpty()) {

            System.out.println(
                    "No split details found for this expense!");

            return;
        }

        System.out.println("\n===== EXPENSE SPLIT DETAILS =====");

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
        }

        System.out.println("================================");
    }
}
