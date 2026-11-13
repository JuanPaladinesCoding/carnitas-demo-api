# Carnicería Carnitas · API

Backend de la tienda y del panel de Carnicería Carnitas. Spring Boot 4, Java 21, Gradle, Spring Security con JWT, JPA/Hibernate y PostgreSQL.

## Puesta en marcha

```bash
cp .env.example .env      # completa DB_PASSWORD y JWT_SECRET
./gradlew bootRun         # http://localhost:8080
```

Compilar el jar de producción:

```bash
./gradlew clean bootJar   # build/libs/carnitas-api.jar
java -jar build/libs/carnitas-api.jar
```

## Variables de entorno

| Variable | Obligatoria | Por defecto | Uso |
| --- | --- | --- | --- |
| `DB_URL` | sí | | URL JDBC de PostgreSQL |
| `DB_USER` | sí | | Usuario de la base |
| `DB_PASSWORD` | sí | | Contraseña de la base |
| `JWT_SECRET` | sí | | Clave HMAC de los tokens (mínimo 32 bytes) |
| `JWT_EXPIRATION_MS` | no | `86400000` | Vigencia del token |
| `FRONTEND_URL` | no | `http://localhost:5173` | Origen permitido por CORS |
| `DDL_AUTO` | no | `validate` | Estrategia de Hibernate sobre el esquema |
| `CASHBACK_TASA` | no | `0.01` | Porcentaje de cashback por pedido entregado |
| `EMISOR_RUC` | no | `0707280319001` | RUC impreso en las facturas |
| `EMISOR_RAZON_SOCIAL` | no | `Carnicería Carnitas` | Razón social del emisor |
| `EMISOR_DIRECCION` | no | `Ciudadela Eloy Alfaro, Guayaquil` | Dirección del emisor |
| `FACTURA_ESTABLECIMIENTO` | no | `001` | Código de establecimiento SRI |
| `FACTURA_PUNTO_EMISION` | no | `001` | Punto de emisión SRI |

En un archivo `.env`, escribe los acentos como `í` (Spring lee los `.properties` en ISO-8859-1). En variables de entorno del servidor se escriben normal.

## Estructura

Paquetes por funcionalidad bajo `com.carnitas.api`. Cada módulo sigue el mismo esquema: `domain` (entidades y enums), `repository`, `service`, `web` (controladores públicos/cliente), `web/admin` (controladores del panel) y `web/dto`.

```
auth          registro e inicio de sesión
security      JWT, filtro y configuración de Spring Security
usuario       usuarios, roles, perfil y administración de clientes
catalogo      categorías y productos (público y admin)
envio         zonas de envío
inventario    ajustes de stock, mermas y alertas
pedido        pedidos, estados, pesaje y seguimiento
cashback      saldo, movimientos y tasa configurable
facturacion   facturas, secuencial y datos del emisor
notificacion  notificaciones internas
reporte       resumen diario y totales de ventas
shared        manejo de errores y utilidades web
```

## Despliegue en Railway

`nixpacks.toml` arranca con:

```
java $JAVA_OPTS -Dserver.port=$PORT -jar build/libs/carnitas-api.jar
```
