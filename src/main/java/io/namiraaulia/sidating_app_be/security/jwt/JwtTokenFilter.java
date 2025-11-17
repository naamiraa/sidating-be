package io.namiraaulia.sidating_app_be.security.jwt;
 
import java.io.IOException;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
 
 
import org.springframework.security.core.userdetails.User;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
 
@Component
public class JwtTokenFilter extends OncePerRequestFilter{
    // @Autowired
    // private JwtUtils jwtUtils;
 
    // @Autowired
    // private UserDetailsService userDetailService;
 
    // private static final Logger logger = LoggerFactory.getLogger(JwtTokenFilter.class);
 
    // @Override
    // protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException{
    //     try {
    //         // Ambil token dari header
    //         String jwt = parseJwt(request);

    //         // Validasi token
    //         if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                
    //             // Ekstrak SEMUA info dari token (pake jwtutils)
    //             String username = jwtUtils.getUserNameFromJwtToken(jwt);
    //             String role = jwtUtils.getRoleFromJwtToken(jwt);
    //             // Konversi String ID dari token ke UUID
    //             UUID userId = UUID.fromString(jwtUtils.getIdFromJwtToken(jwt)); 

    //             // Buat daftar hak akses (Roles)
    //             List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(role));

    //             // Buat objek Autentikasi
    //             UsernamePasswordAuthenticationToken authentication =
    //                     new UsernamePasswordAuthenticationToken(username, null, authorities);

    //             // ngasih uuid ke "details"
    //             // ambil ini di ReplyRestService
    //             authentication.setDetails(userId);

    //             // Simpan di Security Context
    //             // Karena ini sudah diisi, Spring Security ga pake
    //             // manggil UserDetailsServiceImpl lagi
    //             SecurityContextHolder.getContext().setAuthentication(authentication);
    //         }
    //     } catch (Exception e) {
    //         logger.error("Cannot set user authentication: {}", e);
    //     }

    //     filterChain.doFilter(request, response);
    // }
 
    // private String parseJwt(HttpServletRequest request){
    //     String headerAuth = request.getHeader("Authorization");
 
    //     if(StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")){
    //         return headerAuth.substring(7);
    //     }
    //     return null;
    // }

    @Autowired
    private JwtUtils jwtUtils;

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = parseJwt(request);

            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                System.out.println(">>> STEP 1: Token Valid. Mengekstrak data user...");

                // 1. Ambil Data Langsung dari Token
                String username = jwtUtils.getUserNameFromJwtToken(jwt);
                String roleName = jwtUtils.getRoleFromJwtToken(jwt);
                String userIdString = jwtUtils.getIdFromJwtToken(jwt);

                System.out.println(">>> Data Token -> User: " + username + ", Role: " + roleName + ", ID: " + userIdString);

                // 2. Buat Authority (Hak Akses)
                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                if (roleName != null) {
                    authorities.add(new SimpleGrantedAuthority(roleName));
                }

                // 3. Buat UserDetails Palsu (Bypass Database)
                UserDetails userDetails = new User(username, "", authorities);

                // 4. Set Authentication ke Spring Security
                UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
                
            
                if (userIdString != null) {
                     authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                }

                SecurityContextHolder.getContext().setAuthentication(authentication);
                System.out.println(">>> STEP 2: Authentication BERHASIL di-set ke SecurityContext!");
            }
        } catch (Exception e) {
            System.out.println(">>> ERROR di JwtTokenFilter: " + e.getMessage());
            e.printStackTrace();
            logger.error("Cannot set user authentication: {}", e);
        }

        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request){
        String headerAuth = request.getHeader("Authorization");

        // --- DEBUG LOG ---
        if (headerAuth != null) {
            System.out.println("!!! HEADER AUTH DITERIMA: " + headerAuth);
        } else {
            System.out.println("!!! HEADER AUTH KOSONG");
        }
        // -----------------

        if(StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")){
            String tokenPotongan = headerAuth.substring(7);
            System.out.println("!!! TOKEN YANG AKAN DIPROSES: " + tokenPotongan); // DEBUG
            return tokenPotongan;
        }
        return null;
    }
}