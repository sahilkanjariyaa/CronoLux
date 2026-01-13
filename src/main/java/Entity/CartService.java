package EJB;

import Entity.CartItems;
import java.util.List;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;

@Stateless
public class CartService {

    @PersistenceContext(unitName = "watchpu")
    private EntityManager em;

    /**
     * Load cart items for a user and initialize product in same query.
     * Assumes Carts -> userId relationship exists.
     */
    public List<CartItems> getCartItemsForUser(Integer userId) {
        return em.createQuery(
            "SELECT ci FROM CartItems ci JOIN FETCH ci.productId p WHERE ci.cartId.userId.userId = :uid",
            CartItems.class)
            .setParameter("uid", userId)
            .getResultList();
    }

    public void removeCartItemsForUser(Integer userId) {
        // remove by JPQL - deletes all cart items belonging to user's cart
        em.createQuery("DELETE FROM CartItems ci WHERE ci.cartId.userId.userId = :uid")
          .setParameter("uid", userId)
          .executeUpdate();
    }

    public BigDecimal computeSubtotalForUser(Integer userId) {
        List<CartItems> items = getCartItemsForUser(userId);
        return items.stream()
                .map(ci -> ci.getProductId().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
