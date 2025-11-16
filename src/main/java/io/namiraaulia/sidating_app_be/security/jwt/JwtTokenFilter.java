package io.namiraaulia.sidating_app_be.security.jwt;
 
import java.io.IOException;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
 
 
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.UUID;
 
@Component
public class JwtTokenFilter extends OncePerRequestFilter{
    @Autowired
    private JwtUtils jwtUtils;
 
    @Autowired
    private UserDetailsService userDetailService;
 
    private static final Logger logger = LoggerFactory.getLogger(JwtTokenFilter.class);
 
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException{
        try {
            // Ambil token dari header
            String jwt = parseJwt(request);

            // Validasi token
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                
                // Ekstrak SEMUA info dari token (pake jwtutils)
                String username = jwtUtils.getUserNameFromJwtToken(jwt);
                String role = jwtUtils.getRoleFromJwtToken(jwt);
                // Konversi String ID dari token ke UUID
                UUID userId = UUID.fromString(jwtUtils.getIdFromJwtToken(jwt)); 

                // Buat daftar hak akses (Roles)
                List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(role));

                // Buat objek Autentikasi
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(username, null, authorities);

                // ngasih uuid ke "details"
                // ambil ini di ReplyRestService
                authentication.setDetails(userId);

                // Simpan di Security Context
                // Karena ini sudah diisi, Spring Security ga pake
                // manggil UserDetailsServiceImpl lagi
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication: {}", e);
        }

        filterChain.doFilter(request, response);
    }
 
    private String parseJwt(HttpServletRequest request){
        String headerAuth = request.getHeader("Authorization");
 
        if(StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")){
            return headerAuth.substring(7);
        }
        return null;
    }
}