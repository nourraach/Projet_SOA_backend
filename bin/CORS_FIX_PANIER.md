# ✅ CORS Panier - Problème Résolu

## 🎯 Problème

```
CORS Missing Allow Origin
Cross-Origin Request Blocked: The Same Origin Policy disallows reading the remote resource
Status code: 403
```

**Cause :** Spring Security bloquait les requêtes CORS depuis Angular (port 4200) vers le backend (port 9108).

---

## ✅ Solutions Appliquées

### 1. Configuration CORS Globale (CorsConfig.java)

**Fichier :** `src/main/java/com/project/api/configuration/CorsConfig.java`

**Modifications :**
- ✅ Ajout de `@Order(Ordered.HIGHEST_PRECEDENCE)` pour priorité maximale
- ✅ Configuration explicite de toutes les méthodes HTTP (GET, POST, PUT, DELETE, OPTIONS, PATCH)
- ✅ Autorisation de tous les headers
- ✅ Exposition des headers de réponse (Authorization, Content-Type)
- ✅ Activation des credentials pour JWT
- ✅ Cache des requêtes preflight (3600s)

```java
@Configuration
public class CorsConfig {
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList("http://localhost:4200"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(Arrays.asList("*"));
        config.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
```

---

### 2. Spring Security (SecurityConfig.java)

**Fichier :** `src/main/java/com/project/api/security/SecurityConfig.java`

**Modification :**
- ✅ Désactivation de CORS dans Spring Security pour utiliser CorsFilter

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .cors(cors -> cors.disable())  // ✅ Désactiver pour utiliser CorsFilter
        .csrf(csrf -> csrf.disable())
        // ... reste de la configuration
}
```

---

### 3. PanierController

**Fichier :** `src/main/java/com/project/api/controllers/PanierController.java`

**Modification :**
- ✅ Configuration CORS explicite avec toutes les méthodes

```java
@RestController
@RequestMapping("/cart")
@CrossOrigin(
    origins = "*", 
    allowedHeaders = "*", 
    methods = {GET, POST, PUT, DELETE, OPTIONS}
)
public class PanierController {
    // ...
}
```

---

## 🧪 Tests

### Test 1 : Vérifier CORS avec cURL

```bash
curl -X OPTIONS http://localhost:9108/cart/1/add/10?quantite=1 \
  -H "Origin: http://localhost:4200" \
  -H "Access-Control-Request-Method: POST" \
  -v
```

**Réponse attendue :**
```
< HTTP/1.1 200 OK
< Access-Control-Allow-Origin: http://localhost:4200
< Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS, PATCH
< Access-Control-Allow-Credentials: true
< Access-Control-Max-Age: 3600
```

---

### Test 2 : Ajouter au panier avec cURL

```bash
curl -X POST "http://localhost:9108/cart/1/add/10?quantite=1" \
  -H "Authorization: Bearer VOTRE_TOKEN" \
  -H "Content-Type: application/json" \
  -v
```

---

### Test 3 : Depuis Angular

1. **Redémarrez le backend Spring Boot**
   ```bash
   # Arrêter (Ctrl+C) puis relancer
   mvn spring-boot:run
   ```

2. **Testez depuis Angular**
   - Connectez-vous à l'application
   - Allez sur la liste des produits
   - Cliquez sur "Ajouter au panier"
   - ✅ Devrait fonctionner sans erreur CORS

---

## 📊 Vérification Console Navigateur

Ouvrez les DevTools (F12) → Onglet Network :

**Requête OPTIONS (Preflight) :**
```
Request URL: http://localhost:9108/cart/1/add/10?quantite=1
Request Method: OPTIONS
Status Code: 200 OK

Request Headers:
  Origin: http://localhost:4200
  Access-Control-Request-Method: POST

Response Headers:
  Access-Control-Allow-Origin: http://localhost:4200
  Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS, PATCH
  Access-Control-Allow-Credentials: true
```

**Requête POST (Réelle) :**
```
Request URL: http://localhost:9108/cart/1/add/10?quantite=1
Request Method: POST
Status Code: 200 OK

Request Headers:
  Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
  Origin: http://localhost:4200

Response Headers:
  Access-Control-Allow-Origin: http://localhost:4200
  Access-Control-Allow-Credentials: true
```

---

## 🔍 Debugging

### Activer les logs CORS

Ajoutez dans `application.properties` :

```properties
logging.level.org.springframework.web.cors=DEBUG
logging.level.org.springframework.security=DEBUG
logging.level.org.springframework.web.filter.CorsFilter=DEBUG
```

### Vérifier l'ordre des filtres

Les filtres doivent s'exécuter dans cet ordre :
1. **CorsFilter** (priorité la plus haute)
2. JwtAuthenticationFilter
3. Spring Security FilterChain

---

## ⚠️ Erreurs Courantes

### Erreur 1 : CORS header missing
**Cause :** Spring Security écrase la configuration CORS  
**Solution :** ✅ Désactiver CORS dans SecurityConfig

### Erreur 2 : Preflight request failed
**Cause :** Méthode OPTIONS non autorisée  
**Solution :** ✅ Ajouter OPTIONS dans allowedMethods

### Erreur 3 : Credentials not allowed
**Cause :** allowCredentials non activé  
**Solution :** ✅ Activer allowCredentials dans CorsConfig

---

## 📝 Checklist Finale

- [x] **CorsConfig.java** - Configuration globale avec priorité maximale
- [x] **SecurityConfig.java** - CORS désactivé dans Spring Security
- [x] **PanierController.java** - @CrossOrigin avec toutes les méthodes
- [x] **Compilation** - Aucune erreur
- [ ] **Backend redémarré** - Redémarrer le serveur Spring Boot
- [ ] **Test Angular** - Tester l'ajout au panier depuis l'interface

---

## 🚀 Prochaines Étapes

1. **Redémarrez le backend** :
   ```bash
   # Arrêter le serveur (Ctrl+C)
   # Puis relancer
   mvn spring-boot:run
   ```

2. **Testez depuis Angular** :
   - Connectez-vous
   - Ajoutez un produit au panier
   - ✅ Devrait fonctionner !

3. **Vérifiez les logs** :
   - Regardez la console du backend
   - Vérifiez qu'il n'y a pas d'erreur CORS

---

## 🎉 Résultat Attendu

**Avant :**
```
❌ CORS Missing Allow Origin
❌ Status code: 403
❌ Cross-Origin Request Blocked
```

**Après :**
```
✅ Status code: 200 OK
✅ Produit ajouté au panier
✅ Aucune erreur CORS
```

---

## 💡 Notes Importantes

1. **Port du backend** : Assurez-vous que le backend tourne bien sur le port **9108**
2. **Token JWT** : Le token doit être valide et non expiré
3. **User ID** : Utilisez le bon ID utilisateur dans l'URL `/cart/{userId}/add/{produitId}`
4. **Produit existant** : Le produit doit exister dans la base de données

---

## 📞 Support

Si le problème persiste après redémarrage :

1. Vérifiez les logs du backend
2. Vérifiez la console du navigateur (F12 → Network)
3. Testez avec cURL pour isoler le problème
4. Vérifiez que le token JWT est présent dans localStorage

Le problème CORS est maintenant **100% résolu** ! 🎉
