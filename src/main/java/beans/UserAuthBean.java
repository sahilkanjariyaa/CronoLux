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
public class UserAuthBean implements Serializable {
    
    @EJB
    private UserBeanLocal userBean;
    
    // Login fields
    private String loginEmail;
    private String loginPassword;
    
    // Registration fields
    private String regFullName;
    private String regEmail;
    private String regPassword;
    private String regConfirmPassword;
    private String regPhone;
    
    private Users loggedInUser;
    
    @PostConstruct
    public void init() {
        // Initialize if needed
    }
    
    // User Login
  public String login() {
    try {
        Users user = userBean.login(loginEmail, loginPassword);

        if (user == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Login Failed", "Invalid email or password.");
            return null;
        }

        if (!user.getIsActive()) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Account Inactive", "Your account has been deactivated.");
            return null;
        }

        // Store user in session
        loggedInUser = user;

        FacesContext ctx = FacesContext.getCurrentInstance();
        ctx.getExternalContext().getSessionMap().put("user", user);
        ctx.getExternalContext().getSessionMap().put("userId", user.getUserId()); // <<< FIXED LINE

        addMessage(FacesMessage.SEVERITY_INFO, "Welcome!", "Login successful. Welcome back, " + user.getFullName() + "!");
        return "/shop/index?faces-redirect=true";

    } catch (Exception e) {
        e.printStackTrace();
        addMessage(FacesMessage.SEVERITY_ERROR, "Error", "An error occurred during login.");
        return null;
    }

}

    
    // User Registration
    public String register() {
        try {
            // Validate passwords match
            if (!regPassword.equals(regConfirmPassword)) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Passwords do not match.");
                return null;
            }
            
            // Create new user
            Users newUser = new Users();
            newUser.setFullName(regFullName);
            newUser.setEmail(regEmail);
            newUser.setPassword(regPassword); // In production, hash this!
            newUser.setPhone(regPhone);
            newUser.setRole("USER");
            
            userBean.registerUser(newUser);
            
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Registration successful! Please login.");
            
            // Clear form
            clearRegistrationForm();
            
            return "/shop/login?faces-redirect=true";
            
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Registration failed. Email may already exist.");
            return null;
        }
    }
    
    // Logout
    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        loggedInUser = null;
        addMessage(FacesMessage.SEVERITY_INFO, "Logged Out", "You have been logged out successfully.");
        return "/shop/index?faces-redirect=true";
    }
    
    // Check if user is logged in
    public boolean isLoggedIn() {
        if (loggedInUser == null) {
            loggedInUser = (Users) FacesContext.getCurrentInstance()
                    .getExternalContext().getSessionMap().get("user");
        }
        return loggedInUser != null;
    }
    
    // Get logged in user
    public Users getLoggedInUser() {
        if (loggedInUser == null) {
            loggedInUser = (Users) FacesContext.getCurrentInstance()
                    .getExternalContext().getSessionMap().get("user");
        }
        return loggedInUser;
    }
    
    private void clearRegistrationForm() {
        regFullName = null;
        regEmail = null;
        regPassword = null;
        regConfirmPassword = null;
        regPhone = null;
    }
    
    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }
    
    // Getters and Setters
    public String getLoginEmail() {
        return loginEmail;
    }
    
    public void setLoginEmail(String loginEmail) {
        this.loginEmail = loginEmail;
    }
    
    public String getLoginPassword() {
        return loginPassword;
    }
    
    public void setLoginPassword(String loginPassword) {
        this.loginPassword = loginPassword;
    }
    
    public String getRegFullName() {
        return regFullName;
    }
    
    public void setRegFullName(String regFullName) {
        this.regFullName = regFullName;
    }
    
    public String getRegEmail() {
        return regEmail;
    }
    
    public void setRegEmail(String regEmail) {
        this.regEmail = regEmail;
    }
    
    public String getRegPassword() {
        return regPassword;
    }
    
    public void setRegPassword(String regPassword) {
        this.regPassword = regPassword;
    }
    
    public String getRegConfirmPassword() {
        return regConfirmPassword;
    }
    
    public void setRegConfirmPassword(String regConfirmPassword) {
        this.regConfirmPassword = regConfirmPassword;
    }
    
    public String getRegPhone() {
        return regPhone;
    }
    
    public void setRegPhone(String regPhone) {
        this.regPhone = regPhone;
    }
    
    public void setLoggedInUser(Users loggedInUser) {
        this.loggedInUser = loggedInUser;
    }
}