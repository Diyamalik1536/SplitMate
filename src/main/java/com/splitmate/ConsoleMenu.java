package com.splitmate;

import com.splitmate.dao.GroupDAO;
import com.splitmate.dao.UserDAO;

import com.splitmate.model.User;
import com.splitmate.model.Settlement;

import com.splitmate.service.GroupService;
import com.splitmate.service.GroupMemberService;
import com.splitmate.service.ExpenseService;
import com.splitmate.service.BudgetService;
import com.splitmate.service.BudgetAlert;
import com.splitmate.service.CategoryReport;
import com.splitmate.service.BalanceService;
import com.splitmate.service.SettlementService;
import com.splitmate.service.SettlementCalculationService;
import com.splitmate.service.ExpenseSplitService;
import com.splitmate.service.MemberExpenseReport;
import com.splitmate.service.DateExpenseReport;
import com.splitmate.service.HighestCategoryReport;
import com.splitmate.service.FinancialReportExporter;
import com.splitmate.service.ReportTask;
import com.splitmate.dao.GroupMemberDAO;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.splitmate.split.EqualSplit;

import java.math.BigDecimal;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Console Menu
 * Updated On   : 09-12-2026
 */

public class ConsoleMenu {

    private final GroupService groupService = new GroupService();
    private final GroupDAO groupDAO = new GroupDAO();
    private final ExpenseService expenseService = new ExpenseService();

    private final BudgetService budgetService = new BudgetService();
    private final BudgetAlert budgetAlert = new BudgetAlert();
    private final CategoryReport categoryReport = new CategoryReport();

    public void showMenu(String password) {

        Scanner scanner = new Scanner(System.in);

        UserDAO userDAO = new UserDAO(password);

        BalanceService balanceService = new BalanceService(password);

        SettlementService settlementService =
                new SettlementService(password);

        SettlementCalculationService settlementCalculationService =
                new SettlementCalculationService(password);

        GroupMemberService groupMemberService =
                new GroupMemberService(password);

        ExpenseSplitService expenseSplitService =
                new ExpenseSplitService();

        while (true) {

            System.out.println("\n========== SPLITMATE ==========");

            System.out.println("1. Create Group");
            System.out.println("2. View All Groups");
            System.out.println("3. Update Group Budget");

            System.out.println("4. Add Expense");
            System.out.println("5. View Group Expenses");
            System.out.println("6. Update Expense");
            System.out.println("7. Delete Expense");

            System.out.println("8. Equal Split");

            System.out.println("9. View Budget Summary");
            System.out.println("10. Check Budget Alerts");
            System.out.println("11. View Category Expense Report");

            System.out.println("12. Add User");
            System.out.println("13. View All Users");
            System.out.println("14. Find User by ID");

            System.out.println("15. Add Member to Group");
            System.out.println("16. Remove Member from Group");
            System.out.println("17. View Group Members");
            System.out.println("18. View Complete Group Details");

            System.out.println("\n--- Advanced Expense Splitting ---");
            System.out.println("19. Automatic Equal Split");
            System.out.println("20. Unequal Split");
            System.out.println("21. Percentage-Based Split");
            System.out.println("22. View Expense Split Details");

            System.out.println("\n--- Settlement Management ---");
            System.out.println("23. Calculate Individual Member Balance");
            System.out.println("24. Who Owes Whom");
            System.out.println("25. Record Settlement Payment");
            System.out.println("26. View Settlement History");

            System.out.println("\n--- Advanced Financial Reports ---");
            System.out.println("27. Member-Wise Expense Report");
            System.out.println("28. Date-Wise Expense Report");
            System.out.println("29. Highest Expense Category");
            System.out.println("30. Export Financial Report to CSV");
            System.out.println("31. Generate Reports Using Thread");
            System.out.println("32. Exit");

            System.out.println("===============================");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1": {

                        System.out.print("Enter group name: ");
                        String name = scanner.nextLine();

                        System.out.print("Enter total budget: ");
                        BigDecimal budget =
                                new BigDecimal(scanner.nextLine().trim());

                        boolean created =
                                groupService.createGroup(name, budget, password);

                        System.out.println(created
                                ? "Group created successfully!"
                                : "Group creation failed.");

                        break;
                    }

                    case "2": {

                        System.out.println("\n--- All Groups ---");
                        groupDAO.viewGroups(password);

                        break;
                    }

                    case "3": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter new budget: ");
                        BigDecimal budget =
                                new BigDecimal(scanner.nextLine().trim());

                        boolean updated =
                                groupService.updateGroupBudget(
                                        groupId, budget, password);

                        System.out.println(updated
                                ? "Budget updated successfully!"
                                : "Budget update failed.");

                        break;
                    }

                    case "4": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter description: ");
                        String description = scanner.nextLine();

                        System.out.print(
                                "Enter category (Food/Travel/Hotel/Shopping/Other): ");
                        String category = scanner.nextLine();

                        System.out.print("Enter amount: ");
                        BigDecimal amount =
                                new BigDecimal(scanner.nextLine().trim());

                        System.out.print("Enter paid by user ID: ");
                        int userId =
                                Integer.parseInt(scanner.nextLine().trim());

                        boolean added = expenseService.addExpense(
                                groupId, description, category,
                                amount, userId, password);

                        System.out.println(added
                                ? "Expense added successfully!"
                                : "Expense addition failed.");

                        break;
                    }

                    case "5": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        expenseService.viewExpenses(groupId, password);

                        break;
                    }

                    case "6": {

                        System.out.print("Enter expense ID: ");
                        int expenseId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter new description: ");
                        String description = scanner.nextLine();

                        System.out.print("Enter new category: ");
                        String category = scanner.nextLine();

                        System.out.print("Enter new amount: ");
                        BigDecimal amount =
                                new BigDecimal(scanner.nextLine().trim());

                        boolean updated = expenseService.updateExpense(
                                expenseId, description, category,
                                amount, password);

                        System.out.println(updated
                                ? "Expense updated successfully!"
                                : "Expense update failed.");

                        break;
                    }

                    case "7": {

                        System.out.print("Enter expense ID to delete: ");
                        int expenseId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Confirm deletion (yes/no): ");
                        String confirmation = scanner.nextLine();

                        if (!confirmation.equalsIgnoreCase("yes")) {
                            System.out.println("Deletion cancelled.");
                            break;
                        }

                        boolean deleted =
                                expenseService.deleteExpense(expenseId, password);

                        System.out.println(deleted
                                ? "Expense deleted successfully!"
                                : "Expense deletion failed.");

                        break;
                    }

                    case "8": {

                        System.out.print("Enter total expense amount: ");
                        BigDecimal amount =
                                new BigDecimal(scanner.nextLine().trim());

                        System.out.print("Enter number of members: ");
                        int count =
                                Integer.parseInt(scanner.nextLine().trim());

                        if (count <= 0) {
                            System.out.println("Invalid member count!");
                            break;
                        }

                        List<Integer> memberIds = new ArrayList<>();

                        for (int i = 1; i <= count; i++) {

                            System.out.print("Enter member " + i + " ID: ");
                            memberIds.add(
                                    Integer.parseInt(scanner.nextLine().trim()));
                        }

                        EqualSplit.displayShares(amount, memberIds);

                        break;
                    }

                    case "9": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        budgetService.displayBudgetSummary(groupId, password);

                        break;
                    }

                    case "10": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        budgetAlert.checkBudgetAlert(groupId, password);

                        break;
                    }

                    case "11": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        categoryReport.displayCategoryReport(groupId, password);

                        break;
                    }

                    case "12": {

                        System.out.print("Enter user name: ");
                        String name = scanner.nextLine().trim();

                        System.out.print("Enter email: ");
                        String email = scanner.nextLine().trim();

                        if (name.isEmpty()) {
                            System.out.println("Name cannot be empty!");
                            break;
                        }

                        if (email.length() > 255 ||
                                !email.matches(
                                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

                            System.out.println("Invalid email address!");
                            break;
                        }

                        if (userDAO.emailExists(email)) {
                            System.out.println("Email already exists!");
                            break;
                        }

                        User user = new User(name, email);

                        int userId = userDAO.addUser(user);

                        if (userId > 0) {
                            System.out.println("User added successfully!");
                            System.out.println("Generated User ID: " + userId);
                        } else {
                            System.out.println("User addition failed.");
                        }

                        break;
                    }

                    case "13": {

                        List<User> users = userDAO.getAllUsers();

                        if (users.isEmpty()) {
                            System.out.println("No users found.");
                            break;
                        }

                        for (User user : users) {
                            System.out.println("--------------------");
                            System.out.println("User ID: " + user.getUserId());
                            System.out.println("Name: " + user.getName());
                            System.out.println("Email: " + user.getEmail());
                        }

                        break;
                    }

                    case "14": {

                        System.out.print("Enter user ID: ");
                        int userId =
                                Integer.parseInt(scanner.nextLine().trim());

                        User user = userDAO.getUserById(userId);

                        if (user == null) {
                            System.out.println("User not found.");
                        } else {
                            System.out.println("User ID: " + user.getUserId());
                            System.out.println("Name: " + user.getName());
                            System.out.println("Email: " + user.getEmail());
                        }

                        break;
                    }

                    case "15": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter user ID: ");
                        int userId =
                                Integer.parseInt(scanner.nextLine().trim());

                        boolean added =
                                groupMemberService.addMember(groupId, userId);

                        System.out.println(added
                                ? "Member added successfully!"
                                : "Member addition failed.");

                        break;
                    }

                    case "16": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter user ID to remove: ");
                        int userId =
                                Integer.parseInt(scanner.nextLine().trim());

                        boolean removed =
                                groupMemberService.removeMember(groupId, userId);

                        System.out.println(removed
                                ? "Member removed successfully!"
                                : "Member removal failed.");

                        break;
                    }

                    case "17": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        groupMemberService.viewGroupMembers(groupId);

                        break;
                    }

                    case "18": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        groupService.viewGroupDetails(groupId, password);

                        break;
                    }

                    // Advanced Expense Splitting

                    case "19": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter expense ID: ");
                        int expenseId =
                                Integer.parseInt(scanner.nextLine().trim());

                        expenseSplitService.createSplit(
                                expenseId,
                                groupId,
                                "EQUAL",
                                new HashMap<Integer, BigDecimal>(),
                                password
                        );

                        break;
                    }

                    case "20": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter expense ID: ");
                        int expenseId =
                                Integer.parseInt(scanner.nextLine().trim());

                        List<Integer> memberIds =
                                expenseSplitService.getGroupMemberIds(
                                        groupId, password);

                        if (memberIds.isEmpty()) {
                            System.out.println("No group members found!");
                            break;
                        }

                        Map<Integer, BigDecimal> unequalShares =
                                new HashMap<>();

                        for (int memberId : memberIds) {

                            System.out.print(
                                    "Enter amount for User ID "
                                            + memberId + ": ");

                            BigDecimal amount =
                                    new BigDecimal(scanner.nextLine().trim());

                            unequalShares.put(memberId, amount);
                        }

                        expenseSplitService.createSplit(
                                expenseId,
                                groupId,
                                "UNEQUAL",
                                unequalShares,
                                password
                        );

                        break;
                    }

                    case "21": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter expense ID: ");
                        int expenseId =
                                Integer.parseInt(scanner.nextLine().trim());

                        List<Integer> memberIds =
                                expenseSplitService.getGroupMemberIds(
                                        groupId, password);

                        if (memberIds.isEmpty()) {
                            System.out.println("No group members found!");
                            break;
                        }

                        Map<Integer, BigDecimal> percentages =
                                new HashMap<>();

                        for (int memberId : memberIds) {

                            System.out.print(
                                    "Enter percentage for User ID "
                                            + memberId + ": ");

                            BigDecimal percentage =
                                    new BigDecimal(scanner.nextLine().trim());

                            percentages.put(memberId, percentage);
                        }

                        expenseSplitService.createSplit(
                                expenseId,
                                groupId,
                                "PERCENTAGE",
                                percentages,
                                password
                        );

                        break;
                    }

                    case "22": {

                        System.out.print("Enter expense ID: ");
                        int expenseId =
                                Integer.parseInt(scanner.nextLine().trim());

                        expenseSplitService.viewSplitDetails(
                                expenseId, password);

                        break;
                    }

                    // Settlement Management

                    case "23": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        balanceService.displayBalances(groupId);

                        break;
                    }

                    case "24": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        settlementCalculationService.displayWhoOwesWhom(
                                groupId);

                        break;
                    }

                    case "25": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter sender user ID: ");
                        int fromUserId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter receiver user ID: ");
                        int toUserId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter settlement amount: ");
                        BigDecimal amount =
                                new BigDecimal(scanner.nextLine().trim());

                        int settlementId =
                                settlementService.recordSettlement(
                                        groupId,
                                        fromUserId,
                                        toUserId,
                                        amount
                                );

                        System.out.println(
                                "Settlement recorded! ID: " + settlementId);

                        break;
                    }

                    case "26": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        List<Settlement> history =
                                settlementService.getSettlementHistory(groupId);

                        if (history.isEmpty()) {
                            System.out.println("No settlement history found.");
                        } else {
                            for (Settlement settlement : history) {
                                System.out.println(settlement);
                            }
                        }

                        break;
                    }

                    // Advanced Financial Reports
                    case "27":
                    case "28":
                    case "29":
                    case "30":
                    case "31": {
                        System.out.print("Enter group ID: ");
                        int groupId = Integer.parseInt(scanner.nextLine().trim());
                        if (groupId <= 0 || !new GroupMemberDAO(password).groupExists(groupId)) {
                            System.out.println("Invalid group ID or group not found!");
                            break;
                        }
                        switch (choice) {
                            case "27":
                                new MemberExpenseReport().displayReport(groupId, password);
                                break;
                            case "28": {
                                System.out.print("Enter start date (YYYY-MM-DD): ");
                                LocalDate startDate = LocalDate.parse(scanner.nextLine().trim());
                                System.out.print("Enter end date (YYYY-MM-DD): ");
                                LocalDate endDate = LocalDate.parse(scanner.nextLine().trim());
                                if (startDate.isAfter(endDate)) {
                                    System.out.println("Start date cannot be after end date!");
                                    break;
                                }
                                new DateExpenseReport().displayReport(groupId, startDate, endDate, password);
                                break;
                            }
                            case "29":
                                new HighestCategoryReport().displayReport(groupId, password);
                                break;
                            case "30":
                                new FinancialReportExporter().exportReport(groupId, password);
                                break;
                            case "31": {
                                Thread reportThread = new Thread(new ReportTask(groupId, password), "SplitMate-Report-Thread");
                                reportThread.start();
                                try {
                                    reportThread.join();
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                    System.out.println("Report wait interrupted. Exiting menu.");
                                    return;
                                }
                                break;
                            }
                        }
                        break;
                    }

                    case "32": {

                        System.out.println("Thank you for using SplitMate!");
                        return;
                    }

                    default:
                        System.out.println("Invalid choice! Try again.");
                }

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date! Use YYYY-MM-DD.");

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input! Please enter valid numbers.");

            } catch (IllegalArgumentException e) {

                System.out.println("Error: " + e.getMessage());

            } catch (SQLException e) {

                System.out.println("Database error: " + e.getMessage());

            } catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
