# 📦 Dépendances à ajouter dans pom.xml

## ⚠️ IMPORTANT: Ajoutez ces dépendances dans votre fichier `pom.xml`

Ouvrez le fichier `pom.xml` et ajoutez ces dépendances dans la section `<dependencies>`:

```xml
<!-- OAuth2 Client pour Google Login -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>

<!-- OAuth2 Resource Server -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>

<!-- Spring Boot Starter Mail (déjà présent normalement) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

## 📋 Fichiers créés

### Modèles
- ✅ `src/main/java/com/project/api/model/PasswordResetToken.java`

### Repositories
- ✅ `src/main/java/com/project/api/repository/PasswordResetTokenRepository.java`

### Services
- ✅ `src/main/java/com/project/api/services/EmailService.java`
- ✅ `src/main/java/com/project/api/services/PasswordResetService.java`
- ✅ `src/main/java/com/project/api/services/OAuth2Service.java`

### Contrôleurs
- ✅ `src/main/java/com/project/api/controllers/OAuth2LoginController.java`
- ✅ `src/main/java/com/project/api/controllers/AuthController.java` (mis à jour)

### Configuration
- ✅ `src/main/java/com/project/api/security/SecurityConfig.java` (mis à jour)
- ✅ `src/main/resources/application.properties` (mis à jour)

## 🔧 Configuration requise

### 1. Google Cloud Console

Pour activer Google Login, vous devez:

1. Aller sur https://console.cloud.google.com/
2. Créer un nouveau projet
3. Activer "Google+ API"
4. Créer des identifiants OAuth 2.0:
   - Type: Application Web
   - URI de redirection autorisés:
     - `http://localhost:9104/login/oauth2/code/google`
     - `http://localhost:4200`
5. Copier le **Client ID** et **Client Secret**
6. Les ajouter dans `application.properties`:
   ```properties
   spring.security.oauth2.client.registration.google.client-id=VOTRE_CLIENT_ID
   spring.security.oauth2.client.registration.google.client-secret=VOTRE_CLIENT_SECRET
   ```

### 2. Configuration Email (Gmail)

Le fichier `application.properties` contient déjà la configuration email:

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=springproject6@gmail.com
spring.mail.password=rqpx wait orfw hahm
```

**Note:** Le mot de passe utilisé est un "Mot de passe d'application" Gmail, pas votre mot de passe normal.

Pour créer un mot de passe d'application:
1. Allez dans votre compte Google
2. Sécurité → Validation en deux étapes (activez-la si nécessaire)
3. Mots de passe des applications → Générer
4. Utilisez ce mot de passe dans `application.properties`

## 🚀 Endpoints disponibles

### Mot de passe oublié

**Demander la réinitialisation:**
```http
POST http://localhost:9104/api/auth/forgot-password
Content-Type: application/json

{
  "email": "user@example.com"
}
```

**Réinitialiser le mot de passe:**
```http
POST http://localhost:9104/api/auth/reset-password
Content-Type: application/json

{
  "token": "le-token-recu-par-email",
  "newPassword": "nouveauMotDePasse123"
}
```

### Google Login

**Obtenir l'URL de connexion Google:**
```http
GET http://localhost:9104/api/auth/oauth2/google/url
```

**Callback après authentification Google:**
```http
GET http://localhost:9104/api/auth/oauth2/google/callback
```

## ✅ Prochaines étapes

1. **Ajoutez les dépendances** dans `pom.xml`
2. **Configurez Google Cloud Console** et ajoutez vos identifiants
3. **Redémarrez le serveur** Spring Boot
4. **Testez les endpoints** avec Postman
5. **Implémentez le frontend** Angular (voir le guide)

## 🧪 Test rapide

### Test mot de passe oublié (Postman)

1. **Demander la réinitialisation:**
```
POST http://localhost:9104/api/auth/forgot-password
Body: { "email": "votre@email.com" }
```

2. **Vérifiez votre email** pour recevoir le lien

3. **Réinitialisez le mot de passe:**
```
POST http://localhost:9104/api/auth/reset-password
Body: { 
  "token": "le-token-de-l-email", 
  "newPassword": "nouveauMDP123" 
}
```

## 📝 Notes importantes

- Le token de réinitialisation expire après **24 heures**
- L'email est envoyé depuis `springproject6@gmail.com`
- Le lien de réinitialisation pointe vers `http://localhost:4200/reset-password`
- Pour Google Login, vous devez configurer les identifiants OAuth2

## 🎯 Résumé

✅ Backend complet créé
✅ Endpoints de réinitialisation de mot de passe
✅ Service d'envoi d'emails configuré
✅ OAuth2 Google préparé (nécessite configuration)
✅ Sécurité mise à jour

Il ne reste plus qu'à:
1. Ajouter les dépendances dans pom.xml
2. Configurer Google Cloud Console
3. Redémarrer le serveur
4. Implémenter le frontend Angular
