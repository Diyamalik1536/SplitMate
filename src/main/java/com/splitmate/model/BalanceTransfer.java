
package com.splitmate.model;

import java.math.BigDecimal;

public class BalanceTransfer {

    private int fromUserId;
    private String fromUserName;

    private int toUserId;
    private String toUserName;

    private BigDecimal amount;

    public BalanceTransfer(int fromUserId, String fromUserName,
                           int toUserId, String toUserName,
                           BigDecimal amount) {
        this.fromUserId = fromUserId;
        this.fromUserName = fromUserName;
        this.toUserId = toUserId;
        this.toUserName = toUserName;
        this.amount = amount;
    }

    public int getFromUserId() {
        return fromUserId;
    }

    public String getFromUserName() {
        return fromUserName;
    }

    public int getToUserId() {
        return toUserId;
    }

    public String getToUserName() {
        return toUserName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return fromUserName + " pays " + toUserName
                + " : Rs. " + amount;
    }
}
