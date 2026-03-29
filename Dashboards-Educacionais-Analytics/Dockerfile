# Estágio de build
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
# Argumento opcional para construir com URL da API diferente, se necessário
ARG VITE_API_BASE_URL=http://localhost:8080
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL
RUN npm run build

# Estágio de produção com Nginx
FROM nginx:alpine
# Copia o build do Vite para a pasta de HTML do Nginx
COPY --from=builder /app/dist /usr/share/nginx/html
# Copia a configuração customizada do Nginx para suportar SPA (React Router)
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
