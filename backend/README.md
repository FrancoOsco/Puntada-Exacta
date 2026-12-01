# Backend — Java 21 y Spring Boot

Abrir esta carpeta (`backend/`) o su `pom.xml` como proyecto Maven en IntelliJ IDEA. Configurar JDK 21. Iniciar PostgreSQL primero con `docker compose up -d postgres` desde la raíz, o `docker compose up -d` desde `database/`.

Ejecutar `src/main/java/pe/utp/puntadaexacta/PuntadaExactaApplication.java`, o `mvn spring-boot:run` desde esta carpeta si Maven está instalado. Verificar http://localhost:8080/actuator/health.

- `src/main/java`: controladores REST, servicios, entidades, repositorios y generación de boletas PDF.
- `src/main/resources/application.yml`: configuración de conexión y Flyway.
- `src/main/resources/db/migration`: esquema y datos iniciales, administrados por Flyway al iniciar el backend. No ejecutar manualmente estos SQL en paralelo.
- `src/test`: pruebas unitarias (`mvn test` desde esta carpeta).
- `Dockerfile`: imagen del backend; el Compose de la raíz utiliza `./backend` como contexto.

La configuración local predeterminada usa `localhost:5433`. Si personalizas las credenciales o el puerto, configura las variables de entorno `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `DB_HOST` y `DB_PORT` en la configuración de ejecución de IntelliJ; Spring Boot no carga automáticamente el archivo `.env` de Compose. Las boletas locales se guardan en `backend/storage/boletas` cuando el directorio de trabajo es `backend`.

Los contratos HTTP y la colección Postman están en `../docs/`. No ejecutar el backend local al mismo tiempo que `puntada-api` en Docker. Sin autenticación; uso académico local.
