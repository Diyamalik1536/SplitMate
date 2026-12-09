
package com.splitmate.service;

import java.time.LocalDate;

 /*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Budget tracking and reports
 * Developed By : Gitanshi
 * Date         : 9-12-2026
 */   

public class ReportTask implements Runnable {

    private final int groupId;
    private final String password;

    public ReportTask(int groupId, String password) {
        this.groupId = groupId;
        this.password = password;
    }

    @Override
    public void run() {

        System.out.println(
                "\nReport task started on thread: "
                        + Thread.currentThread().getName());

        MemberExpenseReport memberReport =
                new MemberExpenseReport();

        DateExpenseReport dateReport =
                new DateExpenseReport();

        HighestCategoryReport highestReport =
                new HighestCategoryReport();

        memberReport.displayReport(groupId, password);

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(1);

        dateReport.displayReport(
                groupId, startDate, endDate, password);

        highestReport.displayReport(groupId, password);

        System.out.println("\nAll reports completed.");

    }
}
