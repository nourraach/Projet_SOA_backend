# 🐳 Docker Setup - E-Commerce Application

Configuration Docker complète pour l'application E-Commerce (Backend Spring Boot + Frontend Angular + PostgreSQL)

## 📁 Fichiers Créés

### Backend (Racine du projet)
- ✅ `Dockerfile` - Image Docker du backend Spring Boot
- ✅ `.dockerignore` - Fichiers à ignorer lors du build
- ✅ `docker-compose.yml` - Orchestration de tous les services
- ✅ `src/main/resources/application-prod.properties` - Configuration production
- ✅ `deploy.sh` / `deploy.cmd` - Scripts de déploiement

### Frontend (Template à copier)
- ✅ `frontend-docker-template/Dockerfile` - Image Docker Angular
- ✅ `frontend-docker-template/nginx.conf` - Configuration Nginx
- ✅ `frontend-docker-template/.dockerignore` - Fichiers à ignorer
- ✅ `frontend-docker-template/FRONTEND_DOCKER_SETUP.md` - Guide détaillé

### Documentation
- ✅ `DOCKER_DEPLOYMENT_GUIDE.md` - Guide complet de déploiement
- ✅ `DOCKER_README.md` - Ce fichier

## 🚀 Démarrage Rapide

### Option 1 : Backend + PostgreSQL uniquement

```bash
# Windows
deploy.cmd dev

# Linux/Mac
chmod +x deploy.sh
./deploy.sh dev
```

Ou manuellement :
```bash
docker-compose up -d
```

### Option 2 : Application complète (Backend + Frontend + PostgreSQL)

1. **Configurer le frontend** :
   - Copiez les fichiers de `frontend-docker-template/` dans votre projet Angular
   - Suivez les instructions dans `frontend-docker-template/FRONTEND_DOCKER_SETUP.md`
   - Modifiez `docker-compose.yml` pour décommenter la section `frontend`

2. **Lancer tout** :
```bash
docker-compose up -d
```

## 📊 Services Disponibles

| Service | URL | Description |
|---------|-----|-------------|
| Backend | http://localhost:9104 | API Spring Boot |
| Frontend | http://localhost:4200 | Application Angular |
| PostgreSQL | localhost:5432 | Base de données |
| Adminer | http://localhost:8080 | Interface DB (optionnel) |

## 🛠️ Commandes Utiles

### Gestion des services

```bash
# Démarrer
docker-compose up -d

# Arrêter
docker-compose down

# Redémarrer
docker-compose restart

# Voir l'état
docker-compose ps

# Voir les logs
docker-compose logs -f

# Logs d'un service spécifique
docker-compose logs -f backend
docker-compose logs -f postgres
```

### Build et Rebuild

```bash
# Rebuild une image
docker-compose build backend

# Rebuild et redémarrer
docker-compose up -d --build

# Rebuild sans cache
docker-compose build --no-cache
```

### Base de données

```bash
# Accéder à PostgreSQL
docker exec -it ecommerce-postgres psql -U postgres -d DBprojet

# Backup
docker exec ecommerce-postgres pg_dump -U postgres DBprojet > backup.sql

# Restaurer
docker exec -i ecommerce-postgres psql -U postgres DBprojet < backup.sql

# Insérer les produits
docker exec -i ecommerce-postgres psql -U postgres DBprojet < insert_produits.sql
```

## 🔧 Configuration

### Variables d'environnement

Créez un fichier `.env` à la racine :

```env
# Database
POSTGRES_DB=DBprojet
POSTGRES_USER=postgres
POSTGRES_PASSWORD=votre_mot_de_passe_securise

# Backend
SERVER_PORT=9104
JWT_SECRET=votre_secret_jwt_tres_long_et_securise

# Mail
SPRING_MAIL_USERNAME=votre_email@gmail.com
SPRING_MAIL_PASSWORD=votre_app_password

# Google reCAPTCHA
GOOGLE_RECAPTCHA_SECRET_KEY=votre_cle_recaptcha
```

Puis dans `docker-compose.yml`, ajoutez :
```yaml
services:
  backend:
    env_file:
      - .env
```

### Ports personnalisés

Modifiez dans `docker-compose.yml` :
```yaml
ports:
  - "VOTRE_PORT:9104"  # Backend
  - "VOTRE_PORT:80"    # Frontend
  - "VOTRE_PORT:5432"  # PostgreSQL
```

## 📦 Structure du Projet

```
projet-ecommerce/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   │           ├── application.properties
│   │           └── application-prod.properties
│   ├── Dockerfile
│   ├── .dockerignore
│   ├── pom.xml
│   └── mvnw
├── frontend/                    # Votre projet Angular
│   ├── src/
│   ├── Dockerfile              # À copier depuis frontend-docker-template/
│   ├── nginx.conf              # À copier depuis frontend-docker-template/
│   ├── .dockerignore           # À copier depuis frontend-docker-template/
│   └── package.json
├── docker-compose.yml
├── insert_produits.sql
├── deploy.sh
├── deploy.cmd
└── README.md
```

## 🔒 Sécurité

### ⚠️ Avant de déployer en production :

1. **Changez tous les mots de passe** :
   ```bash
   # Générer un mot de passe sécurisé
   openssl rand -base64 32
   ```

2. **Ne commitez JAMAIS** :
   - Les mots de passe
   - Les clés JWT
   - Les secrets API
   - Le fichier `.env`

3. **Ajoutez au `.gitignore`** :
   ```
   .env
   .env.local
   .env.*.local
   ```

4. **Utilisez des secrets Docker** (production) :
   ```yaml
   secrets:
     db_password:
       file: ./secrets/db_password.txt
   ```

## 🌐 Déploiement en Production

### Sur un VPS (DigitalOcean, AWS EC2, etc.)

```bash
# 1. Installer Docker et Docker Compose sur le serveur
curl -fsSL https://get.docker.com -o get-docker.sh
sh get-docker.sh

# 2. Cloner le projet
git clone votre-repo
cd votre-repo

# 3. Configurer les variables d'environnement
nano .env

# 4. Lancer l'application
docker-compose up -d

# 5. Configurer un reverse proxy (Nginx) avec SSL
# Voir DOCKER_DEPLOYMENT_GUIDE.md
```

### Avec CI/CD (GitHub Actions)

Créez `.github/workflows/deploy.yml` :
```yaml
name: Deploy to Production

on:
  push:
    branches: [ main ]

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      
      - name: Deploy to server
        uses: appleboy/ssh-action@master
        with:
          host: ${{ secrets.SERVER_HOST }}
          username: ${{ secrets.SERVER_USER }}
          key: ${{ secrets.SSH_PRIVATE_KEY }}
          script: |
            cd /path/to/app
            git pull
            docker-compose up -d --build
```

## 🐛 Troubleshooting

### Le backend ne démarre pas

```bash
# Vérifier les logs
docker-compose logs backend

# Vérifier que PostgreSQL est prêt
docker-compose logs postgres

# Redémarrer
docker-compose restart backend
```

### Erreur de connexion à la base de données

```bash
# Vérifier la connectivité
docker exec ecommerce-backend ping postgres

# Vérifier les variables d'environnement
docker exec ecommerce-backend env | grep SPRING_DATASOURCE
```

### Port déjà utilisé

```bash
# Windows
netstat -ano | findstr :9104

# Linux/Mac
lsof -i :9104

# Tuer le processus ou changer le port dans docker-compose.yml
```

### Problèmes de build

```bash
# Nettoyer tout
docker-compose down -v
docker system prune -a -f

# Rebuild from scratch
docker-compose build --no-cache
docker-compose up -d
```

## 📚 Documentation Complète

- 📖 **Guide de déploiement détaillé** : `DOCKER_DEPLOYMENT_GUIDE.md`
- 🎨 **Configuration frontend** : `frontend-docker-template/FRONTEND_DOCKER_SETUP.md`
- 🔧 **Configuration Spring Boot** : `src/main/resources/application-prod.properties`

## ✅ Checklist de Déploiement

### Développement Local
- [ ] Docker Desktop installé
- [ ] `docker-compose up -d` fonctionne
- [ ] Backend accessible sur http://localhost:9104
- [ ] PostgreSQL accessible
- [ ] Données de test insérées

### Frontend (si applicable)
- [ ] Fichiers Docker copiés dans le projet Angular
- [ ] Nom du projet mis à jour dans Dockerfile
- [ ] Build Docker réussit
- [ ] Frontend accessible sur http://localhost:4200
- [ ] Appels API fonctionnent

### Production
- [ ] Variables d'environnement configurées
- [ ] Mots de passe changés
- [ ] Secrets sécurisés (pas dans Git)
- [ ] HTTPS configuré
- [ ] Backups automatiques configurés
- [ ] Monitoring en place
- [ ] Logs centralisés

## 🎯 Prochaines Étapes

1. ✅ Tester localement avec Docker
2. ⬜ Configurer le frontend Angular
3. ⬜ Ajouter un reverse proxy (Nginx/Traefik)
4. ⬜ Configurer HTTPS avec Let's Encrypt
5. ⬜ Mettre en place CI/CD
6. ⬜ Configurer le monitoring (Prometheus/Grafana)
7. ⬜ Automatiser les backups

## 💡 Conseils

- **Développement** : Utilisez `docker-compose` pour un environnement cohérent
- **Production** : Utilisez des orchestrateurs (Kubernetes, Docker Swarm) pour la scalabilité
- **Monitoring** : Ajoutez Prometheus + Grafana pour surveiller vos services
- **Logs** : Centralisez avec ELK Stack (Elasticsearch, Logstash, Kibana)
- **Backups** : Automatisez les backups PostgreSQL quotidiens

## 📞 Support

Pour plus d'aide :
- Consultez `DOCKER_DEPLOYMENT_GUIDE.md` pour des instructions détaillées
- Vérifiez les logs : `docker-compose logs -f`
- Testez la santé des services : `docker-compose ps`

---

**Bon déploiement ! 🚀**
