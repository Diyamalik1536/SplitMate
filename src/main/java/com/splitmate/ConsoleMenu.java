
package com.splitmate;

import com.splitmate.dao.GroupDAO;
import com.splitmate.dao.UserDAO;
import com.splitmate.model.User;
import com.splitmate.service.GroupService;
import com.splitmate.service.GroupMemberService;
import com.splitmate.service.ExpenseService;
import com.splitmate.service.BudgetService;
import com.splitmate.service.BudgetAlert;
import com.splitmate.service.CategoryReport;
import com.splitmate.split.EqualSplit;
import com.splitmate.service.BalanceService;
import com.splitmate.service.SettlementService;
import com.splitmate.service.SettlementCalculationService;
import com.splitmate.model.Settlement;
import java.sql.Timestamp;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Console Menu
 * Developed By : Diya
 * Date         : 18-11-2026
 * Evaluation   : 1 and 2
 * Last Updated : 08-12-2026
 *
 * Integration:
 * Group Management - Diya
 * Expense Management & Equal Split - Dhani
 * Budget Analytics, Alerts & Category Report - Gitanshi
 * User Management - Pranjal
 *
 * Evaluation 2:
 * Group Membership & Complete Group Details - Diya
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

            // Evaluation 2: Group Membership Management

            System.out.println("15. Add Member to Group");
            System.out.println("16. Remove Member from Group");
            System.out.println("17. View Group Members");
            System.out.println("18. View Complete Group Details");

            System.out.println("19. Calculate Individual Member Balance");
            System.out.println("20. Who Owes Whom");
            System.out.println("21. Record Settlement Payment");
            System.out.println("22. View Settlement History");
            System.out.println("23. Exit");

            System.out.println("===============================");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    // Evaluation 1: Group Management

                    case "1": {

                        System.out.print("Enter group name: ");
                        String name = scanner.nextLine();

                        System.out.print("Enter total budget: ");
                        BigDecimal budget =
                                new BigDecimal(scanner.nextLine().trim());

                        boolean created = groupService.createGroup(
                                name, budget, password);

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
                        BigDecimal newBudget =
                                new BigDecimal(scanner.nextLine().trim());

                        boolean updated = groupService.updateGroupBudget(
                                groupId, newBudget, password);

                        System.out.println(updated
                                ? "Budget updated successfully!"
                                : "Budget update failed.");

                        break;
                    }

                    // Evaluation 1: Expense Management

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
                        int paidByUserId =
                                Integer.parseInt(scanner.nextLine().trim());

                        boolean added = expenseService.addExpense(
                                groupId, description, category,
                                amount, paidByUserId, password);

                        System.out.println(added
                                ? "Expense added successfully!"
                                : "Expense addition failed.");

                        break;
                    }

                    case "5": {

                        System.out.print("Enter group ID: ");
                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.println("\n--- Group Expenses ---");

                        expenseService.viewExpenses(groupId, password);

                        break;
                    }

                    case "6": {

                        System.out.print("Enter expense ID: ");
                        int expenseId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter new description: ");
                        String description = scanner.nextLine();

                        System.out.print(
                                "Enter new category (Food/Travel/Hotel/Shopping/Other): ");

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

                        System.out.print(
                                "Are you sure you want to delete this expense? (yes/no): ");

                        String confirmation = scanner.nextLine().trim();

                        if (!confirmation.equalsIgnoreCase("yes")) {

                            System.out.println("Deletion cancelled.");
                            break;
                        }

                        boolean deleted = expenseService.deleteExpense(
                                expenseId, password);

                        System.out.println(deleted
                                ? "Expense deleted successfully!"
                                : "Expense deletion failed.");

                        break;
                    }

                    // Evaluation 1: Equal Split

                    case "8": {

                        System.out.print("Enter total expense amount: ");
                        BigDecimal totalAmount =
                                new BigDecimal(scanner.nextLine().trim());

                        System.out.print("Enter number of members: ");
                        int count =
                                Integer.parseInt(scanner.nextLine().trim());

                        if (count <= 0) {

                            System.out.println(
                                    "Number of members must be greater than zero!");

                            break;
                        }

                        List<Integer> memberIds = new ArrayList<>();

                        for (int i = 1; i <= count; i++) {

                            System.out.print("Enter member " + i + " ID: ");

                            int memberId =
                                    Integer.parseInt(scanner.nextLine().trim());

                            memberIds.add(memberId);
                        }

                        EqualSplit.displayShares(totalAmount, memberIds);

                        break;
                    }

                    // Evaluation 1: Budget Analytics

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

                    // Evaluation 1: User Management

                    case "12": {

                        System.out.print("Enter user name: ");
                        String name = scanner.nextLine().trim();

                        System.out.print("Enter email: ");
                        String email = scanner.nextLine().trim();

                        if (name.isEmpty()) {

                            System.out.println(
                                    "User name cannot be empty!");

                            break;
                        }

                        if (name.length() > 100) {

                            System.out.println(
                                    "User name cannot exceed 100 characters!");

                            break;
                        }

                        if (email.length() > 255 ||
                                !email.matches(
                                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

                            System.out.println(
                                    "Please enter a valid email address!");

                            break;
                        }

                        if (userDAO.emailExists(email)) {

                            System.out.println("Email already exists!");

                            break;
                        }

                        User user = new User(name, email);

                        int userId = userDAO.addUser(user);

                        if (userId > 0) {

                            System.out.println(
                                    "User added successfully!");

                            System.out.println(
                                    "Generated User ID: " + userId);

                        } else {

                            System.out.println(
                                    "User addition failed.");
                        }

                        break;
                    }

                    case "13": {

                        System.out.println("\n--- All Users ---");

                        List<User> users = userDAO.getAllUsers();

                        if (users.isEmpty()) {

                            System.out.println("No users found.");

                            break;
                        }

                        for (User user : users) {

                            System.out.println("--------------------");

                            System.out.println(
                                    "User ID: " + user.getUserId());

                            System.out.println(
                                    "Name: " + user.getName());

                            System.out.println(
                                    "Email: " + user.getEmail());
                        }

                        break;
                    }

                    case "14": {

                        System.out.print("Enter user ID: ");

                        int userId =
                                Integer.parseInt(scanner.nextLine().trim());

                        if (userId <= 0) {

                            System.out.println("Invalid user ID!");

                            break;
                        }

                        User user = userDAO.getUserById(userId);

                        if (user == null) {

                            System.out.println("User not found.");

                        } else {

                            System.out.println("\n--- User Details ---");

                            System.out.println(
                                    "User ID: " + user.getUserId());

                            System.out.println(
                                    "Name: " + user.getName());

                            System.out.println(
                                    "Email: " + user.getEmail());
                        }

                        break;
                    }

                    /*
                     * Evaluation 2
                     * Module       : Group & Membership Management
                     * Developed By : Diya
                     * Date         : 08-12-2026
                     */

                    // Functionality 1: Add Member to Group

                    case "15": {

                        System.out.print("Enter group ID: ");

                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter user ID: ");

                        int userId =
                                Integer.parseInt(scanner.nextLine().trim());

                        boolean added = groupMemberService.addMember(
                                groupId, userId);

                        System.out.println(added
                                ? "Member added to group successfully!"
                                : "Member addition failed.");

                        break;
                    }

                    // Functionality 2: Remove Member from Group

                    case "16": {

                        System.out.print("Enter group ID: ");

                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter user ID to remove: ");

                        int userId =
                                Integer.parseInt(scanner.nextLine().trim());

                        System.out.print(
                                "Are you sure you want to remove this member? (yes/no): ");

                        String confirmation = scanner.nextLine().trim();

                        if (!confirmation.equalsIgnoreCase("yes")) {

                            System.out.println("Member removal cancelled.");

                            break;
                        }

                        boolean removed = groupMemberService.removeMember(
                                groupId, userId);

                        System.out.println(removed
                                ? "Member removed successfully!"
                                : "Member removal failed.");

                        break;
                    }

                    // Functionality 3: View Group Members

                    case "17": {

                        System.out.print("Enter group ID: ");

                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        groupMemberService.viewGroupMembers(groupId);

                        break;
                    }

                    // Functionality 4: View Complete Group Details

                    case "18": {

                        System.out.print("Enter group ID: ");

                        int groupId =
                                Integer.parseInt(scanner.nextLine().trim());

                        groupService.viewGroupDetails(groupId, password);

                        break;
                    }

                    // Exit Application

                    case "19": {
    System.out.print("Enter Group ID: ");
    int groupId = Integer.parseInt(scanner.nextLine());
    balanceService.displayBalances(groupId);
    break;
}

case "20": {
    System.out.print("Enter Group ID: ");
    int groupId = Integer.parseInt(scanner.nextLine());
    settlementCalculationService.displayWhoOwesWhom(groupId);
    break;
}

case "21": {
    System.out.print("Enter Group ID: ");
    int groupId = Integer.parseInt(scanner.nextLine());

    System.out.print("Enter Sender User ID: ");
    int fromUserId = Integer.parseInt(scanner.nextLine());

    System.out.print("Enter Receiver User ID: ");
    int toUserId = Integer.parseInt(scanner.nextLine());

    System.out.print("Enter Settlement Amount: ");
    BigDecimal amount = new BigDecimal(scanner.nextLine());

    int settlementId = settlementService.recordSettlement(
            groupId, fromUserId, toUserId, amount);

    System.out.println("Settlement recorded successfully. ID: "
            + settlementId);
    break;
}

case "22": {
    System.out.print("Enter Group ID: ");
    int groupId = Integer.parseInt(scanner.nextLine());

    List<Settlement> history =
            settlementService.getSettlementHistory(groupId);

    if (history.isEmpty()) {
        System.out.println("No settlement history found.");
    } else {
        System.out.println("\n========== SETTLEMENT HISTORY ==========");
        for (Settlement settlement : history) {
            System.out.println(settlement);
        }
    }
    break;
}

case "23": {
    System.out.println("Thank you for using SplitMate!");
    return;
}

                    default: {

                        System.out.println("Invalid choice! Try again.");
                    }
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input! Please enter valid numbers.");

            } catch (IllegalArgumentException e) {

                System.out.println("Error: " + e.getMessage());

            } catch (SQLIntegrityConstraintViolationException e) {

                System.out.println(
                        "Database constraint violation: " + e.getMessage());

            } catch (SQLException e) {

                System.out.println(
                        "Database error: " + e.getMessage());
            }

            catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                }
        }
    }
}
