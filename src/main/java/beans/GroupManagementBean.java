package beans;

import EJB.AdminBeanLocal;
import Entity.GroupMaster;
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
public class GroupManagementBean implements Serializable {
    
    @EJB
    private AdminBeanLocal adminBean;
    
    private List<GroupMaster> groupsList;
    private GroupMaster selectedGroup;
    private GroupMaster newGroup;
    
    @PostConstruct
    public void init() {
        loadGroups();
        newGroup = new GroupMaster();
    }
    
    public void loadGroups() {
        try {
            groupsList = adminBean.getAllGroups();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to load groups.");
        }
    }
    
    public void prepareNewGroup() {
        newGroup = new GroupMaster();
    }
    
    public void prepareEditGroup(GroupMaster group) {
        selectedGroup = group;
    }
    
    public void saveGroup() {
        try {
            if (newGroup.getGroupId() == null) {
                adminBean.addGroup(newGroup);
                addMessage(FacesMessage.SEVERITY_INFO, "Success", "Group added successfully.");
            } else {
                adminBean.updateGroup(newGroup);
                addMessage(FacesMessage.SEVERITY_INFO, "Success", "Group updated successfully.");
            }
            loadGroups();
            prepareNewGroup();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to save group.");
        }
    }
    
    public void updateGroup() {
        try {
            adminBean.updateGroup(selectedGroup);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Group updated successfully.");
            loadGroups();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to update group.");
        }
    }
    
    public void deleteGroup(Integer groupId) {
        try {
            adminBean.deleteGroup(groupId);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Group deleted successfully.");
            loadGroups();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to delete group. It may be assigned to users.");
        }
    }
    
    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }
    
    // Getters and Setters
    public List<GroupMaster> getGroupsList() {
        return groupsList;
    }
    
    public void setGroupsList(List<GroupMaster> groupsList) {
        this.groupsList = groupsList;
    }
    
    public GroupMaster getSelectedGroup() {
        return selectedGroup;
    }
    
    public void setSelectedGroup(GroupMaster selectedGroup) {
        this.selectedGroup = selectedGroup;
    }
    
    public GroupMaster getNewGroup() {
        return newGroup;
    }
    
    public void setNewGroup(GroupMaster newGroup) {
        this.newGroup = newGroup;
    }
}