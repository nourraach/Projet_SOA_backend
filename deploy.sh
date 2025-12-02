#!/bin/bash

# Script de déploiement pour l'application E-Commerce
# Usage: ./deploy.sh [dev|prod|stop|clean]

set -e

ENV=${1:-dev}
PROJECT_NAME="ecommerce"

echo "🚀 Déploiement de l'application E-Commerce"
echo "📦 Environnement: $ENV"
echo ""

case $ENV in
  dev)
    echo "🔧 Mode développement"
    docker-compose up -d
    echo ""
    echo "✅ Application démarrée!"
    echo "📊 Backend: http://localhost:9104"
    echo "🌐 Frontend: http://localhost:4200"
    echo "🗄️  PostgreSQL: localhost:5432"
    echo ""
    echo "📝 Voir les logs: docker-compose logs -f"
    ;;
    
  prod)
    echo "🏭 Mode production"
    docker-compose -f docker-compose.yml up -d --build
    echo ""
    echo "✅ Application déployée en production!"
    echo "📊 Backend: http://localhost:9104"
    echo "🌐 Frontend: http://localhost:4200"
    ;;
    
  stop)
    echo "🛑 Arrêt de l'application"
    docker-compose down
    echo "✅ Application arrêtée"
    ;;
    
  clean)
    echo "🧹 Nettoyage complet (⚠️  supprime les données)"
    read -p "Êtes-vous sûr? (y/N) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
      docker-compose down -v
      docker system prune -f
      echo "✅ Nettoyage terminé"
    else
      echo "❌ Annulé"
    fi
    ;;
    
  logs)
    echo "📋 Affichage des logs"
    docker-compose logs -f
    ;;
    
  restart)
    echo "🔄 Redémarrage de l'application"
    docker-compose restart
    echo "✅ Application redémarrée"
    ;;
    
  status)
    echo "📊 État des services"
    docker-compose ps
    ;;
    
  *)
    echo "Usage: ./deploy.sh [dev|prod|stop|clean|logs|restart|status]"
    echo ""
    echo "Commandes disponibles:"
    echo "  dev      - Démarrer en mode développement"
    echo "  prod     - Démarrer en mode production"
    echo "  stop     - Arrêter l'application"
    echo "  clean    - Nettoyer complètement (supprime les données)"
    echo "  logs     - Afficher les logs"
    echo "  restart  - Redémarrer l'application"
    echo "  status   - Afficher l'état des services"
    exit 1
    ;;
esac
