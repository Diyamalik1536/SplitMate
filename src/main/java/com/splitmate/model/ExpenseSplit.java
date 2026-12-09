
package com.splitmate.model;

import java.math.BigDecimal;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Expense Management and Splitting
 * Developed By : Dhani
 * Updated on : 9-12-2026
 */

public class ExpenseSplit {

    private int splitId;
    private int expenseId;
    private int userId;
    private String userName;
    private String splitType;
    private BigDecimal percentage;
    private BigDecimal shareAmount;

    public ExpenseSplit(int expenseId, int userId,
                        String splitType, BigDecimal percentage,
                        BigDecimal shareAmount) {

        this.expenseId = expenseId;
        this.userId = userId;
        this.splitType = splitType;
        this.percentage = percentage;
        this.shareAmount = shareAmount;
    }

    public int getSplitId() {
        return splitId;
    }

    public int getExpenseId() {
        return expenseId;
    }

    public int getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getSplitType() {
        return splitType;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public BigDecimal getShareAmount() {
        return shareAmount;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
