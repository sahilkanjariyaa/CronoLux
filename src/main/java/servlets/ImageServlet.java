package servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Servlet to serve uploaded product images
 */
@WebServlet(name = "ImageServlet", urlPatterns = {"/uploads/products/*"})
public class ImageServlet extends HttpServlet {
    
    // IMPORTANT: This should match the UPLOAD_DIR in ProductImageManagementBean
    private static final String IMAGE_DIR = "C:/uploads/watch-images/products/";
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Get the requested image filename from URL
        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null || pathInfo.equals("/")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        
        // Remove leading slash
        String fileName = pathInfo.substring(1);
        
        System.out.println("ImageServlet: Requested file: " + fileName);
        
        // Construct full file path
        File imageFile = new File(IMAGE_DIR + fileName);
        
        System.out.println("ImageServlet: Full path: " + imageFile.getAbsolutePath());
        System.out.println("ImageServlet: File exists: " + imageFile.exists());
        
        if (!imageFile.exists() || imageFile.isDirectory()) {
            System.err.println("ImageServlet: File not found!");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        
        // Set content type based on file extension
        String contentType = getServletContext().getMimeType(fileName);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }
        response.setContentType(contentType);
        response.setContentLengthLong(imageFile.length());
        
        // Set cache headers for better performance
        response.setHeader("Cache-Control", "public, max-age=31536000"); // Cache for 1 year
        
        System.out.println("ImageServlet: Serving file with content type: " + contentType);
        
        // Write file to response
        try (FileInputStream in = new FileInputStream(imageFile);
             OutputStream out = response.getOutputStream()) {
            
            byte[] buffer = new byte[8192];
            int bytesRead;
            
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            
            System.out.println("ImageServlet: File served successfully!");
        } catch (IOException e) {
            System.err.println("ImageServlet: Error serving file: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    protected void doHead(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}