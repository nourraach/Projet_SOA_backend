# 🔍 Guide de Débogage JWT - Frontend Angular

## Problème Actuel
Le backend rejette les requêtes avec: **"No Authorization header or invalid format"**

## ✅ Checklist Frontend Angular

### 1. Vérifier le Stockage du Token après Login

Après un login réussi, vérifiez dans la console du navigateur:
```javascript
// Dans la console Chrome/Firefox (F12)
console.log(localStorage.getItem('token'));
// OU
console.log(sessionStorage.getItem('token'));
```

**Résultat attendu:** Une longue chaîne JWT (ex: `eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`)

---

### 2. Vérifier l'Intercepteur HTTP

Votre application Angular doit avoir un **HTTP Interceptor** qui ajoute automatiquement le header Authorization.

**Fichier à vérifier:** `auth.interceptor.ts` ou `jwt.interceptor.ts`

**Code attendu:**
```typescript
import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const token = localStorage.getItem('token'); // ou sessionStorage
    
    if (token) {
      const cloned = req.clone({
        headers: req.headers.set('Authorization', `Bearer ${token}`)
      });
      return next.handle(cloned);
    }
    
    return next.handle(req);
  }
}
```

**Enregistrement dans `app.module.ts` ou `app.config.ts`:**
```typescript
// Pour Angular < 17 (app.module.ts)
providers: [
  {
    provide: HTTP_INTERCEPTORS,
    useClass: AuthInterceptor,
    multi: true
  }
]

// Pour Angular 17+ (app.config.ts)
export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient(withInterceptors([authInterceptor]))
  ]
};
```

---

### 3. Vérifier les Requêtes HTTP dans le Navigateur

1. Ouvrez les **DevTools** (F12)
2. Allez dans l'onglet **Network** (Réseau)
3. Essayez de passer une commande
4. Cliquez sur la requête `POST /orders/checkout`
5. Vérifiez les **Request Headers**

**Headers attendus:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json
```

---

### 4. Vérifier le Service de Commande

**Fichier:** `order.service.ts` ou `commande.service.ts`

**Code attendu:**
```typescript
checkout(): Observable<any> {
  // ✅ BON: L'intercepteur ajoute automatiquement le header
  return this.http.post(`${this.apiUrl}/orders/checkout`, {});
  
  // ❌ MAUVAIS: Ne pas ajouter manuellement le header si vous avez un intercepteur
  // const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
  // return this.http.post(`${this.apiUrl}/orders/checkout`, {}, { headers });
}
```

---

### 5. Vérifier l'URL de l'API

**Fichier:** `environment.ts` ou dans les services

```typescript
// ✅ BON
apiUrl: 'http://localhost:9104'

// ❌ MAUVAIS (ne pas mettre de slash à la fin)
apiUrl: 'http://localhost:9104/'
```

**Dans les services:**
```typescript
// ✅ BON
this.http.post(`${this.apiUrl}/orders/checkout`, {})

// ❌ MAUVAIS (double slash)
this.http.post(`${this.apiUrl}//orders/checkout`, {})
```

---

## 🔧 Solutions Rapides

### Solution 1: Vérifier si le token existe
```typescript
// Dans votre service de commande
checkout(): Observable<any> {
  const token = localStorage.getItem('token');
  console.log('Token avant requête:', token ? 'Présent' : 'ABSENT');
  
  if (!token) {
    console.error('❌ Pas de token! Redirection vers login...');
    // Rediriger vers la page de login
  }
  
  return this.http.post(`${this.apiUrl}/orders/checkout`, {});
}
```

### Solution 2: Ajouter le header manuellement (temporaire)
```typescript
checkout(): Observable<any> {
  const token = localStorage.getItem('token');
  const headers = new HttpHeaders({
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  });
  
  return this.http.post(`${this.apiUrl}/orders/checkout`, {}, { headers });
}
```

---

## 🎯 Endpoints Backend Concernés

Ces endpoints nécessitent le token JWT:

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/orders/checkout` | Passer une commande |
| GET | `/orders` | Liste des commandes |
| GET | `/cart` | Voir le panier |
| POST | `/cart/add/{id}` | Ajouter au panier |
| DELETE | `/cart/remove/{id}` | Retirer du panier |
| DELETE | `/cart/clear` | Vider le panier |
| POST | `/cart/applyPromo/{code}` | Appliquer un code promo |
| DELETE | `/cart/removePromo` | Retirer le code promo |
| GET | `/api/favoris` | Liste des favoris |

---

## 📝 Test Manuel avec Postman

Pour vérifier que le backend fonctionne:

1. **Login:**
```
POST http://localhost:9104/api/auth/login
Body (JSON):
{
  "email": "votre@email.com",
  "password": "votreMotDePasse"
}
```

2. **Copier le token** de la réponse

3. **Passer une commande:**
```
POST http://localhost:9104/orders/checkout
Headers:
  Authorization: Bearer VOTRE_TOKEN_ICI
```

Si ça fonctionne dans Postman mais pas dans Angular, le problème est 100% côté frontend.

---

## 🚨 Erreurs Courantes

### Erreur: "No Authorization header"
- ❌ L'intercepteur n'est pas enregistré
- ❌ Le token n'est pas stocké après le login
- ❌ Le token est stocké avec une mauvaise clé

### Erreur: "Invalid format"
- ❌ Le header n'a pas le format `Bearer TOKEN`
- ❌ Il y a un espace en trop: `Bearer  TOKEN` (double espace)
- ❌ Le mot "Bearer" est mal écrit

### Erreur: 403 Forbidden
- ❌ Le token est expiré
- ❌ Le token est invalide
- ❌ L'utilisateur n'existe plus dans la base de données

---

## 📞 Besoin d'Aide?

Si le problème persiste, partagez:
1. Le code de votre intercepteur
2. Le code de votre service de commande
3. Une capture d'écran des headers dans Network (DevTools)
