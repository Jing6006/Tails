# Tails

Tails is a training and student management system with a Spring Boot backend, a Vue 3 admin/student web client, and a WeChat Mini Program client.

## Modules

- `tails-admin/` - Spring Boot 3 backend, MyBatis, Redis, MySQL, WebSocket, OpenAPI.
- `ui/` - Vue 3 + Vite web client for admin and student portals.
- `wechat-miniapp/` - Native WeChat Mini Program student client.
- `sql/` - Database schema and migration scripts.

## Requirements

- JDK 17 or newer
- Maven wrapper from `tails-admin/`
- Node.js 18 or newer
- MySQL 8 compatible database
- Redis 6 compatible server

## Backend

```powershell
cd tails-admin
$env:TAILS_DB_URL="jdbc:mysql://127.0.0.1:3306/tails?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
$env:TAILS_DB_USERNAME="root"
$env:TAILS_DB_PASSWORD="your_password"
$env:TAILS_REDIS_HOST="127.0.0.1"
.\mvnw.cmd spring-boot:run
```

Optional integrations are configured with environment variables:

- `TAILS_OSS_ENDPOINT`, `TAILS_OSS_BUCKET`, `TAILS_OSS_REGION`, `TAILS_OSS_ACCESS_KEY_ID`, `TAILS_OSS_ACCESS_KEY_SECRET`
- `TAILS_AMAP_KEY`
- `TAILS_DEEPSEEK_API_KEY`, `TAILS_DEEPSEEK_API_URL`, `TAILS_DEEPSEEK_MODEL`

## Web Client

```powershell
cd ui
npm install
Copy-Item .env.example .env
npm run dev
```

The Vite dev server proxies `/api` to `VITE_BACKEND_HOST:VITE_BACKEND_PORT`.

## Mini Program

Open `wechat-miniapp/` in WeChat DevTools. Update `app.js` `globalData.baseUrl` to your backend host before preview or release.

## Open Source Readiness

Before publishing a fresh public repository:

- Rotate any Aliyun OSS, AMap, WeChat, database, or AI provider credentials that were ever committed.
- Recreate the repository from clean source or purge secret history with a history rewrite tool.
- Do not publish `.idea/`, `.claude/`, `target/`, `node_modules/`, `dist/`, run logs, or the `项目详情/` personal documents.
- Replace personal or real sample data in `sql/tails.sql` with anonymized seed data.
- Decide whether `tails-admin/` and `ui/` should be ordinary directories or documented submodules. The current parent repository records them as gitlinks but has no `.gitmodules`.

## License

MIT. See `LICENSE`.
