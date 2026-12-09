
package com.splitmate.service;

import com.splitmate.dao.BalanceDAO;
import com.splitmate.model.MemberBalance;

import java.util.List;

public class BalanceService {

    private final BalanceDAO balanceDAO;

    public BalanceService(String dbPassword) {
        balanceDAO = new BalanceDAO(dbPassword);
    }

    // Calculate individual member balances
    public List<MemberBalance> calculateBalances(int groupId)
            throws Exception {

        if (groupId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid group ID.");
        }

        return balanceDAO.calculateBalances(groupId);
    }

    // Display individual member balances
    public void displayBalances(int groupId) throws Exception {

        List<MemberBalance> balances =
                calculateBalances(groupId);

        System.out.println("\n========== MEMBER BALANCES ==========");

        for (MemberBalance balance : balances) {

            System.out.println("\nMember: " + balance.getUserName());
            System.out.println("Total Paid: " + balance.getTotalPaid());
            System.out.println("Total Share: " + balance.getTotalShare());

            if (balance.getNetBalance().compareTo(
                    java.math.BigDecimal.ZERO) > 0) {

                System.out.println("Will Receive: "
                        + balance.getNetBalance());

            } else if (balance.getNetBalance().compareTo(
                    java.math.BigDecimal.ZERO) < 0) {

                System.out.println("Owes: "
                        + balance.getNetBalance().abs());

            } else {

                System.out.println("Status: Settled");
            }
        }

        System.out.println("\n=====================================");
    }
}
