package beans;

import EJB.AdminBeanLocal;
import Entity.Brands;
import Entity.Categories;
import Entity.Products;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class ProductManagementBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private AdminBeanLocal adminBean;

    // Lists
    private List<Products> productsList;
    private List<Categories> categoriesList;
    private List<Brands> brandsList;

    // ADD PRODUCT VARIABLES
    private Products newProduct;
    private Integer newCategoryId;
    private Integer newBrandId;

    // EDIT PRODUCT VARIABLES
    private Products selectedProduct;
    private Integer selectedCategoryId;
    private Integer selectedBrandId;

    private String searchKeyword;

    @PostConstruct
    public void init() {
        loadLists();
        prepareNewProduct();  // ensure newProduct is initialized once at startup
    }

    private void loadLists() {
        productsList = adminBean.getAllProducts();
        categoriesList = adminBean.getAllCategories();
        brandsList = adminBean.getAllBrands();
    }

    // ------------------------------------------------------------------
    // PREPARE NEW PRODUCT (Called before opening modal)
    // ------------------------------------------------------------------
    public void prepareNewProduct() {
        newProduct = new Products();
        newProduct.setIsActive(true);  
        newProduct.setStockQuantity(0);
        newProduct.setPrice(null);

        newCategoryId = null;
        newBrandId = null;
    }

    // ------------------------------------------------------------------
    // SAVE PRODUCT
    // ------------------------------------------------------------------
    public void saveProduct() {
        try {
            if (newCategoryId == null) {
                msg("Category is required.");
                return;
            }
            if (newBrandId == null) {
                msg("Brand is required.");
                return;
            }

            Categories cat = adminBean.getCategoryById(newCategoryId);
            Brands br = adminBean.getBrandById(newBrandId);

            newProduct.setCategoryId(cat);
            newProduct.setBrandId(br);

            adminBean.addProduct(newProduct);

            msg("Product added successfully.");

            prepareNewProduct();   // reset form
            loadLists();           // refresh table

        } catch (Exception ex) {
            ex.printStackTrace();
            msg("Error while adding product: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // PREPARE EDIT PRODUCT
    // ------------------------------------------------------------------
    public void prepareEditProduct() {
        if (selectedProduct == null)
            return;

        selectedCategoryId = selectedProduct.getCategoryId() != null
                ? selectedProduct.getCategoryId().getCategoryId()
                : null;

        selectedBrandId = selectedProduct.getBrandId() != null
                ? selectedProduct.getBrandId().getBrandId()
                : null;
    }

    // ------------------------------------------------------------------
    // UPDATE PRODUCT
    // ------------------------------------------------------------------
    public void updateProduct() {
        try {
            Categories cat = adminBean.getCategoryById(selectedCategoryId);
            Brands br = adminBean.getBrandById(selectedBrandId);

            selectedProduct.setCategoryId(cat);
            selectedProduct.setBrandId(br);

            adminBean.updateProduct(selectedProduct);
            msg("Product updated successfully.");

            loadLists();

        } catch (Exception ex) {
            ex.printStackTrace();
            msg("Error while updating product: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // DELETE PRODUCT
    // ------------------------------------------------------------------
    public void deleteProduct(Integer productId) {
        adminBean.deleteProduct(productId);
        loadLists();
    }

    // ------------------------------------------------------------------
    // ENABLE / DISABLE PRODUCT
    // ------------------------------------------------------------------
    public void toggleProductStatus(Integer productId) {
        Products p = adminBean.getProductById(productId);
        if (p.getIsActive()) {
            adminBean.disableProduct(productId);
        } else {
            adminBean.enableProduct(productId);
        }
        loadLists();
    }

    // ------------------------------------------------------------------
    // SEARCH
    // ------------------------------------------------------------------
    public void searchProducts() {
        if (searchKeyword == null || searchKeyword.trim().isEmpty()) {
            productsList = adminBean.getAllProducts();
        } else {
            productsList = adminBean.searchProducts(searchKeyword);
        }
    }

    // ------------------------------------------------------------------
    // UTILITY
    // ------------------------------------------------------------------
    private void msg(String text) {
        FacesContext.getCurrentInstance()
                .addMessage(null, new FacesMessage(text));
    }

    // ------------------------------------------------------------------
    // GETTERS / SETTERS
    // ------------------------------------------------------------------

    public List<Products> getProductsList() {
        return productsList;
    }

    public Products getNewProduct() {
        return newProduct;
    }

    public Integer getNewCategoryId() {
        return newCategoryId;
    }

    public void setNewCategoryId(Integer newCategoryId) {
        this.newCategoryId = newCategoryId;
    }

    public Integer getNewBrandId() {
        return newBrandId;
    }

    public void setNewBrandId(Integer newBrandId) {
        this.newBrandId = newBrandId;
    }

    public List<Categories> getCategoriesList() {
        return categoriesList;
    }

    public List<Brands> getBrandsList() {
        return brandsList;
    }

    public Products getSelectedProduct() {
        return selectedProduct;
    }

    public void setSelectedProduct(Products selectedProduct) {
        this.selectedProduct = selectedProduct;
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

    public String getSearchKeyword() {
        return searchKeyword;
    }

    public void setSearchKeyword(String searchKeyword) {
        this.searchKeyword = searchKeyword;
    }
}
