# Frontend CreditSim : pages statiques servies par Nginx, avec relais de /api vers le backend
FROM nginx:1.27-alpine

# Adresse du backend (nom du service dans docker-compose.yml), modifiable au lancement
ENV BACKEND_URL=http://backend:8080

# Le modèle est transformé en configuration (envsubst) au démarrage de l'image
COPY nginx.conf /etc/nginx/templates/default.conf.template

COPY *.html /usr/share/nginx/html/
COPY js/ /usr/share/nginx/html/js/
COPY client/ /usr/share/nginx/html/client/
COPY gestionnaire/ /usr/share/nginx/html/gestionnaire/
COPY admin/ /usr/share/nginx/html/admin/

EXPOSE 80
