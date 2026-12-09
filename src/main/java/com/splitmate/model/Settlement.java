
package com.splitmate.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Settlement {

    private int settlementId;
    private int groupId;
    private int fromUserId;
    private int toUserId;
    private BigDecimal amount;
    private Timestamp settlementDate;

    public Settlement(int settlementId, int groupId,
                      int fromUserId, int toUserId,
                      BigDecimal amount, Timestamp settlementDate) {

        this.settlementId = settlementId;
        this.groupId = groupId;
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.amount = amount;
        this.settlementDate = settlementDate;
    }

    public int getSettlementId() {
        return settlementId;
    }

    public void setSettlementId(int settlementId) {
        this.settlementId = settlementId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(int fromUserId) {
        this.fromUserId = fromUserId;
    }

    public int getToUserId() {
        return toUserId;
    }

    public void setToUserId(int toUserId) {
        this.toUserId = toUserId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Timestamp getSettlementDate() {
        return settlementDate;
    }

    public void setSettlementDate(Timestamp settlementDate) {
        this.settlementDate = settlementDate;
    }

    @Override
    public String toString() {
        return "Settlement{" +
                "settlementId=" + settlementId +
                ", groupId=" + groupId +
                ", fromUserId=" + fromUserId +
                ", toUserId=" + toUserId +
                ", amount=" + amount +
                ", settlementDate=" + settlementDate +
                '}';
    }
}
