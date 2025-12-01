# Documentation API - Guide Frontend

## Configuration de Base

**URL de base de l'API :** `http://localhost:9104`

**CORS :** Configuré pour accepter les requêtes depuis `http://localhost:4200` (Angular)

---

## 📦 Modèles de Données (Interfaces TypeScript)

### User
```typescript
interface User {
  id: number;
  nom: string;
  email: string;
}
```

### Categorie
```typescript
interface Categorie {
  idCat: number;
  nom_Cat: string;
  produits?: Produit[];
}
```

### Produit
```typescript
interface Produit {
  idProduit: number;
  libelle: string;
  prix_unitaires: number;
  image: string;
  descriptionCourte: string;
  descriptionLongue: string;
  marque: string;
  typePeau: string;           // "normal", "sec", "mixte", "sensible"
  paysOrigine: string;
  hypoallergenique: boolean;
  note: number;               // rating (ex: 4.5)
  ingredients: string;
}
```

### LignePanier
```typescript
interface LignePanier {
  id: number;
  produit: Produit;
  quantite: number;
  sousTotal: number;
}
```

### CodePromo
```typescript
interface CodePromo {
  code: string;
  pourcentage: number | null;  // ex: 10 pour 10%
  montantFixe: number | null;
  actif: boolean;
}
```

### Panier
```typescript
interface Panier {
  idPanier: number;
  total: number;
  remise: number;
  totalFinal: number;
  codePromo: CodePromo | null;
  lignes: LignePanier[];
}
```

### LigneCommande
```typescript
interface LigneCommande {
  id: number;
  produit: Produit;
  quantite: number;
  sousTotal: number;
}
```

### Commande
```typescript
interface Commande {
  idCommande: number;
  total: number;
  remise: number;
  totalFinal: number;
  dateCmd: string;  // ISO 8601 format
  lignes: LigneCommande[];
}
```

---

## 🔌 Endpoints API

### 1. USERS

#### Créer un utilisateur
```
POST /users
Content-Type: application/json

Body:
{
  "nom": "John Doe",
  "email": "john@example.com"
}

Response: User
```

#### Récupérer tous les utilisateurs
```
GET /users

Response: User[]
```

---

### 2. CATÉGORIES

#### Créer une catégorie
```
POST /api/categories
Content-Type: application/json

Body:
{
  "nom_Cat": "Soins du visage"
}

Response: Categorie
```

#### Récupérer toutes les catégories
```
GET /api/categories

Response: Categorie[]
```

#### Récupérer une catégorie par ID
```
GET /api/categories/{id}

Response: Categorie
```

#### Modifier une catégorie
```
PUT /api/categories/{id}
Content-Type: application/json

Body:
{
  "nom_Cat": "Nouveau nom"
}

Response: Categorie
```

#### Supprimer une catégorie
```
DELETE /api/categories/{id}

Response: "Categorie supprimée"
```

---

### 3. PRODUITS

#### Créer un produit
```
POST /api/produits/categorie/{idCat}
Content-Type: application/json

Body:
{
  "libelle": "Crème hydratante",
  "prix_unitaires": 29.99,
  "image": "url_image.jpg",
  "descriptionCourte": "Hydrate en profondeur",
  "descriptionLongue": "Description détaillée...",
  "marque": "L'Oréal",
  "typePeau": "normal",
  "paysOrigine": "France",
  "hypoallergenique": true,
  "note": 4.5,
  "ingredients": "Aqua, Glycerin..."
}

Response: Produit
```

#### Récupérer tous les produits
```
GET /api/produits

Response: Produit[]
```

#### Récupérer un produit par ID
```
GET /api/produits/{id}

Response: Produit
```

#### Modifier un produit
```
PUT /api/produits/{id}
Content-Type: application/json

Body: Produit (même structure que création)

Response: Produit
```

#### Supprimer un produit
```
DELETE /api/produits/{id}

Response: "Produit supprimé"
```

---

### 4. PANIER

#### Récupérer le panier d'un utilisateur
```
GET /cart/{userId}

Response: Panier
```

#### Ajouter un produit au panier
```
POST /cart/{userId}/add/{produitId}?quantite=2

Query params:
- quantite (optionnel, défaut: 1)

Response: Panier
```

#### Retirer un produit du panier
```
DELETE /cart/{userId}/remove/{produitId}

Response: Panier
```

#### Appliquer un code promo
```
POST /cart/{userId}/applyPromo/{code}

Exemple: POST /cart/1/applyPromo/PROMO10

Response: Panier
```

#### Retirer le code promo
```
DELETE /cart/{userId}/removePromo

Response: Panier
```

#### Vider le panier
```
DELETE /cart/{userId}/clear

Response: Panier
```

---

### 5. COMMANDES

#### Valider le panier (checkout)
```
POST /orders/{userId}/checkout

Response: Commande
```

---

## 💡 Exemples d'utilisation (Angular/TypeScript)

### Service Angular pour les Produits
```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ProduitService {
  private apiUrl = 'http://localhost:9104/api/produits';

  constructor(private http: HttpClient) {}

  getAllProduits(): Observable<Produit[]> {
    return this.http.get<Produit[]>(this.apiUrl);
  }

  getProduit(id: number): Observable<Produit> {
    return this.http.get<Produit>(`${this.apiUrl}/${id}`);
  }

  createProduit(produit: Produit, idCat: number): Observable<Produit> {
    return this.http.post<Produit>(`${this.apiUrl}/categorie/${idCat}`, produit);
  }

  updateProduit(id: number, produit: Produit): Observable<Produit> {
    return this.http.put<Produit>(`${this.apiUrl}/${id}`, produit);
  }

  deleteProduit(id: number): Observable<string> {
    return this.http.delete(`${this.apiUrl}/${id}`, { responseType: 'text' });
  }
}
```

### Service Angular pour le Panier
```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PanierService {
  private apiUrl = 'http://localhost:9104/cart';

  constructor(private http: HttpClient) {}

  getCart(userId: number): Observable<Panier> {
    return this.http.get<Panier>(`${this.apiUrl}/${userId}`);
  }

  addProduct(userId: number, produitId: number, quantite: number = 1): Observable<Panier> {
    return this.http.post<Panier>(
      `${this.apiUrl}/${userId}/add/${produitId}?quantite=${quantite}`,
      {}
    );
  }

  removeProduct(userId: number, produitId: number): Observable<Panier> {
    return this.http.delete<Panier>(`${this.apiUrl}/${userId}/remove/${produitId}`);
  }

  applyPromo(userId: number, code: string): Observable<Panier> {
    return this.http.post<Panier>(`${this.apiUrl}/${userId}/applyPromo/${code}`, {});
  }

  removePromo(userId: number): Observable<Panier> {
    return this.http.delete<Panier>(`${this.apiUrl}/${userId}/removePromo`);
  }

  clearCart(userId: number): Observable<Panier> {
    return this.http.delete<Panier>(`${this.apiUrl}/${userId}/clear`);
  }
}
```

### Service Angular pour les Commandes
```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class CommandeService {
  private apiUrl = 'http://localhost:9104/orders';

  constructor(private http: HttpClient) {}

  checkout(userId: number): Observable<Commande> {
    return this.http.post<Commande>(`${this.apiUrl}/${userId}/checkout`, {});
  }
}
```

---

## 🎯 Flux d'utilisation typique

1. **Afficher les produits**
   - `GET /api/categories` → Récupérer les catégories
   - `GET /api/produits` → Récupérer tous les produits

2. **Ajouter au panier**
   - `POST /cart/{userId}/add/{produitId}?quantite=1`

3. **Voir le panier**
   - `GET /cart/{userId}`

4. **Appliquer un code promo**
   - `POST /cart/{userId}/applyPromo/PROMO10`

5. **Valider la commande**
   - `POST /orders/{userId}/checkout`

---

## ⚠️ Notes importantes

- Tous les prix sont en `double` (nombres décimaux)
- Les IDs sont de type `Long` (nombres entiers)
- Les dates sont au format ISO 8601 (ex: "2024-01-15T14:30:00")
- Le panier est automatiquement créé s'il n'existe pas lors du premier appel
- Le checkout vide automatiquement le panier après création de la commande
- Les codes promo peuvent être en pourcentage OU montant fixe (pas les deux)

---

## 🔧 Configuration HttpClient dans Angular

N'oubliez pas d'importer `HttpClientModule` dans votre `app.module.ts` :

```typescript
import { HttpClientModule } from '@angular/common/http';

@NgModule({
  imports: [
    HttpClientModule,
    // autres imports...
  ]
})
export class AppModule { }
```
