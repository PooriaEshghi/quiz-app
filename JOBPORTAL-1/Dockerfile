# Multi-stage build per una Create React App.
# STAGE 1 ("build"): Node compila i sorgenti in file statici.
# STAGE 2 ("runtime"): Nginx serve SOLO i file statici -> immagine finale minuscola,
# senza Node né sorgenti a bordo.

# ---------- STAGE 1: build ----------
FROM node:20-alpine AS build
WORKDIR /app

# Copio PRIMA solo i manifest delle dipendenze: se non cambiano, Docker
# riusa la cache di "npm ci" anche quando modifico il codice (build più veloci).
COPY package.json package-lock.json ./
RUN npm ci

# Ora copio il resto del codice e genero la build di produzione in /app/build.
COPY . .
RUN npm run build

# ---------- STAGE 2: runtime ----------
FROM nginx:alpine AS runtime

# Config Nginx per una Single Page App (fallback su index.html per il routing).
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copio i file statici prodotti dallo stage "build" nella docroot di Nginx.
COPY --from=build /app/build /usr/share/nginx/html

# Nginx ascolta sulla 80 (il compose la pubblica come 3000 sull'host).
EXPOSE 80

# L'immagine nginx ha già il CMD giusto; lo esplicito per chiarezza.
CMD ["nginx", "-g", "daemon off;"]
