FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM python:3.12-alpine
WORKDIR /app
COPY --from=build /app/dist ./dist
COPY servidor.py entrypoint.sh ./
ENV PORT=8080
CMD ["sh", "entrypoint.sh"]
