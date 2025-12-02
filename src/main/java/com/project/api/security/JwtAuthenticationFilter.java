package com.project.api.security;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    // 🚀 Liste des routes à ignorer par le filtre JWT (endpoints publics)
    private static final List<String> EXCLUDED_PATHS = List.of(
            // --- AuthController ---
            "/api/auth/login",
            "/api/auth/register",

            // --- ProduitController ---
            "/api/produits",
            "/api/produits/*",
            "/api/produits/categorie/*",

            // --- CategorieController ---
            "/api/categories",
            "/api/categories/*",

            // --- ANCIENS endpoints Panier (publics) ---
            // SEULEMENT les anciens endpoints avec userId dans le path
            "/cart/1/add/*",    // exemple spécifique
            "/cart/1/remove/*", // exemple spécifique  
            "/cart/1/applyPromo/*",
            "/cart/1/removePromo",
            "/cart/1/clear",
            "/cart/1",

            // --- FavoriController (ANCIENS ENDPOINTS NON AUTH PROTÉGÉS) ---
            "/api/favoris/user/*/produit/*",
            "/api/favoris/user/*",
            "/api/favoris/user/*/count",
            "/api/favoris/user/*/produit/*/check"
    );

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();
        
        // Log pour debugging
        System.out.println("🔍 JWT Filter - Path: " + path + ", Method: " + method);
        
        boolean shouldExclude = EXCLUDED_PATHS.stream().anyMatch(excluded -> {
            // Vérification plus précise
            if (excluded.contains("*")) {
                String pattern = excluded.replace("/*", "");
                return path.startsWith(pattern);
            }
            return path.equals(excluded);
        });
        
        if (shouldExclude) {
            System.out.println("✅ Path excluded from JWT filter: " + path);
        } else {
            System.out.println("🔒 Path requires JWT authentication: " + path);
        }
        
        return shouldExclude;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        // Ignorer les requêtes OPTIONS (preflight CORS)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("❌ No Authorization header or invalid format");
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);
        final String userEmail = jwtUtil.extractUsername(jwt);

        System.out.println("🔑 JWT Token - Email: " + userEmail);

        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            if (jwtUtil.validateToken(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                System.out.println("✅ User authenticated: " + userEmail);
                System.out.println("🔑 User authorities: " + userDetails.getAuthorities());
                System.out.println("🔍 Token role: " + jwtUtil.extractRole(jwt));
                if (userDetails instanceof com.project.api.model.User) {
                    com.project.api.model.User user = (com.project.api.model.User) userDetails;
                    System.out.println("👤 User role from DB: " + user.getRole());
                }
            } else {
                System.out.println("❌ JWT token validation failed");
            }
        }

        filterChain.doFilter(request, response);
    }
}