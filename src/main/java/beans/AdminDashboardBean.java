package beans;

import EJB.AdminBeanLocal;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.math.BigDecimal;

@Named
@RequestScoped
public class AdminDashboardBean {

    @EJB
    private AdminBeanLocal adminBean;

    private Long totalUsers;
    private Long totalProducts;
    private Long totalOrders;
    private BigDecimal totalSales;
    private Long pendingOrders;

    @PostConstruct
    public void init() {
        loadDashboardData();
    }

    public void loadDashboardData() {
        try {
            totalUsers = safeLong(adminBean.getTotalUsers());
            totalProducts = safeLong(adminBean.getTotalProducts());
            totalOrders = safeLong(adminBean.getTotalOrders());
            totalSales = safeDecimal(adminBean.getTotalSales());
            pendingOrders = safeLong(adminBean.getPendingOrdersCount());

        } catch (Exception e) {
            e.printStackTrace();
            totalUsers = 0L;
            totalProducts = 0L;
            totalOrders = 0L;
            totalSales = BigDecimal.ZERO;
            pendingOrders = 0L;
        }
    }

    private Long safeLong(Long val) {
        return val != null ? val : 0L;
    }

    private BigDecimal safeDecimal(BigDecimal val) {
        return val != null ? val : BigDecimal.ZERO;
    }

    // Getters
    public Long getTotalUsers() {
        return totalUsers;
    }

    public Long getTotalProducts() {
        return totalProducts;
    }

    public Long getTotalOrders() {
        return totalOrders;
    }

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public Long getPendingOrders() {
        return pendingOrders;
    }
}
