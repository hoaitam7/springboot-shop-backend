package com.codewithmosh.store.services;

import com.codewithmosh.store.entities.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    // Lấy Secret Key từ application.properties/yaml (Cần cấu hình)
    // Tên property thường là: jwt.secret.key
    @Value("${jwt.secret.key}")
    private String SECRET_KEY;

    // Thời gian hết hạn của token (1 giờ)
    private static final long TOKEN_VALIDITY = 1000 * 60 * 60 * 2; // 2 giờ

    /**
     * Tạo Token JWT cho người dùng.
     * @param user Đối tượng User (hoặc UserDetails)
     * @return Chuỗi JWT đã được ký.
     */
    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        // Thêm các thông tin cơ bản vào Claims
        claims.put("id", user.getId());
        claims.put("role", user.getRole().name()); // Lưu trữ Role
        return createToken(claims, user.getEmail());
    }

    /**
     * Phương thức nội bộ để xây dựng Token.
     */
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + TOKEN_VALIDITY))
                .signWith(getSignKey(), Jwts.SIG.HS256)
                .compact();
    }

    // --- CÁC PHƯƠNG THỨC GIẢI MÃ VÀ XÁC THỰC TOKEN ---

    /**
     * Lấy tất cả Claims từ Token (Phương thức cốt lõi)
     * ĐÃ SỬA LỖI parserBuilder() TẠI ĐÂY
     */
    private Claims getClaimsFromToken(String token) {
        // Cú pháp đúng cho JJWT phiên bản 0.12.x trở lên
        return Jwts.parser()
                .verifyWith(getSignKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Trích xuất thông tin cụ thể từ Claims (Ví dụ: username)
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Trích xuất Username (Subject) từ Token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    /**
     * Trích xuất ID người dùng từ Token
     */
    public Long extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("id", Long.class));
    }

    /**
     * Trích xuất Role người dùng từ Token
     */
    public String extractUserRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }


    /**
     * Kiểm tra tính hợp lệ của Token
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        // Kiểm tra username khớp và token chưa hết hạn
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Kiểm tra Token đã hết hạn chưa
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Lấy thời gian hết hạn từ Token
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Lấy Secret Key dưới dạng đối tượng Key
     */
    private SecretKey getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
