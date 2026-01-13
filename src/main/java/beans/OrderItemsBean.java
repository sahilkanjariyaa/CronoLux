package beans;

import EJB.UserBeanLocal;
import Entity.OrderItems;
import Entity.Orders;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Named("orderItemsBean")
@ViewScoped
public class OrderItemsBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private UserBeanLocal userBean;

    private Integer orderId;
    private Orders order;
    private List<OrderItems> orderItems;

    @PostConstruct
    public void init() {
        FacesContext context = FacesContext.getCurrentInstance();
        Map<String, String> params =
                context.getExternalContext().getRequestParameterMap();

        String id = params.get("orderId");

        if (id != null && !id.isEmpty()) {
            try {
                orderId = Integer.valueOf(id);
                loadOrderDetails();
            } catch (NumberFormatException e) {
                order = null;
            }
        }
    }

    private void loadOrderDetails() {
        order = userBean.getOrderById(orderId);
        if (order != null) {
            orderItems = userBean.getOrderItems(orderId);
        }
    }

    public Integer getOrderId() {
        return orderId;
    }

    public Orders getOrder() {
        return order;
    }

    public List<OrderItems> getOrderItems() {
        return orderItems;
    }
}
