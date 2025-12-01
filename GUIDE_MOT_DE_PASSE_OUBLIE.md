# 🔐 Guide: Mot de Passe Oublié

## ✅ Fichiers Backend Créés

### Modèles
- ✅ `src/main/java/com/project/api/model/PasswordResetToken.java`

### Repositories
- ✅ `src/main/java/com/project/api/repository/PasswordResetTokenRepository.java`

### Services
- ✅ `src/main/java/com/project/api/services/EmailService.java`
- ✅ `src/main/java/com/project/api/services/PasswordResetService.java`

### Contrôleurs
- ✅ `src/main/java/com/project/api/controllers/AuthController.java` (mis à jour)

### Configuration
- ✅ `src/main/resources/application.properties` (déjà configuré avec Gmail)

---

## 📦 Dépendance à ajouter

Ouvrez `pom.xml` et vérifiez que cette dépendance est présente:

```xml
<!-- Spring Boot Starter Mail -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

Si elle n'est pas présente, ajoutez-la dans la section `<dependencies>`.

---

## 🔧 Configuration Email (Déjà faite)

Votre fichier `application.properties` contient déjà la configuration:

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=springproject6@gmail.com
spring.mail.password=rqpx wait orfw hahm
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

✅ **Aucune modification nécessaire!**

---

## 🚀 Endpoints Backend Disponibles

### 1. Demander la réinitialisation du mot de passe

```http
POST http://localhost:9104/api/auth/forgot-password
Content-Type: application/json

{
  "email": "user@example.com"
}
```

**Réponse (200 OK):**
```json
{
  "message": "Email de réinitialisation envoyé"
}
```

**Réponse (400 Bad Request):**
```json
{
  "error": "Utilisateur non trouvé"
}
```

### 2. Réinitialiser le mot de passe

```http
POST http://localhost:9104/api/auth/reset-password
Content-Type: application/json

{
  "token": "le-token-recu-par-email",
  "newPassword": "nouveauMotDePasse123"
}
```

**Réponse (200 OK):**
```json
{
  "message": "Mot de passe réinitialisé avec succès"
}
```

**Réponse (400 Bad Request):**
```json
{
  "error": "Token invalide"
}
```
ou
```json
{
  "error": "Token expiré"
}
```

---

## 📧 Format de l'Email Envoyé

L'utilisateur recevra un email avec ce contenu:

```
Sujet: Réinitialisation de votre mot de passe

Bonjour,

Vous avez demandé la réinitialisation de votre mot de passe.

Cliquez sur le lien suivant pour réinitialiser votre mot de passe :
http://localhost:4200/reset-password?token=abc123...

Ce lien expire dans 24 heures.

Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.

Cordialement,
L'équipe
```

---

## 🎨 Frontend Angular à Implémenter

### 1. Créer `forgot-password.component.ts`

```typescript
import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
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
        <button type="submit" [disabled]="loading">
          {{ loading ? 'Envoi...' : 'Envoyer' }}
        </button>
      </form>

      <div *ngIf="message" class="message" [class.success]="success">
        {{ message }}
      </div>

      <a routerLink="/login" class="back-link">Retour à la connexion</a>
    </div>
  `,
  styles: [`
    .forgot-password-container {
      max-width: 400px;
      margin: 50px auto;
      padding: 30px;
      border-radius: 10px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.1);
      background: white;
    }
    
    h2 {
      text-align: center;
      color: #333;
      margin-bottom: 10px;
    }
    
    p {
      text-align: center;
      color: #666;
      margin-bottom: 30px;
    }
    
    form {
      display: flex;
      flex-direction: column;
      gap: 15px;
    }
    
    input {
      padding: 12px;
      border: 1px solid #ddd;
      border-radius: 5px;
      font-size: 16px;
    }
    
    button {
      padding: 12px;
      background: #ec4899;
      color: white;
      border: none;
      border-radius: 5px;
      font-size: 16px;
      cursor: pointer;
      transition: background 0.3s;
    }
    
    button:hover:not(:disabled) {
      background: #db2777;
    }
    
    button:disabled {
      background: #ccc;
      cursor: not-allowed;
    }
    
    .message {
      margin: 20px 0;
      padding: 12px;
      border-radius: 5px;
      background: #fee;
      color: #c00;
      text-align: center;
    }
    
    .message.success {
      background: #efe;
      color: #0a0;
    }
    
    .back-link {
      display: block;
      text-align: center;
      margin-top: 20px;
      color: #ec4899;
      text-decoration: none;
    }
    
    .back-link:hover {
      text-decoration: underline;
    }
  `]
})
export class ForgotPasswordComponent {
  email = '';
  message = '';
  success = false;
  loading = false;

  constructor(private http: HttpClient) {}

  sendResetEmail() {
    if (!this.email) {
      this.message = 'Veuillez entrer votre email';
      this.success = false;
      return;
    }

    this.loading = true;
    this.message = '';

    this.http.post('http://localhost:9104/api/auth/forgot-password', { email: this.email })
      .subscribe({
        next: () => {
          this.message = 'Email envoyé ! Vérifiez votre boîte de réception.';
          this.success = true;
          this.loading = false;
        },
        error: (err) => {
          this.message = err.error?.error || 'Erreur lors de l\'envoi de l\'email.';
          this.success = false;
          this.loading = false;
        }
      });
  }
}
```

### 2. Créer `reset-password.component.ts`

```typescript
import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  template: `
    <div class="reset-password-container">
      <h2>Réinitialiser le mot de passe</h2>
      
      <form (ngSubmit)="resetPassword()" *ngIf="!success">
        <input 
          type="password" 
          [(ngModel)]="newPassword" 
          name="newPassword"
          placeholder="Nouveau mot de passe" 
          required
          minlength="6">
        <input 
          type="password" 
          [(ngModel)]="confirmPassword" 
          name="confirmPassword"
          placeholder="Confirmer le mot de passe" 
          required>
        <button type="submit" [disabled]="loading">
          {{ loading ? 'Réinitialisation...' : 'Réinitialiser' }}
        </button>
      </form>

      <div *ngIf="message" class="message" [class.success]="success">
        {{ message }}
      </div>

      <a routerLink="/login" class="back-link" *ngIf="success">
        Aller à la page de connexion
      </a>
    </div>
  `,
  styles: [`
    .reset-password-container {
      max-width: 400px;
      margin: 50px auto;
      padding: 30px;
      border-radius: 10px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.1);
      background: white;
    }
    
    h2 {
      text-align: center;
      color: #333;
      margin-bottom: 30px;
    }
    
    form {
      display: flex;
      flex-direction: column;
      gap: 15px;
    }
    
    input {
      padding: 12px;
      border: 1px solid #ddd;
      border-radius: 5px;
      font-size: 16px;
    }
    
    button {
      padding: 12px;
      background: #ec4899;
      color: white;
      border: none;
      border-radius: 5px;
      font-size: 16px;
      cursor: pointer;
      transition: background 0.3s;
    }
    
    button:hover:not(:disabled) {
      background: #db2777;
    }
    
    button:disabled {
      background: #ccc;
      cursor: not-allowed;
    }
    
    .message {
      margin: 20px 0;
      padding: 12px;
      border-radius: 5px;
      background: #fee;
      color: #c00;
      text-align: center;
    }
    
    .message.success {
      background: #efe;
      color: #0a0;
    }
    
    .back-link {
      display: block;
      text-align: center;
      margin-top: 20px;
      color: #ec4899;
      text-decoration: none;
    }
    
    .back-link:hover {
      text-decoration: underline;
    }
  `]
})
export class ResetPasswordComponent implements OnInit {
  token = '';
  newPassword = '';
  confirmPassword = '';
  message = '';
  success = false;
  loading = false;

  constructor(
    private http: HttpClient,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit() {
    this.token = this.route.snapshot.queryParams['token'] || '';
    
    if (!this.token) {
      this.message = 'Token manquant ou invalide';
      this.success = false;
    }
  }

  resetPassword() {
    if (this.newPassword.length < 6) {
      this.message = 'Le mot de passe doit contenir au moins 6 caractères';
      this.success = false;
      return;
    }

    if (this.newPassword !== this.confirmPassword) {
      this.message = 'Les mots de passe ne correspondent pas';
      this.success = false;
      return;
    }

    this.loading = true;
    this.message = '';

    this.http.post('http://localhost:9104/api/auth/reset-password', {
      token: this.token,
      newPassword: this.newPassword
    }).subscribe({
      next: () => {
        this.message = 'Mot de passe réinitialisé avec succès ! Redirection...';
        this.success = true;
        this.loading = false;
        setTimeout(() => this.router.navigate(['/login']), 2000);
      },
      error: (err) => {
        this.message = err.error?.error || 'Erreur lors de la réinitialisation';
        this.success = false;
        this.loading = false;
      }
    });
  }
}
```

### 3. Ajouter les routes dans `app.routes.ts`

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

### 4. Ajouter le lien dans `login.component.html`

```html
<div class="login-container">
  <h2>Connexion</h2>
  
  <form (ngSubmit)="login()">
    <input type="email" [(ngModel)]="email" name="email" placeholder="Email" required>
    <input type="password" [(ngModel)]="password" name="password" placeholder="Mot de passe" required>
    <button type="submit">Se connecter</button>
  </form>

  <!-- Lien mot de passe oublié -->
  <a routerLink="/forgot-password" class="forgot-password-link">
    Mot de passe oublié ?
  </a>

  <p>Pas encore de compte ? <a routerLink="/register">S'inscrire</a></p>
</div>
```

Ajoutez ce style dans `login.component.css`:

```css
.forgot-password-link {
  display: block;
  text-align: center;
  margin: 15px 0;
  color: #ec4899;
  text-decoration: none;
  font-size: 14px;
}

.forgot-password-link:hover {
  text-decoration: underline;
}
```

---

## 🧪 Test avec Postman

### Test 1: Demander la réinitialisation

```
POST http://localhost:9104/api/auth/forgot-password
Content-Type: application/json

{
  "email": "nourraach89@gmail.com"
}
```

**Résultat attendu:** Email envoyé à l'adresse

### Test 2: Vérifier l'email

Ouvrez votre boîte email et copiez le token depuis l'URL du lien.

### Test 3: Réinitialiser le mot de passe

```
POST http://localhost:9104/api/auth/reset-password
Content-Type: application/json

{
  "token": "le-token-copie-depuis-email",
  "newPassword": "nouveauMDP123"
}
```

**Résultat attendu:** Mot de passe changé avec succès

---

## ✅ Résumé

### Backend
- ✅ Modèle `PasswordResetToken` créé
- ✅ Service d'envoi d'emails configuré
- ✅ Endpoints `/forgot-password` et `/reset-password` créés
- ✅ Token expire après 24 heures
- ✅ Email envoyé depuis `springproject6@gmail.com`

### Frontend (à implémenter)
- 📝 Créer `forgot-password.component.ts`
- 📝 Créer `reset-password.component.ts`
- 📝 Ajouter les routes
- 📝 Ajouter le lien "Mot de passe oublié ?" sur la page de login

### Prochaines étapes
1. ✅ Vérifier que la dépendance `spring-boot-starter-mail` est dans `pom.xml`
2. ✅ Redémarrer le serveur Spring Boot
3. 📝 Implémenter les composants Angular
4. 🧪 Tester le flux complet

Le backend est prêt! Il ne reste plus qu'à implémenter le frontend Angular. 🚀
