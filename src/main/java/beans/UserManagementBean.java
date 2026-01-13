package beans;

import EJB.AdminBeanLocal;
import Entity.GroupMaster;
import Entity.Users;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class UserManagementBean implements Serializable {

    @EJB
    private AdminBeanLocal adminBean;

    private List<Users> usersList;
    private List<GroupMaster> groupsList;

    private Users newUser;        // Only for add operation
    private Users selectedUser;   // Only for edit operation

    private String searchKeyword;

    @PostConstruct
    public void init() {
        loadUsers();
        loadGroups();
        prepareNewUser(); // ensures newUser is initialized cleanly
    }

    public void loadUsers() {
        try {
            usersList = adminBean.getAllUsers();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to load users.");
        }
    }

    public void loadGroups() {
        try {
            groupsList = adminBean.getAllGroups();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // initialize fresh new user before clicking Add
    public void prepareNewUser() {
        newUser = new Users();
    }

    // prepare selected user for editing
    public void prepareEditUser(Users user) {
        selectedUser = user;
    }

    // ADD NEW USER
    public void saveUser() {
        try {
            adminBean.addUser(newUser);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "User added successfully.");

            loadUsers();
            prepareNewUser(); // reset form

        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to add user.");
        }
    }

    // UPDATE EXISTING USER
    public void saveEditedUser() {
        try {
            if (selectedUser == null || selectedUser.getUserId() == null) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No user selected for update.");
                return;
            }

            adminBean.updateUser(selectedUser);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "User updated successfully.");

            loadUsers();

        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to update user.");
        }
    }

    public void deleteUser(Integer userId) {
        try {
            adminBean.deleteUser(userId);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "User deleted successfully.");
            loadUsers();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to delete user.");
        }
    }

   public void toggleUserStatus(Integer userId) {
    try {
        Users user = adminBean.getUserById(userId);

        if (user == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "User not found.");
            return;
        }

        if (user.getIsActive()) {
            adminBean.disableUser(userId);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "User disabled successfully.");
        } else {
            adminBean.enableUser(userId); // MUST exist in EJB
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "User enabled successfully.");
        }

        loadUsers();

    } catch (Exception e) {
        e.printStackTrace();
        addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to update user status.");
    }
}


    public void assignGroup(Integer userId, Integer groupId) {
        try {
            adminBean.assignUserGroup(userId, groupId);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Group assigned successfully.");
            loadUsers();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to assign group.");
        }
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, summary, detail));
    }

    // Getters and Setters

    public List<Users> getUsersList() {
        return usersList;
    }

    public void setUsersList(List<Users> usersList) {
        this.usersList = usersList;
    }

    public List<GroupMaster> getGroupsList() {
        return groupsList;
    }

    public void setGroupsList(List<GroupMaster> groupsList) {
        this.groupsList = groupsList;
    }

    public Users getNewUser() {
        return newUser;
    }

    public void setNewUser(Users newUser) {
        this.newUser = newUser;
    }

    public Users getSelectedUser() {
        return selectedUser;
    }

    public void setSelectedUser(Users selectedUser) {
        this.selectedUser = selectedUser;
    }

    public String getSearchKeyword() {
        return searchKeyword;
    }

    public void setSearchKeyword(String searchKeyword) {
        this.searchKeyword = searchKeyword;
    }
}
