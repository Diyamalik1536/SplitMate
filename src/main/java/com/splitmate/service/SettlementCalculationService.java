
package com.splitmate.service;

import com.splitmate.dao.SettlementDAO;
import com.splitmate.model.BalanceTransfer;
import com.splitmate.model.MemberBalance;
import com.splitmate.model.Settlement;

import java.math.BigDecimal;
import java.util.*;

public class SettlementCalculationService {

    private final BalanceService balanceService;
    private final SettlementDAO settlementDAO;
    private final String dbPassword;

    public SettlementCalculationService(String dbPassword) {
        this.dbPassword = dbPassword;
        this.balanceService = new BalanceService(dbPassword);
        this.settlementDAO = new SettlementDAO();
    }

    public List<BalanceTransfer> calculateWhoOwesWhom(int groupId)
            throws Exception {

        List<MemberBalance> balances =
                balanceService.calculateBalances(groupId);

        Map<Integer, BigDecimal> netBalances = new HashMap<>();
        Map<Integer, String> names = new HashMap<>();

        for (MemberBalance member : balances) {
            netBalances.put(
                    member.getUserId(),
                    member.getNetBalance()
            );
            names.put(member.getUserId(), member.getUserName());
        }

        // Adjust balances using previously recorded settlements.
        List<Settlement> settlements =
                settlementDAO.getSettlementHistory(groupId, dbPassword);

        for (Settlement settlement : settlements) {

            int from = settlement.getFromUserId();
            int to = settlement.getToUserId();
            BigDecimal amount = settlement.getAmount();

            if (netBalances.containsKey(from)
                    && netBalances.containsKey(to)) {

                netBalances.put(
                        from,
                        netBalances.get(from).add(amount)
                );

                netBalances.put(
                        to,
                        netBalances.get(to).subtract(amount)
                );
            }
        }

        List<Integer> debtors = new ArrayList<>();
        List<Integer> creditors = new ArrayList<>();

        for (Map.Entry<Integer, BigDecimal> entry
                : netBalances.entrySet()) {

            if (entry.getValue().compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(entry.getKey());
            } else if (entry.getValue().compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(entry.getKey());
            }
        }

        List<BalanceTransfer> transfers = new ArrayList<>();

        int i = 0;
        int j = 0;

        while (i < debtors.size() && j < creditors.size()) {

            int debtor = debtors.get(i);
            int creditor = creditors.get(j);

            BigDecimal debt =
                    netBalances.get(debtor).abs();

            BigDecimal credit =
                    netBalances.get(creditor);

            BigDecimal amount = debt.min(credit);

            transfers.add(new BalanceTransfer(
                    debtor,
                    names.get(debtor),
                    creditor,
                    names.get(creditor),
                    amount
            ));

            netBalances.put(
                    debtor,
                    netBalances.get(debtor).add(amount)
            );

            netBalances.put(
                    creditor,
                    netBalances.get(creditor).subtract(amount)
            );

            if (netBalances.get(debtor).compareTo(BigDecimal.ZERO) == 0) {
                i++;
            }

            if (netBalances.get(creditor).compareTo(BigDecimal.ZERO) == 0) {
                j++;
            }
        }

        return transfers;
    }

    public void displayWhoOwesWhom(int groupId) throws Exception {

        List<BalanceTransfer> transfers =
                calculateWhoOwesWhom(groupId);

        System.out.println("\n========== WHO OWES WHOM ==========");

        if (transfers.isEmpty()) {
            System.out.println("Everyone is settled!");
        } else {
            for (BalanceTransfer transfer : transfers) {
                System.out.println(transfer);
            }
        }

        System.out.println("===================================");
    }
}
