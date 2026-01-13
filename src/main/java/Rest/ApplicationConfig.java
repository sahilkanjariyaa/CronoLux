package rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("api")   // Base path: http://host:port/yourapp/api/
public class ApplicationConfig extends Application {
    // No need to override anything for basic configuration
}
