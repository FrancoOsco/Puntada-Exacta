# Frontend Angular 20 — Puntada Exacta

SPA standalone con HttpClient y formularios de Angular. No usa datos simulados, almacenamiento local ni cálculos de remuneración propios: consume la API REST existente. Sin autenticación, igual que el backend original. Uso académico local.

## Desarrollo
Node.js 22.12+; en esta carpeta: `npm install`, `npm start`. Backend en `localhost:8080`, web en `localhost:4200`. Las peticiones relativas `/api/**` utilizan `proxy.conf.json`. Para producción local, el Dockerfile compila Angular y Nginx sirve la SPA y redirige `/api/` a `api:8080`.

## Verificación manual después de iniciar
- Inicio: comprobar dashboard y conexión, sin movimientos inventados.
- Trabajadores: crear un DNI nuevo de 8 dígitos, editar, desactivar y reactivar.
- Tarifas: crear combinación nueva, actualizar precio, desactivar y reactivar. Los registros históricos deben mantener el precio aplicado.
- Producción: registrar 80 piezas con la tarifa inicial de S/ 1.50; consultar por trabajador y fecha.
- Adelantos: registrar S/ 20 para el mismo trabajador y consultar historial.
- Pagos: elegir un periodo no cerrado de hasta 7 días, con producción pendiente y sin otros adelantos. La vista previa debe mostrar S/ 120, S/ 20 y S/ 100. Confirmar explícitamente. Repetir el cierre debe producir un error de negocio.
- Boletas: consultar el detalle, descargar y abrir el PDF generado por Java; comprobar estados PAGADA y DESCONTADO en los módulos respectivos.
- Apagar el backend y actualizar: debe mostrarse un error de conexión. Volver a iniciar y actualizar.

## Estado de validación del paquete
Se revisaron los contratos Java, archivos de configuración y la integridad de los archivos originales. El código TypeScript pasó una comprobación estática con declaraciones de tipos simplificadas. No se pudo instalar Angular ni ejecutar `ng build`, Docker o Maven en el entorno de generación (sin acceso al registro npm y sin Docker/Maven). La prueba integral anterior queda pendiente de ejecutar en una computadora con las dependencias disponibles. El lockfile será generado por npm en la primera instalación.
