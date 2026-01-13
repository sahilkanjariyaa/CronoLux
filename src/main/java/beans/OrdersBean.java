package beans;

import EJB.UserBeanLocal;
import Entity.Orders;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named
@ViewScoped
public class OrdersBean implements Serializable {

    @EJB
    private UserBeanLocal userBean;

    @Inject
    private UserAuthBean userAuthBean;

    private List<Orders> orders = new ArrayList<>();
    private List<Orders> filteredOrders = new ArrayList<>();

    private String filterStatus = "ALL";
    private String searchQuery = "";

    private int currentPage = 1;
    private int pageSize = 5;
    private int totalPages;

    @PostConstruct
    public void init() {
        System.out.println("OrdersBean INIT");
        loadOrders();
    }

    public void loadOrders() {

        if (userAuthBean.getLoggedInUser() == null) {
            orders.clear();
            filteredOrders.clear();
            return;
        }

        Integer userId = userAuthBean.getLoggedInUser().getUserId();
        orders = userBean.getUserOrders(userId);

        applyFilters();
    }

    public void applyFilters() {

        filteredOrders.clear();

        for (Orders o : orders) {

            boolean statusMatch =
                    filterStatus.equalsIgnoreCase("ALL")
                    || (o.getStatus() != null
                        && o.getStatus().equalsIgnoreCase(filterStatus));

            boolean searchMatch =
                    searchQuery == null
                    || searchQuery.trim().isEmpty()
                    || o.getOrderId().toString().contains(searchQuery.trim());

            if (statusMatch && searchMatch) {
                filteredOrders.add(o);
            }
        }

        totalPages = (int) Math.ceil((double) filteredOrders.size() / pageSize);
        currentPage = Math.min(currentPage, totalPages == 0 ? 1 : totalPages);
    }

    /* ===== REQUIRED GETTER ===== */
    public List<Orders> getOrders() {
        return orders;
    }

    /* ===== PAGED LIST ===== */
    public List<Orders> getPagedOrders() {

        int from = (currentPage - 1) * pageSize;
        int to = Math.min(from + pageSize, filteredOrders.size());

        if (from >= filteredOrders.size()) {
            return new ArrayList<>();
        }

        return filteredOrders.subList(from, to);
    }

    public int getTotalOrdersCount() {
        return filteredOrders.size();
    }

    public void searchOrders() {
        currentPage = 1;
        applyFilters();
    }

    public void cancelOrder(Integer orderId) {
        userBean.cancelOrder(orderId);
        loadOrders();
    }

    public String writeReview(Integer productId) {
        return "write-review?faces-redirect=true&id=" + productId;
    }

    public void nextPage() {
        if (currentPage < totalPages) {
            currentPage++;
        }
    }

    public void previousPage() {
        if (currentPage > 1) {
            currentPage--;
        }
    }

    public void goToPage(int page) {
        currentPage = page;
    }

    public List<Integer> getPageNumbers() {
        List<Integer> pages = new ArrayList<>();
        for (int i = 1; i <= totalPages; i++) {
            pages.add(i);
        }
        return pages;
    }

    public String getStatusBadgeClass(String status) {

        if (status == null) {
            return "bg-secondary";
        }

        switch (status.toUpperCase()) {
            case "PENDING":
                return "bg-warning text-dark";
            case "PROCESSING":
                return "bg-info";
            case "SHIPPED":
                return "bg-primary";
            case "DELIVERED":
                return "bg-success";
            case "CANCELLED":
                return "bg-danger";
            default:
                return "bg-secondary";
        }
    }

    public String getFilterStatus() {
        return filterStatus;
    }

    /* ✅ FIXED SETTER */
    public void setFilterStatus(String filterStatus) {
        this.filterStatus = filterStatus;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getTotalPages() {
        return totalPages;
    }
}
