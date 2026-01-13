package beans;

import EJB.AdminBeanLocal;
import Entity.Orders;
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
public class OrderManagementBean implements Serializable {
    
    @EJB
    private AdminBeanLocal adminBean;
    
    private List<Orders> ordersList;
    private Orders selectedOrder;
    private String filterStatus;
    
    @PostConstruct
    public void init() {
        loadOrders();
    }
    
    public void loadOrders() {
        try {
            if (filterStatus != null && !filterStatus.trim().isEmpty()) {
                ordersList = adminBean.getOrdersByStatus(filterStatus);
            } else {
                ordersList = adminBean.getAllOrders();
            }
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to load orders.");
        }
    }
    
    public void filterByStatus() {
        loadOrders();
    }
    
    public void prepareViewOrder(Orders order) {
        selectedOrder = order;
    }
    
    public void updateOrderStatus(Integer orderId, String newStatus) {
        try {
            adminBean.updateOrderStatus(orderId, newStatus);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Order status updated successfully.");
            loadOrders();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to update order status.");
        }
    }
    
    public void updatePaymentStatus(Integer orderId, String newPaymentStatus) {
        try {
            adminBean.updatePaymentStatus(orderId, newPaymentStatus);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Payment status updated successfully.");
            loadOrders();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to update payment status.");
        }
    }
    
    public String getStatusBadgeClass(String status) {
        if (status == null) return "badge bg-secondary";
        
        switch (status.toUpperCase()) {
            case "PENDING":
                return "badge bg-warning text-dark";
            case "PROCESSING":
                return "badge bg-info";
            case "SHIPPED":
                return "badge bg-primary";
            case "DELIVERED":
                return "badge bg-success";
            case "CANCELLED":
                return "badge bg-danger";
            default:
                return "badge bg-secondary";
        }
    }
    
    public String getPaymentBadgeClass(String paymentStatus) {
        if (paymentStatus == null) return "badge bg-secondary";
        
        switch (paymentStatus.toUpperCase()) {
            case "PAID":
                return "badge bg-success";
            case "UNPAID":
                return "badge bg-danger";
            case "PENDING":
                return "badge bg-warning text-dark";
            case "REFUNDED":
                return "badge bg-info";
            default:
                return "badge bg-secondary";
        }
    }
    
    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }
    
    // Getters and Setters
    public List<Orders> getOrdersList() {
        return ordersList;
    }
    
    public void setOrdersList(List<Orders> ordersList) {
        this.ordersList = ordersList;
    }
    
    public Orders getSelectedOrder() {
        return selectedOrder;
    }
    
    public void setSelectedOrder(Orders selectedOrder) {
        this.selectedOrder = selectedOrder;
    }
    
    public String getFilterStatus() {
        return filterStatus;
    }
    
    public void setFilterStatus(String filterStatus) {
        this.filterStatus = filterStatus;
    }
}