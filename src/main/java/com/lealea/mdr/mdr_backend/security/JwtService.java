package com.lealea.mdr.mdr_backend.security;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class JwtService {
    // Token有效期限
    @Value("${EXPIRATION_TIME}")
    private Integer EXPIRATION_TIME;

    // BASE64編碼的密鑰
    @Value("${JWT_KEY}")
    private String SECRET_KEY;

    /**
     * 獲取JWT簽名的密鑰
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 取得JWT內資訊。
     * 
     * @param jwtToken
     * @return
     */
    public String getUserIdFromJwtToken(String jwtToken) {

        try {
            return Jwts
                    .parserBuilder()
                    .setSigningKey(getSignInKey())
                    .build()
                    .parseClaimsJws(jwtToken)
                    .getBody()
                    .getSubject();
        } catch (Exception e) {
            log.error(e.getLocalizedMessage());
        }
        return null;
    }

    /**
     * 簽發JWT
     */
    public String generateJwtToken(UserDetailsImpl userDetailsImpl) {
        return Jwts
                .builder()
                .setSubject(userDetailsImpl.getUsername()) // 以userId做為Subject
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                // .claim("associationId", userDetailsImpl.getAssociationId())
                .signWith(getSignInKey(), SignatureAlgorithm.HS512)
                .compact();
                
    }

    /**
     * 驗證Token有效性，比對JWT和UserDetails的userId是否相同
     * 
     * @return 有效為True，反之False
     */
    public boolean isJwtTokenValid(String jwtToken, UserDetails userDetails) {
        try {
            extractExpiration(jwtToken);
            if (isJwtTokenExpired(jwtToken)) {
                System.out.println("token");
                return false;
            }

            final String userId = getUserIdFromJwtToken(jwtToken);
            if (!userId.equals(userDetails.getUsername())) {
                System.out.println("token無效:user");
                return false;
            } else
                return true;

        } catch (SignatureException e) {
            System.out.println("token無效");
            log.error(e.getLocalizedMessage(), e);
        } catch (ExpiredJwtException e) {
            System.out.println("token無效:expired");
            log.error(e.getLocalizedMessage(), e);
        } catch (Exception e) {
            System.out.println("token無效:unknown");
            log.error(e.getLocalizedMessage(), e);
        }

        return false;
    }

    /**
     * 驗證token是否過期
     */
    private boolean isJwtTokenExpired(String jwtToken) {
        final Date expirationDate = extractExpiration(jwtToken);
        return expirationDate != null && expirationDate.before(new Date());
    }

    private Date extractExpiration(String jwtToken) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(jwtToken)
                .getBody()
                .getExpiration();
    }

    /**
     * 透過jwt取得用戶資訊。
     *
     * @return UserDetailsImpl
     */
    public UserDetailsImpl getUserDetails() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetailsImpl) {
            return (UserDetailsImpl) principal;
        } else {
            return null;
        }
    }

}
