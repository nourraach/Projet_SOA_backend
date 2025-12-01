# 📦 Code Backend Complet - Système de Commande

## ⚠️ PROBLÈME ACTUEL
Le backend fonctionne correctement. Le problème est que **le frontend Angular n'envoie pas le token JWT** dans le header `Authorization`.

---

## 🔴 ERREUR OBSERVÉE
```
❌ No Authorization header or invalid format
```

**Cause:** Le frontend n'inclut pas le header `Authorization: Bearer TOKEN` dans les requêtes.

---

## ✅ SOLUTION FRONTEND

### 1️⃣ Créer un Intercepteur HTTP (auth.interceptor.ts)

```typescript
import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('token');
  
  if (token) {
    const cloned = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
    return next(cloned);
  }
  
  return next(req);
};
```

### 2️⃣ Enregistrer l'Intercepteur (app.config.ts)

```typescript
import { ApplicationConfig } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { authInterceptor } from './interceptors/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient(withInterceptors([authInterceptor]))
  ]
};
```

---

## 📋 ENDPOINTS BACKEND

### 🔐 Endpoint de Commande (NÉCESSITE JWT)

```
POST http://localhost:9104/orders/{userId}/checkout
Authorization: Bearer YOUR_JWT_TOKEN

Response 200:
{
  "idCommande": 1,
  "total": 89.97,
  "remise": 0,
  "totalFinal": 89.97,
  "dateCmd": "2025-11-30T19:00:00",
  "lignes": [
    {
      "id": 1,
      "produit": {
        "idProduit": 1,
        "libelle": "Crème Hydratante",
        "prix_unitaires": 29.99
      },
      "quantite": 3,
      "sousTotal": 89.97
    }
  ]
}
```

---

## 📁 CODE BACKEND COMPLET

### 1. CommandeController.java

```java
package com.project.api.controllers;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.api.model.Commande;
import com.project.api.services.CommandeService;

@RestController
@RequestMapping("/orders")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @PostMapping("/{userId}/checkout")
    public Commande checkout(@PathVariable Long userId) {
        return commandeService.checkout(userId);
    }
}
```

---

### 2. CommandeService.java

```java
package com.project.api.services;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.api.model.Commande;
import com.project.api.model.LigneCommande;
import com.project.api.model.LignePanier;
import com.project.api.model.Panier;
import com.project.api.model.User;
import com.project.api.repository.CommandeRepository;
import com.project.api.repository.PanierRepository;
import com.project.api.repository.UserRepository;

@Service
@Transactional
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final PanierRepository panierRepository;
    private final UserRepository userRepository;

    public CommandeService(CommandeRepository commandeRepository,
                           PanierRepository panierRepository,
                           UserRepository userRepository) {
        this.commandeRepository = commandeRepository;
        this.panierRepository = panierRepository;
        this.userRepository = userRepository;
    }

    public Commande checkout(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Panier panier = panierRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Panier vide"));

        if (panier.getLignes().isEmpty())
            throw new RuntimeException("Panier vide");

        Commande commande = new Commande();
        commande.setUser(user);
        commande.setTotal(panier.getTotal());
        commande.setRemise(panier.getRemise());
        commande.setTotalFinal(panier.getTotalFinal());
        commande.setDateCmd(LocalDateTime.now());

        // Copier les lignes du panier dans la commande
        for (LignePanier lp : panier.getLignes()) {
            LigneCommande lc = new LigneCommande();
            lc.setCommande(commande);
            lc.setProduit(lp.getProduit());
            lc.setQuantite(lp.getQuantite());
            lc.setSousTotal(lp.getSousTotal());
            commande.getLignes().add(lc);
        }

        commandeRepository.save(commande);

        // Vider le panier
        panier.getLignes().clear();
        panier.setTotal(0);
        panier.setRemise(0);
        panier.setTotalFinal(0);
        panier.setCodePromo(null);
        panierRepository.save(panier);

        return commande;
    }
}
```

---

### 3. Commande.java (Model)

```java
package com.project.api.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCommande;

    @ManyToOne
    @JsonIgnore
    private User user;

    private double total;
    private double remise;
    private double totalFinal;

    private LocalDateTime dateCmd;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<LigneCommande> lignes = new ArrayList<>();

    // Constructeurs
    public Commande() {}

    public Commande(User user, double total, double remise, double totalFinal, LocalDateTime dateCmd) {
        this.user = user;
        this.total = total;
        this.remise = remise;
        this.totalFinal = totalFinal;
        this.dateCmd = dateCmd;
    }

    // Getters et Setters
    public Long getIdCommande() { return idCommande; }
    public void setIdCommande(Long idCommande) { this.idCommande = idCommande; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getRemise() { return remise; }
    public void setRemise(double remise) { this.remise = remise; }

    public double getTotalFinal() { return totalFinal; }
    public void setTotalFinal(double totalFinal) { this.totalFinal = totalFinal; }

    public LocalDateTime getDateCmd() { return dateCmd; }
    public void setDateCmd(LocalDateTime dateCmd) { this.dateCmd = dateCmd; }

    public List<LigneCommande> getLignes() { return lignes; }
    public void setLignes(List<LigneCommande> lignes) { this.lignes = lignes; }
}
```

---

### 4. LigneCommande.java (Model)

```java
package com.project.api.model;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonBackReference
    private Commande commande;

    @ManyToOne
    private Produit produit;

    private int quantite;
    private double sousTotal;

    // Constructeurs
    public LigneCommande() {}

    public LigneCommande(Commande commande, Produit produit, int quantite, double sousTotal) {
        this.commande = commande;
        this.produit = produit;
        this.quantite = quantite;
        this.sousTotal = sousTotal;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Commande getCommande() { return commande; }
    public void setCommande(Commande commande) { this.commande = commande; }

    public Produit getProduit() { return produit; }
    public void setProduit(Produit produit) { this.produit = produit; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public double getSousTotal() { return sousTotal; }
    public void setSousTotal(double sousTotal) { this.sousTotal = sousTotal; }
}
```

---

### 5. CommandeRepository.java

```java
package com.project.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.api.model.Commande;
import com.project.api.model.User;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
    List<Commande> findByUser(User user);
}
```

---

### 6. LigneCommandeRepository.java

```java
package com.project.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.api.model.LigneCommande;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {
}
```

---

### 7. SecurityConfig.java

```java
package com.project.api.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter;

    @Autowired
    private UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> {})
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // Autoriser toutes les requêtes OPTIONS (preflight CORS)
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Endpoints publics
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/produits/**").permitAll()
                .requestMatchers("/api/categories/**").permitAll()
                
                // ⭐ ANCIENS endpoints Panier (publics pour compatibilité)
                .requestMatchers("/cart/1/**").permitAll()
                
                // ⭐ NOUVEAUX endpoints Panier (authentifiés)
                .requestMatchers(HttpMethod.GET, "/cart").authenticated()
                .requestMatchers(HttpMethod.POST, "/cart/add/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/cart/remove/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/cart/applyPromo/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/cart/removePromo").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/cart/clear").authenticated()
                
                // ⭐ Endpoints Commandes (authentifiés)
                .requestMatchers("/orders/**").authenticated()
                
                // Autres endpoints protégés
                .requestMatchers("/api/users/**").authenticated()
                .requestMatchers("/api/favoris/**").authenticated()
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

---

### 8. JwtAuthenticationFilter.java

```java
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
            "/api/auth/login",
            "/api/auth/register",
            "/api/produits",
            "/api/produits/*",
            "/api/produits/categorie/*",
            "/api/categories",
            "/api/categories/*",
            "/cart/1/add/*",
            "/cart/1/remove/*",
            "/cart/1/applyPromo/*",
            "/cart/1/removePromo",
            "/cart/1/clear",
            "/cart/1",
            "/api/favoris/user/*/produit/*",
            "/api/favoris/user/*",
            "/api/favoris/user/*/count",
            "/api/favoris/user/*/produit/*/check"
    );

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();
        
        System.out.println("🔍 JWT Filter - Path: " + path + ", Method: " + method);
        
        boolean shouldExclude = EXCLUDED_PATHS.stream().anyMatch(excluded -> {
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
            } else {
                System.out.println("❌ JWT token validation failed");
            }
        }

        filterChain.doFilter(request, response);
    }
}
```

---

### 9. CorsConfig.java

```java
package com.project.api.configuration;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        
        // Autoriser Angular sur localhost:4200
        config.setAllowedOrigins(Arrays.asList("http://localhost:4200"));
        
        // Autoriser toutes les méthodes HTTP
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        
        // Autoriser tous les headers (y compris Authorization)
        config.setAllowedHeaders(Arrays.asList("*"));
        
        // Exposer les headers de réponse
        config.setExposedHeaders(Arrays.asList("Authorization", "Content-Type", "Access-Control-Allow-Headers"));
        
        // IMPORTANT: Autoriser les credentials (nécessaire pour JWT)
        config.setAllowCredentials(true);
        
        // Durée de cache pour les requêtes preflight
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
```

---

## 🎯 SERVICE ANGULAR REQUIS

### order.service.ts

```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private apiUrl = 'http://localhost:9104/orders';

  constructor(private http: HttpClient) {}

  checkout(): Observable<any> {
    // Récupérer l'ID utilisateur depuis localStorage
    const userId = localStorage.getItem('userId');
    
    if (!userId) {
      throw new Error('User not logged in');
    }
    
    // L'intercepteur ajoutera automatiquement le header Authorization
    return this.http.post(`${this.apiUrl}/${userId}/checkout`, {});
  }

  getMyOrders(): Observable<any[]> {
    const userId = localStorage.getItem('userId');
    return this.http.get<any[]>(`${this.apiUrl}/user/${userId}`);
  }
}
```

---

## 🔍 VÉRIFICATION RAPIDE

Dans la console du navigateur (F12):

```javascript
// 1. Vérifier le token
console.log('Token:', localStorage.getItem('token'));
console.log('UserId:', localStorage.getItem('userId'));

// 2. Tester la requête manuellement
const userId = localStorage.getItem('userId');
const token = localStorage.getItem('token');

fetch(`http://localhost:9104/orders/${userId}/checkout`, {
  method: 'POST',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
})
.then(r => r.json())
.then(data => console.log('✅ Commande créée:', data))
.catch(err => console.error('❌ Erreur:', err));
```

---

## ✅ RÉSUMÉ

**Backend:** ✅ Fonctionne correctement
**CORS:** ✅ Configuré pour Angular
**JWT:** ✅ Vérifie l'authentification

**Frontend:** ❌ N'envoie pas le token JWT
**Solution:** Créer un intercepteur HTTP qui ajoute automatiquement le header `Authorization: Bearer TOKEN`
