# fixgo-client-service
Microservicio de clientes de FixGo: perfil, direcciones y datos del cliente

## Ejecución en contenedor (desarrollo)
1. Copiar `.env.example` a `.env` y completar `DB_USERNAME`, `DB_PASSWORD`, `DB_ROOT_PASSWORD` y `DATA_ENCRYPTION_KEY` (`openssl rand -base64 32`). `.env` no se versiona.
2. `docker compose up -d` construye la imagen y levanta MySQL (host `3307`) y el servicio (`8086`). El compose falla si falta alguna variable obligatoria.
3. Salud: `http://localhost:8086/actuator/health`. Con `SWAGGER_ENABLED=true`: `http://localhost:8086/swagger-ui.html`.
4. `docker compose down -v` detiene todo y borra el volumen de datos.

## Autenticación
Los endpoints privados exigen `Authorization: Bearer <ID token de Firebase>` (IC-03, RNF-15). Se comprueban la firma (RS256), la vigencia, el emisor y la audiencia del proyecto indicado en `FIREBASE_PROJECT_ID`. Sin esa variable el servicio arranca, pero rechaza todos los tokens. Si no se pueden obtener las claves públicas, responde 503. El emulador de Firebase emite tokens sin firma, que se rechazan.

Toda la configuración entra por variables de entorno (RNF-27); la imagen no contiene `.env` ni credenciales.
