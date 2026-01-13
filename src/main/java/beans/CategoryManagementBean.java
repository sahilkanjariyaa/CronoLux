package beans;

import EJB.AdminBeanLocal;
import Entity.Categories;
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
public class CategoryManagementBean implements Serializable {

    @EJB
    private AdminBeanLocal adminBean;

    private List<Categories> categoriesList;
    private Categories selectedCategory;
    private Categories newCategory;

    // REQUIRED FIX → avoid converter issues
    private Integer parentCategoryId;

    @PostConstruct
    public void init() {
        loadCategories();
        newCategory = new Categories();
    }

    public void loadCategories() {
        try {
            categoriesList = adminBean.getAllCategories();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to load categories.");
        }
    }

    public void prepareNewCategory() {
        newCategory = new Categories();
        selectedCategory = null;
        parentCategoryId = null;
    }

    public void prepareEditCategory(Categories category) {
        selectedCategory = category;

        newCategory = new Categories();
        newCategory.setCategoryId(category.getCategoryId());
        newCategory.setCategoryName(category.getCategoryName());
        newCategory.setParentId(category.getParentId());

        parentCategoryId = category.getParentId() != null
                ? category.getParentId().getCategoryId()
                : null;
    }

    public void saveCategory() {
        try {

            // Assign parent category
            newCategory.setParentId(findCategoryById(parentCategoryId));

            if (selectedCategory == null) {
                // ADD NEW
                adminBean.addCategory(newCategory);
                addMessage(FacesMessage.SEVERITY_INFO, "Success", "Category added successfully.");
            } else {
                // UPDATE SELECTED
                selectedCategory.setCategoryName(newCategory.getCategoryName());
                selectedCategory.setParentId(newCategory.getParentId());

                adminBean.updateCategory(selectedCategory);
                addMessage(FacesMessage.SEVERITY_INFO, "Success", "Category updated successfully.");
            }

            loadCategories();
            prepareNewCategory();

        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to save category.");
        }
    }

    public void deleteCategory(Integer categoryId) {
        try {
            adminBean.deleteCategory(categoryId);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Category deleted successfully.");
            loadCategories();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to delete category. It may be in use.");
        }
    }

    private Categories findCategoryById(Integer id) {
        if (id == null) return null;

        return categoriesList.stream()
                .filter(c -> c.getCategoryId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, summary, detail));
    }

    // GETTERS & SETTERS
    public List<Categories> getCategoriesList() {
        return categoriesList;
    }

    public Categories getSelectedCategory() {
        return selectedCategory;
    }

    public void setSelectedCategory(Categories selectedCategory) {
        this.selectedCategory = selectedCategory;
    }

    public Categories getNewCategory() {
        return newCategory;
    }

    public void setNewCategory(Categories newCategory) {
        this.newCategory = newCategory;
    }

    public Integer getParentCategoryId() {
        return parentCategoryId;
    }

    public void setParentCategoryId(Integer parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }
}
