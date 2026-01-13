package beans;

import EJB.UserBeanLocal;
import Entity.WishlistItems;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.enterprise.context.SessionScoped;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Named
@SessionScoped
public class WishlistBean implements Serializable {

    @EJB
    private UserBeanLocal userBean;

    private Integer userId;
    private List<WishlistItems> wishlistItems;

    @PostConstruct
    public void init() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        Map<String, Object> session = ctx.getExternalContext().getSessionMap();

        Object uid = session.get("userId");

        if (uid == null) {
            wishlistItems = List.of();
            return;
        }

        userId = (Integer) uid;

        loadWishlist();
    }

    // Redirect to login if user is not logged in (UPDATED)
    private boolean checkLoginRedirect() {

        // Always refresh userId from session
        Map<String, Object> session = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap();

        Object uid = session.get("userId");
        userId = (uid != null) ? (Integer) uid : null;

        if (userId == null) {
            try {
                FacesContext.getCurrentInstance()
                        .getExternalContext()
                        .redirect("/Watch_website/shop/login.xhtml");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return false;
        }
        return true;
    }

    public void loadWishlist() {
        wishlistItems = userBean.getWishlist(userId);
    }

    public List<WishlistItems> getWishlistItems() {
        return wishlistItems;
    }

    public boolean isInWishlist(Integer productId) {
        if (wishlistItems == null) return false;

        return wishlistItems.stream()
                .anyMatch(w -> w.getProductId().getProductId().equals(productId));
    }

    // Add item
    public void addToWishlist(Integer productId) {

        if (!checkLoginRedirect()) return;

        if (!isInWishlist(productId)) {
            userBean.addToWishlist(userId, productId);
        }

        loadWishlist();
    }

    // Remove specific item
    public void removeItem(Integer wishlistItemId) {

        if (!checkLoginRedirect()) return;

        WishlistItems target = wishlistItems.stream()
                .filter(wi -> wi.getWishlistItemId().equals(wishlistItemId))
                .findFirst()
                .orElse(null);

        if (target == null) return;

        Integer productId = target.getProductId().getProductId();

        userBean.removeFromWishlist(userId, productId);
        loadWishlist();
    }

    // Clear all
    public void clearWishlist() {

        if (!checkLoginRedirect()) return;

        for (WishlistItems wi : wishlistItems) {
            userBean.removeFromWishlist(userId, wi.getProductId().getProductId());
        }

        loadWishlist();
    }

    // Toggle add/remove
    public void toggleWishlist(Integer productId) {

        if (!checkLoginRedirect()) return;

        if (isInWishlist(productId)) {
            userBean.removeFromWishlist(userId, productId);
        } else {
            userBean.addToWishlist(userId, productId);
        }

        loadWishlist();
    }
}
