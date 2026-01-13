package beans;

import EJB.AdminBeanLocal;
import Entity.ProductImages;
import Entity.Products;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Named
@ViewScoped
public class ProductImageManagementBean implements Serializable {
    
    @EJB
    private AdminBeanLocal adminBean;
    
    private List<Products> productsList;
    private Integer selectedProductId;
    private List<ProductImages> productImagesList;
    private Part uploadedFile;
    private boolean isPrimary;
    
    // IMPORTANT: Change this to your actual project path
    // Option 1: Use absolute path (RECOMMENDED)
    private static final String UPLOAD_DIR = "C:/uploads/watch-images/products/";
    
    // Option 2: Or use relative to user home
    // private static final String UPLOAD_DIR = System.getProperty("user.home") + "/watch-images/products/";
    
    // URL prefix for accessing images (this goes in database)
    private static final String IMAGE_URL_PREFIX = "uploads/products/";
    
    @PostConstruct
    public void init() {
        loadProducts();
        createUploadDirectoryIfNotExists();
    }
    
    // Create upload directory if it doesn't exist
    private void createUploadDirectoryIfNotExists() {
        try {
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                boolean created = uploadDir.mkdirs();
                System.out.println("Upload directory created: " + created + " at " + UPLOAD_DIR);
            } else {
                System.out.println("Upload directory exists at: " + UPLOAD_DIR);
            }
        } catch (Exception e) {
            System.err.println("Failed to create upload directory: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void loadProducts() {
        try {
            productsList = adminBean.getAllProducts();
        } catch (Exception e) {
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to load products.");
        }
    }
    
    public void loadProductImages() {
        if (selectedProductId != null) {
            try {
                productImagesList = adminBean.getImagesByProduct(selectedProductId);
                System.out.println("Loaded " + (productImagesList != null ? productImagesList.size() : 0) + " images for product " + selectedProductId);
            } catch (Exception e) {
                e.printStackTrace();
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to load product images.");
            }
        }
    }
    
    public void uploadImage() {
        if (uploadedFile == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Please select an image file.");
            return;
        }
        
        if (selectedProductId == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Please select a product.");
            return;
        }
        
        try {
            // Get original filename
            String originalFileName = getFileName(uploadedFile);
            System.out.println("Original filename: " + originalFileName);
            
            if (originalFileName == null || originalFileName.isEmpty()) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Invalid file name.");
                return;
            }
            
            // Get file extension
            String fileExtension = "";
            int dotIndex = originalFileName.lastIndexOf(".");
            if (dotIndex > 0) {
                fileExtension = originalFileName.substring(dotIndex);
            }
            
            System.out.println("File extension: " + fileExtension);
            
            // Validate file type
            if (!isValidImageFile(fileExtension)) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                    "Invalid file type. Only JPG, JPEG, PNG, GIF are allowed.");
                return;
            }
            
            // Generate unique filename
            String uniqueFileName = "product_" + selectedProductId + "_" + UUID.randomUUID().toString() + fileExtension;
            System.out.println("Unique filename: " + uniqueFileName);
            
            // Full file path
            String fullFilePath = UPLOAD_DIR + uniqueFileName;
            System.out.println("Full file path: " + fullFilePath);
            
            // Create upload directory if needed
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                boolean created = uploadDir.mkdirs();
                System.out.println("Directory created: " + created);
            }
            
            // Save file using InputStream and FileOutputStream
            File outputFile = new File(fullFilePath);
            
            try (InputStream inputStream = uploadedFile.getInputStream();
                 FileOutputStream outputStream = new FileOutputStream(outputFile)) {
                
                byte[] buffer = new byte[8192];
                int bytesRead;
                int totalBytes = 0;
                
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                    totalBytes += bytesRead;
                }
                
                System.out.println("File saved successfully! Total bytes: " + totalBytes);
                System.out.println("File exists: " + outputFile.exists());
                System.out.println("File size: " + outputFile.length() + " bytes");
            }
            
            // Verify file was created
            if (!outputFile.exists()) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "File was not saved properly.");
                return;
            }
            
            // Create ProductImages entity
            ProductImages image = new ProductImages();
            image.setImageUrl(IMAGE_URL_PREFIX + uniqueFileName); // Store relative path for database
            image.setIsPrimary(isPrimary);
            
            // Get product and set it
            Products product = adminBean.getProductById(selectedProductId);
            image.setProductId(product);
            
            // Save to database
            adminBean.addProductImage(image);
            
            System.out.println("Image record saved to database with URL: " + image.getImageUrl());
            
            addMessage(FacesMessage.SEVERITY_INFO, "Success", 
                "Image uploaded successfully! Saved to: " + fullFilePath);
            
            // Reload images
            loadProductImages();
            
            // Reset form
            uploadedFile = null;
            isPrimary = false;
            
        } catch (IOException e) {
            System.err.println("IOException during upload: " + e.getMessage());
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to upload image: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Exception during upload: " + e.getMessage());
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "An error occurred: " + e.getMessage());
        }
    }
    
    public void deleteImage(Integer imageId, String imageUrl) {
        try {
            System.out.println("Deleting image ID: " + imageId + ", URL: " + imageUrl);
            
            // Delete from database first
            adminBean.deleteProductImage(imageId);
            
            // Extract filename from URL
            String fileName = imageUrl;
            if (imageUrl.contains("/")) {
                fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
            }
            
            // Delete physical file
            String fullPath = UPLOAD_DIR + fileName;
            File file = new File(fullPath);
            
            System.out.println("Attempting to delete file: " + fullPath);
            
            if (file.exists()) {
                boolean deleted = file.delete();
                System.out.println("File deleted: " + deleted);
            } else {
                System.out.println("File does not exist: " + fullPath);
            }
            
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Image deleted successfully.");
            loadProductImages();
            
        } catch (Exception e) {
            System.err.println("Error deleting image: " + e.getMessage());
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to delete image.");
        }
    }
    
    public void setPrimaryImage(Integer imageId) {
        try {
            System.out.println("Setting image " + imageId + " as primary for product " + selectedProductId);
            
            // First, set all images of this product to non-primary
            List<ProductImages> images = adminBean.getImagesByProduct(selectedProductId);
            for (ProductImages img : images) {
                if (img.getIsPrimary()) {
                    img.setIsPrimary(false);
                    adminBean.updateProductImage(img);
                }
            }
            
            // Then set the selected image as primary
            for (ProductImages img : images) {
                if (img.getImageId().equals(imageId)) {
                    img.setIsPrimary(true);
                    adminBean.updateProductImage(img);
                    System.out.println("Image " + imageId + " set as primary");
                    break;
                }
            }
            
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Primary image updated.");
            loadProductImages();
            
        } catch (Exception e) {
            System.err.println("Error setting primary image: " + e.getMessage());
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to set primary image.");
        }
    }
    
    // Helper method to get filename from Part
    private String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        System.out.println("Content-Disposition: " + contentDisposition);
        
        if (contentDisposition != null) {
            for (String token : contentDisposition.split(";")) {
                if (token.trim().startsWith("filename")) {
                    String fileName = token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
                    System.out.println("Extracted filename: " + fileName);
                    return fileName;
                }
            }
        }
        
        // Fallback: try to get submitted filename
        String submittedFileName = part.getSubmittedFileName();
        System.out.println("Submitted filename: " + submittedFileName);
        return submittedFileName;
    }
    
    // Validate image file extension
    private boolean isValidImageFile(String extension) {
        if (extension == null || extension.isEmpty()) {
            return false;
        }
        String ext = extension.toLowerCase();
        return ext.equals(".jpg") || ext.equals(".jpeg") || 
               ext.equals(".png") || ext.equals(".gif") || ext.equals(".webp");
    }
    
    // Get full image URL for display
    public String getImageDisplayUrl(String imageUrl) {
        if (imageUrl == null) return "";
        
        // Extract filename
        String fileName = imageUrl;
        if (imageUrl.contains("/")) {
            fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
        }
        
        // Return path to physical file
        return UPLOAD_DIR + fileName;
    }
    
    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }
    
    // Getters and Setters
    public List<Products> getProductsList() {
        return productsList;
    }
    
    public void setProductsList(List<Products> productsList) {
        this.productsList = productsList;
    }
    
    public Integer getSelectedProductId() {
        return selectedProductId;
    }
    
    public void setSelectedProductId(Integer selectedProductId) {
        this.selectedProductId = selectedProductId;
    }
    
    public List<ProductImages> getProductImagesList() {
        return productImagesList;
    }
    
    public void setProductImagesList(List<ProductImages> productImagesList) {
        this.productImagesList = productImagesList;
    }
    
    public Part getUploadedFile() {
        return uploadedFile;
    }
    
    public void setUploadedFile(Part uploadedFile) {
        this.uploadedFile = uploadedFile;
    }
    
    public boolean isIsPrimary() {
        return isPrimary;
    }
    
    public void setIsPrimary(boolean isPrimary) {
        this.isPrimary = isPrimary;
    }
    
    public String getUploadDirectory() {
        return UPLOAD_DIR;
    }
}