package EJB;

import Entity.*;
import jakarta.ejb.Local;
import java.util.List;

@Local
public interface UserBeanLocal {

    // ====================== USER ACCOUNT ======================
    Users login(String email, String password);
    void registerUser(Users user);
    Users getUser(Integer userId);
    void updateUserProfile(Users user);
    boolean changePassword(Integer userId, String oldPass, String newPass);

    // ====================== ADDRESS MANAGEMENT ======================
    void addAddress(Addresses addr);
    void updateAddress(Addresses addr);
    void deleteAddress(Integer addressId);
    List<Addresses> getUserAddresses(Integer userId);

    // ====================== PRODUCTS ======================
    List<Products> getAllProducts();
    Products getProduct(Integer productId);
    List<Products> searchProducts(String keyword);
    List<Products> getProductsByCategory(Integer categoryId);
    List<Products> getLatestProducts(int limit);
    List<Products> getPopularProducts(int limit);

    // ====================== CART ======================
    void addToCart(Integer userId, Integer productId, int qty);
    void updateCartItem(Integer cartItemId, int qty);
    void removeCartItem(Integer cartItemId);
    List<CartItems> getCartItems(Integer userId);
    boolean isInCart(Integer userId, Integer productId);
    void clearCart(Integer userId);

    // ====================== WISHLIST ======================
    void addToWishlist(Integer userId, Integer productId);
    void removeFromWishlist(Integer userId, Integer productId);
    List<WishlistItems> getWishlist(Integer userId);
    boolean isInWishlist(Integer userId, Integer productId);

    // ====================== ORDERS ======================
    void placeOrder(Integer userId, Integer addressId, String paymentMethod);
    List<Orders> getUserOrders(Integer userId);
    boolean cancelOrder(Integer orderId);
    String trackOrder(Integer orderId);
    Orders getOrderById(Integer orderId);
    List<OrderItems> getOrderItems(Integer orderId);

    // ====================== PAYMENTS ======================
    void makePayment(Integer orderId);

    // (Optional but recommended)
    boolean hasPaymentDone(Integer orderId);

    // ====================== REVIEWS ======================
    void addReview(Integer userId, Integer productId, int rating, String comment);
    List<Reviews> getProductReviews(Integer productId);
    boolean hasUserPurchased(Integer userId, Integer productId);
}
