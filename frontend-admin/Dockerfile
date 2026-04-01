# ================================
# Link Frontend Admin
# Supports ARM64 (Apple Silicon) and AMD64
# ================================

# Stage 1: Build
FROM --platform=$BUILDPLATFORM node:20-alpine AS builder

WORKDIR /app

# Copy package files
COPY package*.json ./

# Install dependencies
RUN npm install --registry=https://registry.npmmirror.com

# Copy source code
COPY . .

# Build
RUN npm run build

# Stage 2: Runtime with Nginx
FROM nginx:1.25-alpine

LABEL maintainer="Link Team"
LABEL description="Link Admin Frontend"

# Copy custom nginx config
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy built files
COPY --from=builder /app/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
