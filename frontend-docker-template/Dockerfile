# Dockerfile pour Frontend Angular
# À placer dans le dossier de votre projet Angular

# Stage 1: Build de l'application Angular
FROM node:18-alpine AS build

WORKDIR /app

# Copier les fichiers de dépendances
COPY package*.json ./

# Installer les dépendances
RUN npm ci --legacy-peer-deps

# Copier le code source
COPY . .

# Build de production
# Remplacez 'votre-app-name' par le nom de votre projet Angular
RUN npm run build -- --configuration production

# Stage 2: Servir avec Nginx
FROM nginx:alpine

# Copier les fichiers buildés
# Remplacez 'votre-app-name' par le nom de votre projet Angular
COPY --from=build /app/dist/votre-app-name /usr/share/nginx/html

# Copier la configuration Nginx personnalisée
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Exposer le port 80
EXPOSE 80

# Démarrer Nginx
CMD ["nginx", "-g", "daemon off;"]
