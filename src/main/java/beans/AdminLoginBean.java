package beans;

import EJB.UserBeanLocal;
import Entity.Users;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class AdminLoginBean implements Serializable {

    @EJB
    private UserBeanLocal userBean;

    private String email;
    private String password;
    private Users loggedInAdmin;

    @PostConstruct
    public void init() {
        // Initialization if required
    }

    // Login logic
    public String login() {
        try {
            Users user = userBean.login(email, password);

            if (user == null) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Invalid Credentials", "Email or password is incorrect.");
                return null;
            }

            if (!user.getIsActive()) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Account Inactive", "Your account has been deactivated.");
                return null;
            }

            // Determine role
            String role = null;
            if (user.getGroupId() != null && user.getGroupId().getGroupName() != null) {
                role = user.getGroupId().getGroupName().toUpperCase();
            } else if (user.getRole() != null) {
                role = user.getRole().toUpperCase();
            }

            if (!"ADMIN".equals(role)) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have admin privileges.");
                return null;
            }

            // Store admin in session
            loggedInAdmin = user;
            FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("admin", user);

            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Welcome back, " + user.getFullName() + "!");

            return "/admin/admin-dashboard.xhtml?faces-redirect=true";

        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "An error occurred during login.");
            return null;
        }
    }

    // Logout logic
    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        loggedInAdmin = null;

        addMessage(FacesMessage.SEVERITY_INFO, "Logged Out", "You have been logged out successfully.");

        return "/admin/admin-login.xhtml?faces-redirect=true";
    }

    // Check login status
    public boolean isLoggedIn() {
        if (loggedInAdmin == null) {
            loggedInAdmin = (Users) FacesContext.getCurrentInstance()
                    .getExternalContext().getSessionMap().get("admin");
        }
        return loggedInAdmin != null;
    }

    // REQUIRED: Method for page access control
    public void checkAccess() {
        try {
            if (!isLoggedIn()) {
                FacesContext.getCurrentInstance()
                        .getExternalContext()
                        .redirect("/Watch_website/admin/admin-login.xhtml");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Get logged-in admin
    public Users getLoggedInAdmin() {
        if (loggedInAdmin == null) {
            loggedInAdmin = (Users) FacesContext.getCurrentInstance()
                    .getExternalContext().getSessionMap().get("admin");
        }
        return loggedInAdmin;
    }

    // Add a message
    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, summary, detail));
    }

    // Getters & Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setLoggedInAdmin(Users loggedInAdmin) {
        this.loggedInAdmin = loggedInAdmin;
    }
}
