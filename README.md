# Spring Boot: caché y tareas programadas

Proyecto de práctica con **Spring Boot 3** sobre un catálogo de
productos: dos piezas que aparecen en casi cualquier backend real y que
todavía no había practicado, la **caché de lecturas frecuentes** y las
**tareas que se ejecutan solas** cada cierto tiempo.

## Qué practica

- **`@Cacheable`** en el listado y en la búsqueda por id: la primera
  lectura va a la base de datos y las siguientes salen de memoria.
- **`@CacheEvict`** al crear un producto o cambiar un precio, para no
  servir datos viejos después de escribir.
- Un contador de consultas reales a la base de datos y el endpoint
  `/api/productos/estadisticas-cache` para ver la caché en acción.
- **`@Scheduled`** para generar periódicamente un informe de productos
  con stock bajo, consultable en `/api/productos/informe-stock`.
- API REST con DTO (records), validación con Bean Validation y
  persistencia con Spring Data JPA sobre H2.
- **Tests de integración** que comprueban que la segunda lectura no
  toca la base de datos, que escribir vacía la caché y que el informe
  detecta el stock bajo.

La caché es en memoria (`ConcurrentMapCacheManager`), suficiente para
una sola instancia; con varias instancias se usaría Redis, pero las
anotaciones serían las mismas.

## Endpoints

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/api/productos` | Listado (cacheado) |
| GET | `/api/productos/{id}` | Detalle (cacheado) |
| POST | `/api/productos` | Crear (vacía la caché) |
| PUT | `/api/productos/{id}/precio` | Cambiar precio (vacía la caché) |
| GET | `/api/productos/estadisticas-cache` | Consultas reales a la BD |
| GET | `/api/productos/informe-stock` | Último informe programado |

## Cómo ejecutarlo

Requisitos: JDK 21 y Maven.

```bash
mvn test                    # compila y pasa los tests
mvn spring-boot:run         # arranca en http://localhost:8080
```

Para ver la caché: llama dos veces a `GET /api/productos` y después a
`GET /api/productos/estadisticas-cache`; el contador solo sube la
primera vez. El informe de stock se genera cada minuto (configurable
en `application.properties`).

## Tecnologías

Java 21 · Spring Boot 3 · Spring Cache · Spring Scheduling ·
Spring Data JPA · H2 · JUnit 5 · Maven
