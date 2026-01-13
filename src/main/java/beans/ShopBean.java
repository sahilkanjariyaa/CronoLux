package beans;

import EJB.UserBeanLocal;
import Entity.Brands;
import Entity.Categories;
import Entity.Products;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

@Named
@ViewScoped
public class ShopBean implements Serializable {
    
    @EJB
    private UserBeanLocal userBean;
    
    private List<Products> allProducts;
    private List<Products> displayedProducts;
    private List<Products> latestProducts;
    private List<Products> popularProducts;
    private List<Categories> categories;
    private List<Brands> brands;
    
    private String searchKeyword;
    private Integer selectedCategoryId;
    private Integer selectedBrandId;
    private String sortBy = "newest";
    
    @PostConstruct
    public void init() {
        loadProducts();
        loadLatestProducts();
        loadPopularProducts();
    }
    
    public void loadProducts() {
        try {
            allProducts = userBean.getAllProducts()
                    .stream()
                    .filter(p -> p.getIsActive())
                    .collect(Collectors.toList());
            displayedProducts = allProducts;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void loadLatestProducts() {
        try {
            latestProducts = userBean.getLatestProducts(8);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void loadPopularProducts() {
        try {
            popularProducts = userBean.getPopularProducts(8);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void searchProducts() {
        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            try {
                displayedProducts = userBean.searchProducts(searchKeyword)
                        .stream()
                        .filter(p -> p.getIsActive())
                        .collect(Collectors.toList());
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            displayedProducts = allProducts;
        }
        applyFilters();
    }
    
    public void filterByCategory() {
        if (selectedCategoryId != null) {
            try {
                displayedProducts = userBean.getProductsByCategory(selectedCategoryId)
                        .stream()
                        .filter(p -> p.getIsActive())
                        .collect(Collectors.toList());
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            displayedProducts = allProducts;
        }
        applyFilters();
    }
    
    public void applyFilters() {
        // Apply brand filter
        if (selectedBrandId != null) {
            displayedProducts = displayedProducts.stream()
                    .filter(p -> p.getBrandId() != null && p.getBrandId().getBrandId().equals(selectedBrandId))
                    .collect(Collectors.toList());
        }
        
        // Apply sorting
        if ("price_low".equals(sortBy)) {
            displayedProducts = displayedProducts.stream()
                    .sorted((p1, p2) -> p1.getPrice().compareTo(p2.getPrice()))
                    .collect(Collectors.toList());
        } else if ("price_high".equals(sortBy)) {
            displayedProducts = displayedProducts.stream()
                    .sorted((p1, p2) -> p2.getPrice().compareTo(p1.getPrice()))
                    .collect(Collectors.toList());
        } else if ("name".equals(sortBy)) {
            displayedProducts = displayedProducts.stream()
                    .sorted((p1, p2) -> p1.getProductName().compareTo(p2.getProductName()))
                    .collect(Collectors.toList());
        }
    }
    
    public void clearFilters() {
        searchKeyword = null;
        selectedCategoryId = null;
        selectedBrandId = null;
        sortBy = "newest";
        displayedProducts = allProducts;
    }
    
    // Get primary image URL
    public String getPrimaryImageUrl(Products product) {
        if (product.getProductImagesCollection() != null && !product.getProductImagesCollection().isEmpty()) {
            return product.getProductImagesCollection().stream()
                    .filter(img -> img.getIsPrimary())
                    .findFirst()
                    .map(img -> img.getImageUrl())
                    .orElse(product.getProductImagesCollection().iterator().next().getImageUrl());
        }
        return "resources/images/no-image.png";
    }
    
    // Calculate discount percentage
    public int getDiscountPercentage(Products product) {
        if (product.getDiscountPrice() != null && product.getDiscountPrice().compareTo(product.getPrice()) < 0) {
            double discount = ((product.getPrice().doubleValue() - product.getDiscountPrice().doubleValue()) 
                    / product.getPrice().doubleValue()) * 100;
            return (int) Math.round(discount);
        }
        return 0;
    }
    
    // Check if product is on sale
    public boolean isOnSale(Products product) {
        return product.getDiscountPrice() != null && 
               product.getDiscountPrice().compareTo(product.getPrice()) < 0;
    }
    
    // Getters and Setters
    public List<Products> getAllProducts() {
        return allProducts;
    }
    
    public List<Products> getDisplayedProducts() {
        return displayedProducts;
    }
    
    public List<Products> getLatestProducts() {
        return latestProducts;
    }
    
    public List<Products> getPopularProducts() {
        return popularProducts;
    }
    
    public String getSearchKeyword() {
        return searchKeyword;
    }
    
    public void setSearchKeyword(String searchKeyword) {
        this.searchKeyword = searchKeyword;
    }
    
    public Integer getSelectedCategoryId() {
        return selectedCategoryId;
    }
    
    public void setSelectedCategoryId(Integer selectedCategoryId) {
        this.selectedCategoryId = selectedCategoryId;
    }
    
    public Integer getSelectedBrandId() {
        return selectedBrandId;
    }
    
    public void setSelectedBrandId(Integer selectedBrandId) {
        this.selectedBrandId = selectedBrandId;
    }
    
    public String getSortBy() {
        return sortBy;
    }
    
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }
}