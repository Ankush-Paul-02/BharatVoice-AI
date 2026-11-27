# Multi-stage build for BharatVoice AI zero-config companion web demo
FROM node:20-alpine AS builder

WORKDIR /app
COPY web-demo/package.json ./
RUN npm install
COPY web-demo/ ./
RUN npm run build

FROM node:20-alpine AS runner

WORKDIR /app
ENV NODE_ENV=production
ENV PORT=3000
ENV APP_MODE=demo
ENV SPEECH_PROVIDER=mock

COPY --from=builder /app/dist ./dist
COPY --from=builder /app/server.mjs ./server.mjs

EXPOSE 3000

CMD ["node", "server.mjs"]
