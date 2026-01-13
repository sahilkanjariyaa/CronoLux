package beans;

import EJB.UserBeanLocal;
import Entity.Addresses;
import Entity.CartItems;
import Entity.Users;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class AddressBean implements Serializable {

    @EJB
    private UserBeanLocal userBean;

    @Inject
    private UserAuthBean userAuthBean;

    private Addresses address;

    @PostConstruct
    public void init() {
        address = new Addresses();
    }

    /**
     * Save address and place order
     */
    public String saveAddress() {

        Users user = userAuthBean.getLoggedInUser();

        if (user == null) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Please login first",
                            null
                    )
            );
            return null;
        }

        // 🔴 STEP 1: CHECK CART FIRST (CRITICAL FIX)
        List<CartItems> cartItems = userBean.getCartItems(user.getUserId());

        if (cartItems == null || cartItems.isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Your cart is empty. Please add items before checkout.",
                            null
                    )
            );
            return null;
        }

        // ✅ STEP 2: SAVE ADDRESS
        address.setUserId(user);
        userBean.addAddress(address);

        // ✅ STEP 3: PLACE ORDER
        userBean.placeOrder(
                user.getUserId(),
                address.getAddressId(),
                "COD"
        );

        // ✅ STEP 4: REDIRECT
        return "orders?faces-redirect=true";
    }

    public Addresses getAddress() {
        return address;
    }

    public void setAddress(Addresses address) {
        this.address = address;
    }
}
