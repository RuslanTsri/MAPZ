# Stage 1: Verify tests using Node.js 24
FROM node:24-alpine AS test
WORKDIR /app
COPY package.json ./
COPY src ./src
COPY tests ./tests
COPY samples ./samples
RUN node --test tests/uc.test.mjs tests/lab10.test.mjs

# Stage 2: Serve static Tempo Metrics prototype with Nginx
FROM nginx:1.27-alpine AS runtime
COPY index.html styles.css /usr/share/nginx/html/
COPY src /usr/share/nginx/html/src
COPY assets /usr/share/nginx/html/assets
COPY samples /usr/share/nginx/html/samples
EXPOSE 80
HEALTHCHECK --interval=15s --timeout=3s --start-period=5s --retries=3 \
  CMD wget -q --spider http://127.0.0.1/ || exit 1
