# BIAN Payment Initiation Service

Microservicio REST alineado al **Service Domain BIAN: Payment Initiation** (BQ: PaymentOrder),
migrado desde un servicio SOAP legado de órdenes de pago.

Construido con Java 21, Spring Boot 3, Spring WebFlux, R2DBC, arquitectura hexagonal y Contract-First (OpenAPI 3.0).

---

## Contexto y Decisiones de Migración

### Desde SOAP hacia REST BIAN

El servicio SOAP legado expone tres operaciones:
- `createPaymentOrder` → `POST /payment-initiation/payment-orders`
- `getPaymentOrder` → `GET /payment-initiation/payment-orders/{id}`
- `getPaymentOrderStatus` → `GET /payment-initiation/payment-orders/{id}/status`

La nomenclatura BIAN (Banking Industry Architecture Network) se respeta en:
- Resource path: `/payment-initiation/` (Service Domain)
- Resource noun: `payment-orders` (Business Qualifier)
- Verbo HTTP como operación BIAN: POST=Initiate, GET=Retrieve

### Decisiones técnicas clave

| Decisión | Elección | Motivo |
|----------|---------|--------|
| Stack web | Spring WebFlux | No-bloqueante, ideal para alta concurrencia bancaria |
| Persistencia | R2DBC + H2/PostgreSQL | Stack reactivo end-to-end |
| Diseño API | Contract-First (OpenAPI 3.0) | Contrato como fuente de verdad |
| Arquitectura | Hexagonal | Desacoplamiento dominio ↔ infraestructura |
| Error handling | RFC 7807 Problem Details | Estándar para APIs REST bancarias |
| Mappers | MapStruct | Generación en tiempo de compilación, sin reflexión |

---

## Estructura del Proyecto

```
src/main/java/com/bian/integration/consumer/
├── ConsumerApplication.java              — Entry point
├── domain/
│   ├── model/                            — Agregados, entidades y enums del dominio
│   │   ├── PaymentOrder.java             — Aggregate Root
│   │   ├── PaymentOrderStatus.java       — Enum de estados BIAN
│   │   ├── PaymentType.java              — Enum de tipos de pago
│   │   └── Money.java                    — Value Object (record)
│   ├── exception/
│   │   └── PaymentOrderNotFoundException.java
│   └── port/
│       ├── input/                        — Puertos de entrada (use cases)
│       └── output/                       — Puerto de salida (repositorio)
├── application/
│   ├── command/
│   │   └── InitiatePaymentOrderCommand.java
│   └── service/
│       └── PaymentOrderService.java      — Orquestador de los use cases
├── adapter/
│   ├── web/
│   │   ├── PaymentOrderController.java   — Implementa interfaz generada (contract-first)
│   │   └── mapper/PaymentOrderWebMapper.java
│   ├── persistence/
│   │   ├── PaymentOrderPersistenceAdapter.java
│   │   ├── SpringDataPaymentOrderRepository.java
│   │   ├── entity/PaymentOrderEntity.java
│   │   └── mapper/PaymentOrderPersistenceMapper.java
│   └── exception/
│       └── GlobalExceptionHandler.java   — RFC 7807
└── config/

src/main/resources/
├── openapi/payment-initiation.yaml       — Contrato OpenAPI 3.0 (fuente de verdad)
├── schema.sql                            — DDL compatible H2 + PostgreSQL
└── application.properties
```

---

## Ejecución Local

### Prerrequisitos
- Java 21
- Maven 3.9+
- Docker (opcional, para ejecución con PostgreSQL)

### Con Maven (H2 in-memory)

```bash
# Compilar y ejecutar tests
./mvnw clean verify

# Solo ejecutar la aplicación
./mvnw spring-boot:run
```

La aplicación arranca en `http://localhost:8080`.

- **Health:** http://localhost:8080/actuator/health
- **Métricas Prometheus:** http://localhost:8080/actuator/prometheus

### Con Docker Compose (PostgreSQL)

```bash
# Construir imagen y levantar stack completo
docker-compose up --build

# Verificar health
curl http://localhost:8080/actuator/health
```

### Endpoints disponibles

```bash
# Iniciar una orden de pago
curl -X POST http://localhost:8080/payment-initiation/payment-orders \
  -H "Content-Type: application/json" \
  -d '{
    "payerAccountId": "ACC-001-ES",
    "payeeAccountId": "ACC-002-ES",
    "paymentAmount": 1500.75,
    "currency": "EUR",
    "paymentType": "CREDIT_TRANSFER",
    "reference": "REF-20240401-001",
    "description": "Pago proveedor",
    "requestedExecutionDate": "2024-04-05"
  }'

# Recuperar la orden (usar el ID retornado)
curl http://localhost:8080/payment-initiation/payment-orders/{paymentOrderId}

# Recuperar solo el estado
curl http://localhost:8080/payment-initiation/payment-orders/{paymentOrderId}/status
```

---

## Calidad de Código

### Comandos

```bash
# Ejecutar todos los checks (tests + JaCoCo + Checkstyle + SpotBugs)
./mvnw clean verify

# Solo tests con reporte de cobertura
./mvnw clean test jacoco:report
# Reporte en: target/site/jacoco/index.html

# Solo Checkstyle
./mvnw checkstyle:check

# Solo SpotBugs
./mvnw spotbugs:check
```

### Objetivos de cobertura JaCoCo: ≥ 80% de líneas

Las clases excluidas del análisis:
- `ConsumerApplication` (bootstrap)
- Paquetes `config.*` (Spring configuration)
- Código generado por openapi-generator (`adapter.web.api.*`, `adapter.web.dto.*`)

---

## Uso de Inteligencia Artificial

Ver carpeta [`ai/`](./ai/):

| Archivo | Contenido |
|---------|-----------|
| [`ai/prompts.md`](./ai/prompts.md) | Prompts enviados y resumen de respuestas |
| [`ai/decisions.md`](./ai/decisions.md) | Decisiones técnicas con justificación |

### Etapas con IA

1. **Análisis WSDL → BIAN mapping** — Copilot ayudó a mapear operaciones SOAP a operaciones BIAN REST.
2. **Borrador OpenAPI 3.0** — Generado con Copilot y corregido manualmente (tipos, validaciones, ejemplos).
3. **Esqueleto hexagonal** — Copilot generó los esqueletos de capas; se refinaron factory methods, mappers y record pattern.
4. **Tests** — Copilot generó la base de tests; se corrigió `@MockBean` → `@MockitoBean`, se añadieron assertions RFC 7807.

---

## Stack Tecnológico

| Tecnología | Versión | Rol |
|------------|---------|-----|
| Java | 21 | Lenguaje principal |
| Spring Boot | 3.4.5 | Framework principal |
| Spring WebFlux | incluido | Stack reactivo |
| Spring Data R2DBC | incluido | Persistencia reactiva |
| H2 | incluido | BD local/test |
| PostgreSQL | 16 | BD producción |
| openapi-generator | 7.6.0 | Contract-first |
| MapStruct | 1.5.5.Final | Mapping de objetos |
| Lombok | 1.18.32 | Reducción de boilerplate |
| JaCoCo | 0.8.12 | Cobertura ≥ 80% |
| Checkstyle | 3.3.1 | Estilo de código |
| SpotBugs | 4.8.6.2 | Análisis estático |
| Testcontainers | 1.19.8 | Integración con PostgreSQL real |
| Micrometer/Prometheus | incluido | Observabilidad |
