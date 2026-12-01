# Database — PostgreSQL 17

Esta carpeta contiene la configuración independiente de PostgreSQL. La orquestación general en `../compose.yaml` reutiliza el servicio `postgres` de este archivo mediante `extends`.

## Iniciar solo PostgreSQL

Desde la raíz: `docker compose up -d postgres`.

Alternativamente, desde esta carpeta: `docker compose up -d`. Si has personalizado el `.env` de la raíz, desde aquí usa `docker compose --env-file ../.env up -d` para mantener las mismas credenciales y puerto. Para una configuración exclusivamente independiente puedes copiar `.env.example` a `.env` aquí, pero no mantengas valores distintos entre ambos modos.

| Campo | Valor local por defecto |
|---|---|
| Contenedor | puntada-postgres |
| Imagen | postgres:17-alpine |
| Host | 127.0.0.1 |
| Puerto | 5433 |
| Base de datos | puntada_exacta |
| Usuario | puntada |
| Contraseña | puntada_dev_2026 |
| SSL | desactivado localmente |

Las tablas y datos iniciales se crean cuando Spring Boot ejecuta Flyway. Los SQL originales permanecen en `../backend/src/main/resources/db/migration/` para evitar duplicar la inicialización.

Ambos Compose comparten el nombre de proyecto `puntadaexacta-springboot`, los nombres de servicio y el volumen `puntada_pgdata`. Se conserva ese nombre técnico para facilitar la reutilización de los datos de la versión anterior si esta usaba el nombre por defecto (verificar en Docker Desktop si se configuró otro). No se deben levantar dos bases distintas simultáneamente con el mismo puerto o nombre de contenedor. No usar `down -v`, `--remove-orphans` ni borrar volúmenes si se quieren preservar datos. Si aparece una advertencia de contenedores huérfanos al usar el Compose independiente, no eliminarlos: pueden pertenecer al modo completo.

Para detener solamente PostgreSQL: `docker compose stop postgres` desde cualquiera de las dos ubicaciones. La base queda en un volumen Docker. No está desplegada en la nube.
