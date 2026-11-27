import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * 临时工具：为真实链路自检签发学生 Token（不纳入交付）。
 * 参数：secret userId ver
 */
public class IssueToken {
    public static void main(String[] args) {
        String secret = args[0];
        long userId = Long.parseLong(args[1]);
        int ver = Integer.parseInt(args[2]);
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        long now = System.currentTimeMillis();
        String token = Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", "STUDENT")
                .claim("ver", ver)
                .id(UUID.randomUUID().toString())
                .issuedAt(new Date(now))
                .expiration(new Date(now + 604800000L))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
        System.out.println(token);
    }
}
