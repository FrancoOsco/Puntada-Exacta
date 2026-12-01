# Reglas de negocio y alcance (Puntada Exacta)

## Extraídas del documento base
- Actor principal: administrador del taller, que registra producción y adelantos.
- HU01: cantidad positiva × precio de tarifa, se guarda importe y se acumula producción.
- HU02: pago semanal = producción – adelantos; PDF detallado, con firmas.
- Nueve entidades: taller, cargo, trabajador, prenda, operación, tarifa, producción, adelanto, pago semanal.
- El precio aplicado debe preservarse en cada registro, aunque después cambie la tarifa.
- El sistema es de control interno, no hace declaraciones SUNAT ni transfiere dinero.
- Se usa arquitectura MVC + DAO del documento, adaptada a Spring: Controller, Service, Repository (Spring Data JPA).

## Cambios tecnológicos pedidos
- Java 21 + Spring Boot 3.5.16, REST JSON sin ventanas Swing; frontend independiente Angular 20.
- MySQL → PostgreSQL 17 sobre Docker Compose; Flyway SQL, Spring Data JPA.
- Java Swing/NetBeans → IntelliJ IDEA; TablePlus como cliente PostgreSQL.
- OpenPDF 2.2.5 para emitir PDF reales.

## Decisiones de implementación (nuevas, no atribuidas al informe)
- Los periodos cerrables son de hasta 7 días, con fechas seleccionables.
- Se impiden periodos de pago solapados por trabajador.
- No se aceptan fechas futuras en nuevos registros ni cierres.
- No se admiten adelantos que excedan la producción al momento del cierre; requieren regularización.
- No se pueden añadir registros de producción en períodos cerrados ni adelantos retroactivos al último cierre.
- Se bloquea la fila del trabajador durante las operaciones de saldo, evitando carreras entre escritura y cierre.
- No se exige autenticación en esta demo académica; agregar antes de desplegar en un entorno real.
- La boleta se genera en un directorio persistente al confirmar y se puede regenerar si se pierde el archivo.

## Equivalencias de arquitectura
| Modelo original | Implementación |
|---|---|
| Vista Java Swing | Frontend Angular 20 que consume controladores REST y JSON |
| Controlador clásico | Servicios de aplicación |
| DAO con JDBC | Repositorios Spring Data JPA |
| Singleton JDBC | Datasource/HikariCP administrado por Spring |
| MySQL 8 | PostgreSQL 17 + Flyway |
| PDF en carpeta local | PDF en carpeta persistente configurable |

## Limitaciones conscientes
- El software no emite comprobantes tributarios oficiales de SUNAT.
- No incluye pagos bancarios ni una aplicación móvil.
- La demo tiene un taller preconfigurado y datos académicos de ejemplo.
- Para modo local se necesitan Docker, Java/Maven y Node.js. En modo Docker completo, la compilación ocurre dentro de las imágenes; código no es un binario precompilado.
