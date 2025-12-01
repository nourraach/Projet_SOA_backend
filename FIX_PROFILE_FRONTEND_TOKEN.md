# 🔧 Fix: Token JWT non envoyé depuis le Frontend

## ❌ Problème Identifié

Le backend retourne **403 Forbidden** avec le message:
```
❌ No Authorization header or invalid format
```

**Cause:** Le frontend Angular n'envoie pas le token JWT dans le header `Authorization`.

---

## ✅ Solution: Vérifier l'Intercepteur Angular

### 1. Vérifier que le token existe

Ouvrez la console du navigateur (F12) et tapez:
```javascript
console.log('Token:', localStorage.getItem('token'));
console.log('CurrentUser:', localStorage.getItem('currentUser'));
```

**Résultat attendu:**
```
Token: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
CurrentUser: {"id":2,"nom":"Raach","email":"nourraach89@gmail.com","role":"USER"}
```

Si le token est `null`, **reconnectez-vous** (logout puis login).

---

### 2. Vérifier l'Intercepteur HTTP

Votre fichier `auth.interceptor.ts` doit ressembler à ceci:

```typescript
import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('token');
  
  // Logs pour debugging
  console.log('🔍 [Interceptor] URL:', req.url);
  console.log('🔑 [Interceptor] Token:', token ? 'Présent ✅' : 'Absent ❌');
  
  if (token) {
    const clonedRequest = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
    console.log('✅ [Interceptor] Header Authorization ajouté');
    return next(clonedRequest);
  }
  
  console.log('⚠️ [Interceptor] Pas de token, requête sans Authorization');
  return next(req);
};
```

---

### 3. Vérifier l'enregistrement de l'Intercepteur

Dans `app.config.ts`:

```typescript
import { ApplicationConfig } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { authInterceptor } from './interceptors/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient(withInterceptors([authInterceptor]))  // ⭐ IMPORTANT
  ]
};
```

---

### 4. Vérifier le Service Profile

Votre `profile.service.ts` ou les appels HTTP ne doivent PAS ajouter manuellement le header Authorization (l'intercepteur le fait automatiquement):

```typescript
// ✅ BON - Laisser l'intercepteur gérer le token
updateProfile(userId: number, data: any): Observable<any> {
  return this.http.put(`${this.apiUrl}/api/users/${userId}`, data);
}

// ❌ MAUVAIS - Ne pas ajouter manuellement le header
updateProfile(userId: number, data: any): Observable<any> {
  const headers = new HttpHeaders({
    'Authorization': `Bearer ${token}`  // ❌ Conflit avec l'intercepteur
  });
  return this.http.put(`${this.apiUrl}/api/users/${userId}`, data, { headers });
}
```

---

## 🔄 Solution Rapide

### Étape 1: Redémarrer Angular
```bash
# Arrêter le serveur Angular (Ctrl+C)
# Puis redémarrer
ng serve
```

### Étape 2: Vider le cache du navigateur
1. Ouvrez DevTools (F12)
2. Clic droit sur le bouton de rafraîchissement
3. Sélectionnez "Vider le cache et actualiser de force"

### Étape 3: Se reconnecter
1. Cliquez sur "Déconnexion"
2. Reconnectez-vous avec vos identifiants
3. Vérifiez que le token est bien sauvegardé (console: `localStorage.getItem('token')`)

### Étape 4: Tester le profil
1. Allez sur `/profile`
2. Cliquez sur "Modifier"
3. Changez votre nom
4. Cliquez sur "Enregistrer"

---

## 🧪 Test Manuel dans la Console

Pour vérifier que le backend fonctionne, testez manuellement dans la console du navigateur:

```javascript
const token = localStorage.getItem('token');
const userId = JSON.parse(localStorage.getItem('currentUser')).id;

fetch(`http://localhost:9104/api/users/${userId}`, {
  method: 'PUT',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    nom: 'Test Nom',
    email: 'nourraach89@gmail.com'
  })
})
.then(r => r.json())
.then(data => console.log('✅ Profil mis à jour:', data))
.catch(err => console.error('❌ Erreur:', err));
```

**Si ce test fonctionne** → Le problème est dans l'intercepteur Angular
**Si ce test échoue** → Le problème est dans le backend ou le token est invalide

---

## 🔍 Vérifier les Logs de la Console

Quand vous essayez de modifier le profil, vous devriez voir dans la console:

```
🔍 [Interceptor] URL: http://localhost:9104/api/users/2
🔑 [Interceptor] Token: Présent ✅
✅ [Interceptor] Header Authorization ajouté
```

**Si vous ne voyez PAS ces logs** → L'intercepteur n'est pas appelé
**Si vous voyez "Token: Absent ❌"** → Reconnectez-vous

---

## 🚨 Si l'Intercepteur ne fonctionne pas

### Solution Alternative: Ajouter le header manuellement

Créez un service `profile.service.ts`:

```typescript
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ProfileService {
  private apiUrl = 'http://localhost:9104';

  constructor(private http: HttpClient) {}

  private getAuthHeaders(): { headers: HttpHeaders } {
    const token = localStorage.getItem('token');
    
    if (!token) {
      throw new Error('Non authentifié');
    }
    
    return {
      headers: new HttpHeaders({
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      })
    };
  }

  updateProfile(userId: number, data: any): Observable<any> {
    return this.http.put(
      `${this.apiUrl}/api/users/${userId}`, 
      data, 
      this.getAuthHeaders()
    );
  }

  changePassword(userId: number, passwords: any): Observable<any> {
    return this.http.put(
      `${this.apiUrl}/api/users/${userId}/password`, 
      passwords, 
      this.getAuthHeaders()
    );
  }
}
```

Puis utilisez ce service dans votre composant:

```typescript
import { ProfileService } from '../../services/profile.service';

export class ProfileComponent {
  constructor(private profileService: ProfileService) {}

  updateProfile() {
    this.profileService.updateProfile(this.user.id, {
      nom: this.user.nom,
      email: this.user.email
    }).subscribe({
      next: () => {
        this.message = 'Profil mis à jour avec succès !';
        this.success = true;
      },
      error: (err) => {
        this.message = err.error?.message || 'Erreur lors de la mise à jour';
        this.success = false;
      }
    });
  }
}
```

---

## 📋 Checklist de Diagnostic

- [ ] Token existe dans localStorage
- [ ] Intercepteur enregistré dans app.config.ts
- [ ] Logs de l'intercepteur apparaissent dans la console
- [ ] Angular redémarré
- [ ] Cache du navigateur vidé
- [ ] Utilisateur reconnecté
- [ ] Test manuel dans la console réussi

---

## 🎯 Résumé

**Backend:** ✅ Fonctionne correctement (UserController créé, endpoints prêts)
**Frontend:** ❌ N'envoie pas le token JWT

**Solution:** Vérifier et corriger l'intercepteur HTTP Angular, ou ajouter manuellement le header Authorization dans les requêtes.

Une fois le token correctement envoyé, le profil fonctionnera parfaitement! 🚀
