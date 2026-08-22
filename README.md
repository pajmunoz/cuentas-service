# Cuentas Service

Microservicio REST para la gestión de cuentas bancarias, construido con **Spring Boot 4** y **Java 17**. Expone operaciones CRUD básicas sobre cuentas (creación, consulta y eliminación) persistidas en **MySQL**, y está preparado para ejecutarse en contenedores mediante **Docker Compose**.

## Stack técnico

| Componente | Detalle |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 4.1.1 |
| Persistencia | Spring Data JPA / Hibernate |
| Base de datos | MySQL 8.4 |
| Validación | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Build | Maven (con wrapper `mvnw`) |
| Contenedores | Docker multi-stage build + Docker Compose |

## Arquitectura del proyecto

```
src/main/java/com/banco/cuentas_service/
├── CuentasServiceApplication.java   # Punto de entrada Spring Boot
├── domain/
│   └── Cuenta.java                  # Entidad JPA (tabla `cuentas`)
├── repository/
│   └── CuentaRepository.java        # Repositorio Spring Data JPA
├── service/
│   └── CuentaService.java           # Lógica de negocio
└── web/
    ├── CuentaController.java        # Endpoints REST /api/cuentas
    ├── SaludoController.java        # Endpoint de verificación /api/saludo
    └── dto/
        ├── CrearCuentaRequest.java  # DTO de entrada (request)
        └── CuentaResponse.java      # DTO de salida (response)
```

La capa **web** nunca expone la entidad `Cuenta` directamente: usa DTOs (`CrearCuentaRequest` / `CuentaResponse`) para desacoplar el contrato público de la API del modelo de persistencia.

## Modelo de datos

**Entidad `Cuenta`** (tabla `cuentas`):

| Campo | Tipo | Restricciones |
|---|---|---|
| `id` | `Long` | PK, autoincremental |
| `numero` | `String` | obligatorio, único |
| `titular` | `String` | obligatorio |
| `saldo` | `BigDecimal` | opcional, ≥ 0 (por defecto `0`) |

## API REST

Base path: `/api/cuentas`

| Método | Endpoint | Descripción | Body | Respuesta |
|---|---|---|---|---|
| `POST` | `/api/cuentas` | Crea una cuenta | `CrearCuentaRequest` | `201 Created` + `CuentaResponse` |
| `GET` | `/api/cuentas` | Lista todas las cuentas | — | `200 OK` + `CuentaResponse[]` |
| `GET` | `/api/cuentas/{id}` | Obtiene una cuenta por id | — | `200 OK` + `CuentaResponse` |
| `DELETE` | `/api/cuentas/{id}` | Elimina una cuenta | — | `204 No Content` |
| `GET` | `/api/saludo` | Verifica que el servicio está activo | — | `200 OK` + texto plano |

### Ejemplo — Crear cuenta

```bash
curl -X POST http://localhost:8080/api/cuentas \
  -H "Content-Type: application/json" \
  -d '{
    "numero": "001-123456",
    "titular": "Pablo Jara",
    "saldoInicial": 500.00
  }'
```

Respuesta:

```json
{
  "id": 1,
  "numero": "001-123456",
  "titular": "Pablo Jara",
  "saldo": 500.00
}
```

Las validaciones (`@NotBlank`, `@PositiveOrZero`) se aplican automáticamente sobre el request; si fallan, Spring responde `400 Bad Request`.

## Configuración

La configuración vive en `src/main/resources/application.yml`. Las propiedades de conexión a base de datos se pueden sobrescribir por variables de entorno (tienen prioridad sobre el archivo empaquetado):

| Variable de entorno | Propiedad | Uso |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `spring.datasource.url` | URL JDBC de MySQL |
| `SPRING_DATASOURCE_USERNAME` | `spring.datasource.username` | Usuario de BD |
| `SPRING_DATASOURCE_PASSWORD` | `spring.datasource.password` | Password de BD |

`spring.jpa.hibernate.ddl-auto: update` está pensado solo para desarrollo (Hibernate crea/actualiza el esquema automáticamente). En un entorno productivo se recomienda migraciones versionadas (Flyway/Liquibase) y `ddl-auto: validate`.

## Ejecución con Docker Compose (recomendado)

### 1. Variables de entorno

Crea un archivo `.env` en la raíz del proyecto (no se versiona en Git) con:

```env
MYSQL_ROOT_PASSWORD=tu_password_root
MYSQL_DATABASE=cuentas_db
MYSQL_USER=cuentas_user
MYSQL_PASSWORD=tu_password
```

### 2. Levantar los servicios

```bash
docker compose up --build
```

Esto levanta:
- **`mysql`**: MySQL 8.4 con volumen persistente (`cuentas_mysql_data`) y healthcheck.
- **`app`**: la aplicación Spring Boot (build multi-stage con `maven:3.9-eclipse-temurin-17` y runtime `eclipse-temurin:17-jre`), expuesta en `http://localhost:8080`. Espera a que MySQL esté saludable antes de iniciar (`depends_on.condition: service_healthy`).

### 3. Probar

```bash
curl http://localhost:8080/api/saludo
```

## Ejecución local (sin Docker)

Requiere MySQL corriendo localmente y `mvnw`:

```bash
./mvnw spring-boot:run
```

Por defecto se conecta a `jdbc:mysql://localhost:3306/cuentas_db` con las credenciales definidas en `application.yml` (ajústalas o usa variables de entorno según tu entorno local).

## Build del jar

```bash
./mvnw clean package -DskipTests
java -jar target/cuentas-service-0.0.1-SNAPSHOT.jar
```
