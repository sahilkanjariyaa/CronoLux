package security;

import io.jsonwebtoken.Claims;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class JwtFilter implements ContainerRequestFilter {

    @Override
    public void filter(ContainerRequestContext req) {

        // Normalize path (very important)
        String path = req.getUriInfo().getPath().toLowerCase();

        // =====================================================
        // 1. PUBLIC ENDPOINTS — no JWT required
        // =====================================================
        if (path.equals("users/login")
                || path.equals("users/register")
                || path.equals("admin/login")                  // ADMIN LOGIN ALLOWED
                || path.startsWith("users/products")           // Catalog browsing
                || path.startsWith("users/products/search")
                || path.startsWith("users/products/category")
                || path.startsWith("users/products/latest")
                || path.startsWith("users/products/popular")) {

            return; // allow without token
        }

        // =====================================================
        // 2. MUST HAVE AUTH HEADER
        // =====================================================
        String auth = req.getHeaderString("Authorization");

        if (auth == null || !auth.startsWith("Bearer ")) {
            abort(req, "Missing or invalid Authorization header");
            return;
        }

        String token = auth.substring("Bearer ".length());

        // =====================================================
        // 3. VALIDATE JWT TOKEN
        // =====================================================
        Claims claims;
        try {
            claims = JwtUtil.validateToken(token);
        } catch (Exception e) {
            abort(req, "Invalid or expired token");
            return;
        }

        String userId = claims.getSubject();
        String role = claims.get("role", String.class);

        // Pass properties to resource methods
        req.setProperty("userId", userId);
        req.setProperty("role", role);

        // =====================================================
        // 4. ROLE-BASED ACCESS CONTROL
        // =====================================================

        // ADMIN Area
        if (path.startsWith("admin/")) {
            if (!"admin".equalsIgnoreCase(role)) {
                abort(req, "Admin access required");
                return;
            }
        }

        // USER Area
        if (path.startsWith("users/")) {
            if (!"user".equalsIgnoreCase(role)) {
                abort(req, "User access required");
            }
        }
    }

    private void abort(ContainerRequestContext req, String msg) {
        req.abortWith(
                Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\":\"" + msg + "\"}")
                        .build()
        );
    }
}
