package beans;

import EJB.AdminBeanLocal;
import Entity.Brands;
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
public class BrandManagementBean implements Serializable {

    @EJB
    private AdminBeanLocal adminBean;

    private List<Brands> brandsList;
    private Brands selectedBrand;
    private Brands newBrand;

    @PostConstruct
    public void init() {
        loadBrands();
        prepareNewBrand();  // ensures form opens empty
    }

    public void loadBrands() {
        try {
            brandsList = adminBean.getAllBrands();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to load brands.");
        }
    }

    public void prepareNewBrand() {
        newBrand = new Brands();   // empty object for adding
        selectedBrand = null;      // ensures we are NOT editing
    }

    public void prepareEditBrand(Brands brand) {
        selectedBrand = brand;

        // COPY selected brand into newBrand (so UI loads values)
        newBrand = new Brands();
        newBrand.setBrandId(brand.getBrandId());
        newBrand.setBrandName(brand.getBrandName());
        newBrand.setDescription(brand.getDescription());   // FIXED (missing earlier)
    }

    public void saveBrand() {
        try {
            if (selectedBrand == null) {
                // ADD NEW BRAND
                adminBean.addBrand(newBrand);
                addMessage(FacesMessage.SEVERITY_INFO, "Success", "Brand added successfully.");
            } else {
                // UPDATE EXISTING BRAND
                selectedBrand.setBrandName(newBrand.getBrandName());
                selectedBrand.setDescription(newBrand.getDescription()); // FIXED
                adminBean.updateBrand(selectedBrand);

                addMessage(FacesMessage.SEVERITY_INFO, "Success", "Brand updated successfully.");
            }

            loadBrands();
            prepareNewBrand();  // reset form so it’s empty next time

        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to save brand.");
        }
    }

    public void deleteBrand(Integer brandId) {
        try {
            adminBean.deleteBrand(brandId);
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Brand deleted successfully.");
            loadBrands();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR,
                    "Error", "Failed to delete brand. It may be in use.");
        }
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, summary, detail));
    }

    // Getters & Setters
    public List<Brands> getBrandsList() {
        return brandsList;
    }

    public Brands getSelectedBrand() {
        return selectedBrand;
    }

    public void setSelectedBrand(Brands selectedBrand) {
        this.selectedBrand = selectedBrand;
    }

    public Brands getNewBrand() {
        return newBrand;
    }

    public void setNewBrand(Brands newBrand) {
        this.newBrand = newBrand;
    }
}
