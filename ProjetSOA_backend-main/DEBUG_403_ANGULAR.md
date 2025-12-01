# 🔍 Debug 403 - Angular vers Backend

## 🎯 Problème Actuel

Vous recevez un **403 Forbidden** depuis Angular, mais les headers CORS sont présents. Cela signifie que **le token JWT n'est pas envoyé ou n'est pas valide**.

---

## ✅ Vérifications à faire

### 1. Vérifier que le token est dans localStorage

**Ouvrez la console du navigateur (F12) et tapez :**

```javascript
console.log('Token:', localStorage.getItem('token'));
console.log('User ID:', localStorage.getItem('userId'));
```

**Résultat attendu :**
```
Token: eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjIsInN1YiI6ImFiaXJAZXhhbXBsZS5jb20iLCJpYXQiOjE3MzI4OTU2NjUsImV4cCI6MTczMjk4MjA2NX0...
User ID: 2
```

**Si le token est null ou undefined :**
→ Vous devez vous reconnecter

---

### 2. Vérifier que l'intercepteur ajoute le token

**Dans la console du navigateur (F12) → Onglet Network :**

1. Cliquez sur la requête `POST cart/add/2?quantite=1`
2. Regardez les **Request Headers**
3. Cherchez le header `Authorization`

**Ce que vous devriez voir :**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Si le header Authorization est absent :**
→ L'intercepteur ne fonctionne pas

---

### 3. Vérifier que le token n'a pas expiré

**Dans la console du navigateur, décodez le token :**

```javascript
const token = localStorage.getItem('token');
if (token) {
  const payload = JSON.parse(atob(token.split('.')[1]));
  const exp = new Date(payload.exp * 1000);
  const now = new Date();
  console.log('Token expire le:', exp);
  console.log('Date actuelle:', now);
  console.log('Token expiré?', exp < now);
}
```

**Si le token est expiré :**
→ Vous devez vous reconnecter

---

## 🔧 Solutions

### Solution 1 : Reconnectez-vous

1. **Allez sur la page de connexion**
2. **Connectez-vous avec vos identifiants**
3. **Vérifiez que le token est sauvegardé** :
   ```javascript
   console.log(localStorage.getItem('token'));
   ```
4. **Réessayez d'ajouter au panier**

---

### Solution 2 : Vérifier l'intercepteur HTTP

**Fichier : `src/app/interceptors/auth.interceptor.ts`**

Assurez-vous que l'intercepteur est bien configuré :

```typescript
import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('token');
  
  console.log('🔍 Interceptor - Token:', token ? 'Présent' : 'Absent');
  
  if (token) {
    const clonedRequest = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
    
    console.log('✅ Interceptor - Header ajouté:', clonedRequest.headers.get('Authorization'));
    
    return next(clonedRequest);
  }
  
  console.log('⚠️ Interceptor - Pas de token, requête non modifiée');
  return next(req);
};
```

**Fichier : `src/app/app.config.ts`**

Vérifiez que l'intercepteur est bien enregistré :

```typescript
import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { authInterceptor } from './interceptors/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(
      withInterceptors([authInterceptor])  // ✅ Intercepteur enregistré
    )
  ]
};
```

---

### Solution 3 : Tester avec un token manuel

**Dans votre service Angular, ajoutez temporairement le token en dur :**

```typescript
// panier.service.ts
addToCart(produitId: number, quantite: number = 1) {
  const token = localStorage.getItem('token');
  
  console.log('🔍 Service - Token:', token);
  
  return this.http.post(
    `${this.apiUrl}/cart/add/${produitId}?quantite=${quantite}`,
    {},
    {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    }
  );
}
```

---

### Solution 4 : Vérifier le service d'authentification

**Fichier : `auth.service.ts`**

Assurez-vous que le token est bien sauvegardé après la connexion :

```typescript
login(email: string, password: string): Observable<any> {
  return this.http.post(`${this.apiUrl}/auth/login`, { email, password })
    .pipe(
      tap(response => {
        console.log('✅ Login réussi:', response);
        console.log('✅ Token:', response.token);
        console.log('✅ User ID:', response.id);
        
        // Sauvegarder le token
        localStorage.setItem('token', response.token);
        localStorage.setItem('userId', response.id.toString());
        
        console.log('✅ Token sauvegardé dans localStorage');
      })
    );
}
```

---

## 🧪 Test Complet

### Étape 1 : Vider le localStorage

```javascript
// Dans la console du navigateur
localStorage.clear();
console.log('localStorage vidé');
```

### Étape 2 : Se reconnecter

1. Allez sur la page de connexion
2. Connectez-vous
3. Vérifiez dans la console :
   ```javascript
   console.log('Token:', localStorage.getItem('token'));
   console.log('User ID:', localStorage.getItem('userId'));
   ```

### Étape 3 : Tester l'ajout au panier

1. Allez sur la liste des produits
2. Cliquez sur "Ajouter au panier"
3. Ouvrez la console (F12) → Network
4. Vérifiez la requête POST :
   - **Request Headers** doit contenir `Authorization: Bearer ...`
   - **Response** doit être 200 OK

---

## 📊 Checklist de Diagnostic

- [ ] **Token présent dans localStorage** ?
  ```javascript
  localStorage.getItem('token')
  ```

- [ ] **Token non expiré** ?
  ```javascript
  const payload = JSON.parse(atob(token.split('.')[1]));
  new Date(payload.exp * 1000) > new Date()
  ```

- [ ] **Intercepteur configuré** dans `app.config.ts` ?

- [ ] **Header Authorization présent** dans la requête (F12 → Network) ?

- [ ] **Backend redémarré** avec les dernières modifications ?

---

## 🎯 Test avec cURL (pour isoler le problème)

**Testez directement avec cURL pour vérifier que le backend fonctionne :**

```bash
# 1. Connexion
curl -X POST http://localhost:9108/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"abir@example.com","password":"votre_mot_de_passe"}'

# Copiez le token de la réponse

# 2. Ajouter au panier
curl -X POST "http://localhost:9108/cart/add/2?quantite=1" \
  -H "Authorization: Bearer VOTRE_TOKEN_ICI" \
  -v
```

**Si cURL fonctionne mais pas Angular :**
→ Le problème vient du frontend (token non envoyé)

**Si cURL ne fonctionne pas non plus :**
→ Le problème vient du backend (token invalide ou endpoint mal configuré)

---

## 💡 Solution Rapide

**Ajoutez des logs partout pour débugger :**

### Dans l'intercepteur
```typescript
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('token');
  console.log('🔍 [Interceptor] URL:', req.url);
  console.log('🔍 [Interceptor] Token:', token ? 'Présent ✅' : 'Absent ❌');
  
  if (token) {
    const clonedRequest = req.clone({
      setHeaders: { Authorization: `Bearer ${token}` }
    });
    console.log('✅ [Interceptor] Header ajouté');
    return next(clonedRequest);
  }
  
  return next(req);
};
```

### Dans le service
```typescript
addToCart(produitId: number, quantite: number = 1) {
  console.log('🛒 [Service] Ajout au panier - Produit:', produitId, 'Quantité:', quantite);
  console.log('🔑 [Service] Token:', localStorage.getItem('token') ? 'Présent ✅' : 'Absent ❌');
  
  return this.http.post(
    `${this.apiUrl}/cart/add/${produitId}?quantite=${quantite}`,
    {}
  ).pipe(
    tap(response => console.log('✅ [Service] Réponse:', response)),
    catchError(error => {
      console.error('❌ [Service] Erreur:', error);
      return throwError(() => error);
    })
  );
}
```

---

## 🎉 Résultat Attendu

Après avoir suivi ces étapes, vous devriez voir dans la console :

```
🔍 [Interceptor] URL: http://localhost:9108/cart/add/2?quantite=1
🔍 [Interceptor] Token: Présent ✅
✅ [Interceptor] Header ajouté
🛒 [Service] Ajout au panier - Produit: 2 Quantité: 1
🔑 [Service] Token: Présent ✅
✅ [Service] Réponse: {id: 1, lignesPanier: [...], total: 59.98}
```

Et dans le Network (F12) :
```
POST http://localhost:9108/cart/add/2?quantite=1
Status: 200 OK ✅
Request Headers:
  Authorization: Bearer eyJhbGciOiJIUzI1NiJ9... ✅
```

---

## 📞 Si le problème persiste

Partagez :
1. Le résultat de `localStorage.getItem('token')` dans la console
2. Les Request Headers de la requête (F12 → Network)
3. Le code de votre intercepteur
4. Le code de votre service panier

Je pourrai alors identifier précisément le problème ! 🔍
