package EJB;

import Entity.*;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Stateless
public class AdminBean implements AdminBeanLocal {

    @PersistenceContext(unitName = "watchpu")
    private EntityManager em;

    // ================= USERS =======================
    @Override
    public List<Users> getAllUsers() {
        return em.createNamedQuery("Users.findAll", Users.class).getResultList();
    }

    @Override
    public Users getUserById(Integer userId) {
        return em.find(Users.class, userId);
    }

    @Override
    public void addUser(Users user) {
        user.setCreatedAt(new Date());
        em.persist(user);
    }

    @Override
    public void updateUser(Users user) {
        em.merge(user);
    }

    @Override
    public void deleteUser(Integer userId) {
        Users u = em.find(Users.class, userId);
        if (u != null) {
            em.remove(u);
        }
    }

    // Soft delete user
    @Override
    public void disableUser(Integer userId) {
        Users u = em.find(Users.class, userId);
        if (u != null) {
            u.setIsActive(false);
            em.merge(u);
        }
    }

    @Override
    public void enableUser(Integer userId) {
        Users user = em.find(Users.class, userId);
        if (user != null) {
            user.setIsActive(true);
            em.merge(user);
        }
    }

    // Assign group to user
    @Override
    public void assignUserGroup(Integer userId, Integer groupId) {
        Users user = em.find(Users.class, userId);
        GroupMaster group = em.find(GroupMaster.class, groupId);
        if (user != null && group != null) {
            user.setGroupId(group);
            em.merge(user);
        }
    }

    // ================= GROUP MASTER =================
    @Override
    public List<GroupMaster> getAllGroups() {
        return em.createNamedQuery("GroupMaster.findAll", GroupMaster.class).getResultList();
    }

    @Override
    public void addGroup(GroupMaster gm) {
        gm.setCreatedAt(new Date());
        em.persist(gm);
    }

    @Override
    public void updateGroup(GroupMaster gm) {
        em.merge(gm);
    }

    @Override
    public void deleteGroup(Integer groupId) {
        GroupMaster gm = em.find(GroupMaster.class, groupId);
        if (gm != null) {
            em.remove(gm);
        }
    }

    // ================= CATEGORIES ===================
    @Override
    public void addCategory(Categories c) {
        em.persist(c);
    }

    @Override
    public void updateCategory(Categories c) {
        em.merge(c);
    }

    @Override
    public void deleteCategory(Integer categoryId) {
        Categories c = em.find(Categories.class, categoryId);
        if (c != null) {
            em.remove(c);
        }
    }

    @Override
    public List<Categories> getAllCategories() {
        return em.createNamedQuery("Categories.findAll", Categories.class).getResultList();
    }

    @Override
    public Categories getCategoryById(Integer categoryId) {
        return em.find(Categories.class, categoryId);
    }

    // ================= BRANDS =======================
    @Override
    public void addBrand(Brands b) {
        em.persist(b);
    }

    @Override
    public void updateBrand(Brands b) {
        em.merge(b);
    }

    @Override
    public void deleteBrand(Integer brandId) {
        Brands b = em.find(Brands.class, brandId);
        if (b != null) {
            em.remove(b);
        }
    }

    @Override
    public List<Brands> getAllBrands() {
        return em.createNamedQuery("Brands.findAll", Brands.class).getResultList();
    }

    @Override
    public Brands getBrandById(Integer brandId) {
        return em.find(Brands.class, brandId);
    }

    // ================= PRODUCTS =====================
    @Override
    public void addProduct(Products p) {
        try {
            // Defensive validation: ensure we at least have category/brand references
            if (p == null) {
                throw new IllegalArgumentException("Product is null");
            }

            // If the UI provided only IDs (unlikely with your current flow) or detached entities,
            // we ensure we have managed Category & Brand instances before persisting.
            Categories cat = null;
            Brands br = null;

            // Case A: p.getCategoryId() already an entity with id -> re-attach
            if (p.getCategoryId() != null && p.getCategoryId().getCategoryId() != null) {
                cat = em.find(Categories.class, p.getCategoryId().getCategoryId());
            }

            // Case B: p.getCategoryId() null -> nothing provided from UI -> fail fast with clear message
            if (cat == null) {
                throw new IllegalArgumentException("Category must be provided and exist in the database.");
            }

            // Brand same handling
            if (p.getBrandId() != null && p.getBrandId().getBrandId() != null) {
                br = em.find(Brands.class, p.getBrandId().getBrandId());
            }
            if (br == null) {
                throw new IllegalArgumentException("Brand must be provided and exist in the database.");
            }

            // Attach managed instances to the product
            p.setCategoryId(cat);
            p.setBrandId(br);

            // Ensure NOT NULL required fields are present
            if (p.getIsActive() == null) {
                p.setIsActive(Boolean.TRUE);
            }
            if (p.getCreatedAt() == null) {
                p.setCreatedAt(new Date());
            }

            // If price/stock are mandatory in DB, ensure not null / valid (optional sanity checks)
            if (p.getPrice() == null) {
                throw new IllegalArgumentException("Price is required.");
            }
            // stockQuantity is primitive int in your entity — no null check required,
            // but you may validate positive values:
            if (p.getStockQuantity() < 0) {
                throw new IllegalArgumentException("Stock quantity cannot be negative.");
            }

            // Persist and flush immediately to reveal DB constraint errors now (not later)
            em.persist(p);
            em.flush();

        } catch (IllegalArgumentException iae) {
            // Validation problem — rethrow as Runtime to mark transaction rollback and surface message
            iae.printStackTrace();
            throw iae;
        } catch (Exception ex) {
            // Unexpected problem — print stacktrace and wrap to ensure container rolls back
            ex.printStackTrace();
            throw new RuntimeException("Add Product Failed: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void updateProduct(Products p) {
        em.merge(p);
    }

    @Override
    public void deleteProduct(Integer productId) {
        Products p = em.find(Products.class, productId);
        if (p != null) {
            em.remove(p);
        }
    }

    @Override
    public Products getProductById(Integer productId) {
        return em.find(Products.class, productId);
    }

    @Override
    public List<Products> getAllProducts() {
        return em.createNamedQuery("Products.findAll", Products.class).getResultList();
    }

    // Soft delete product
    @Override
    public void disableProduct(Integer productId) {
        Products p = em.find(Products.class, productId);
        if (p != null) {
            p.setIsActive(false);
            em.merge(p);
        }
    }

    @Override
    public void enableProduct(Integer productId) {
        Products p = em.find(Products.class, productId);
        if (p != null) {
            p.setIsActive(true);
            em.merge(p);
        }
    }

    // Product Search
    @Override
    public List<Products> searchProducts(String keyword) {
        return em.createQuery(
                "SELECT p FROM Products p WHERE LOWER(p.productName) LIKE :kw",
                Products.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }

    // Stock Management
    @Override
    public void increaseStock(Integer productId, int qty) {
        Products p = em.find(Products.class, productId);
        if (p != null) {
            p.setStockQuantity(p.getStockQuantity() + qty);
            em.merge(p);
        }
    }

    @Override
    public void decreaseStock(Integer productId, int qty) {
        Products p = em.find(Products.class, productId);
        if (p != null && p.getStockQuantity() >= qty) {
            p.setStockQuantity(p.getStockQuantity() - qty);
            em.merge(p);
        }
    }

    // ================= PRODUCT IMAGES ===============
    @Override
    public void addProductImage(ProductImages img) {
        img.setCreatedAt(new Date());
        em.persist(img);
    }

    @Override
    public void deleteProductImage(Integer imageId) {
        ProductImages pi = em.find(ProductImages.class, imageId);
        if (pi != null) {
            em.remove(pi);
        }
    }

    @Override
    public void updateProductImage(ProductImages img) {
        em.merge(img);
    }

    @Override
    public List<ProductImages> getImagesByProduct(Integer productId) {
        return em.createQuery(
                "SELECT i FROM ProductImages i WHERE i.productId.productId = :pid",
                ProductImages.class)
                .setParameter("pid", productId)
                .getResultList();
    }

    // ================= ORDERS =======================
    @Override
    public List<Orders> getAllOrders() {
        return em.createNamedQuery("Orders.findAll", Orders.class).getResultList();
    }

    @Override
    public Orders getOrderById(Integer orderId) {
        return em.find(Orders.class, orderId);
    }

    @Override
    public void updateOrderStatus(Integer orderId, String status) {
        Orders o = em.find(Orders.class, orderId);
        if (o != null) {
            o.setStatus(status);
            em.merge(o);
        }
    }

    @Override
    public void updatePaymentStatus(Integer orderId, String paymentStatus) {
        Orders o = em.find(Orders.class, orderId);
        if (o != null) {
            o.setPaymentStatus(paymentStatus);
            em.merge(o);
        }
    }

    @Override
    public List<Orders> getOrdersByStatus(String status) {
        return em.createQuery(
                "SELECT o FROM Orders o WHERE o.status = :st",
                Orders.class)
                .setParameter("st", status)
                .getResultList();
    }

    @Override
    public List<Orders> getOrdersBetween(Date start, Date end) {
        return em.createQuery(
                "SELECT o FROM Orders o WHERE o.orderDate BETWEEN :s AND :e",
                Orders.class)
                .setParameter("s", start)
                .setParameter("e", end)
                .getResultList();
    }

    // ================= PAYMENTS =====================
    @Override
    public List<Payments> getPaymentsByOrder(Integer orderId) {
        return em.createQuery(
                "SELECT p FROM Payments p WHERE p.orderId.orderId = :oid",
                Payments.class)
                .setParameter("oid", orderId)
                .getResultList();
    }

    // ================= REVIEWS ======================
    @Override
    public List<Reviews> getAllReviews() {
        return em.createNamedQuery("Reviews.findAll", Reviews.class).getResultList();
    }

    @Override
    public List<Reviews> getPendingReviews() {
        return em.createQuery(
                "SELECT r FROM Reviews r WHERE r.status = 'PENDING'",
                Reviews.class)
                .getResultList();
    }

    @Override
    public void approveReview(Integer reviewId) {
        Reviews r = em.find(Reviews.class, reviewId);
        if (r != null) {
            r.setStatus("APPROVED");
            em.merge(r);
        }
    }

    @Override
    public void rejectReview(Integer reviewId) {
        Reviews r = em.find(Reviews.class, reviewId);
        if (r != null) {
            r.setStatus("REJECTED");
            em.merge(r);
        }
    }

    @Override
    public void deleteReview(Integer reviewId) {
        Reviews r = em.find(Reviews.class, reviewId);
        if (r != null) {
            em.remove(r);
        }
    }

    // ================= DASHBOARD ANALYTICS ==========
    @Override
    public Long getTotalUsers() {
        return em.createQuery("SELECT COUNT(u) FROM Users u", Long.class).getSingleResult();
    }

    @Override
    public Long getTotalProducts() {
        return em.createQuery("SELECT COUNT(p) FROM Products p", Long.class).getSingleResult();
    }

    @Override
    public Long getTotalOrders() {
        return em.createQuery("SELECT COUNT(o) FROM Orders o", Long.class).getSingleResult();
    }

    @Override
    public BigDecimal getTotalSales() {
        BigDecimal sum = em.createQuery("SELECT SUM(o.totalAmount) FROM Orders o", BigDecimal.class)
                .getSingleResult();
        return sum != null ? sum : BigDecimal.ZERO;
    }

    @Override
    public Long getPendingOrdersCount() {
        return em.createQuery(
                "SELECT COUNT(o) FROM Orders o WHERE o.status = 'PENDING'",
                Long.class)
                .getSingleResult();
    }

}
