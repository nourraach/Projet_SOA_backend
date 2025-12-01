# 📋 Spécification Complète des Endpoints Backend

## 🔐 Base URL
```
http://localhost:9104
```

---

## 1️⃣ AUTHENTIFICATION (Public)

### Login
```http
POST /api/auth/login
Content-Type: application/json

Body:
{
  "email": "user@example.com",
  "password": "password123"
}

Response 200:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "email": "user@example.com",
  "nom": "Doe",
  "prenom": "John"
}
```

### Register
```http
POST /api/auth/register
Content-Type: application/json

Body:
{
  "email": "newuser@example.com",
  "password": "password123",
  "nom": "Doe",
  "prenom": "Jane"
}

Response 200:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 2,
  "email": "newuser@example.com",
  "nom": "Doe",
  "prenom": "Jane"
}
```

---

## 2️⃣ PRODUITS (Public)

### Liste tous les produits
```http
GET /api/produits

Response 200:
[
  {
    "idProduit": 1,
    "libelle": "Crème Hydratante",
    "prix_unitaires": 29.99,
    "marque": "L'Oréal",
    "image": "url_image",
    "categorie": {
      "idCat": 1,
      "nom_Cat": "Soins du visage"
    }
  }
]
```

### Produit par ID
```http
GET /api/produits/{id}

Response 200:
{
  "idProduit": 1,
  "libelle": "Crème Hydratante",
  "descriptionCourte": "Hydrate en profondeur",
  "descriptionLongue": "Description complète...",
  "prix_unitaires": 29.99,
  "marque": "L'Oréal",
  "ingredients": "Aqua, Glycerin...",
  "image": "url_image",
  "note": 4.5,
  "hypoallergenique": true,
  "typePeau": "Tous types",
  "paysOrigine": "France",
  "categorie": {
    "idCat": 1,
    "nom_Cat": "Soins du visage"
  }
}
```

### Produits par catégorie
```http
GET /api/produits/categorie/{categorieId}

Response 200: [array of products]
```

---

## 3️⃣ CATÉGORIES (Public)

### Liste toutes les catégories
```http
GET /api/categories

Response 200:
[
  {
    "idCat": 1,
    "nom_Cat": "Soins du visage"
  },
  {
    "idCat": 2,
    "nom_Cat": "Maquillage"
  }
]
```

---

## 4️⃣ PANIER (Authentifié - Nécessite JWT)

⚠️ **IMPORTANT:** Tous ces endpoints nécessitent le header:
```
Authorization: Bearer YOUR_JWT_TOKEN
```

### Voir mon panier
```http
GET /cart
Authorization: Bearer YOUR_JWT_TOKEN

Response 200:
{
  "idPanier": 1,
  "total": 89.97,
  "remise": 0,
  "totalFinal": 89.97,
  "lignesPanier": [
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
  ],
  "codePromo": null
}
```

### Ajouter un produit au panier
```http
POST /cart/add/{produitId}?quantite=1
Authorization: Bearer YOUR_JWT_TOKEN

Response 200: [Panier object]
```

### Retirer un produit du panier
```http
DELETE /cart/remove/{produitId}
Authorization: Bearer YOUR_JWT_TOKEN

Response 200: [Panier object]
```

### Appliquer un code promo
```http
POST /cart/applyPromo/{code}
Authorization: Bearer YOUR_JWT_TOKEN

Response 200: [Panier object with discount]
```

### Retirer le code promo
```http
DELETE /cart/removePromo
Authorization: Bearer YOUR_JWT_TOKEN

Response 200: [Panier object]
```

### Vider le panier
```http
DELETE /cart/clear
Authorization: Bearer YOUR_JWT_TOKEN

Response 200: [Empty Panier object]
```

---

## 5️⃣ COMMANDES (Authentifié - Nécessite JWT)

⚠️ **IMPORTANT:** Tous ces endpoints nécessitent le header:
```
Authorization: Bearer YOUR_JWT_TOKEN
```

### Passer une commande (Checkout)
```http
POST /orders/checkout
Authorization: Bearer YOUR_JWT_TOKEN

Response 200:
{
  "idCommande": 1,
  "dateCommande": "2025-11-30T19:00:00",
  "statut": "EN_ATTENTE",
  "montantTotal": 89.97,
  "lignesCommande": [
    {
      "id": 1,
      "produit": {
        "idProduit": 1,
        "libelle": "Crème Hydratante"
      },
      "quantite": 3,
      "prixUnitaire": 29.99,
      "sousTotal": 89.97
    }
  ]
}
```

### Liste de mes commandes
```http
GET /orders
Authorization: Bearer YOUR_JWT_TOKEN

Response 200: [array of orders]
```

### Détails d'une commande
```http
GET /orders/{orderId}
Authorization: Bearer YOUR_JWT_TOKEN

Response 200: [Order object]
```

---

## 6️⃣ FAVORIS (Authentifié - Nécessite JWT)

⚠️ **IMPORTANT:** Tous ces endpoints nécessitent le header:
```
Authorization: Bearer YOUR_JWT_TOKEN
```

### Liste de mes favoris
```http
GET /api/favoris
Authorization: Bearer YOUR_JWT_TOKEN

Response 200:
[
  {
    "id": 1,
    "produit": {
      "idProduit": 1,
      "libelle": "Crème Hydratante",
      "prix_unitaires": 29.99,
      "image": "url_image"
    },
    "dateAjout": "2025-11-30T10:00:00"
  }
]
```

### Ajouter aux favoris
```http
POST /api/favoris/produit/{produitId}
Authorization: Bearer YOUR_JWT_TOKEN

Response 200:
{
  "id": 1,
  "produit": {...},
  "dateAjout": "2025-11-30T19:00:00"
}
```

### Retirer des favoris
```http
DELETE /api/favoris/produit/{produitId}
Authorization: Bearer YOUR_JWT_TOKEN

Response 204: No Content
```

### Vérifier si un produit est en favori
```http
GET /api/favoris/produit/{produitId}/check
Authorization: Bearer YOUR_JWT_TOKEN

Response 200:
{
  "isFavorite": true
}
```

### Nombre de favoris
```http
GET /api/favoris/count
Authorization: Bearer YOUR_JWT_TOKEN

Response 200:
{
  "count": 5
}
```

---

## 🔧 Configuration Angular Requise

### 1. Intercepteur HTTP (auth.interceptor.ts)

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

### 2. Enregistrement dans app.config.ts (Angular 17+)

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

### 3. Service d'Authentification (auth.service.ts)

```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:9104/api/auth';

  constructor(private http: HttpClient) {}

  login(email: string, password: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/login`, { email, password })
      .pipe(
        tap(response => {
          // Sauvegarder le token
          localStorage.setItem('token', response.token);
          localStorage.setItem('userId', response.userId);
          localStorage.setItem('userEmail', response.email);
        })
      );
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('userEmail');
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem('token');
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }
}
```

### 4. Service Panier (cart.service.ts)

```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class CartService {
  private apiUrl = 'http://localhost:9104/cart';

  constructor(private http: HttpClient) {}

  getCart(): Observable<any> {
    return this.http.get(this.apiUrl);
  }

  addProduct(produitId: number, quantite: number = 1): Observable<any> {
    return this.http.post(`${this.apiUrl}/add/${produitId}?quantite=${quantite}`, {});
  }

  removeProduct(produitId: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/remove/${produitId}`);
  }

  clearCart(): Observable<any> {
    return this.http.delete(`${this.apiUrl}/clear`);
  }
}
```

### 5. Service Commande (order.service.ts)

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
    return this.http.post(`${this.apiUrl}/checkout`, {});
  }

  getMyOrders(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }

  getOrderById(orderId: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/${orderId}`);
  }
}
```

---

## 🚨 Erreurs Courantes et Solutions

### Erreur: "No Authorization header"
**Cause:** L'intercepteur n'ajoute pas le header
**Solution:** Vérifier que l'intercepteur est bien enregistré dans app.config.ts

### Erreur: "Invalid format"
**Cause:** Le format du header est incorrect
**Solution:** S'assurer que le format est `Bearer TOKEN` (avec un espace)

### Erreur: 403 Forbidden
**Cause:** Token expiré ou invalide
**Solution:** Se reconnecter pour obtenir un nouveau token

### Erreur: CORS
**Cause:** Le frontend n'est pas sur localhost:4200
**Solution:** Vérifier que votre app Angular tourne sur le bon port

---

## ✅ Test Rapide

Dans la console du navigateur (F12):

```javascript
// 1. Vérifier le token
console.log('Token:', localStorage.getItem('token'));

// 2. Tester une requête manuelle
fetch('http://localhost:9104/cart', {
  headers: {
    'Authorization': 'Bearer ' + localStorage.getItem('token')
  }
})
.then(r => r.json())
.then(data => console.log('Panier:', data))
.catch(err => console.error('Erreur:', err));
```

Si cette requête fonctionne dans la console mais pas dans Angular, le problème est dans l'intercepteur.
