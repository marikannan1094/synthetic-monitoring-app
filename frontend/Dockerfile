# Stage 1: Build React/Vite/TypeScript static assets
FROM node:20-alpine AS build

WORKDIR /app

# Copy package config first to leverage Docker layer caching
COPY package.json package-lock.json ./
RUN npm ci

# Copy project configuration and sources
COPY tsconfig*.json vite.config.ts index.html ./
COPY src ./src

# Accept the API Base URL at build-time
ARG VITE_API_BASE_URL
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL

# Build the project (dist/ folder output)
RUN npm run build

# Stage 2: Serve the static files using Nginx
FROM nginx:alpine

# Copy the built output files from build stage to Nginx target root
COPY --from=build /app/dist /usr/share/nginx/html

# Replace the default Nginx config with our SPA-routing config
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
