# Guide de Déploiement Docker - E-Commerce Application

## 📋 Prérequis

- Docker Desktop installé (Windows/Mac) ou Docker Engine (Linux)
- Docker Compose installé
- Au moins 2GB de RAM disponible

## 🚀 Démarrage Rapide

### 1. Backend + PostgreSQL

```bash
# Construire et démarrer tous les services
docker-compose up -d

# Voir les logs
docker-compose logs -f

# Voir les logs d'un service spécifique
docker-compose logs -f backend
docker-compose logs -f postgres
```

### 2. Vérifier que tout fonctionne

```bash
# Vérifier l'état des conteneurs
docker-compose ps

# Tester le backend
curl http://localhost:9104/api/produits

# Tester PostgreSQL
docker exec -it ecommerce-postgres psql -U postgres -d DBprojet -c "SELECT COUNT(*) FROM produit;"
```

## 🛠️ Commandes Utiles

### Gestion des conteneurs

```bash
# Arrêter tous les services
docker-compose down

# Arrêter et supprimer les volumes (⚠️ supprime les données)
docker-compose down -v

# Redémarrer un service
docker-compose restart backend

# Reconstruire les images
docker-compose build

# Reconstruire et redémarrer
docker-compose up -d --build
```

### Logs et Debugging

```bash
# Voir les logs en temps réel
docker-compose logs -f

# Voir les 100 dernières lignes
docker-compose logs --tail=100

# Accéder au shell du conteneur backend
docker exec -it ecommerce-backend sh

# Accéder à PostgreSQL
docker exec -it ecommerce-postgres psql -U postgres -d DBprojet
```

### Base de données

```bash
# Backup de la base de données
docker exec ecommerce-postgres pg_dump -U postgres DBprojet > backup.sql

# Restaurer la base de données
docker exec -i ecommerce-postgres psql -U postgres DBprojet < backup.sql

# Exécuter un script SQL
docker exec -i ecommerce-postgres psql -U postgres DBprojet < insert_produits.sql
```

## 📦 Structure des Fichiers Docker

```
projet/
├── Dockerfile                          # Image du backend
├── .dockerignore                       # Fichiers à ignorer
├── docker-compose.yml                  # Orchestration des services
├── insert_produits.sql                 # Données initiales
└── src/main/resources/
    └── application-prod.properties     # Config production
```

## 🔧 Configuration

### Variables d'environnement

Vous pouvez créer un fichier `.env` à la racine pour personnaliser :

```env
# Database
POSTGRES_DB=DBprojet
POSTGRES_USER=postgres
POSTGRES_PASSWORD=votre_mot_de_passe

# Backend
SERVER_PORT=9104
JWT_SECRET=votre_secret_jwt

# Mail
SPRING_MAIL_USERNAME=votre_email@gmail.com
SPRING_MAIL_PASSWORD=votre_app_password
```

Puis modifier `docker-compose.yml` pour utiliser :
```yaml
env_file:
  - .env
```

## 🌐 Frontend Angular (à ajouter)

### 1. Créer le Dockerfile pour Angular

Créez `frontend/Dockerfile` :

```dockerfile
# Stage 1: Build
FROM node:18-alpine AS build
WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY . .
RUN npm run build --prod

# Stage 2: Serve with Nginx
FROM nginx:alpine
COPY --from=build /app/dist/votre-app /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

### 2. Créer nginx.conf

Créez `frontend/nginx.conf` :

```nginx
server {
    listen 80;
    server_name localhost;
    root /usr/share/nginx/html;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://backend:9104;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
    }
}
```

### 3. Décommenter dans docker-compose.yml

```yaml
frontend:
  build:
    context: ./frontend
    dockerfile: Dockerfile
  container_name: ecommerce-frontend
  restart: unless-stopped
  ports:
    - "4200:80"
  depends_on:
    - backend
  networks:
    - ecommerce-network
```

## 🔒 Sécurité en Production

### Recommandations :

1. **Ne jamais commiter les secrets** dans Git
   - Utilisez des variables d'environnement
   - Utilisez Docker secrets ou un gestionnaire de secrets

2. **Changer les mots de passe par défaut**
   ```bash
   # Générer un mot de passe sécurisé
   openssl rand -base64 32
   ```

3. **Utiliser HTTPS en production**
   - Ajoutez un reverse proxy (Nginx/Traefik)
   - Configurez SSL/TLS avec Let's Encrypt

4. **Limiter les ressources**
   ```yaml
   deploy:
     resources:
       limits:
         cpus: '1'
         memory: 1G
       reservations:
         cpus: '0.5'
         memory: 512M
   ```

## 📊 Monitoring

### Ajouter Spring Boot Actuator

Dans `pom.xml` :
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Dans `application-prod.properties` :
```properties
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=always
```

Accéder aux métriques :
```bash
curl http://localhost:9104/actuator/health
curl http://localhost:9104/actuator/metrics
```

## 🚢 Déploiement en Production

### Option 1: VPS (DigitalOcean, AWS EC2, etc.)

```bash
# Sur le serveur
git clone votre-repo
cd votre-repo
docker-compose -f docker-compose.prod.yml up -d
```

### Option 2: Cloud Platform

- **AWS ECS/Fargate** : Utilisez les images Docker
- **Google Cloud Run** : Déployez directement depuis le Dockerfile
- **Azure Container Instances** : Déployez avec Azure CLI
- **Heroku** : Utilisez le Dockerfile avec `heroku.yml`

### Option 3: Kubernetes

Créez des manifests Kubernetes à partir de vos images Docker.

## 🐛 Troubleshooting

### Le backend ne démarre pas

```bash
# Vérifier les logs
docker-compose logs backend

# Vérifier que PostgreSQL est prêt
docker-compose logs postgres

# Redémarrer les services
docker-compose restart
```

### Erreur de connexion à la base de données

```bash
# Vérifier que PostgreSQL est accessible
docker exec ecommerce-backend ping postgres

# Vérifier les variables d'environnement
docker exec ecommerce-backend env | grep SPRING_DATASOURCE
```

### Port déjà utilisé

```bash
# Trouver le processus utilisant le port
netstat -ano | findstr :9104  # Windows
lsof -i :9104                 # Mac/Linux

# Changer le port dans docker-compose.yml
ports:
  - "9105:9104"  # Port externe:Port interne
```

## 📝 Checklist de Déploiement

- [ ] Tester localement avec Docker
- [ ] Vérifier que tous les services démarrent
- [ ] Tester les endpoints API
- [ ] Vérifier les logs (pas d'erreurs)
- [ ] Configurer les variables d'environnement de production
- [ ] Changer tous les mots de passe par défaut
- [ ] Configurer les backups de la base de données
- [ ] Mettre en place le monitoring
- [ ] Configurer HTTPS
- [ ] Tester la restauration depuis un backup

## 🎯 Prochaines Étapes

1. Ajouter le frontend Angular
2. Configurer un reverse proxy (Nginx/Traefik)
3. Mettre en place CI/CD (GitHub Actions, GitLab CI)
4. Ajouter des tests automatisés
5. Configurer le monitoring (Prometheus, Grafana)
