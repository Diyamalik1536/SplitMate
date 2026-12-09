
package com.splitmate.split;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Expense Management and Splitting
 * Developed By : Dhani
 * Updated on : 9-12-2026
 */

public interface SplitStrategy {

    Map<Integer, BigDecimal> calculateShares(
            BigDecimal totalAmount,
            List<Integer> memberIds,
            Map<Integer, BigDecimal> values
    );
}
