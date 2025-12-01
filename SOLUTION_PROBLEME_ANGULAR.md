# 🔧 Solution au Problème de Commande Angular

## 📊 Analyse du Code Frontend

Votre code Angular est **presque parfait**! L'intercepteur fonctionne et ajoute bien le token.

### ✅ Ce qui fonctionne:
1. **AuthService** - Sauvegarde correctement le token et currentUser
2. **Intercepteur** - Ajoute automatiquement le header Authorization
3. **CommandeService** - Utilise correctement l'intercepteur (pas de headers manuels)

### ⚠️ Problème identifié:

**CartService ajoute manuellement le header Authorization** alors que l'intercepteur le fait déjà automatiquement. Cela peut causer des conflits ou des headers dupliqués.

---

## 🎯 SOLUTION: Simplifier CartService

### ❌ Code Actuel (Problématique)

```typescript
private getHeaders() {
  const token = localStorage.getItem('token');
  return {
    headers: new HttpHeaders({
      'Content-Type': 'application/json',
      ...(token ? { 'Authorization': `Bearer ${token}` } : {})
    }),
    withCredentials: true
  };
}

getCart(): Observable<any> {
  return this.http.get(`${this.apiUrl}`, this.getHeaders());
}
```

### ✅ Code Corrigé (Recommandé)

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

  // ✅ Laisser l'intercepteur gérer le token automatiquement
  getCart(): Observable<any> {
    return this.http.get(`${this.apiUrl}`);
  }

  addProduct(productId: number, quantite: number = 1): Observable<any> {
    return this.http.post(`${this.apiUrl}/add/${productId}?quantite=${quantite}`, {});
  }

  removeProduct(produitId: number): Observable<Panier> {
    return this.http.delete<Panier>(`${this.apiUrl}/remove/${produitId}`);
  }

  applyPromo(code: string): Observable<Panier> {
    return this.http.post<Panier>(`${this.apiUrl}/applyPromo/${code}`, {});
  }

  removePromo(): Observable<Panier> {
    return this.http.delete<Panier>(`${this.apiUrl}/removePromo`);
  }

  clearCart(): Observable<Panier> {
    return this.http.delete<Panier>(`${this.apiUrl}/clear`);
  }
}
```

---

## 🔍 Vérification: Que se passe-t-il dans la console?

Quand vous cliquez sur "Passer la commande", vous devriez voir dans la console du navigateur:

```
🛒 [CommandeService] Checkout - Token: Présent ✅
👤 [CommandeService] CurrentUser: Présent ✅
🆔 [CommandeService] UserId: 1
📡 [CommandeService] Calling: http://localhost:9104/orders/1/checkout
🔍 [Interceptor] URL: http://localhost:9104/orders/1/checkout
🔑 [Interceptor] Token: Présent ✅
✅ [Interceptor] Header Authorization ajouté
📋 [Interceptor] Headers: ['Authorization']
```

---

## 🚨 Si le problème persiste

### Test 1: Vérifier le token dans la console

Ouvrez la console du navigateur (F12) et tapez:

```javascript
console.log('Token:', localStorage.getItem('token'));
console.log('CurrentUser:', localStorage.getItem('currentUser'));
```

**Résultat attendu:**
```
Token: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
CurrentUser: {"id":1,"nom":"Doe","email":"user@example.com","role":"USER"}
```

### Test 2: Tester manuellement la requête

```javascript
const userId = JSON.parse(localStorage.getItem('currentUser')).id;
const token = localStorage.getItem('token');

fetch(`http://localhost:9104/orders/${userId}/checkout`, {
  method: 'POST',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
})
.then(r => r.json())
.then(data => console.log('✅ Commande:', data))
.catch(err => console.error('❌ Erreur:', err));
```

**Si ce test fonctionne** → Le problème est dans Angular
**Si ce test échoue** → Le problème est dans le backend ou le token est invalide

---

## 🔄 Autre Solution: Forcer le header dans CommandeService (temporaire)

Si simplifier CartService ne résout pas le problème, essayez d'ajouter explicitement le header dans CommandeService:

```typescript
checkout(): Observable<Commande> {
  const token = localStorage.getItem('token');
  const currentUser = localStorage.getItem('currentUser');
  
  if (!currentUser) {
    throw new Error('Utilisateur non connecté');
  }
  
  const user = JSON.parse(currentUser);
  const userId = user.id;
  
  // Ajouter explicitement le header
  const headers = new HttpHeaders({
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  });
  
  return this.http.post<Commande>(
    `${this.apiUrl}/${userId}/checkout`, 
    {}, 
    { headers }
  );
}
```

---

## 🎯 Vérification Backend

Le backend attend:
- **URL:** `POST http://localhost:9104/orders/{userId}/checkout`
- **Header:** `Authorization: Bearer TOKEN`
- **Body:** `{}` (vide)

Le backend retourne:
```json
{
  "idCommande": 1,
  "total": 89.97,
  "remise": 0,
  "totalFinal": 89.97,
  "dateCmd": "2025-11-30T19:00:00",
  "lignes": [...]
}
```

---

## 📝 Checklist Finale

- [ ] Le token existe dans localStorage
- [ ] Le currentUser existe dans localStorage avec un `id`
- [ ] L'intercepteur est bien enregistré dans `app.config.ts`
- [ ] CartService ne duplique PAS le header Authorization
- [ ] Les logs de l'intercepteur apparaissent dans la console
- [ ] Le backend est démarré sur le port 9104
- [ ] L'URL appelée est correcte: `/orders/{userId}/checkout`

---

## 💡 Conseil Final

Le code que vous avez partagé semble correct. Le problème est probablement:

1. **Token expiré** - Reconnectez-vous pour obtenir un nouveau token
2. **UserId incorrect** - Vérifiez que `currentUser.id` correspond à un utilisateur existant
3. **Panier vide** - Le backend rejette si le panier est vide

Essayez de vous reconnecter complètement (logout puis login) pour obtenir un token frais, puis réessayez de passer une commande.
