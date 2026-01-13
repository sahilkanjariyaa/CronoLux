package rest;

import EJB.AdminBeanLocal;
import EJB.UserBeanLocal;
import Entity.Brands;
import Entity.Categories;
import Entity.GroupMaster;
import Entity.Orders;
import Entity.Products;
import Entity.Reviews;
import Entity.Users;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.WebApplicationException;
import security.JwtUtil;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/admin")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AdminResource {

    @EJB
    private AdminBeanLocal adminBean;

    // We use UserBeanLocal only for login/auth
    @EJB
    private UserBeanLocal userBean;

    // ===========================
    // DTOs
    // ===========================
    public static class AdminLoginRequest {
        public String email;
        public String password;
    }

    public static class OrderStatusRequest {
        public String status;
    }

    public static class PaymentStatusRequest {
        public String paymentStatus;
    }

    // ===========================
    // Helper: require ADMIN
    // ===========================
    private void requireAdmin(ContainerRequestContext ctx) {
        Object roleObj = ctx.getProperty("role");
        if (roleObj == null || !"ADMIN".equalsIgnoreCase(roleObj.toString())) {
            throw new WebApplicationException(
                    Response.status(Response.Status.UNAUTHORIZED)
                            .entity(Map.of("error", "Admin only"))
                            .build()
            );
        }
    }

    // ============================================================
    // LOGIN (this endpoint is PUBLIC, whitelisted in JwtFilter)
    // ============================================================
    @POST
    @Path("/login")
    public Response adminLogin(AdminLoginRequest req) {

        if (req == null || req.email == null || req.password == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Email and password are required"))
                    .build();
        }

        // authenticate using Users table
        Users admin = userBean.login(req.email, req.password);

        if (admin == null || !admin.getIsActive()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Invalid credentials or inactive account"))
                    .build();
        }

        // Role from GroupMaster if present, else from Users.role
        String rawRole = null;
        if (admin.getGroupId() != null && admin.getGroupId().getGroupName() != null) {
            rawRole = admin.getGroupId().getGroupName(); // ADMIN / USER
        } else if (admin.getRole() != null) {
            rawRole = admin.getRole();
        }

        String role = (rawRole == null) ? "USER" : rawRole.toUpperCase();

        if (!"ADMIN".equals(role)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("error", "Not an admin account"))
                    .build();
        }

        // Generate JWT
        String subject = String.valueOf(admin.getUserId());
        String token = JwtUtil.generateToken(subject, role);

        Map<String, Object> resp = new HashMap<>();
        resp.put("message", "Login successful");
        resp.put("token", token);
        resp.put("adminId", admin.getUserId());
        resp.put("fullName", admin.getFullName());
        resp.put("email", admin.getEmail());
        resp.put("role", role);

        return Response.ok(resp).build();
    }

    // ============================================================
    // USERS (ADMIN ONLY)
    // ============================================================
    @GET
    @Path("/users")
    public Response getAllUsers(@Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        List<Users> list = adminBean.getAllUsers();
        return Response.ok(list).build();
    }

    @GET
    @Path("/users/{userId}")
    public Response getUser(@PathParam("userId") Integer userId,
                            @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        Users u = adminBean.getUserById(userId);
        if (u == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(u).build();
    }

    @POST
    @Path("/users")
    public Response addUser(Users user,
                            @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.addUser(user);
        return Response.status(Response.Status.CREATED).entity(user).build();
    }

    @PUT
    @Path("/users/{userId}")
    public Response updateUser(@PathParam("userId") Integer userId,
                               Users user,
                               @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        user.setUserId(userId);
        adminBean.updateUser(user);
        return Response.ok(user).build();
    }

    @DELETE
    @Path("/users/{userId}")
    public Response deleteUser(@PathParam("userId") Integer userId,
                               @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.deleteUser(userId);
        return Response.noContent().build();
    }

    @POST
    @Path("/users/{userId}/disable")
    public Response disableUser(@PathParam("userId") Integer userId,
                                @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.disableUser(userId);
        return Response.ok(Map.of("message", "User disabled")).build();
    }

    @POST
    @Path("/users/{userId}/groups/{groupId}")
    public Response assignGroup(@PathParam("userId") Integer userId,
                                @PathParam("groupId") Integer groupId,
                                @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.assignUserGroup(userId, groupId);
        return Response.ok(Map.of("message", "Group assigned")).build();
    }

    // ============================================================
    // GROUP MASTER (ADMIN ONLY)
    // ============================================================
    @GET
    @Path("/groups")
    public Response getAllGroups(@Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        List<GroupMaster> list = adminBean.getAllGroups();
        return Response.ok(list).build();
    }

    @POST
    @Path("/groups")
    public Response addGroup(GroupMaster gm,
                             @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.addGroup(gm);
        return Response.status(Response.Status.CREATED).entity(gm).build();
    }

    @PUT
    @Path("/groups/{groupId}")
    public Response updateGroup(@PathParam("groupId") Integer groupId,
                                GroupMaster gm,
                                @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        gm.setGroupId(groupId);
        adminBean.updateGroup(gm);
        return Response.ok(gm).build();
    }

    @DELETE
    @Path("/groups/{groupId}")
    public Response deleteGroup(@PathParam("groupId") Integer groupId,
                                @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.deleteGroup(groupId);
        return Response.noContent().build();
    }

    // ============================================================
    // CATEGORIES (ADMIN ONLY)
    // ============================================================
    @GET
    @Path("/categories")
    public Response getAllCategories(@Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        List<Categories> list = adminBean.getAllCategories();
        return Response.ok(list).build();
    }

    @POST
    @Path("/categories")
    public Response addCategory(Categories c,
                                @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.addCategory(c);
        return Response.status(Response.Status.CREATED).entity(c).build();
    }

    @PUT
    @Path("/categories/{categoryId}")
    public Response updateCategory(@PathParam("categoryId") Integer categoryId,
                                   Categories c,
                                   @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        c.setCategoryId(categoryId);
        adminBean.updateCategory(c);
        return Response.ok(c).build();
    }

    @DELETE
    @Path("/categories/{categoryId}")
    public Response deleteCategory(@PathParam("categoryId") Integer categoryId,
                                   @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.deleteCategory(categoryId);
        return Response.noContent().build();
    }

    // ============================================================
    // BRANDS (ADMIN ONLY)
    // ============================================================
    @GET
    @Path("/brands")
    public Response getAllBrands(@Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        List<Brands> list = adminBean.getAllBrands();
        return Response.ok(list).build();
    }

    @POST
    @Path("/brands")
    public Response addBrand(Brands b,
                             @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.addBrand(b);
        return Response.status(Response.Status.CREATED).entity(b).build();
    }

    @PUT
    @Path("/brands/{brandId}")
    public Response updateBrand(@PathParam("brandId") Integer brandId,
                                Brands b,
                                @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        b.setBrandId(brandId);
        adminBean.updateBrand(b);
        return Response.ok(b).build();
    }

    @DELETE
    @Path("/brands/{brandId}")
    public Response deleteBrand(@PathParam("brandId") Integer brandId,
                                @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.deleteBrand(brandId);
        return Response.noContent().build();
    }

    // ============================================================
    // PRODUCTS (ADMIN ONLY)
    // ============================================================
    @GET
    @Path("/products")
    public Response getAllProducts(@Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        List<Products> list = adminBean.getAllProducts();
        return Response.ok(list).build();
    }

    @GET
    @Path("/products/{productId}")
    public Response getProduct(@PathParam("productId") Integer productId,
                               @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        Products p = adminBean.getProductById(productId);
        if (p == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(p).build();
    }

    @POST
    @Path("/products")
    public Response addProduct(Products p,
                               @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.addProduct(p);
        return Response.status(Response.Status.CREATED).entity(p).build();
    }

    @PUT
    @Path("/products/{productId}")
    public Response updateProduct(@PathParam("productId") Integer productId,
                                  Products p,
                                  @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        p.setProductId(productId);
        adminBean.updateProduct(p);
        return Response.ok(p).build();
    }

    @DELETE
    @Path("/products/{productId}")
    public Response deleteProduct(@PathParam("productId") Integer productId,
                                  @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.deleteProduct(productId);
        return Response.noContent().build();
    }

    @POST
    @Path("/products/{productId}/disable")
    public Response disableProduct(@PathParam("productId") Integer productId,
                                   @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.disableProduct(productId);
        return Response.ok(Map.of("message", "Product disabled")).build();
    }

    @GET
    @Path("/products/search")
    public Response searchProducts(@QueryParam("q") String keyword,
                                   @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        List<Products> list = adminBean.searchProducts(keyword == null ? "" : keyword);
        return Response.ok(list).build();
    }

    @POST
    @Path("/products/{productId}/stock/increase")
    public Response increaseStock(@PathParam("productId") Integer productId,
                                  @QueryParam("qty") int qty,
                                  @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.increaseStock(productId, qty);
        return Response.ok(Map.of("message", "Stock increased")).build();
    }

    @POST
    @Path("/products/{productId}/stock/decrease")
    public Response decreaseStock(@PathParam("productId") Integer productId,
                                  @QueryParam("qty") int qty,
                                  @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.decreaseStock(productId, qty);
        return Response.ok(Map.of("message", "Stock decreased")).build();
    }

    // ============================================================
    // ORDERS (ADMIN ONLY)
    // ============================================================
    @GET
    @Path("/orders")
    public Response getAllOrders(@Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        List<Orders> list = adminBean.getAllOrders();
        return Response.ok(list).build();
    }

    @GET
    @Path("/orders/{orderId}")
    public Response getOrder(@PathParam("orderId") Integer orderId,
                             @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        Orders o = adminBean.getOrderById(orderId);
        if (o == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(o).build();
    }

    @POST
    @Path("/orders/{orderId}/status")
    public Response updateOrderStatus(@PathParam("orderId") Integer orderId,
                                      OrderStatusRequest reqBody,
                                      @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.updateOrderStatus(orderId, reqBody.status);
        return Response.ok(Map.of("message", "Order status updated")).build();
    }

    @POST
    @Path("/orders/{orderId}/payment-status")
    public Response updatePaymentStatus(@PathParam("orderId") Integer orderId,
                                        PaymentStatusRequest reqBody,
                                        @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.updatePaymentStatus(orderId, reqBody.paymentStatus);
        return Response.ok(Map.of("message", "Payment status updated")).build();
    }

    // ============================================================
    // REVIEWS (ADMIN ONLY)
    // ============================================================
    @GET
    @Path("/reviews")
    public Response getAllReviews(@Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        List<Reviews> list = adminBean.getAllReviews();
        return Response.ok(list).build();
    }

    @GET
    @Path("/reviews/pending")
    public Response getPendingReviews(@Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        List<Reviews> list = adminBean.getPendingReviews();
        return Response.ok(list).build();
    }

    @POST
    @Path("/reviews/{reviewId}/approve")
    public Response approveReview(@PathParam("reviewId") Integer reviewId,
                                  @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.approveReview(reviewId);
        return Response.ok(Map.of("message", "Review approved")).build();
    }

    @POST
    @Path("/reviews/{reviewId}/reject")
    public Response rejectReview(@PathParam("reviewId") Integer reviewId,
                                 @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.rejectReview(reviewId);
        return Response.ok(Map.of("message", "Review rejected")).build();
    }

    @DELETE
    @Path("/reviews/{reviewId}")
    public Response deleteReview(@PathParam("reviewId") Integer reviewId,
                                 @Context ContainerRequestContext ctx) {
        requireAdmin(ctx);
        adminBean.deleteReview(reviewId);
        return Response.noContent().build();
    }

    // ============================================================
    // DASHBOARD (ADMIN ONLY)
    // ============================================================
    @GET
    @Path("/dashboard")
    public Response getDashboardStats(@Context ContainerRequestContext ctx) {
        requireAdmin(ctx);

        Long totalUsers = adminBean.getTotalUsers();
        Long totalProducts = adminBean.getTotalProducts();
        Long totalOrders = adminBean.getTotalOrders();
        BigDecimal totalSales = adminBean.getTotalSales();
        Long pendingOrders = adminBean.getPendingOrdersCount();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("totalProducts", totalProducts);
        stats.put("totalOrders", totalOrders);
        stats.put("totalSales", totalSales);
        stats.put("pendingOrders", pendingOrders);

        return Response.ok(stats).build();
    }
}
