package beans;

import EJB.UserBeanLocal;
import Entity.ProductImages;
import Entity.Products;
import Entity.Reviews;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Named
@ViewScoped
public class ProductDetailBean implements Serializable {
    
    @EJB
    private UserBeanLocal userBean;
    
    @Inject
    private CartBean cartBean;
    
    private Products product;
    private List<ProductImages> productImages;
    private List<Reviews> reviews;
    private int quantity = 1;
    private String selectedImage;
    
    @PostConstruct
    public void init() {
        loadProduct();
    }
    
    public void loadProduct() {
        try {
            Map<String, String> params = FacesContext.getCurrentInstance()
                    .getExternalContext().getRequestParameterMap();
            
            String productIdStr = params.get("id");
            
            if (productIdStr != null && !productIdStr.isEmpty()) {
                Integer productId = Integer.parseInt(productIdStr);
                product = userBean.getProduct(productId);
                
                if (product != null) {
                    loadProductImages();
                    loadReviews();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void loadProductImages() {
        if (product != null && product.getProductImagesCollection() != null) {
            productImages = product.getProductImagesCollection().stream().toList();
            if (!productImages.isEmpty()) {
                selectedImage = getPrimaryImageUrl();
            }
        }
    }
    
    public void loadReviews() {
        if (product != null) {
            try {
                reviews = userBean.getProductReviews(product.getProductId());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // UPDATED: Added login check + redirect
    public void addToCart() {
        try {
            // Check if user is logged in
            Object user = FacesContext.getCurrentInstance()
                            .getExternalContext()
                            .getSessionMap()
                            .get("user");

            if (user == null) {
                // Redirect to login page automatically
                FacesContext.getCurrentInstance()
                        .getExternalContext()
                        .redirect("/Watch_website/shop/login.xhtml"); 
                return;
            }

            // User is logged in → proceed normally
            if (product != null) {
                cartBean.addToCart(product.getProductId(), quantity);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    public void selectImage(String imageUrl) {
        this.selectedImage = imageUrl;
    }
    
    public String getPrimaryImageUrl() {
        if (product != null && product.getProductImagesCollection() != null && 
            !product.getProductImagesCollection().isEmpty()) {
            return product.getProductImagesCollection().stream()
                    .filter(img -> img.getIsPrimary())
                    .findFirst()
                    .map(img -> img.getImageUrl())
                    .orElse(product.getProductImagesCollection().iterator().next().getImageUrl());
        }
        return "resources/images/no-image.png";
    }
    
    public boolean isOnSale() {
        return product != null && product.getDiscountPrice() != null && 
               product.getDiscountPrice().compareTo(product.getPrice()) < 0;
    }
    
    public int getDiscountPercentage() {
        if (isOnSale()) {
            double discount = ((product.getPrice().doubleValue() - product.getDiscountPrice().doubleValue()) 
                    / product.getPrice().doubleValue()) * 100;
            return (int) Math.round(discount);
        }
        return 0;
    }
    
    public double getAverageRating() {
        if (reviews == null || reviews.isEmpty()) {
            return 0.0;
        }
        
        double sum = reviews.stream()
                .mapToInt(Reviews::getRating)
                .sum();
        
        return sum / reviews.size();
    }
    
    public String getStarRating(int rating) {
        StringBuilder stars = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            if (i <= rating) {
                stars.append("★");
            } else {
                stars.append("☆");
            }
        }
        return stars.toString();
    }
    
    public boolean isInStock() {
        return product != null && product.getStockQuantity() > 0;
    }
    
    // Getters and Setters
    public Products getProduct() {
        return product;
    }
    
    public List<ProductImages> getProductImages() {
        return productImages;
    }
    
    public List<Reviews> getReviews() {
        return reviews;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public String getSelectedImage() {
        return selectedImage != null ? selectedImage : getPrimaryImageUrl();
    }
    
    public void setSelectedImage(String selectedImage) {
        this.selectedImage = selectedImage;
    }
}
