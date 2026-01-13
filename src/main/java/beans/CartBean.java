package beans;

import EJB.UserBeanLocal;
import Entity.CartItems;
import Entity.Products;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;   // CHANGED
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Named
@SessionScoped            // FIX: NOW SESSION SCOPED
public class CartBean implements Serializable {   // FIX: IMPLEMENT SERIALIZABLE

    @EJB
    private UserBeanLocal userBean;

    @Inject
    private UserAuthBean userAuthBean;

    private List<CartItems> cartItems;
    private BigDecimal subtotal;
    private BigDecimal shipping;
    private BigDecimal tax;
    private BigDecimal total;

    @PostConstruct
    public void init() {
        loadCart();
    }

    public void loadCart() {
        try {
            if (!userAuthBean.isLoggedIn() || userAuthBean.getLoggedInUser() == null) {
                cartItems = new ArrayList<>();
                calculateTotals();
                return;
            }

            Integer userId = userAuthBean.getLoggedInUser().getUserId();
            cartItems = userBean.getCartItems(userId);

            if (cartItems == null) {
                cartItems = new ArrayList<>();
            }

            calculateTotals();

        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to load cart.");
        }
    }

    public void addToCart(Integer productId, int quantity) {
        if (!userAuthBean.isLoggedIn() || userAuthBean.getLoggedInUser() == null) {
            addMessage(FacesMessage.SEVERITY_WARN, "Login Required", "Please login to add items to cart.");
            return;
        }

        try {
            Integer userId = userAuthBean.getLoggedInUser().getUserId();

            if (userBean.isInCart(userId, productId)) {
                addMessage(FacesMessage.SEVERITY_INFO, "Already in Cart", "This item is already in your cart.");
                return;
            }

            userBean.addToCart(userId, productId, quantity);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Item added to cart successfully!");

            loadCart();

        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to add item to cart.");
        }
    }

    public void updateQuantity(Integer cartItemId, int newQuantity) {
        try {
            if (newQuantity < 1) {
                removeItem(cartItemId);
                return;
            }

            userBean.updateCartItem(cartItemId, newQuantity);
            loadCart();

            addMessage(FacesMessage.SEVERITY_INFO, "Updated", "Quantity updated successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to update quantity.");
        }
    }

    public void removeItem(Integer cartItemId) {
        try {
            userBean.removeCartItem(cartItemId);
            loadCart();
            addMessage(FacesMessage.SEVERITY_INFO, "Removed", "Item removed from cart.");

        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to remove item.");
        }
    }

    public void clearCart() {
        try {
            if (userAuthBean.isLoggedIn() && userAuthBean.getLoggedInUser() != null) {
                Integer userId = userAuthBean.getLoggedInUser().getUserId();
                userBean.clearCart(userId);
                loadCart();
                addMessage(FacesMessage.SEVERITY_INFO, "Cleared", "Cart cleared successfully.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to clear cart.");
        }
    }

    public void calculateTotals() {
        subtotal = BigDecimal.ZERO;

        if (cartItems != null && !cartItems.isEmpty()) {
            for (CartItems item : cartItems) {
                Products product = item.getProductId();

                BigDecimal basePrice = product.getPrice();
                BigDecimal discount = product.getDiscountPrice();

                BigDecimal finalPrice =
                        (discount != null
                                && discount.compareTo(BigDecimal.ZERO) > 0
                                && discount.compareTo(basePrice) < 0)
                                ? discount
                                : basePrice;

                BigDecimal itemTotal = finalPrice.multiply(new BigDecimal(item.getQuantity()));
                subtotal = subtotal.add(itemTotal);
            }
        }

        if (subtotal.compareTo(new BigDecimal("500")) >= 0) {
            shipping = BigDecimal.ZERO;
        } else {
            shipping = new BigDecimal("25.00");
        }

        tax = subtotal.multiply(new BigDecimal("0.10"));
        total = subtotal.add(shipping).add(tax);
    }

    public int getCartItemCount() {
        return cartItems != null ? cartItems.size() : 0;
    }

    public BigDecimal getItemTotal(CartItems item) {
        Products product = item.getProductId();

        BigDecimal basePrice = product.getPrice();
        BigDecimal discount = product.getDiscountPrice();

        BigDecimal finalPrice =
                (discount != null
                        && discount.compareTo(BigDecimal.ZERO) > 0
                        && discount.compareTo(basePrice) < 0)
                        ? discount
                        : basePrice;

        return finalPrice.multiply(new BigDecimal(item.getQuantity()));
    }

    public String getPrimaryImageUrl(Products product) {
        try {
            if (product == null || product.getProductImagesCollection() == null ||
                    product.getProductImagesCollection().isEmpty()) {
                return "resources/images/no-image.png";
            }

            return product.getProductImagesCollection()
                    .stream()
                    .filter(img -> Boolean.TRUE.equals(img.getIsPrimary()))
                    .findFirst()
                    .map(img -> img.getImageUrl())
                    .orElse(
                            product.getProductImagesCollection()
                                    .iterator()
                                    .next()
                                    .getImageUrl()
                    );

        } catch (Exception e) {
            return "resources/images/no-image.png";
        }
    }

    public BigDecimal getFreeShippingRemaining() {
        if (subtotal == null) return new BigDecimal("500");
        return new BigDecimal("500").subtract(subtotal);
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance()
                .addMessage(null, new FacesMessage(severity, summary, detail));
    }

    public List<CartItems> getCartItems() {
        return cartItems != null ? cartItems : new ArrayList<>();
    }

    public BigDecimal getSubtotal() {
        return subtotal != null ? subtotal : BigDecimal.ZERO;
    }

    public BigDecimal getShipping() {
        return shipping != null ? shipping : BigDecimal.ZERO;
    }

    public BigDecimal getTax() {
        return tax != null ? tax : BigDecimal.ZERO;
    }

    public BigDecimal getTotal() {
        return total != null ? total : BigDecimal.ZERO;
    }
}
