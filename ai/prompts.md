# AI Prompts — Registro de Uso de Inteligencia Artificial

Este documento registra los prompts utilizados durante el desarrollo del
microservicio BIAN Payment Initiation, conforme al requerimiento de evidencia de IA.

---

## 1. Análisis del WSDL y Propuesta de Mapping BIAN

**Prompt enviado a GitHub Copilot Chat:**

> "Analiza este servicio SOAP de órdenes de pago. El WSDL expone operaciones:
> createPaymentOrder, getPaymentOrder, getPaymentOrderStatus.
> Campos de entrada: fromAccountId, toAccountId, amount, currency, paymentType, reference.
> Campos de respuesta: orderId, status (CREATED/PENDING/APPROVED/FAILED), timestamp.
> ¿Cómo mapearías esto al Service Domain BIAN Payment Initiation con el BQ PaymentOrder?
> ¿Cuáles serían los endpoints REST alineados a BIAN?"

**Resumen de la respuesta:**
- BIAN SD: Payment Initiation / BQ: PaymentOrder
- Operaciones BIAN → REST mapping:
  - `createPaymentOrder` → `POST /payment-initiation/payment-orders` (Initiate)
  - `getPaymentOrder` → `GET /payment-initiation/payment-orders/{id}` (Retrieve)
  - `getPaymentOrderStatus` → `GET /payment-initiation/payment-orders/{id}/status` (Retrieve Status)
- Estados SOAP → Estados BIAN: CREATED→INITIATED, PENDING→PENDING, APPROVED→AUTHORIZED/COMPLETED, FAILED→REJECTED
- Corrección manual: Se agregó PROCESSING y CANCELLED como estados intermedios relevantes para el ciclo de vida bancario real.

---

## 2. Generación del Borrador OpenAPI 3.0

**Prompt:**

> "Genera un archivo openapi.yaml 3.0 para el endpoint POST /payment-initiation/payment-orders
> con campos: payerAccountId, payeeAccountId, paymentAmount (number), currency (ISO 4217),
> paymentType (enum: CREDIT_TRANSFER, DIRECT_DEBIT, INSTANT_PAYMENT, INTERNAL_TRANSFER),
> reference, description. La respuesta debe tener paymentOrderId (UUID), paymentOrderStatus, initiatedDate.
> Incluye también GET /{id} y GET /{id}/status. Usa RFC 7807 para errores (application/problem+json).
> Alinea la nomenclatura a BIAN SD Payment Initiation."

**Resumen de la respuesta:**
- Generó la estructura base de paths, components/schemas y components/responses.
- Propuso ProblemDetail con type, title, status, detail, instance.

**Correcciones manuales realizadas:**
- Se añadieron `minLength: 3 / maxLength: 3` a currency para validación OpenAPI.
- Se cambió `format: decimal` (no es estándar OpenAPI) a `type: number` sin format.
- Se añadió `minimum: 0.01` a paymentAmount para validación de negocio.
- Se ajustaron los `operationId` para que sigan el patrón camelCase de spring generator.
- Se completaron los ejemplos (`example:`) en cada campo.

---

## 3. Esqueleto de Arquitectura Hexagonal

**Prompt:**

> "Genera el esqueleto de un microservicio Spring Boot 3 con arquitectura hexagonal en Java 21
> para el caso de uso 'Initiar orden de pago'. La estructura debe tener:
> - domain/model: PaymentOrder aggregate root con factory method initiate()
> - domain/port/input: InitiatePaymentOrderUseCase (Mono<PaymentOrder>)
> - domain/port/output: PaymentOrderOutputPort (Mono<PaymentOrder> save, findById)
> - application/service: PaymentOrderService implementando los use cases
> - adapter/web: Controller que implementa la interfaz generada por openapi-generator
> - adapter/persistence: R2DBC con SpringDataPaymentOrderRepository
> Usar Spring WebFlux (reactivo), Lombok, MapStruct."

**Resumen de la respuesta:**
- Generó la estructura de paquetes y esqueletos de clases.
- Propuso el patrón command para InitiatePaymentOrderCommand.
- Generó la configuración básica del mapper MapStruct.

**Correcciones manuales realizadas:**
- Se añadió el factory method `reconstitute()` en PaymentOrder para separar creación de reconstrucción.
- Se refactorizó el Money value object como Java record para inmutabilidad garantizada.
- Se corrigió el mapper de persistencia para manejar LocalDateTime ↔ OffsetDateTime correctamente.
- Se añadieron los tres use cases separados en lugar de uno genérico.

---

## 4. Generación de Tests

**Prompt:**

> "Genera tests completos para:
> 1. MoneyTest: validar invariantes del record Money (nulos, importe <= 0, currency != 3 chars)
> 2. PaymentOrderServiceTest: mock del output port, verificar initiate/findById/findStatusById con StepVerifier
> 3. PaymentOrderControllerTest: @WebFluxTest con WebTestClient, mock use cases, verificar 201/404/400
> 4. PaymentOrderIntegrationTest: @SpringBootTest con H2 in-memory, flujo E2E completo
> Usar JUnit 5, AssertJ, Mockito, reactor-test StepVerifier."

**Resumen de la respuesta:**
- Generó la estructura base de los tests con @DisplayName descriptivos.
- Propuso @MockBean para los use cases en el controller test.

**Correcciones manuales realizadas:**
- Se cambió `@MockBean` (deprecated en Spring Boot 3.4) por `@MockitoBean`.
- Se añadió `@Import({PaymentOrderWebMapperImpl.class, GlobalExceptionHandler.class})` en el test slice.
- Se corrigieron los métodos de fluent builder del request DTO para compatibilidad con el generador spring.
- Se añadieron assertions de RFC 7807 en los tests de error (verificar `application/problem+json`).
