package beans;

import EJB.UserBeanLocal;
import Entity.Users;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;

@Named("reviewBean")
@ViewScoped
public class ReviewBean implements Serializable {

    private static final long serialVersionUID = 1L;

    // =========================
    // DEPENDENCIES
    // =========================
    @EJB
    private UserBeanLocal userBean;

    @Inject
    private UserAuthBean userAuthBean;

    // =========================
    // FIELDS
    // =========================
    private Integer productId;
    private int rating;
    private String comment;

    // =========================
    // INIT
    // =========================
    @PostConstruct
    public void init() {
        String pid = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap()
                .get("productId");

        if (pid != null && !pid.isEmpty()) {
            try {
                productId = Integer.valueOf(pid);
            } catch (NumberFormatException e) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Invalid product reference.");
            }
        }
    }

    // =========================
    // SUBMIT REVIEW
    // =========================
    public String submitReview() {

        // 1. Login check
        if (!userAuthBean.isLoggedIn()) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Please login to submit a review.");
            return null;
        }

        // 2. Product validation
        if (productId == null) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Invalid product.");
            return null;
        }

        Users user = userAuthBean.getLoggedInUser();

        // 3. Purchase validation
        if (!userBean.hasUserPurchased(user.getUserId(), productId)) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    "You can review this product only after purchasing it.");
            return null;
        }

        // 4. Rating validation
        if (rating < 1 || rating > 5) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Rating must be between 1 and 5.");
            return null;
        }

        // 5. Save review
        userBean.addReview(
                user.getUserId(),
                productId,
                rating,
                comment
        );

        // 6. Success message
//        addMessage(FacesMessage.SEVERITY_INFO,
//                "Your review has been submitted and is pending approval.");

        // Preserve message after redirect
        FacesContext.getCurrentInstance()
                .getExternalContext()
                .getFlash()
                .setKeepMessages(true);

        // 7. Redirect to HOME page
        return "/shop/index.xhtml?faces-redirect=true";
    }

    // =========================
    // UTIL
    // =========================
    private void addMessage(FacesMessage.Severity severity, String message) {
        FacesContext.getCurrentInstance()
                .addMessage(null, new FacesMessage(severity, message, null));
    }

    // =========================
    // GETTERS & SETTERS
    // =========================
    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
