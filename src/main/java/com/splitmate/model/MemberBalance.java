package com.splitmate.model;

import java.math.BigDecimal;

public class MemberBalance {

    private int userId;
    private String userName;
    private BigDecimal totalPaid;
    private BigDecimal totalShare;
    private BigDecimal netBalance;

    public MemberBalance(int userId, String userName,
                         BigDecimal totalPaid,
                         BigDecimal totalShare,
                         BigDecimal netBalance) {
        this.userId = userId;
        this.userName = userName;
        this.totalPaid = totalPaid;
        this.totalShare = totalShare;
        this.netBalance = netBalance;
    }

    public int getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public BigDecimal getTotalPaid() {
        return totalPaid;
    }

    public BigDecimal getTotalShare() {
        return totalShare;
    }

    public BigDecimal getNetBalance() {
        return netBalance;
    }

    @Override
    public String toString() {
        return "MemberBalance{" +
                "userId=" + userId +
                ", userName='" + userName + '\'' +
                ", totalPaid=" + totalPaid +
                ", totalShare=" + totalShare +
                ", netBalance=" + netBalance +
                '}';
    }
}