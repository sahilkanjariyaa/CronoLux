package rest;

import EJB.UserBeanLocal;
import Entity.Addresses;
import Entity.CartItems;
import Entity.Orders;
import Entity.OrderItems;
import Entity.Products;
import Entity.Reviews;
import Entity.Users;
import Entity.WishlistItems;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.container.ContainerRequestContext;
import security.JwtUtil;

import java.util.List;
import java.util.Map;

@Path("/users")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class UserResource {

    @EJB
    private UserBeanLocal userBean;

    // ============================================================
    // AUTH / ACCOUNT
    // ============================================================

    public static class LoginRequest {
        public String email;
        public String password;
    }

    public static class ChangePasswordRequest {
        public String oldPassword;
        public String newPassword;
    }

    // ---------- LOGIN (PUBLIC; whitelisted in JwtFilter) ----------
    @POST
    @Path("/login")
    public Response login(LoginRequest req) {
        Users u = userBean.login(req.email, req.password);
        if (u == null || !u.getIsActive()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Invalid credentials or inactive user"))
                    .build();
        }

        // Role from GroupMaster if set, else from Users.role
        String rawRole = null;
        if (u.getGroupId() != null && u.getGroupId().getGroupName() != null) {
            rawRole = u.getGroupId().getGroupName(); // ADMIN/USER
        } else if (u.getRole() != null) {
            rawRole = u.getRole();
        }
        String role = (rawRole == null) ? "USER" : rawRole.toUpperCase();

        // Generate JWT
        String token = JwtUtil.generateToken(
                String.valueOf(u.getUserId()),
                role
        );

        return Response.ok(
                Map.of(
                        "message", "Login successful",
                        "token", token,
                        "userId", u.getUserId(),
                        "fullName", u.getFullName(),
                        "email", u.getEmail(),
                        "role", role
                )
        ).build();
    }

    // ---------- REGISTER (PUBLIC) ----------
    @POST
    @Path("/register")
    public Response register(Users user) {
        userBean.registerUser(user);
        return Response.status(Response.Status.CREATED).entity(user).build();
    }

    // ============================================================
    // HELPER: token data
    // ============================================================
    private Integer getLoggedUserId(ContainerRequestContext ctx) {
        try {
            Object val = ctx.getProperty("userId");
            return (val == null) ? null : Integer.parseInt(val.toString());
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isSelf(ContainerRequestContext ctx, Integer pathUserId) {
        Integer tokenUserId = getLoggedUserId(ctx);
        return tokenUserId != null && tokenUserId.equals(pathUserId);
    }

    // ============================================================
    // USER PROFILE (Protected)
    // ============================================================

    @GET
    @Path("/{userId}")
    public Response getUser(@Context ContainerRequestContext ctx,
                            @PathParam("userId") Integer userId) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("error", "Access denied"))
                    .build();
        }

        Users u = userBean.getUser(userId);
        if (u == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(u).build();
    }

    @PUT
    @Path("/{userId}")
    public Response updateUser(@Context ContainerRequestContext ctx,
                               @PathParam("userId") Integer userId,
                               Users user) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("error", "You cannot modify another user's profile"))
                    .build();
        }

        user.setUserId(userId);
        userBean.updateUserProfile(user);
        return Response.ok(user).build();
    }

    @POST
    @Path("/{userId}/change-password")
    public Response changePassword(@Context ContainerRequestContext ctx,
                                   @PathParam("userId") Integer userId,
                                   ChangePasswordRequest reqBody) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("error", "Unauthorized"))
                    .build();
        }

        boolean ok = userBean.changePassword(userId, reqBody.oldPassword, reqBody.newPassword);
        if (!ok) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Invalid old password"))
                    .build();
        }
        return Response.ok(Map.of("message", "Password changed")).build();
    }

    // ============================================================
    // ADDRESSES (Protected)
    // ============================================================

    @GET
    @Path("/{userId}/addresses")
    public Response getAddresses(@Context ContainerRequestContext ctx,
                                 @PathParam("userId") Integer userId) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        List<Addresses> list = userBean.getUserAddresses(userId);
        return Response.ok(list).build();
    }

    @POST
    @Path("/{userId}/addresses")
    public Response addAddress(@Context ContainerRequestContext ctx,
                               @PathParam("userId") Integer userId,
                               Addresses addr) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        // If needed: addr.setUserId(new Users(userId));
        userBean.addAddress(addr);
        return Response.status(Response.Status.CREATED).entity(addr).build();
    }

    @PUT
    @Path("/{userId}/addresses/{addressId}")
    public Response updateAddress(@Context ContainerRequestContext ctx,
                                  @PathParam("userId") Integer userId,
                                  @PathParam("addressId") Integer addressId,
                                  Addresses addr) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        addr.setAddressId(addressId);
        userBean.updateAddress(addr);
        return Response.ok(addr).build();
    }

    @DELETE
    @Path("/{userId}/addresses/{addressId}")
    public Response deleteAddress(@Context ContainerRequestContext ctx,
                                  @PathParam("userId") Integer userId,
                                  @PathParam("addressId") Integer addressId) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        userBean.deleteAddress(addressId);
        return Response.noContent().build();
    }

    // ============================================================
    // PRODUCTS (CATALOG – PUBLIC, no JWT)
    // ============================================================

    @GET
    @Path("/products")
    public Response getAllProducts() {
        List<Products> list = userBean.getAllProducts();
        return Response.ok(list).build();
    }

    @GET
    @Path("/products/{productId}")
    public Response getProduct(@PathParam("productId") Integer productId) {
        Products p = userBean.getProduct(productId);
        if (p == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(p).build();
    }

    @GET
    @Path("/products/search")
    public Response searchProducts(@QueryParam("q") String keyword) {
        List<Products> list = userBean.searchProducts(keyword == null ? "" : keyword);
        return Response.ok(list).build();
    }

    @GET
    @Path("/products/category/{categoryId}")
    public Response productsByCategory(@PathParam("categoryId") Integer categoryId) {
        List<Products> list = userBean.getProductsByCategory(categoryId);
        return Response.ok(list).build();
    }

    @GET
    @Path("/products/latest")
    public Response latestProducts(@QueryParam("limit") @DefaultValue("10") int limit) {
        List<Products> list = userBean.getLatestProducts(limit);
        return Response.ok(list).build();
    }

    @GET
    @Path("/products/popular")
    public Response popularProducts(@QueryParam("limit") @DefaultValue("10") int limit) {
        List<Products> list = userBean.getPopularProducts(limit);
        return Response.ok(list).build();
    }

    // ============================================================
    // CART (Protected)
    // ============================================================

    public static class CartRequest {
        public Integer productId;
        public int quantity;
    }

    @GET
    @Path("/{userId}/cart")
    public Response getCart(@Context ContainerRequestContext ctx,
                            @PathParam("userId") Integer userId) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        List<CartItems> list = userBean.getCartItems(userId);
        return Response.ok(list).build();
    }

    @POST
    @Path("/{userId}/cart")
    public Response addToCart(@Context ContainerRequestContext ctx,
                              @PathParam("userId") Integer userId,
                              CartRequest reqBody) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        userBean.addToCart(userId, reqBody.productId, reqBody.quantity);
        return Response.status(Response.Status.CREATED).build();
    }

    @PUT
    @Path("/cart/items/{cartItemId}")
    public Response updateCartItem(@PathParam("cartItemId") Integer cartItemId,
                                   CartRequest reqBody) {
        // Ownership check can be added if needed
        userBean.updateCartItem(cartItemId, reqBody.quantity);
        return Response.ok().build();
    }

    @DELETE
    @Path("/cart/items/{cartItemId}")
    public Response removeCartItem(@PathParam("cartItemId") Integer cartItemId) {
        userBean.removeCartItem(cartItemId);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{userId}/cart")
    public Response clearCart(@Context ContainerRequestContext ctx,
                              @PathParam("userId") Integer userId) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        userBean.clearCart(userId);
        return Response.noContent().build();
    }

    // ============================================================
    // WISHLIST (Protected)
    // ============================================================

    public static class WishlistRequest {
        public Integer productId;
    }

    @GET
    @Path("/{userId}/wishlist")
    public Response getWishlist(@Context ContainerRequestContext ctx,
                                @PathParam("userId") Integer userId) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        List<WishlistItems> list = userBean.getWishlist(userId);
        return Response.ok(list).build();
    }

    @POST
    @Path("/{userId}/wishlist")
    public Response addToWishlist(@Context ContainerRequestContext ctx,
                                  @PathParam("userId") Integer userId,
                                  WishlistRequest reqBody) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        userBean.addToWishlist(userId, reqBody.productId);
        return Response.status(Response.Status.CREATED).build();
    }

    @DELETE
    @Path("/{userId}/wishlist/{productId}")
    public Response removeFromWishlist(@Context ContainerRequestContext ctx,
                                       @PathParam("userId") Integer userId,
                                       @PathParam("productId") Integer productId) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        userBean.removeFromWishlist(userId, productId);
        return Response.noContent().build();
    }

    // ============================================================
    // ORDERS (Protected)
    // ============================================================

    public static class PlaceOrderRequest {
        public Integer addressId;
        public String paymentMethod;
    }

    @POST
    @Path("/{userId}/orders")
    public Response placeOrder(@Context ContainerRequestContext ctx,
                               @PathParam("userId") Integer userId,
                               PlaceOrderRequest reqBody) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        userBean.placeOrder(userId, reqBody.addressId, reqBody.paymentMethod);
        return Response.status(Response.Status.CREATED).build();
    }

    @GET
    @Path("/{userId}/orders")
    public Response getUserOrders(@Context ContainerRequestContext ctx,
                                  @PathParam("userId") Integer userId) {

        if (!isSelf(ctx, userId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        List<Orders> list = userBean.getUserOrders(userId);
        return Response.ok(list).build();
    }

    @GET
    @Path("/orders/{orderId}")
    public Response getOrderItems(@PathParam("orderId") Integer orderId) {
        List<OrderItems> items = userBean.getOrderItems(orderId);
        return Response.ok(items).build();
    }

    @POST
    @Path("/orders/{orderId}/cancel")
    public Response cancelOrder(@PathParam("orderId") Integer orderId) {
        boolean ok = userBean.cancelOrder(orderId);
        if (!ok) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Cannot cancel this order"))
                    .build();
        }
        return Response.ok(Map.of("message", "Order cancelled")).build();
    }

    @GET
    @Path("/orders/{orderId}/track")
    public Response trackOrder(@PathParam("orderId") Integer orderId) {
        String status = userBean.trackOrder(orderId);
        return Response.ok(status).build();
    }

    // ============================================================
    // REVIEWS
    //  - addReview: Protected (must be logged in USER)
    //  - getReviews: Public
    // ============================================================

    public static class ReviewRequest {
        public int rating;
        public String comment;
    }

    @POST
    @Path("/products/{productId}/reviews")
    public Response addReview(@Context ContainerRequestContext ctx,
                              @PathParam("productId") Integer productId,
                              ReviewRequest reqBody) {

        Integer userId = getLoggedUserId(ctx);
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Unauthorized"))
                    .build();
        }

        if (!userBean.hasUserPurchased(userId, productId)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("error", "User has not purchased this product"))
                    .build();
        }

        userBean.addReview(userId, productId, reqBody.rating, reqBody.comment);
        return Response.status(Response.Status.CREATED)
                .entity(Map.of("message", "Review added"))
                .build();
    }

    @GET
    @Path("/products/{productId}/reviews")
    public Response getReviews(@PathParam("productId") Integer productId) {
        List<Reviews> list = userBean.getProductReviews(productId);
        return Response.ok(list).build();
    }
}
