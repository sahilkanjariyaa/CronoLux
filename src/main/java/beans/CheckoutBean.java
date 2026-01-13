package beans;

import Entity.Addresses;
import Entity.OrderItems;
import Entity.Orders;
import Entity.Payments;
import Entity.CartItems;
import Entity.Users;
import EJB.CartService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Named
@ViewScoped
public class CheckoutBean implements Serializable {

    private static final long serialVersionUID = 1L;

    // Shipping fields
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String country = "India";

    // Payment fields — mark transient to avoid session serialization
    private transient String cardNumber;
    private transient String expiryDate;
    private transient String cvv;
    private transient String cardholderName;
    private String paymentMethod = "CARD"; // matches DB ENUM: CARD, UPI, NETBANKING, COD

    private String orderNotes;

    @Inject
    private CartBean cartBean;

    @Inject
    private UserAuthBean userAuthBean;

    @Inject
    private CartService cartService;

    @PersistenceContext(unitName = "watchpu")
    private EntityManager em;

    @PostConstruct
    public void init() {
        // prefill user info if available
        Users u = userAuthBean.getLoggedInUser();
        if (u != null) {
            // optionally prefill email/phone from user
            // this.email = u.getEmail();
        }
    }

    public String placeOrder() {
        FacesContext fc = FacesContext.getCurrentInstance();
        Users user = userAuthBean.getLoggedInUser();
        if (user == null) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Not logged in", "Please login to place order."));
            return null;
        }

        // ensure cart not empty
        List<CartItems> items = cartService.getCartItemsForUser(user.getUserId());
        if (items == null || items.isEmpty()) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Cart empty", "Your cart is empty."));
            return null;
        }

        // Build and persist address
        Addresses addr = new Addresses();
        addr.setUserId(user);
        addr.setFullName((firstName == null ? "" : firstName.trim()) + " " + (lastName == null ? "" : lastName.trim()));
        addr.setPhone(phone);
        addr.setLine1(addressLine1);
        addr.setLine2(addressLine2);
        addr.setCity(city);
        addr.setState(state);
        addr.setPostalCode(postalCode);
        addr.setCountry(country);
        addr.setIsDefault(false);

        em.persist(addr);
        em.flush(); // ensure address_id available

        // Create order
        Orders order = new Orders();
        order.setUserId(user);
        order.setAddressId(addr);
        order.setOrderDate(new Date());
        order.setStatus("PENDING");
        order.setPaymentStatus("PENDING");
        order.setPaymentMethod(paymentMethod);
        BigDecimal totalAmount = cartBean.getTotal();
        order.setTotalAmount(totalAmount);

        em.persist(order);
        em.flush();

        // Persist order items
        for (CartItems ci : items) {
            OrderItems oi = new OrderItems();
            oi.setOrderId(order);
            oi.setProductId(ci.getProductId());
            oi.setQuantity(ci.getQuantity());
            BigDecimal unitPrice = ci.getProductId().getPrice(); // assumes not null
            oi.setUnitPrice(unitPrice);
            oi.setSubtotal(unitPrice.multiply(BigDecimal.valueOf(ci.getQuantity())));
            em.persist(oi);
        }

        // Persist payment record (PENDING for non-instant methods)
        Payments payment = new Payments();
        payment.setOrderId(order);
        payment.setAmount(totalAmount);
        payment.setMethod(paymentMethod);
        payment.setStatus(paymentMethod.equals("COD") ? "PENDING" : "PENDING"); // adjust when gateway integrated
        payment.setTransactionId(UUID.randomUUID().toString()); // placeholder, map real tx id after gateway
        payment.setPaidAt(new Timestamp(System.currentTimeMillis()));
        em.persist(payment);

        // Clear cart
        cartBean.clearCart();

        // Optional: send confirmation email, create shipment task, etc.

        return "/order-confirmation.xhtml?faces-redirect=true";
    }

    // =================================================================
    // Getters & Setters
    // =================================================================

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddressLine1() { return addressLine1; }
    public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }

    public String getAddressLine2() { return addressLine2; }
    public void setAddressLine2(String addressLine2) { this.addressLine2 = addressLine2; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }

    public String getCardholderName() { return cardholderName; }
    public void setCardholderName(String cardholderName) { this.cardholderName = cardholderName; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getOrderNotes() { return orderNotes; }
    public void setOrderNotes(String orderNotes) { this.orderNotes = orderNotes; }
}
