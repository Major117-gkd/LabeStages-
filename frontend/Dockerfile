# ===== Stage 1: Build =====
FROM node:20-alpine AS builder
WORKDIR /app

# Copy package files first for dependency caching
COPY package.json package-lock.json ./
RUN npm ci --legacy-peer-deps

# Copy source and build for production
COPY . .
RUN npm run build -- --configuration production

# ===== Stage 2: Serve with Nginx =====
FROM nginx:alpine AS runtime

# Copy built Angular app
COPY --from=builder /app/dist/labe-stages-frontend /usr/share/nginx/html

# Copy custom nginx config for Angular routing support
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
