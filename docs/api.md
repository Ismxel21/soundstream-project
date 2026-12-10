# API de SoundStream (backend)

Backend en Java 17 sobre Tomcat 10.1 (Jakarta Servlet 6), autenticación por sesión y acceso a PostgreSQL por JDBC.
Responsable: Alessandro. Consumidor principal: Dome (frontend).

## Convenciones

- **Origen único:** el navegador llama con rutas relativas (`/api/...`). Todo pasa por Cloudflare Tunnel y Nginx, así que no se necesita CORS.
- **Rutas de Nginx:** `/` sirve el frontend estático, `/api/` se reenvía a Tomcat (`soundstream-api:8080`) y `/protected-media/` es interna (`internal;`), solo para `X-Accel-Redirect`.
- **Formato:** `application/json` en peticiones y respuestas, salvo `/api/audio/{id}` (ver sección 7).
- **Sesión:** la cookie de sesión la crea Tomcat en el login (`HttpOnly`). El navegador la envía solo, incluso en el reproductor `<audio>`.
- **Errores:** siempre JSON con el campo `error`, por ejemplo `{"error": "Session required"}`.
- **Endpoints protegidos:** responden `401` si no hay sesión.
- **Estado actual:** login, catálogo y búsqueda usan **datos de prueba** (usuario `demo`/`demo`, 5 canciones) hasta conectar PostgreSQL.

## 1. Estado del servicio

`GET /api/health` — público

Respuesta `200 OK`:

```json
{ "status": "UP", "service": "soundstream-api", "database": "UP" }
```

Mientras la base de datos no esté configurada (sin `DB_URL`), responde `200` con `"database": "NOT_CONFIGURED"`.

Respuesta `503 Service Unavailable` cuando PostgreSQL no responde:

```json
{ "status": "DOWN", "service": "soundstream-api", "database": "DOWN", "error": "Database connection unavailable" }
```

## 2. Iniciar sesión

`POST /api/auth/login` — público

```json
{ "username": "demo", "password": "demo" }
```

| Código | Cuándo | Cuerpo |
|---|---|---|
| 200 | Credenciales válidas; crea la sesión | `{"authenticated": true, "user": {"id": 1, "username": "demo"}}` |
| 400 | JSON inválido o campos vacíos | `{"error": "Invalid request"}` |
| 401 | Credenciales incorrectas | `{"authenticated": false, "error": "Invalid credentials"}` |

## 3. Sesión actual

`GET /api/auth/me` — el frontend lo llama al cargar la página para saber si hay sesión.

| Código | Cuerpo |
|---|---|
| 200 | `{"authenticated": true, "user": {"id": 1, "username": "demo"}}` |
| 401 | `{"authenticated": false, "error": "Session required"}` |

## 4. Cerrar sesión

`POST /api/auth/logout` — requiere sesión. `204 No Content` e invalida la sesión; `401` si no había sesión.

## 5. Catálogo

`GET /api/songs?page=1&size=20` — requiere sesión

- `page` empieza en 1 (por defecto 1). `size` va de 1 a 50 (por defecto 20).

```json
{
  "page": 1, "size": 20, "total": 5,
  "items": [ { "id": 1, "title": "Demo Track 1", "artist": "Demo Artist", "durationSeconds": 180 } ]
}
```

Errores: `400` si `page` o `size` no son válidos, `401` sin sesión.

## 6. Búsqueda

`GET /api/search?q=texto` — requiere sesión

Busca el texto en título o artista (sin distinguir mayúsculas), máximo 50 resultados.

```json
{ "query": "demo", "total": 3, "items": [ { "id": 1, "title": "Demo Track 1", "artist": "Demo Artist", "durationSeconds": 180 } ] }
```

Errores: `400` si falta `q`, `401` sin sesión.

## 7. Audio

`GET /api/audio/{id}` — requiere sesión

- `id`: entero, identificador de la canción (el mismo `id` del catálogo).
- Tomcat solo **autoriza**: no envía el archivo. Si todo es válido responde `200` sin cuerpo y con la cabecera `X-Accel-Redirect` hacia `/protected-media/{id}.mp3`, y Nginx entrega el audio con soporte HTTP Range (`206 Partial Content`).
- Para el frontend: basta `<audio src="/api/audio/1">`. El navegador gestiona los saltos de posición con Range.

| Código | Cuándo |
|---|---|
| 200 | Autorizado (cuerpo vacío + `X-Accel-Redirect`; el cliente recibe el audio) |
| 400 | `id` no numérico |
| 401 | Sin sesión válida |
| 403 | Sesión válida pero sin permiso sobre la pista (pendiente de BD) |
| 404 | La pista no existe (pendiente de BD) |

## 8. Pendiente por definir

- Esquema SQL (usuarios y canciones) y algoritmo de hash de contraseñas: Jorge.
- Reemplazar los datos de prueba por consultas a PostgreSQL.
- Archivos de audio: nombre real en el volumen de Nginx (hoy se asume `{id}.mp3`).
