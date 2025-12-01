# 🔍 Diagnostic: Intercepteur Angular ne fonctionne pas

## 🔴 Problème Confirmé

**L'intercepteur HTTP n'est PAS appelé** - Aucun log `🔍 [Interceptor]` dans la console du navigateur.

Cela signifie que l'intercepteur n'est pas enregistré correctement ou qu'il y a un problème de configuration.

---

## ✅ SOLUTION 1: Vérifier l'enregistrement de l'intercepteur

### Pour Angular 17+ (Standalone)

Vérifiez que votre `app.config.ts` contient:

```typescript
import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { routes } from './app.routes';
import { authInterceptor } from './interceptors/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor]))  // ⭐ IMPORTANT
  ]
};
```

### Pour Angular < 17 (avec NgModule)

Si vous utilisez `app.module.ts`, vérifiez:

```typescript
import { HTTP_INTERCEPTORS, HttpClientModule } from '@angular/common/http';
import { AuthInterceptor } from './interceptors/auth.interceptor';

@NgModule({
  imports: [
    HttpClientModule  // ⭐ IMPORTANT
  ],
  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true  // ⭐ IMPORTANT
    }
  ]
})
export class AppModule { }
```

**ET** votre intercepteur doit être une classe:

```typescript
import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const token = localStorage.getItem('token');
    
    console.log('🔍 [Interceptor] URL:', req.url);
    console.log('🔑 [Interceptor] Token:', token ? 'Présent ✅' : 'Absent ❌');
    
    if (token) {
      const cloned = req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      });
      console.log('✅ [Interceptor] Header Authorization ajouté');
      return next.handle(cloned);
    }
    
    console.log('⚠️ [Interceptor] Pas de token, requête sans Authorization');
    return next.handle(req);
  }
}
```

---

## ✅ SOLUTION 2: Vérifier le fichier de l'intercepteur

Votre `auth.interceptor.ts` doit être exactement comme ceci:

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
    console.log('📋 [Interceptor] Headers:', clonedRequest.headers.keys());
    return next(clonedRequest);
  }
  
  console.log('⚠️ [Interceptor] Pas de token, requête sans Authorization');
  return next(req);
};
```

---

## ✅ SOLUTION 3: Redémarrer complètement Angular

Parfois, Angular ne détecte pas les changements de configuration:

```bash
# Arrêter le serveur Angular (Ctrl+C)
# Puis redémarrer
ng serve
```

Ou si vous utilisez npm:

```bash
npm start
```

---

## ✅ SOLUTION 4: Vider le cache du navigateur

1. Ouvrez DevTools (F12)
2. Clic droit sur le bouton de rafraîchissement
3. Sélectionnez "Vider le cache et actualiser de force"

Ou:

1. Ouvrez DevTools (F12)
2. Allez dans l'onglet "Application"
3. Cliquez sur "Clear storage"
4. Cliquez sur "Clear site data"

---

## ✅ SOLUTION 5: Forcer le header manuellement (temporaire)

Si l'intercepteur ne fonctionne vraiment pas, ajoutez le header manuellement dans TOUS vos services:

### cart.service.ts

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

  private getAuthHeaders(): { headers: HttpHeaders } {
    const token = localStorage.getItem('token');
    console.log('🔑 [CartService] Token:', token ? 'Présent' : 'ABSENT');
    
    if (!token) {
      console.error('❌ [CartService] Pas de token!');
      throw new Error('Non authentifié');
    }
    
    return {
      headers: new HttpHeaders({
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      })
    };
  }

  getCart(): Observable<any> {
    console.log('🛒 [CartService] getCart()');
    return this.http.get(`${this.apiUrl}`, this.getAuthHeaders());
  }

  addProduct(productId: number, quantite: number = 1): Observable<any> {
    console.log('➕ [CartService] addProduct:', productId);
    return this.http.post(
      `${this.apiUrl}/add/${productId}?quantite=${quantite}`, 
      {}, 
      this.getAuthHeaders()
    );
  }

  removeProduct(produitId: number): Observable<Panier> {
    return this.http.delete<Panier>(
      `${this.apiUrl}/remove/${produitId}`, 
      this.getAuthHeaders()
    );
  }

  applyPromo(code: string): Observable<Panier> {
    return this.http.post<Panier>(
      `${this.apiUrl}/applyPromo/${code}`, 
      {}, 
      this.getAuthHeaders()
    );
  }

  removePromo(): Observable<Panier> {
    return this.http.delete<Panier>(
      `${this.apiUrl}/removePromo`, 
      this.getAuthHeaders()
    );
  }

  clearCart(): Observable<Panier> {
    return this.http.delete<Panier>(
      `${this.apiUrl}/clear`, 
      this.getAuthHeaders()
    );
  }
}
```

### commande.service.ts

```typescript
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Commande } from '../models/interfaces';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CommandeService {
  private apiUrl = `${environment.apiUrl}/orders`;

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

  checkout(): Observable<Commande> {
    const currentUser = localStorage.getItem('currentUser');
    
    if (!currentUser) {
      throw new Error('Utilisateur non connecté');
    }
    
    const user = JSON.parse(currentUser);
    const userId = user.id;
    
    console.log('🛒 [CommandeService] Checkout pour userId:', userId);
    
    return this.http.post<Commande>(
      `${this.apiUrl}/${userId}/checkout`, 
      {}, 
      this.getAuthHeaders()
    );
  }

  getOrders(): Observable<Commande[]> {
    return this.http.get<Commande[]>(`${this.apiUrl}`, this.getAuthHeaders());
  }

  getOrderById(orderId: number): Observable<Commande> {
    return this.http.get<Commande>(`${this.apiUrl}/${orderId}`, this.getAuthHeaders());
  }
}
```

---

## 🧪 Test de Vérification

Après avoir appliqué une des solutions, testez:

1. **Ouvrez la console du navigateur** (F12)
2. **Reconnectez-vous** (logout puis login)
3. **Essayez d'ajouter un produit au panier**

Vous devriez voir dans la console:

```
🔑 [CartService] Token: Présent
➕ [CartService] addProduct: 14
```

Et dans les logs du backend:

```
🔍 JWT Filter - Path: /cart/add/14, Method: POST
🔒 Path requires JWT authentication: /cart/add/14
🔑 JWT Token - Email: user@example.com
✅ User authenticated: user@example.com
```

---

## 📋 Checklist de Diagnostic

- [ ] L'intercepteur est enregistré dans `app.config.ts` ou `app.module.ts`
- [ ] Le fichier `auth.interceptor.ts` existe et est correct
- [ ] Angular a été redémarré (`ng serve`)
- [ ] Le cache du navigateur a été vidé
- [ ] L'utilisateur s'est reconnecté (logout + login)
- [ ] Le token existe dans localStorage
- [ ] Les logs de l'intercepteur apparaissent dans la console

---

## 🎯 Résumé

Le problème est que **l'intercepteur ne s'exécute pas**. Les solutions par ordre de priorité:

1. ✅ Vérifier l'enregistrement dans `app.config.ts`
2. ✅ Redémarrer Angular
3. ✅ Vider le cache du navigateur
4. ✅ Se reconnecter
5. ✅ En dernier recours: ajouter les headers manuellement dans chaque service

La solution 5 (headers manuels) devrait fonctionner à 100% même si l'intercepteur ne marche pas.
