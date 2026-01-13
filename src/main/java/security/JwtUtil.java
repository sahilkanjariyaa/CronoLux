package security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtUtil {

    // 1) Use at least 32+ chars and change in real deployment
    private static final String SECRET_KEY = "WatchWebsite_2025_SecretKey_32CharsMinimum";
    private static final SecretKey KEY =
            Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    // 2) Token validity (24 hours)
    private static final long EXPIRATION = 24 * 60 * 60 * 1000L;

    // 3) Generate token: subject = userId, role = ADMIN/USER
    public static String generateToken(String subject, String role) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(subject)
                .claim("role", role)
                .issuedAt(new Date(now))
                .expiration(new Date(now + EXPIRATION))
                .signWith(KEY)
                .compact();
    }

    // 4) Validate token and return Claims (throws if invalid/expired)
    public static Claims validateToken(String token) {
        JwtParser parser = Jwts.parser()
                .verifyWith(KEY)
                .build();
        return parser.parseSignedClaims(token).getPayload();
    }
}
