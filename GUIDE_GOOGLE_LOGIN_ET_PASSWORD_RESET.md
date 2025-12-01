# 🔐 Guide: Google Login + Mot de Passe Oublié

## 📋 Table des Matières
1. [Connexion avec Google (OAuth2)](#1-connexion-avec-google-oauth2)
2. [Mot de Passe Oublié (Email)](#2-mot-de-passe-oublié-email)

---

# 1. Connexion avec Google (OAuth2)

## 🎯 Backend - Spring Boot

### Étape 1: Ajouter les dépendances dans `pom.xml`

```xml
<!-- OAuth2 Client -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>

<!-- Spring Security OAuth2 Resource Server -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

### Étape 2: Configuration Google Cloud Console

1. Allez sur https://console.cloud.google.com/
2. Créez un nouveau projet ou sélectionnez un projet existant
3. Activez "Google+ API"
4. Allez dans "Identifiants" → "Créer des identifiants" → "ID client OAuth 2.0"
5. Type d'application: "Application Web"
6. URI de redirection autorisés:
   - `http://localhost:9104/login/oauth2/code/google`
   - `http://localhost:4200` (pour Angular)
7. Notez le **Client ID** et **Client Secret**

### Étape 3: Configuration dans `application.properties`

```properties
# Configuration OAuth2 Google
spring.security.oauth2.client.registration.google.client-id=VOTRE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=VOTRE_CLIENT_SECRET
spring.security.oauth2.client.registration.google.scope=profile,email
spring.security.oauth2.client.registration.google.redirect-uri={baseUrl}/login/oauth2/code/{registrationId}

spring.security.oauth2.client.provider.google.authorization-uri=https://accounts.google.com/o/oauth2/v2/auth
spring.security.oauth2.client.provider.google.token-uri=https://oauth2.googleapis.com/token
spring.security.oauth2.client.provider.google.user-info-uri=https://www.googleapis.com/oauth2/v3/userinfo
spring.security.oauth2.client.provider.google.user-name-attribute=sub
```

### Étape 4: Créer `OAuth2LoginController.java`

```java
package com.project.api.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.*;

import com.project.api.dto.AuthResponse;
import com.project.api.services.OAuth2Service;

@RestController
@RequestMapping("/api/auth/oauth2")
@CrossOrigin(origins = "http://localhost:4200")
public class OAuth2LoginController {

    @Autowired
    private OAuth2Service oauth2Service;

    /**
     * Endpoint appelé après l'authentification Google réussie
     */
    @GetMapping("/google/callback")
    public ResponseEntity<AuthResponse> googleCallback(OAuth2AuthenticationToken authentication) {
        AuthResponse response = oauth2Service.processGoogleLogin(authentication);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint pour obtenir l'URL de connexion Google
     */
    @GetMapping("/google/url")
    public ResponseEntity<String> getGoogleLoginUrl() {
        String url = "https://accounts.google.com/o/oauth2/v2/auth?" +
                "client_id=VOTRE_CLIENT_ID&" +
                "redirect_uri=http://localhost:9104/login/oauth2/code/google&" +
                "response_type=code&" +
                "scope=profile email";
        return ResponseEntity.ok(url);
    }
}
```

### Étape 5: Créer `OAuth2Service.java`

```java
package com.project.api.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.project.api.dto.AuthResponse;
import com.project.api.model.User;
import com.project.api.repository.UserRepository;
import com.project.api.security.JwtUtil;

import java.util.UUID;

@Service
public class OAuth2Service {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AuthResponse processGoogleLogin(OAuth2AuthenticationToken authentication) {
        OAuth2User oauth2User = authentication.getPrincipal();
        
        String email = oauth2User.getAttribute("email");
        String nom = oauth2User.getAttribute("family_name");
        String prenom = oauth2User.getAttribute("given_name");
        
        // Vérifier si l'utilisateur existe déjà
        User user = userRepository.findByEmail(email).orElse(null);
        
        if (user == null) {
            // Créer un nouveau compte
            user = new User();
            user.setEmail(email);
            user.setNom(nom != null ? nom : "");
            user.setPrenom(prenom != null ? prenom : "");
            user.setRole("USER");
            // Générer un mot de passe aléatoire (non utilisé pour Google login)
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            userRepository.save(user);
        }
        
        // Générer le token JWT
        String token = jwtUtil.generateToken(user.getEmail());
        
        return new AuthResponse(
            token,
            user.getId(),
            user.getNom(),
            user.getEmail(),
            user.getPrenom(),
            user.getRole()
        );
    }
}
```

### Étape 6: Mettre à jour `SecurityConfig.java`

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .cors(cors -> {})
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            .requestMatchers("/api/auth/**").permitAll()
            .requestMatchers("/login/oauth2/**").permitAll()  // ⭐ Nouveau
            .requestMatchers("/oauth2/**").permitAll()        // ⭐ Nouveau
            .requestMatchers("/api/produits/**").permitAll()
            .requestMatchers("/api/categories/**").permitAll()
            // ... reste de la configuration
        )
        .oauth2Login(oauth2 -> oauth2
            .defaultSuccessUrl("http://localhost:4200/auth/google/callback", true)
        )
        .sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )
        .authenticationProvider(authenticationProvider())
        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
}
```

---

## 🎨 Frontend - Angular

### Étape 1: Installer Google Sign-In

```bash
npm install @abacritt/angularx-social-login
```

### Étape 2: Configurer dans `app.config.ts`

```typescript
import { ApplicationConfig } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { 
  SocialAuthServiceConfig, 
  GoogleLoginProvider 
} from '@abacritt/angularx-social-login';

export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient(withInterceptors([authInterceptor])),
    {
      provide: 'SocialAuthServiceConfig',
      useValue: {
        autoLogin: false,
        providers: [
          {
            id: GoogleLoginProvider.PROVIDER_ID,
            provider: new GoogleLoginProvider('VOTRE_CLIENT_ID')
          }
        ]
      } as SocialAuthServiceConfig
    }
  ]
};
```

### Étape 3: Mettre à jour `auth.service.ts`

```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { SocialAuthService, GoogleLoginProvider } from '@abacritt/angularx-social-login';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:9104/api/auth';

  constructor(
    private http: HttpClient,
    private socialAuthService: SocialAuthService
  ) {}

  // Connexion Google
  loginWithGoogle(): void {
    this.socialAuthService.signIn(GoogleLoginProvider.PROVIDER_ID)
      .then(user => {
        // Envoyer le token Google au backend
        this.http.post<AuthResponse>(`${this.apiUrl}/oauth2/google`, {
          token: user.idToken
        }).subscribe(response => {
          this.saveAuthData(response);
        });
      });
  }

  // ... reste du code
}
```

### Étape 4: Mettre à jour `login.component.html`

```html
<div class="login-container">
  <h2>Connexion</h2>
  
  <!-- Formulaire classique -->
  <form (ngSubmit)="login()">
    <input type="email" [(ngModel)]="email" placeholder="Email" required>
    <input type="password" [(ngModel)]="password" placeholder="Mot de passe" required>
    <button type="submit">Se connecter</button>
  </form>

  <!-- Séparateur -->
  <div class="separator">
    <span>OU</span>
  </div>

  <!-- Bouton Google -->
  <button class="google-btn" (click)="loginWithGoogle()">
    <img src="assets/google-icon.svg" alt="Google">
    Se connecter avec Google
  </button>

  <!-- Lien mot de passe oublié -->
  <a routerLink="/forgot-password" class="forgot-password">
    Mot de passe oublié ?
  </a>
</div>
```

### Étape 5: Mettre à jour `login.component.ts`

```typescript
import { Component } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  email = '';
  password = '';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  login() {
    this.authService.login({ email: this.email, password: this.password })
      .subscribe({
        next: () => this.router.navigate(['/products']),
        error: () => alert('Identifiants incorrects')
      });
  }

  loginWithGoogle() {
    this.authService.loginWithGoogle();
  }
}
```

---

# 2. Mot de Passe Oublié (Email)

## 🎯 Backend - Spring Boot

### Étape 1: Ajouter la dépendance Email dans `pom.xml`

```xml
<!-- Spring Boot Starter Mail -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

### Étape 2: Configuration Email dans `application.properties`

```properties
# Configuration Email (Gmail)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=votre.email@gmail.com
spring.mail.password=votre_mot_de_passe_application
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

**Note:** Pour Gmail, vous devez créer un "Mot de passe d'application":
1. Allez dans votre compte Google
2. Sécurité → Validation en deux étapes
3. Mots de passe des applications → Générer

### Étape 3: Créer le modèle `PasswordResetToken.java`

```java
package com.project.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token;

    @ManyToOne
    private User user;

    private LocalDateTime expiryDate;

    public PasswordResetToken() {}

    public PasswordResetToken(String token, User user) {
        this.token = token;
        this.user = user;
        this.expiryDate = LocalDateTime.now().plusHours(24); // Expire après 24h
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryDate);
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public LocalDateTime getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDateTime expiryDate) { this.expiryDate = expiryDate; }
}
```

### Étape 4: Créer `PasswordResetTokenRepository.java`

```java
package com.project.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.project.api.model.PasswordResetToken;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    void deleteByToken(String token);
}
```

### Étape 5: Créer `EmailService.java`

```java
package com.project.api.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendPasswordResetEmail(String to, String token) {
        String resetUrl = "http://localhost:4200/reset-password?token=" + token;
        
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Réinitialisation de votre mot de passe");
        message.setText(
            "Bonjour,\n\n" +
            "Vous avez demandé la réinitialisation de votre mot de passe.\n\n" +
            "Cliquez sur le lien suivant pour réinitialiser votre mot de passe :\n" +
            resetUrl + "\n\n" +
            "Ce lien expire dans 24 heures.\n\n" +
            "Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.\n\n" +
            "Cordialement,\n" +
            "L'équipe"
        );
        
        mailSender.send(message);
    }
}
```

### Étape 6: Créer `PasswordResetService.java`

```java
package com.project.api.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.api.model.PasswordResetToken;
import com.project.api.model.User;
import com.project.api.repository.PasswordResetTokenRepository;
import com.project.api.repository.UserRepository;

import java.util.UUID;

@Service
@Transactional
public class PasswordResetService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public void requestPasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Générer un token unique
        String token = UUID.randomUUID().toString();

        // Sauvegarder le token
        PasswordResetToken resetToken = new PasswordResetToken(token, user);
        tokenRepository.save(resetToken);

        // Envoyer l'email
        emailService.sendPasswordResetEmail(email, token);
    }

    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token invalide"));

        if (resetToken.isExpired()) {
            throw new RuntimeException("Token expiré");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Supprimer le token utilisé
        tokenRepository.deleteByToken(token);
    }
}
```

### Étape 7: Mettre à jour `AuthController.java`

```java
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired
    private PasswordResetService passwordResetService;

    // ... autres méthodes

    /**
     * Demander la réinitialisation du mot de passe
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        
        try {
            passwordResetService.requestPasswordReset(email);
            return ResponseEntity.ok("Email de réinitialisation envoyé");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }

    /**
     * Réinitialiser le mot de passe avec le token
     */
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        String newPassword = request.get("newPassword");
        
        try {
            passwordResetService.resetPassword(token, newPassword);
            return ResponseEntity.ok("Mot de passe réinitialisé avec succès");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }
}
```

---

## 🎨 Frontend - Angular

### Étape 1: Créer `forgot-password.component.ts`

```typescript
import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="forgot-password-container">
      <h2>Mot de passe oublié</h2>
      <p>Entrez votre email pour recevoir un lien de réinitialisation</p>
      
      <form (ngSubmit)="sendResetEmail()">
        <input 
          type="email" 
          [(ngModel)]="email" 
          name="email"
          placeholder="Votre email" 
          required>
        <button type="submit">Envoyer</button>
      </form>

      <div *ngIf="message" class="message" [class.success]="success">
        {{ message }}
      </div>

      <a routerLink="/login">Retour à la connexion</a>
    </div>
  `,
  styles: [`
    .forgot-password-container {
      max-width: 400px;
      margin: 50px auto;
      padding: 30px;
      border-radius: 10px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.1);
    }
    .message {
      margin: 20px 0;
      padding: 10px;
      border-radius: 5px;
      background: #fee;
      color: #c00;
    }
    .message.success {
      background: #efe;
      color: #0a0;
    }
  `]
})
export class ForgotPasswordComponent {
  email = '';
  message = '';
  success = false;

  constructor(private http: HttpClient) {}

  sendResetEmail() {
    this.http.post('http://localhost:9104/api/auth/forgot-password', { email: this.email })
      .subscribe({
        next: () => {
          this.message = 'Email envoyé ! Vérifiez votre boîte de réception.';
          this.success = true;
        },
        error: () => {
          this.message = 'Erreur lors de l\'envoi de l\'email.';
          this.success = false;
        }
      });
  }
}
```

### Étape 2: Créer `reset-password.component.ts`

```typescript
import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="reset-password-container">
      <h2>Réinitialiser le mot de passe</h2>
      
      <form (ngSubmit)="resetPassword()">
        <input 
          type="password" 
          [(ngModel)]="newPassword" 
          name="newPassword"
          placeholder="Nouveau mot de passe" 
          required>
        <input 
          type="password" 
          [(ngModel)]="confirmPassword" 
          name="confirmPassword"
          placeholder="Confirmer le mot de passe" 
          required>
        <button type="submit">Réinitialiser</button>
      </form>

      <div *ngIf="message" class="message" [class.success]="success">
        {{ message }}
      </div>
    </div>
  `,
  styles: [`
    .reset-password-container {
      max-width: 400px;
      margin: 50px auto;
      padding: 30px;
      border-radius: 10px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.1);
    }
  `]
})
export class ResetPasswordComponent implements OnInit {
  token = '';
  newPassword = '';
  confirmPassword = '';
  message = '';
  success = false;

  constructor(
    private http: HttpClient,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit() {
    this.token = this.route.snapshot.queryParams['token'] || '';
  }

  resetPassword() {
    if (this.newPassword !== this.confirmPassword) {
      this.message = 'Les mots de passe ne correspondent pas';
      this.success = false;
      return;
    }

    this.http.post('http://localhost:9104/api/auth/reset-password', {
      token: this.token,
      newPassword: this.newPassword
    }).subscribe({
      next: () => {
        this.message = 'Mot de passe réinitialisé avec succès !';
        this.success = true;
        setTimeout(() => this.router.navigate(['/login']), 2000);
      },
      error: () => {
        this.message = 'Erreur lors de la réinitialisation';
        this.success = false;
      }
    });
  }
}
```

### Étape 3: Ajouter les routes dans `app.routes.ts`

```typescript
import { Routes } from '@angular/router';
import { ForgotPasswordComponent } from './components/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './components/reset-password/reset-password.component';

export const routes: Routes = [
  // ... autres routes
  { path: 'forgot-password', component: ForgotPasswordComponent },
  { path: 'reset-password', component: ResetPasswordComponent }
];
```

---

## ✅ Résumé

### Google Login:
1. ✅ Configurer Google Cloud Console
2. ✅ Ajouter OAuth2 dans Spring Boot
3. ✅ Installer `angularx-social-login` dans Angular
4. ✅ Ajouter le bouton Google dans le formulaire de login

### Mot de Passe Oublié:
1. ✅ Configurer l'envoi d'emails (Gmail)
2. ✅ Créer le système de tokens de réinitialisation
3. ✅ Créer les endpoints backend
4. ✅ Créer les composants Angular (forgot-password et reset-password)

Les deux fonctionnalités sont maintenant prêtes à être implémentées! 🚀
