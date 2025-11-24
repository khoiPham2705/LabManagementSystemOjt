# # Multi-stage build for React frontend
# FROM node:20-alpine AS builder

# WORKDIR /app

# # Copy package files
# COPY package*.json ./

# # Install dependencies
# RUN npm ci

# # Copy source code
# COPY . .

# # Build with Vite only, skip TypeScript type checking
# RUN npx vite build

# # Production stage with Nginx
# FROM nginx:alpine

# # Copy built files from builder stage
# COPY --from=builder /app/dist /usr/share/nginx/html

# # Copy custom nginx configuration (optional)
# # COPY nginx.conf /etc/nginx/conf.d/default.conf

# # Expose port
# EXPOSE 80

# # Start Nginx
# CMD ["nginx", "-g", "daemon off;"]
