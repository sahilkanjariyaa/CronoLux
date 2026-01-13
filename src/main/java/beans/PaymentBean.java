package beans;

import Entity.Orders;
import EJB.UserBeanLocal;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.Map;

@Named("paymentBean")
@ViewScoped
public class PaymentBean implements Serializable {

    @EJB
    private UserBeanLocal userBean;

    private Orders order;

    // ============================================================
    // INIT
    // ============================================================
    @PostConstruct
    public void init() {

        FacesContext fc = FacesContext.getCurrentInstance();
        Map<String, String> params =
                fc.getExternalContext().getRequestParameterMap();

        String orderIdParam = params.get("orderId");

        if (orderIdParam != null) {
            try {
                Integer orderId = Integer.parseInt(orderIdParam);
                order = userBean.getOrderById(orderId);
            } catch (NumberFormatException e) {
                order = null;
            }
        }
    }

    // ============================================================
    // ACTION
    // ============================================================
    public String confirmPayment() {

        if (order == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Invalid Order", null));
            return null;
        }

        try {
            userBean.makePayment(order.getOrderId());

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO,
                            "Payment Successful",
                            "Your order has been confirmed"));

            return "/shop/order-success.xhtml?faces-redirect=true";

        } catch (Exception e) {

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Payment Failed",
                            e.getMessage()));

            return null;
        }
    }

    // ============================================================
    // GETTER
    // ============================================================
    public Orders getOrder() {
        return order;
    }
}
