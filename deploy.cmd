@echo off
REM Script de déploiement pour Windows
REM Usage: deploy.cmd [dev|prod|stop|clean]

SET ENV=%1
IF "%ENV%"=="" SET ENV=dev

echo ========================================
echo   Deploiement E-Commerce Application
echo ========================================
echo Environnement: %ENV%
echo.

IF "%ENV%"=="dev" GOTO dev
IF "%ENV%"=="prod" GOTO prod
IF "%ENV%"=="stop" GOTO stop
IF "%ENV%"=="clean" GOTO clean
IF "%ENV%"=="logs" GOTO logs
IF "%ENV%"=="restart" GOTO restart
IF "%ENV%"=="status" GOTO status
GOTO usage

:dev
echo Mode developpement
docker-compose up -d
echo.
echo Application demarree!
echo Backend: http://localhost:9104
echo Frontend: http://localhost:4200
echo PostgreSQL: localhost:5432
echo.
echo Voir les logs: docker-compose logs -f
GOTO end

:prod
echo Mode production
docker-compose -f docker-compose.yml up -d --build
echo.
echo Application deployee en production!
echo Backend: http://localhost:9104
echo Frontend: http://localhost:4200
GOTO end

:stop
echo Arret de l'application
docker-compose down
echo Application arretee
GOTO end

:clean
echo Nettoyage complet (supprime les donnees)
SET /P CONFIRM=Etes-vous sur? (Y/N):
IF /I "%CONFIRM%"=="Y" (
    docker-compose down -v
    docker system prune -f
    echo Nettoyage termine
) ELSE (
    echo Annule
)
GOTO end

:logs
echo Affichage des logs
docker-compose logs -f
GOTO end

:restart
echo Redemarrage de l'application
docker-compose restart
echo Application redemarree
GOTO end

:status
echo Etat des services
docker-compose ps
GOTO end

:usage
echo Usage: deploy.cmd [dev^|prod^|stop^|clean^|logs^|restart^|status]
echo.
echo Commandes disponibles:
echo   dev      - Demarrer en mode developpement
echo   prod     - Demarrer en mode production
echo   stop     - Arreter l'application
echo   clean    - Nettoyer completement (supprime les donnees)
echo   logs     - Afficher les logs
echo   restart  - Redemarrer l'application
echo   status   - Afficher l'etat des services
GOTO end

:end
