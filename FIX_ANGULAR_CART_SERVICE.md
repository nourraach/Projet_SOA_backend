# 🔧 FIX URGENT: CartService Angular

## 🔴 Problème Confirmé

Le backend reçoit la requête `POST /cart/add/14` mais **sans le header Authorization**.

```
? JWT Filter - Path: /cart/add/14, Method: POST
? Path requires JWT authentication: /cart/add/14
❌ No Authorization header or invalid format
```

---

## ✅ SOLUTION IMMÉDIATE

Remplacez **TOUT** le contenu de votre fichier `cart.service.ts` par ce code:

```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Panier } from '../models/interfaces';

@Injectable({
  providedIn: 'root'
})
export class CartService {
  private apiUrl = 'http://localhost:9104/cart';

  constructor(private http: HttpClient) {}

  getCart(): Observable<any> {
    console.log('🛒 [CartService] getCart()');
    return this.http.get(`${this.apiUrl}`);
  }

  addProduct(productId: number, quantite: number = 1): Observable<any> {
    console.log('➕ [CartService] addProduct:', productId, 'quantite:', quantite);
    console.log('🔑 [CartService] Token:', localStorage.getItem('token') ? 'Présent' : 'ABSENT');
    return this.http.post(`${this.apiUrl}/add/${productId}?quantite=${quantite}`, {});
  }

  removeProduct(produitId: number): Observable<Panier> {
    console.log('➖ [CartService] removeProduct:', produitId);
    return this.http.delete<Panier>(`${this.apiUrl}/remove/${produitId}`);
  }

  applyPromo(code: string): Observable<Panier> {
    console.log('🎟️ [CartService] applyPromo:', code);
    return this.http.post<Panier>(`${this.apiUrl}/applyPromo/${code}`, {});
  }

  removePromo(): Observable<Panier> {
    console.log('🗑️ [CartService] removePromo');
    return this.http.delete<Panier>(`${this.apiUrl}/removePromo`);
  }

  clearCart(): Observable<Panier> {
    console.log('🧹 [CartService] clearCart');
    return this.http.delete<Panier>(`${this.apiUrl}/clear`);
  }
}
```

---

## 🔍 Pourquoi ça va fonctionner?

1. **Suppression de `getHeaders()`** - Plus de conflit avec l'intercepteur
2. **Suppression de `withCredentials`** - Pas nécessaire ici
3. **L'intercepteur gère tout** - Il ajoute automatiquement `Authorization: Bearer TOKEN`
4. **Logs ajoutés** - Pour déboguer facilement

---

## 🧪 Test Après Modification

1. **Sauvegardez** le fichier `cart.service.ts`
2. **Rechargez** votre application Angular (Ctrl+R)
3. **Reconnectez-vous** (logout puis login)
4. **Essayez d'ajouter un produit au panier**

Dans la console du navigateur, vous devriez voir:

```
➕ [CartService] addProduct: 14 quantite: 1
🔑 [CartService] Token: Présent
🔍 [Interceptor] URL: http://localhost:9104/cart/add/14?quantite=1
🔑 [Interceptor] Token: Présent ✅
✅ [Interceptor] Header Authorization ajouté
```

---

## 🚨 Si ça ne fonctionne toujours pas

### Vérification 1: Le token existe-t-il?

Ouvrez la console (F12) et tapez:

```javascript
console.log('Token:', localStorage.getItem('token'));
console.log('CurrentUser:', localStorage.getItem('currentUser'));
```

Si le token est `null`, **reconnectez-vous**.

### Vérification 2: L'intercepteur est-il enregistré?

Vérifiez dans `app.config.ts`:

```typescript
export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient(withInterceptors([authInterceptor]))
  ]
};
```

### Vérification 3: Test manuel

Dans la console du navigateur:

```javascript
const token = localStorage.getItem('token');

fetch('http://localhost:9104/cart/add/14?quantite=1', {
  method: 'POST',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  },
  body: '{}'
})
.then(r => r.json())
.then(data => console.log('✅ Panier:', data))
.catch(err => console.error('❌ Erreur:', err));
```

Si ce test fonctionne, le problème est dans l'intercepteur Angular.

---

## 💡 Alternative: Forcer le header manuellement (temporaire)

Si la solution ci-dessus ne fonctionne pas, ajoutez temporairement le header manuellement:

```typescript
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Panier } from '../models/interfaces';

@Injectable({
  providedIn: 'root'
})
export class CartService {
  private apiUrl = 'http://localhost:9104/cart';

  constructor(private http: HttpClient) {}

  private getHeaders(): { headers: HttpHeaders } {
    const token = localStorage.getItem('token');
    return {
      headers: new HttpHeaders({
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      })
    };
  }

  getCart(): Observable<any> {
    return this.http.get(`${this.apiUrl}`, this.getHeaders());
  }

  addProduct(productId: number, quantite: number = 1): Observable<any> {
    return this.http.post(
      `${this.apiUrl}/add/${productId}?quantite=${quantite}`, 
      {}, 
      this.getHeaders()
    );
  }

  removeProduct(produitId: number): Observable<Panier> {
    return this.http.delete<Panier>(
      `${this.apiUrl}/remove/${produitId}`, 
      this.getHeaders()
    );
  }

  applyPromo(code: string): Observable<Panier> {
    return this.http.post<Panier>(
      `${this.apiUrl}/applyPromo/${code}`, 
      {}, 
      this.getHeaders()
    );
  }

  removePromo(): Observable<Panier> {
    return this.http.delete<Panier>(
      `${this.apiUrl}/removePromo`, 
      this.getHeaders()
    );
  }

  clearCart(): Observable<Panier> {
    return this.http.delete<Panier>(
      `${this.apiUrl}/clear`, 
      this.getHeaders()
    );
  }
}
```

**Note:** Cette solution ajoute le header manuellement au lieu de compter sur l'intercepteur. C'est moins élégant mais ça devrait fonctionner.

---

## 📋 Checklist Finale

- [ ] Token existe dans localStorage
- [ ] Intercepteur enregistré dans app.config.ts
- [ ] CartService simplifié (sans getHeaders avec withCredentials)
- [ ] Application Angular rechargée
- [ ] Utilisateur reconnecté (logout + login)
- [ ] Backend démarré sur port 9104

---

## 🎯 Résumé

Le problème est que le header `Authorization` n'est pas envoyé. La solution la plus simple est de laisser l'intercepteur gérer tout automatiquement en supprimant la méthode `getHeaders()` qui cause des conflits.
