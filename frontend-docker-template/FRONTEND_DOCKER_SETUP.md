# Configuration Docker pour Frontend Angular

## 📋 Instructions d'Installation

### 1. Copier les fichiers dans votre projet Angular

Copiez ces fichiers à la racine de votre projet Angular :
- `Dockerfile`
- `nginx.conf`
- `.dockerignore`

### 2. Modifier le Dockerfile

Dans le `Dockerfile`, remplacez `votre-app-name` par le nom de votre projet Angular.

Pour trouver le nom de votre projet :
```bash
# Regardez dans angular.json
cat angular.json | grep "\"name\""
```

Ou vérifiez le dossier créé après le build :
```bash
npm run build
ls dist/
```

### 3. Configurer l'URL du backend

#### Option A : Utiliser le proxy Nginx (Recommandé pour Docker)

Le fichier `nginx.conf` fourni redirige automatiquement `/api` vers le backend.

Dans vos services Angular, utilisez :
```typescript
// environment.ts
export const environment = {
  production: false,
  apiUrl: '/api'  // Pas besoin de localhost:9104
};

// environment.prod.ts
export const environment = {
  production: true,
  apiUrl: '/api'
};
```

#### Option B : URL directe du backend

Modifiez `nginx.conf` pour permettre CORS, ou configurez l'URL du backend :
```typescript
export const environment = {
  production: true,
  apiUrl: 'http://backend:9104/api'  // Dans Docker
  // ou
  apiUrl: 'http://localhost:9104/api'  // En local
};
```

### 4. Tester localement

```bash
# Dans le dossier de votre projet Angular

# Build de l'image
docker build -t ecommerce-frontend .

# Lancer le conteneur
docker run -p 4200:80 ecommerce-frontend

# Accéder à l'application
# Ouvrir http://localhost:4200
```

### 5. Intégrer avec docker-compose

Décommentez la section `frontend` dans le fichier `docker-compose.yml` à la racine du projet :

```yaml
frontend:
  build:
    context: ./chemin-vers-votre-frontend  # Ajustez le chemin
    dockerfile: Dockerfile
  container_name: ecommerce-frontend
  restart: unless-stopped
  ports:
    - "4200:80"
  depends_on:
    - backend
  networks:
    - ecommerce-network
  environment:
    - API_URL=http://backend:9104
```

### 6. Lancer l'application complète

```bash
# À la racine du projet (où se trouve docker-compose.yml)
docker-compose up -d

# Vérifier que tout fonctionne
docker-compose ps
docker-compose logs -f frontend
```

## 🔧 Configuration Avancée

### Variables d'environnement dans Angular

Pour utiliser des variables d'environnement au runtime (pas au build) :

1. Créez `assets/config.json` :
```json
{
  "apiUrl": "${API_URL}"
}
```

2. Créez un script `env.sh` :
```bash
#!/bin/sh
# Remplacer les variables d'environnement dans config.json
envsubst < /usr/share/nginx/html/assets/config.json.template > /usr/share/nginx/html/assets/config.json
exec nginx -g 'daemon off;'
```

3. Modifiez le Dockerfile :
```dockerfile
FROM nginx:alpine
COPY --from=build /app/dist/votre-app /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY env.sh /docker-entrypoint.d/env.sh
RUN chmod +x /docker-entrypoint.d/env.sh
```

### Multi-stage avec différents environnements

```dockerfile
# Build pour dev
FROM node:18-alpine AS build-dev
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build -- --configuration development

# Build pour prod
FROM node:18-alpine AS build-prod
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build -- --configuration production

# Runtime
FROM nginx:alpine
ARG BUILD_ENV=prod
COPY --from=build-${BUILD_ENV} /app/dist/votre-app /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
```

Build avec :
```bash
docker build --build-arg BUILD_ENV=dev -t frontend:dev .
docker build --build-arg BUILD_ENV=prod -t frontend:prod .
```

## 🚀 Optimisations

### 1. Réduire la taille de l'image

```dockerfile
# Utiliser une image Nginx minimale
FROM nginx:alpine

# Supprimer les fichiers inutiles
RUN rm -rf /usr/share/nginx/html/*

# Copier uniquement les fichiers nécessaires
COPY --from=build /app/dist/votre-app /usr/share/nginx/html
```

### 2. Cache des dépendances npm

```dockerfile
# Copier d'abord package.json pour utiliser le cache Docker
COPY package*.json ./
RUN npm ci

# Puis copier le reste
COPY . .
```

### 3. Compression et optimisation Nginx

Ajoutez dans `nginx.conf` :
```nginx
# Compression Brotli (meilleure que gzip)
brotli on;
brotli_comp_level 6;
brotli_types text/plain text/css application/json application/javascript text/xml application/xml;

# Cache
location ~* \.(jpg|jpeg|png|gif|ico|css|js)$ {
    expires 1y;
    add_header Cache-Control "public, immutable";
}
```

## 🐛 Troubleshooting

### Erreur : Cannot find module

```bash
# Nettoyer et réinstaller
rm -rf node_modules package-lock.json
npm install
docker build --no-cache -t frontend .
```

### Erreur : CORS

Si vous avez des erreurs CORS :
1. Vérifiez que le proxy Nginx est bien configuré
2. Ou ajoutez CORS dans le backend Spring Boot (déjà fait normalement)

### L'application ne charge pas

```bash
# Vérifier les logs Nginx
docker logs ecommerce-frontend

# Vérifier que les fichiers sont bien copiés
docker exec ecommerce-frontend ls -la /usr/share/nginx/html

# Tester Nginx
docker exec ecommerce-frontend nginx -t
```

### Routes Angular ne fonctionnent pas

Vérifiez que `nginx.conf` contient :
```nginx
location / {
    try_files $uri $uri/ /index.html;
}
```

## 📦 Structure Finale

```
projet/
├── backend/
│   ├── Dockerfile
│   ├── .dockerignore
│   └── src/...
├── frontend/
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── .dockerignore
│   └── src/...
└── docker-compose.yml
```

## ✅ Checklist

- [ ] Dockerfile créé dans le projet Angular
- [ ] nginx.conf configuré
- [ ] .dockerignore créé
- [ ] Nom du projet Angular mis à jour dans Dockerfile
- [ ] Variables d'environnement configurées
- [ ] Test local réussi (`docker build` + `docker run`)
- [ ] Intégration dans docker-compose.yml
- [ ] Test complet avec `docker-compose up`
- [ ] Vérification des appels API
- [ ] Routes Angular fonctionnent correctement

## 🎯 Commandes Rapides

```bash
# Build
docker build -t ecommerce-frontend .

# Run standalone
docker run -p 4200:80 ecommerce-frontend

# Avec docker-compose
docker-compose up -d frontend

# Logs
docker-compose logs -f frontend

# Rebuild
docker-compose up -d --build frontend

# Shell dans le conteneur
docker exec -it ecommerce-frontend sh
```
