# Puntada Exacta — Angular / Spring Boot / PostgreSQL

Aplicación web Angular 20 con API REST para registrar producción al destajo, adelantos, cierres semanales y boletas PDF en talleres de confección. Adaptada del informe académico `Avance3_de_Proyecto Puntada Exacta.docx`.

## Tecnologías
- **Java 21**, **Spring Boot 3.5.16**, Maven, Spring Web (REST), Spring Data JPA, Bean Validation.
- **PostgreSQL 17** en **Docker Compose**, migraciones **Flyway**, TablePlus para inspección.
- **OpenPDF 2.2.5** para boletas A5; sin Swing; interfaz Angular 20.
- **IntelliJ IDEA** (recomendado); colección de solicitudes HTTP en `docs/requests.http`.

## Organización del repositorio

```text
PuntadaExacta/
  backend/    Java 21, Spring Boot, Maven, Flyway, PDF
  frontend/   Angular 20, proxy local, Nginx
  database/   PostgreSQL: Compose independiente y guía
  docs/       Contratos HTTP y reglas de negocio
  compose.yaml   Orquestación de los tres componentes
```

El Compose general reutiliza la definición de PostgreSQL en `database/compose.yaml`. Se conserva el nombre técnico `puntadaexacta-springboot` para compartir volúmenes entre modos y facilitar el uso de los datos de la versión anterior si se empleó el nombre de proyecto por defecto. El nombre de la carpeta del repositorio es `PuntadaExacta`.

## Inicio rápido (Windows PowerShell)
1. Instalar **Java 21**, **Docker Desktop** e **IntelliJ IDEA**. Dejar Docker ejecutándose.
2. Extraer ZIP. En la raíz del proyecto, copiar `.env.example` a `.env` si desea personalizar las credenciales (son **solo de desarrollo**).
3. Levantar PostgreSQL: `docker compose up -d postgres` desde la raíz. También se puede usar el Compose independiente en `database/` (ver su README).
4. Abrir `backend/` o `backend/pom.xml` en IntelliJ IDEA y elegir **Load Maven Project** cuando aparezca.
5. Configurar **Project SDK 21**. Habilitar *annotation processing* si IntelliJ no reconoce Lombok.
6. Ejecutar `PuntadaExactaApplication.java` (botón verde) o desde una terminal con Maven instalado dentro de `backend/`: `mvn spring-boot:run`.
7. Verificar: `http://localhost:8080/actuator/health` → `{"status":"UP"}`.
8. Si se modifican credenciales o puerto en `.env`, configurar también las variables de entorno del backend local en IntelliJ (ver `backend/README.md`). En IntelliJ (ediciones con HTTP Client) abrir `docs/requests.http` desde la raíz para enviar peticiones, o importar `docs/PuntadaExacta.postman_collection.json` en Postman.

**Alternativa: ejecutar Angular, aplicación y PostgreSQL en Docker:** `docker compose --profile full up -d --build`. No es necesario instalar Maven ni Node local en este caso, pero sí Docker. Acceso web: http://localhost:4200. Para detener: `docker compose --profile full down`. No usar `down -v` si desea conservar datos.

## Frontend Angular (modo desarrollo)
1. Mantener PostgreSQL y Spring Boot activos (pasos anteriores).
2. Instalar Node.js 22.12+ (se recomienda la rama 22 LTS).
3. Abrir una terminal en `frontend` y ejecutar `npm install` y `npm start`.
4. Abrir http://localhost:4200. El proxy del servidor Angular dirige `/api/**` a `http://localhost:8080`, sin cambiar CORS ni el backend.
5. Para compilar: `npm run build` dentro de `frontend`. La salida está en `dist/puntada-exacta/browser`.

El modo Docker completo incluye Nginx, que sirve el frontend y redirige la API al contenedor `api`. No se debe ejecutar Angular local o Spring Boot local a la vez que sus respectivos contenedores (conflictos de puertos). El sistema no tiene autenticación; mantenerlo en localhost y no exponerlo a Internet.

## TablePlus (conexión a PostgreSQL)
| Campo | Valor |
|---|---|
| Tipo | PostgreSQL |
| Host | `127.0.0.1` |
| Port | `5433` (configurable en `.env`) |
| User | `puntada` |
| Password | `puntada_dev_2026` (o el valor de `.env`) |
| Database | `puntada_exacta` |
| SSL | Desactivado para esta instancia local |

> TablePlus es un cliente gráfico de la base de datos, **no** la interfaz de usuario de la aplicación.

## API disponible
| Método | Ruta | Uso |
|---|---|---|
| GET | `/api/catalogos/talleres`, `/cargos`, `/prendas`, `/operaciones` | Catálogos |
| GET | `/api/dashboard` | Resumen de operaciones |
| GET/POST | `/api/trabajadores` | Listar y crear trabajadores |
| GET/PUT | `/api/trabajadores/{id}` | Ver / actualizar |
| PATCH | `/api/trabajadores/{id}/estado` | Activar / desactivar |
| GET/POST | `/api/tarifas` | Tarifas por prenda y operación |
| PUT | `/api/tarifas/{id}/precio` | Cambiar precio futuro |
| PATCH | `/api/tarifas/{id}/estado` | Activar / desactivar tarifa |
| GET/POST | `/api/producciones` | Listar / registrar unidades producidas |
| GET/POST | `/api/adelantos` | Listar / registrar adelantos |
| GET | `/api/pagos/preview?trabajadorId=1&desde=2026-10-26&hasta=2026-10-31` | Simular cierre sin cambios |
| POST | `/api/pagos` | Confirmar cierre y crear PDF |
| GET | `/api/pagos`, `/api/pagos/{id}` | Pagos anteriores |
| GET | `/api/pagos/{id}/boleta` | Descargar PDF generado |
| POST | `/api/pagos/{id}/regenerar-boleta` | Recrear PDF si falta |
| GET | `/v3/api-docs` | Especificación OpenAPI JSON, **sin Swagger UI** |

## Demostración práctica del flujo mediante API (alternativa al frontend)
La migración V2 crea un taller, tres cargos, cuatro prendas, tres operaciones, siete tarifas y un trabajador (`trabajadorId: 1`, `tarifaId: 1`, S/1.50 por pieza). No crea producción ni pagos.

**1. Registra producción** (`POST /api/producciones`):
```json
{"trabajadorId":1,"tarifaId":1,"fecha":"2026-10-26","cantidad":80}
```
Importe resultante: **S/120.00**.

**2. Registra adelanto** (`POST /api/adelantos`):
```json
{"trabajadorId":1,"fecha":"2026-10-28","monto":20.00,"motivo":"Pasajes"}
```

**3. Comprueba el pago** con `GET /api/pagos/preview?trabajadorId=1&desde=2026-10-26&hasta=2026-10-31`. Resultado esperado: **S/100.00**.

**4. Confirma** (`POST /api/pagos`):
```json
{"trabajadorId":1,"desde":"2026-10-26","hasta":"2026-10-31"}
```
Se guardará el pago, se asociarán producciones y adelantos, y se generará una boleta A5.

**5. Descarga** con `GET /api/pagos/1/boleta`. Si repite el cierre, recibirá un error 409.

## Base de datos y persistencia
- `backend/src/main/resources/db/migration/V1__schema.sql`: 9 tablas, controles de integridad, índices, vista `vw_resumen_pago`.
- `backend/src/main/resources/db/migration/V2__datos_iniciales.sql`: datos académicos de prueba.
- `spring.jpa.hibernate.ddl-auto=validate`: se valida el esquema existente, no se modifica automáticamente.
- PostgreSQL está persistido en volumen Docker `puntada_pgdata`; los PDFs en `backend/storage/boletas` en IntelliJ (directorio de trabajo `backend/`) o el volumen `puntada_pdfs` en Docker completo.

## Pruebas
Con Java 21 + Maven: ejecutar `mvn test` dentro de `backend/`. Incluye pruebas unitarias de cálculo exacto (`BigDecimal`) y semana laboral.

## Errores y alcance
- HTTP **400**: JSON inválido o campos incompletos.
- HTTP **404**: ID inexistente.
- HTTP **409**: datos duplicados, fechas ya cerradas, adelantos excesivos, etc.
- Datos financieros con `NUMERIC`, no `FLOAT`; se usa `@Transactional` para el cierre y bloqueo pesimista por trabajador.
- **No incluye autenticación/autorización**, recuperación de contraseña, facturación SUNAT ni transferencias. Es un prototipo académico web. **No exponer directamente a Internet ni usar datos reales en este entorno** sin añadir seguridad, copias de seguridad y observabilidad.
- Más decisiones explícitas en `docs/REGLAS_Y_ALCANCE.md`.

## Notas para defensa
- Arquitectura adaptada de MVC clásico → `api` (Controller), `service` (Business Logic), `domain` (JPA/repositories).
- Cambiar tarifas no altera precios históricos de producción.
- Los adelantos se liquidan una única vez y los registros quedan vinculados al pago.
- La solución ofrece una interfaz web Angular que consume la API REST, sin ventanas Java Swing.
