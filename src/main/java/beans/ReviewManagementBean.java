package beans;

import EJB.AdminBeanLocal;
import Entity.Reviews;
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
public class ReviewManagementBean implements Serializable {
    
    @EJB
    private AdminBeanLocal adminBean;
    
    private List<Reviews> reviewsList;
    private List<Reviews> pendingReviewsList;
    private Reviews selectedReview;
    private boolean showPendingOnly;
    
    @PostConstruct
    public void init() {
        loadReviews();
    }
    
    public void loadReviews() {
        try {
            if (showPendingOnly) {
                reviewsList = adminBean.getPendingReviews();
            } else {
                reviewsList = adminBean.getAllReviews();
            }
            pendingReviewsList = adminBean.getPendingReviews();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to load reviews.");
        }
    }
    
    public void togglePendingFilter() {
        loadReviews();
    }
    
    public void prepareViewReview(Reviews review) {
        selectedReview = review;
    }
    
    public void approveReview(Integer reviewId) {
        try {
            adminBean.approveReview(reviewId);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Review approved successfully.");
            loadReviews();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to approve review.");
        }
    }
    
    public void rejectReview(Integer reviewId) {
        try {
            adminBean.rejectReview(reviewId);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Review rejected successfully.");
            loadReviews();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to reject review.");
        }
    }
    
    public void deleteReview(Integer reviewId) {
        try {
            adminBean.deleteReview(reviewId);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Review deleted successfully.");
            loadReviews();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to delete review.");
        }
    }
    
    public String getStatusBadgeClass(String status) {
        if (status == null) return "badge bg-secondary";
        
        switch (status.toUpperCase()) {
            case "PENDING":
                return "badge bg-warning text-dark";
            case "APPROVED":
                return "badge bg-success";
            case "REJECTED":
                return "badge bg-danger";
            default:
                return "badge bg-secondary";
        }
    }
    
    public String getStarRating(int rating) {
        StringBuilder stars = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            if (i <= rating) {
                stars.append("★");
            } else {
                stars.append("☆");
            }
        }
        return stars.toString();
    }
    
    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }
    
    // Getters and Setters
    public List<Reviews> getReviewsList() {
        return reviewsList;
    }
    
    public void setReviewsList(List<Reviews> reviewsList) {
        this.reviewsList = reviewsList;
    }
    
    public List<Reviews> getPendingReviewsList() {
        return pendingReviewsList;
    }
    
    public void setPendingReviewsList(List<Reviews> pendingReviewsList) {
        this.pendingReviewsList = pendingReviewsList;
    }
    
    public Reviews getSelectedReview() {
        return selectedReview;
    }
    
    public void setSelectedReview(Reviews selectedReview) {
        this.selectedReview = selectedReview;
    }
    
    public boolean isShowPendingOnly() {
        return showPendingOnly;
    }
    
    public void setShowPendingOnly(boolean showPendingOnly) {
        this.showPendingOnly = showPendingOnly;
    }
}