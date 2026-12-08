
package com.splitmate.service;

import com.splitmate.dao.GroupDAO;
import com.splitmate.model.Group;

import java.math.BigDecimal;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Group Management Service
 * Developed By : Diya
 * Date         : 17-11-2026
 * Evaluation   : 1 and 2
 * Last Updated : 08-12-2026
 */

public class GroupService {

    private final GroupDAO groupDAO = new GroupDAO();

    // Evaluation 1: Create a new group
    public boolean createGroup(String name,
                               BigDecimal budget,
                               String password) {

        if (name == null || name.trim().isEmpty()) {
            System.out.println("Group name cannot be empty!");
            return false;
        }

        if (budget == null ||
                budget.compareTo(BigDecimal.ZERO) <= 0) {

            System.out.println("Budget must be greater than zero!");
            return false;
        }

        Group group = new Group(0, name.trim(), budget);

        return groupDAO.addGroup(group, password);
    }

    // Evaluation 1: Validate and update group budget
    public boolean updateGroupBudget(int groupId,
                                     BigDecimal newBudget,
                                     String password) {

        if (groupId <= 0) {
            System.out.println("Invalid group ID!");
            return false;
        }

        if (newBudget == null ||
                newBudget.compareTo(BigDecimal.ZERO) <= 0) {

            System.out.println("Budget must be greater than zero!");
            return false;
        }

        return groupDAO.updateBudget(groupId, newBudget, password);
    }

    /*
     * New Feature  : View Complete Group Details
     * Developed By : Diya
     * Date         : 08-12-2026
     * Evaluation   : 2
     */

    public void viewGroupDetails(int groupId, String password) {

        if (groupId <= 0) {
            System.out.println("Invalid group ID!");
            return;
        }

        groupDAO.viewGroupDetails(groupId, password);
    }
}
