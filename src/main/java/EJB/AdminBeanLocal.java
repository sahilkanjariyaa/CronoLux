package EJB;

import Entity.*;
import jakarta.ejb.Local;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Local
public interface AdminBeanLocal {

    // ===================== USERS ===========================
    List<Users> getAllUsers();

    Users getUserById(Integer userId);

    void addUser(Users user);

    void updateUser(Users user);

    void deleteUser(Integer userId);

    // Soft delete user
    void disableUser(Integer userId);

    void enableUser(Integer userId);

    // Assign group to user
    void assignUserGroup(Integer userId, Integer groupId);

    // ===================== GROUP MASTER =====================
    List<GroupMaster> getAllGroups();

    void addGroup(GroupMaster gm);

    void updateGroup(GroupMaster gm);

    void deleteGroup(Integer groupId);

    // ===================== CATEGORIES =======================
    void addCategory(Categories c);

    void updateCategory(Categories c);

    void deleteCategory(Integer categoryId);

    List<Categories> getAllCategories();

    // *** REQUIRED FOR CONVERTER ***
    Categories getCategoryById(Integer categoryId);

    // ===================== BRANDS ===========================
    void addBrand(Brands b);

    void updateBrand(Brands b);

    void deleteBrand(Integer brandId);

    List<Brands> getAllBrands();

    // *** REQUIRED FOR CONVERTER ***
    Brands getBrandById(Integer brandId);

    // ===================== PRODUCTS =========================
    void addProduct(Products p);

    void updateProduct(Products p);

    void deleteProduct(Integer productId);

    Products getProductById(Integer productId);

    List<Products> getAllProducts();

    // Soft delete product
    void disableProduct(Integer productId);

    void enableProduct(Integer productId);

    // Product search
    List<Products> searchProducts(String keyword);

    // Stock management
    void increaseStock(Integer productId, int qty);

    void decreaseStock(Integer productId, int qty);

    // ===================== PRODUCT IMAGES ===================
    void addProductImage(ProductImages img);

    void deleteProductImage(Integer imageId);

    // Add this to AdminBeanLocal.java
    void updateProductImage(ProductImages img);

    List<ProductImages> getImagesByProduct(Integer productId);

    // ===================== ORDERS ===========================
    List<Orders> getAllOrders();

    Orders getOrderById(Integer orderId);

    void updateOrderStatus(Integer orderId, String status);

    void updatePaymentStatus(Integer orderId, String paymentStatus);

    // Filter orders
    List<Orders> getOrdersByStatus(String status);

    List<Orders> getOrdersBetween(Date start, Date end);

    // ===================== PAYMENTS =========================
    List<Payments> getPaymentsByOrder(Integer orderId);

    // ===================== REVIEWS ==========================
    List<Reviews> getAllReviews();

    List<Reviews> getPendingReviews();

    void approveReview(Integer reviewId);

    void rejectReview(Integer reviewId);

    void deleteReview(Integer reviewId);

    // ===================== DASHBOARD ANALYTICS ==============
    Long getTotalUsers();

    Long getTotalProducts();

    Long getTotalOrders();

    BigDecimal getTotalSales();

    Long getPendingOrdersCount();
}
