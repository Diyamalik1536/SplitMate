package com.splitmate.service;

import com.splitmate.dao.GroupMemberDAO;
import com.splitmate.model.User;

import java.sql.SQLException;
import java.util.List;

/*
 * Project Name : SplitMate - Group Budget Planner
 * Module       : Group Membership Management
 * Developed By : Diya
 * Date         : 08-12-2026
 * Evaluation   : 2
 */

public class GroupMemberService {

    private final GroupMemberDAO groupMemberDAO;

    public GroupMemberService(String password) {
        this.groupMemberDAO = new GroupMemberDAO(password);
    }

    // Functionality 1: Add Member to Group

    public boolean addMember(int groupId, int userId)
            throws SQLException {

        if (groupId <= 0 || userId <= 0) {
            System.out.println("Invalid group or user ID!");
            return false;
        }

        if (!groupMemberDAO.groupExists(groupId)) {
            System.out.println("Group does not exist!");
            return false;
        }

        if (!groupMemberDAO.userExists(userId)) {
            System.out.println("User does not exist!");
            return false;
        }

        if (groupMemberDAO.isMember(groupId, userId)) {
            System.out.println("User is already a group member!");
            return false;
        }

        return groupMemberDAO.addMember(groupId, userId);
    }

    // Functionality 2: Remove Member from Group

    public boolean removeMember(int groupId, int userId)
            throws SQLException {

        if (groupId <= 0 || userId <= 0) {
            System.out.println("Invalid group or user ID!");
            return false;
        }

        if (!groupMemberDAO.groupExists(groupId)) {
            System.out.println("Group does not exist!");
            return false;
        }

        if (!groupMemberDAO.isMember(groupId, userId)) {
            System.out.println("User is not a member of this group!");
            return false;
        }

        if (groupMemberDAO.hasExpenses(groupId)) {
            System.out.println(
                "Member cannot be removed because "
                + "the group has existing expenses!"
            );
            return false;
        }

        return groupMemberDAO.removeMember(groupId, userId);
    }

    // Functionality 3: View Group Members

    public void viewGroupMembers(int groupId)
            throws SQLException {

        if (groupId <= 0) {
            System.out.println("Invalid group ID!");
            return;
        }

        if (!groupMemberDAO.groupExists(groupId)) {
            System.out.println("Group does not exist!");
            return;
        }

        List<User> members =
                groupMemberDAO.viewGroupMembers(groupId);

        if (members.isEmpty()) {
            System.out.println("No members found in this group!");
            return;
        }

        System.out.println("\n--- Group Members ---");

        for (User user : members) {

            System.out.println("--------------------");
            System.out.println("User ID: " + user.getUserId());
            System.out.println("Name: " + user.getName());
            System.out.println("Email: " + user.getEmail());
        }

        System.out.println("\nTotal Members: " + members.size());
    }
}