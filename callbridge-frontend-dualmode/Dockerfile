# ---- Build stage ----------------------------------------------------------
FROM node:24-alpine AS build
WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY . .

# Relative URLs keep the browser talking to nginx, which proxies to the backend.
ARG REACT_APP_API_BASE=/api
ARG REACT_APP_WS_URL=/ws
ENV REACT_APP_API_BASE=$REACT_APP_API_BASE
ENV REACT_APP_WS_URL=$REACT_APP_WS_URL

RUN npm run build

# ---- Runtime stage --------------------------------------------------------
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/build /usr/share/nginx/html

EXPOSE 80
