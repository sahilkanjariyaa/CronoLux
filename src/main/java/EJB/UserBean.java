package EJB;

import Entity.*;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Stateless
public class UserBean implements UserBeanLocal {

    @PersistenceContext(unitName = "watchpu")
    private EntityManager em;

    // ============================================================
    // USER ACCOUNT
    // ============================================================
    @Override
    public Users login(String email, String password) {
        List<Users> list = em.createQuery(
                "SELECT u FROM Users u WHERE u.email = :email AND u.password = :pass AND u.isActive = true",
                Users.class)
                .setParameter("email", email)
                .setParameter("pass", password)
                .getResultList();

        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public void registerUser(Users user) {
        user.setCreatedAt(new Date());
        user.setIsActive(true);
        em.persist(user);
    }

    @Override
    public Users getUser(Integer userId) {
        return em.find(Users.class, userId);
    }

    @Override
    public void updateUserProfile(Users user) {
        em.merge(user);
    }

    @Override
    public boolean changePassword(Integer userId, String oldPass, String newPass) {
        Users u = em.find(Users.class, userId);
        if (u != null && u.getPassword().equals(oldPass)) {
            u.setPassword(newPass);
            em.merge(u);
            return true;
        }
        return false;
    }

    // ============================================================
    // ADDRESS MANAGEMENT
    // ============================================================
    @Override
    public void addAddress(Addresses address) {

        if (address.getUserId() == null) {
            throw new IllegalStateException("User must be set before saving address");
        }

        em.persist(address);
    }

    @Override
    public void updateAddress(Addresses addr) {
        em.merge(addr);
    }

    @Override
    public void deleteAddress(Integer addressId) {
        Addresses a = em.find(Addresses.class, addressId);
        if (a != null) {
            em.remove(a);
        }
    }

    @Override
    public List<Addresses> getUserAddresses(Integer userId) {
        return em.createQuery(
                "SELECT a FROM Addresses a WHERE a.userId.userId = :uid",
                Addresses.class)
                .setParameter("uid", userId)
                .getResultList();
    }

    // ============================================================
    // PRODUCTS
    // ============================================================
    @Override
    public List<Products> getAllProducts() {
        return em.createNamedQuery("Products.findAll", Products.class).getResultList();
    }

    @Override
    public Products getProduct(Integer productId) {
        return em.find(Products.class, productId);
    }

    @Override
    public List<Products> searchProducts(String keyword) {
        return em.createQuery(
                "SELECT p FROM Products p WHERE LOWER(p.productName) LIKE :kw",
                Products.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }

    @Override
    public List<Products> getProductsByCategory(Integer categoryId) {
        return em.createQuery(
                "SELECT p FROM Products p WHERE p.categoryId.categoryId = :cid",
                Products.class)
                .setParameter("cid", categoryId)
                .getResultList();
    }

    @Override
    public List<Products> getLatestProducts(int limit) {
        return em.createQuery(
                "SELECT p FROM Products p ORDER BY p.createdAt DESC",
                Products.class)
                .setMaxResults(limit)
                .getResultList();
    }

    @Override
    public List<Products> getPopularProducts(int limit) {
        return em.createQuery(
                "SELECT p FROM Products p ORDER BY p.stockQuantity ASC",
                Products.class)
                .setMaxResults(limit)
                .getResultList();
    }

    // ============================================================
    // CART
    // ============================================================
    @Override
    public void addToCart(Integer userId, Integer productId, int qty) {
        Users user = em.find(Users.class, userId);
        Products product = em.find(Products.class, productId);

        Carts cart = em.createQuery(
                "SELECT c FROM Carts c WHERE c.userId.userId = :uid",
                Carts.class)
                .setParameter("uid", userId)
                .getResultStream()
                .findFirst()
                .orElse(null);

        if (cart == null) {
            cart = new Carts();
            cart.setCreatedAt(new Date());
            cart.setUpdatedAt(new Date());
            cart.setUserId(user);
            em.persist(cart);
        }

        if (isInCart(userId, productId)) {
            CartItems existing = em.createQuery(
                    "SELECT ci FROM CartItems ci WHERE ci.cartId.userId.userId = :uid AND ci.productId.productId = :pid",
                    CartItems.class)
                    .setParameter("uid", userId)
                    .setParameter("pid", productId)
                    .getSingleResult();

            existing.setQuantity(existing.getQuantity() + qty);
            em.merge(existing);
        } else {
            CartItems item = new CartItems();
            item.setCartId(cart);
            item.setProductId(product);
            item.setQuantity(qty);
            item.setAddedAt(new Date());
            em.persist(item);
        }
    }

    @Override
    public boolean isInCart(Integer userId, Integer productId) {
        return !em.createQuery(
                "SELECT ci FROM CartItems ci WHERE ci.cartId.userId.userId = :uid AND ci.productId.productId = :pid",
                CartItems.class)
                .setParameter("uid", userId)
                .setParameter("pid", productId)
                .getResultList()
                .isEmpty();
    }

    @Override
    public void updateCartItem(Integer cartItemId, int qty) {
        CartItems ci = em.find(CartItems.class, cartItemId);
        if (ci != null) {
            ci.setQuantity(qty);
            em.merge(ci);
        }
    }

    @Override
    public void removeCartItem(Integer cartItemId) {
        CartItems ci = em.find(CartItems.class, cartItemId);
        if (ci != null) {
            em.remove(ci);
        }
    }

    @Override
    public List<CartItems> getCartItems(Integer userId) {
        return em.createQuery(
                "SELECT ci FROM CartItems ci WHERE ci.cartId.userId.userId = :uid",
                CartItems.class)
                .setParameter("uid", userId)
                .getResultList();
    }

    @Override
    public void clearCart(Integer userId) {
        List<CartItems> items = getCartItems(userId);
        for (CartItems ci : items) {
            em.remove(ci);
        }
    }

    // ============================================================
    // WISHLIST
    // ============================================================
    @Override
    public void addToWishlist(Integer userId, Integer productId) {

        if (isInWishlist(userId, productId)) {
            return;
        }

        Users user = em.find(Users.class, userId);
        Products product = em.find(Products.class, productId);

        Wishlists wishlist = em.createQuery(
                "SELECT w FROM Wishlists w WHERE w.userId.userId = :uid",
                Wishlists.class)
                .setParameter("uid", userId)
                .getResultStream()
                .findFirst()
                .orElse(null);

        if (wishlist == null) {
            wishlist = new Wishlists();
            wishlist.setUserId(user);
            wishlist.setCreatedAt(new Date());
            em.persist(wishlist);
        }

        WishlistItems wi = new WishlistItems();
        wi.setWishlistId(wishlist);
        wi.setProductId(product);
        wi.setCreatedAt(new Date());

        em.persist(wi);
    }

    @Override
    public boolean isInWishlist(Integer userId, Integer productId) {
        return !em.createQuery(
                "SELECT wi FROM WishlistItems wi WHERE wi.wishlistId.userId.userId = :uid AND wi.productId.productId = :pid",
                WishlistItems.class)
                .setParameter("uid", userId)
                .setParameter("pid", productId)
                .getResultList()
                .isEmpty();
    }

    @Override
    public void removeFromWishlist(Integer userId, Integer productId) {
        List<WishlistItems> list = em.createQuery(
                "SELECT wi FROM WishlistItems wi WHERE wi.wishlistId.userId.userId = :uid AND wi.productId.productId = :pid",
                WishlistItems.class)
                .setParameter("uid", userId)
                .setParameter("pid", productId)
                .getResultList();

        list.forEach(em::remove);
    }

    @Override
    public List<WishlistItems> getWishlist(Integer userId) {
        return em.createQuery(
                "SELECT wi FROM WishlistItems wi WHERE wi.wishlistId.userId.userId = :uid",
                WishlistItems.class)
                .setParameter("uid", userId)
                .getResultList();
    }

    // ============================================================
    // ORDERS
    // ============================================================
    @Override
    public void placeOrder(Integer userId, Integer addressId, String paymentMethod) {

        Users user = em.find(Users.class, userId);
        Addresses addr = em.find(Addresses.class, addressId);

        List<CartItems> cartItems = getCartItems(userId);

        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalStateException("Cannot place order: cart is empty");
        }

        Orders order = new Orders();
        order.setUserId(user);
        order.setAddressId(addr);
        order.setOrderDate(new Date());
        order.setStatus("PENDING");
        order.setPaymentMethod(paymentMethod);
        order.setTotalAmount(java.math.BigDecimal.ZERO);

        em.persist(order);

        java.math.BigDecimal total = java.math.BigDecimal.ZERO;

        for (CartItems ci : cartItems) {
            OrderItems oi = new OrderItems();
            oi.setOrderId(order);
            oi.setProductId(ci.getProductId());
            oi.setQuantity(ci.getQuantity());
            oi.setUnitPrice(ci.getProductId().getPrice());
            oi.setSubtotal(
                    ci.getProductId().getPrice()
                            .multiply(new java.math.BigDecimal(ci.getQuantity()))
            );
            em.persist(oi);

            total = total.add(oi.getSubtotal());
        }

        order.setTotalAmount(total);
        em.merge(order);

        clearCart(userId);
    }

    @Override
    public List<Orders> getUserOrders(Integer userId) {
        return em.createQuery(
                "SELECT o FROM Orders o WHERE o.userId.userId = :uid ORDER BY o.orderDate DESC",
                Orders.class)
                .setParameter("uid", userId)
                .getResultList();
    }

    @Override
    public boolean cancelOrder(Integer orderId) {
        Orders o = em.find(Orders.class, orderId);

        if (o != null && !"SHIPPED".equalsIgnoreCase(o.getStatus())) {
            o.setStatus("CANCELLED");
            em.merge(o);
            return true;
        }
        return false;
    }

    @Override
    public String trackOrder(Integer orderId) {
        Orders o = em.find(Orders.class, orderId);
        return o != null ? o.getStatus() : "NOT FOUND";
    }

    @Override
    public Orders getOrderById(Integer orderId) {
        return em.find(Orders.class, orderId);
    }

    @Override
    public List<OrderItems> getOrderItems(Integer orderId) {
        return em.createQuery(
                "SELECT oi FROM OrderItems oi WHERE oi.orderId.orderId = :oid",
                OrderItems.class)
                .setParameter("oid", orderId)
                .getResultList();
    }

    // ============================================================
    // REVIEWS
    // ============================================================
    @Override
    public void addReview(Integer userId, Integer productId, int rating, String comment) {

        if (!hasUserPurchased(userId, productId)) {
            return;
        }

        Reviews r = new Reviews();
        r.setUserId(em.find(Users.class, userId));
        r.setProductId(em.find(Products.class, productId));
        r.setRating(rating);
        r.setComment(comment);
        r.setStatus("PENDING");
        r.setCreatedAt(new Date());

        em.persist(r);
    }

    @Override
    public List<Reviews> getProductReviews(Integer productId) {
        return em.createQuery(
                "SELECT r FROM Reviews r WHERE r.productId.productId = :pid AND r.status = 'APPROVED'",
                Reviews.class)
                .setParameter("pid", productId)
                .getResultList();
    }

    @Override
    public boolean hasUserPurchased(Integer userId, Integer productId) {
        List<OrderItems> list = em.createQuery(
                "SELECT oi FROM OrderItems oi WHERE oi.orderId.userId.userId = :uid AND oi.productId.productId = :pid",
                OrderItems.class)
                .setParameter("uid", userId)
                .setParameter("pid", productId)
                .getResultList();

        return !list.isEmpty();
    }

    // ============================================================
// PAYMENTS
// ============================================================
    @Override
    public void makePayment(Integer orderId) {

        Orders order = em.find(Orders.class, orderId);

        if (order == null) {
            throw new IllegalStateException("Invalid order");
        }

        // ===== Prevent duplicate payment =====
        boolean alreadyPaid = !em.createQuery(
                "SELECT p FROM Payments p WHERE p.orderId.orderId = :oid AND p.status = 'SUCCESS'",
                Payments.class)
                .setParameter("oid", orderId)
                .getResultList()
                .isEmpty();

        if (alreadyPaid) {
            throw new IllegalStateException("Payment already completed");
        }

        // ===== Create payment record =====
        Payments payment = new Payments();
        payment.setOrderId(order);
        payment.setAmount(order.getTotalAmount());
        payment.setMethod(order.getPaymentMethod()); // COD / CARD / UPI
        payment.setStatus("SUCCESS");
        payment.setTransactionId(UUID.randomUUID().toString());
        payment.setPaidAt(new Date());

        em.persist(payment);

        // ===== Update order =====
        order.setStatus("CONFIRMED");
        order.setPaymentStatus("PAID"); // keep only if this column exists
        em.merge(order);
    }

    @Override
    public boolean hasPaymentDone(Integer orderId) {
        return !em.createQuery(
                "SELECT p FROM Payments p WHERE p.orderId.orderId = :oid AND p.status = 'SUCCESS'",
                Payments.class)
                .setParameter("oid", orderId)
                .getResultList()
                .isEmpty();
    }

}
