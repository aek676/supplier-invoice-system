# Supplier Invoice System

Este proyecto consiste en la creación de un sistema backend y su respectivo cliente para consultar datos de proveedores y sus facturas asociadas.

## 1. Fase de Análisis

El objetivo principal es resolver dos casos de uso muy específicos mediante un servicio web.

### 1.1. Requisitos funcionales

El sistema debe procesar las siguientes entradas para generar las siguientes salidas:

| Entrada | Salida |
|---------|--------|
| CIF | Nombre, Email y código interno del proveedor con ese CIF |
| CIF y dos fechas | Facturas (número de factura, fecha, importe...) de las facturas de ese proveedor en ese rango de fechas |

### 1.2. Reglas de negocio

El sistema debe ser robusto y prever los siguientes escenarios para proteger la integridad de la información:

- Proveedor inexistente: Si se solicita información (datos o facturas) de un CIF que no está registrado en el sistema, la petición debe ser rechazada informando de que el recurso no existe.
- Fechas inconsistentes: El sistema no debe permitir la búsqueda si el rango de fechas es ilógico (ej. la fecha de inicio es estrictamente posterior a la fecha de fin).
- Formato de datos incorrecto: Si las fechas no se envían en un formato estándar reconocible, el sistema debe rechazar la petición por formato inválido.
- Búsqueda sin resultados (Caso válido): Si el CIF existe pero el proveedor no tiene ninguna factura emitida en el rango de fechas solicitado, el sistema debe devolver una lista vacía con éxito, ya que no representa un error.

## 2. Diseño

Para dar solución a los requisitos analizados, el sistema se estructurará de la siguiente manera:

### 2.1. Diseño del Modelo de Datos

Se requieren dos entidades principales relacionadas entre sí (1 a Muchos):

1. Proveedor: Almacenará el cif (identificador único), nombre, email, código interno.
2. Factura: Almacenará el número de factura (identificador único), fecha, importe y una referencia al proveedor al que pertenece.

```mermaid
erDiagram
    SUPPLIER ||--o{ INVOICE : "has"

    SUPPLIER {
        Long id PK
        String cif UK "Unique, not null"
        String name "Not null"
        String email "Not null" 
        String internal_code "Not null"
    }

    INVOICE {
        Long id PK
        String invoice_number UK "Unique, not null"
        LocalDate date "Not null"
        BigDecimal amount "Not null"
        Long supplier_id FK "Not null"
    }  
```

### 2.2. API REST

| Endpoint | Método | Descripción |
|----------|--------|-------------|
| `/api/suppliers/{cif}` | GET | Obtener datos del proveedor |
| `/api/suppliers/{cif}/invoices?startDate=&endDate=` | GET | Listar facturas por rango |

#### Ejemplos de Request/Response

```bash
# Obtener proveedor
GET /api/suppliers/A12345678
```

```json
{
  "cif": "A12345678",
  "name": "Acme Corp",
  "email": "contact@acme.com",
  "internalCode": "SUP-001"
}
```

```bash
# Obtener facturas
GET /api/suppliers/A12345678/invoices?startDate=2024-01-01&endDate=2024-12-31
```

```json
{
  "invoices": [
    {
      "invoiceNumber": "INV-2024-001",
      "date": "2024-03-15",
      "amount": 1500.00
    }
  ]
}
```

### 2.3. Diseño del Manejo de Errores

Para dar respuesta a los casos límite definidos en el análisis, se implementará una arquitectura de excepciones centralizada:

- Provedor No Encontrado: Se traducirá automáticamente a un código HTTP 404 Not Found.
- Fechas inválidas/inconsistentes: Se traducirá a un código HTTP 400 Bad Request.
- En todos los casos de error, el sistema devolverá un JSON estandarizado con el timestamp, status y un message claro para el cliente.

### 2.4. Diseño del Cliente y Testing

Para cumplir con los requisitos de calidad, se incluirán Tests Unitarios que simularán las respuestas del servidor (mocks) para validar:

1. El correcto mapeo de los JSON a objetos Java en los casos de éxito (200 OK).
2. La correcta captura y gestión de errores cuando el servidor simule un 404 o un 400.

## 3. Implementación

### 3.1. Stack Tecnológico

Se emplearán las siguientes tecnologías:

- Java 8
- Gradle 8.14
- Spring Boot 2.7.18
- PostgreSQL
- Docker
- Kubernetes

### 3.2. supplier-invoice-api

### 3.2.1 Dependencias

Para este proyecto se incluyen las siguientes dependencias:

- Spring Web: Para crear la API REST con Controllers y manejar HTTP requests/responses.
- Spring HATEOAS: Añade hipermedios a las respuestas REST, facilitando la navegación entre recursos relacionados.
- Spring Data JPA: Para interactuar con la BD de forma declarativa.
- PostgreSQL Driver: Driver JDBC para conectar a PostgreSQL la app.
- Spring Boot Actuator: Endpoints de salud/métricas.
- Lombok: Genera el código repetitivo para reducir el boilerplate.

### 3.2.2 Arquitectura y diseño de la aplicación

Se siguió una arquitectura de capas bastante estándar en Spring Boot. A continuación se detalla:

#### Capa Controller

Se implementan los dos endpoints definidos en los requisitos:

```java
@RestController
@RequestMapping("suppliers/")
@RequiredArgsConstructor
public class SupplierController {
  // GET /suppliers/{cif}
  // GET /suppliers/{cif}/invoices?startDate=...&endDate=...
}
```

Para las fechas se utilizó `@DateTimeFormat(iso = ISO.DATE)` que analiza el formato `yyyy-MM-dd` automáticamente. Esto evita la necesidad de realizar el análisis manualmente.

El manejo de errores se implementó mediante un `@ControllerAdvice` - un interceptor centralizado que captura todas las excepciones y las convierte en respuestas JSON. De este modo, se evita la repetición de bloques try-catch en cada controlador.

#### Capa Servicio

La lógica de negocio implementada es la siguiente:

- `SupplierService`: Busca el proveedor por CIF. Si no existe, lanza una excepción custom `SupplierNotFoundException`.
- `InvoiceService`: Se validan las reglas de negocio (fechas consistentes) antes de consultar. Esto es importante porque es mejor validar tempranamente los datos de entrada que descubrir el error después.

#### Capa Repositorio

Se utilizó Spring Data JPA para optimizar la capa de persistencia, lo que permite gestionar la complejidad de las consultas SQL manuales. Para ello, se definieron las firmas de los métodos:

```java
Optional<Supplier> findByCif(String cif);
List<Invoice> findBySupplierCifAndDateBetween(String cif, LocalDate start, LocalDate end);
```

Así, Spring genera las queries automáticamente por convención de nombres.

#### Capa Dominio

Dos entidades JPA con su relación 1 a muchos:

- `Supplier` tiene muchas `Invoice`
- Se empleó `FetchType.LAZY` en la relación para no cargar las facturas cuando únicamente se requieren los datos del proveedor (optimización básica)

Se añadieron `@ToString.Exclude` y `@EqualsAndHashCode.Exclude` en las relaciones para evitar recursión infinita y problemas de rendimiento.

#### Capa DTO

Con el objetivo de no exponer las entidades JPA directamente, se crearon DTOs con los datos estrictamente necesarios para la respuesta. Además, se extendió `RepresentationModel` de Spring HATEOAS, enriqueciendo las respuestas con enlaces que facilitan la navegación del cliente sin hardcodear URLs.

#### Assemblers

Los assemblers se encargan de convertir las entidades a DTOs y añadir los hipermedia links. Es una forma de separar la transformación de datos de los controllers.

### 3.3. supplier-invoice-client

### 3.3.1 Dependencias

- Spring Web: Para consumir la API REST del servidor.
- OpenFeign: Para crear clientes REST declarativos en vez de imperativos como en RestTemplate.
- Lombok: Genera el código repetitivo para reducir el boilerplate.

### 3.3.2 Arquitectura y diseño

El cliente REST es un consumidor de la API REST desarrollado en el módulo anterior. Se utiliza **OpenFeign** para realizar las llamadas HTTP de forma declarativa, evitando el código imperativo que requeriría `RestTemplate`.

#### Feign Client

Feign permite definir una interfaz con las operaciones HTTP que se desean consumir. Spring se encarga de implementar esta interfaz automáticamente en tiempo de ejecución:

```java
@FeignClient(name = "supplier-api", url = "${supplier.api.url}")
public interface SupplierClient {
  @GetMapping("/suppliers/{cif}")
  SupplierResponseDTO getSupplier(@PathVariable String cif);

  @GetMapping("/suppliers/{cif}/invoices")
  InvoiceListResponseDTO getInvoices(
      @PathVariable String cif,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate);
}
```

La URL base se configura externamente mediante la propiedad `supplier.api.url` en el archivo `application.properties`, lo que permite modificar la configuración sin cambios en el código.

#### DTOs

Se crearon DTOs que replican la estructura JSON devuelta por la API. Feign realiza el mapeo automático de JSON a objetos Java, eliminando así la necesidad de parseo manual.

#### Ejemplo de uso (CommandLineRunner)

Se implementa un CommandLineRunner con fines demostrativos en el método `main` de la aplicación:

```java
  @Bean
  public CommandLineRunner test(SupplierClient supplierClient) {
    return args -> {
      log.info("=== Testing SupplierClient ===");

      SupplierResponseDTO supplier = supplierClient.getSupplier("A12345678");
      log.info("Supplier: {}", supplier.getName());
      log.info("Email: {}", supplier.getEmail());

      InvoiceListResponseDTO invoices = supplierClient.getInvoices(
          "A12345678",
          LocalDate.of(2024, 1, 1),
          LocalDate.of(2024, 12, 31));
      log.info("Invoices: {}", invoices.getInvoices().size());
    };
  }
```

#### Tests Unitarios

Se implementaron tests unitarios con JUnit 5, Mockito y AssertJ para validar el comportamiento del cliente:

- **Happy Path**: Verifican que el cliente mapea correctamente los datos cuando la API responde con éxito (200 OK)
- **Casos de error**: Validan que se lanzan las excepciones correspondientes cuando:
  - El CIF no existe (404 Not Found)
  - El rango de fechas es inválido (400 Bad Request)
  - La API no está disponible (500 Internal Server Error)

Los tests utilizan mocks de la interfaz `SupplierClient` para simular las respuestas del servidor sin necesidad de una API real.

## 4. Docker

Con el objetivo de verificar el funcionamiento de la aplicación en un entorno controlado, se creó una configuración de Docker con un `Dockerfile` para la aplicación y un `docker-compose.yml` para orquestar los servicios necesarios (aplicación, base de datos y herramienta de administración).

### Dockerfile (supplier-invoice-api)

Se implementa un **multi-stage build** para optimizar la imagen final:

**Stage 1 - Builder:**

- Imagen base: `eclipse-temurin:8-jdk-jammy` (JDK 8 con Ubuntu)
- Copia archivos de Gradle y proyecto
- Ejecuta `./gradlew bootJar` para compilar y crear el JAR ejecutable

**Stage 2 - Runner:**

- Imagen base: `eclipse-temurin:8-jre-alpine` (JRE 8 más ligero)
- Crea un usuario no-root (`appuser`) por seguridad
- Copia el JAR del stage anterior
- Expone el puerto 8080

> [!NOTE]  
> La imagen se construyó y se subió a Docker Hub para uso a futuro en Kubernetes:
>
> ```bash
> docker build -t aek676/supplier-invoice-api:latest ./supplier-invoice-api/
> docker push aek676/supplier-invoice-api:latest
> ```

### docker-compose.yml

Define 3 servicios:

1. **postgres**: Base de datos PostgreSQL 16 Alpine
   - Puerto 5432
   - Volume para persistencia de datos
   - Healthcheck para verificar disponibilidad
   - Script `init.sql` para inicialización

2. **adminer**: Herramienta de administración de BD (interfaz web)
   - Puerto 8081

3. **api-rest**: Aplicación Spring Boot
   - Build desde el Dockerfile
   - Puerto 8080
   - Depende de postgres (espera a que esté disponible)
   - Variables de entorno para conexión a BD

### Cómo probarlo

Para levantar los servicios:

```bash
docker compose up -d
```

Para detener los servicios:

```bash
docker compose down
```

## 5. Kubernetes

Para el despliegue en un cluster de Kubernetes, se crearon los siguientes recursos organizados en la carpeta `k8s/`:

### Entorno de desarrollo local: Minikube

Se utilizó **Minikube** para probar el despliegue localmente. Minikube crea un cluster de Kubernetes de un solo nodo en una máquina virtual, permitiendo desarrollar y testear configuraciones de K8s sin necesidad de un cluster remoto.

### namespace.yaml

Define un namespace `supplier-invoice` para aislar todos los recursos de la aplicación.

### secrets.yaml

Almacena las credenciales de PostgreSQL de forma segura:

- `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`

### postgres/

- **deployment.yaml**: Despliegue de PostgreSQL 16 Alpine con:
  - Volumen persistente para datos
  - Variables de entorno desde Secrets
  - Liveness y Readiness probes con `pg_isready`
  - Recursos limitados (256Mi RAM, 250m CPU)

- **service.yaml**: Servicio ClusterIP en puerto 5432

- **pvc.yaml**: PersistentVolumeClaim para persistencia de datos

- **configmap.yaml**: ConfigMap para el script `init.sql`

### api-rest/

- **deployment.yaml**: Despliegue de la API con:
  - Imagen: `aek676/supplier-invoice-api:latest`
  - Variables de entorno conectadas a Secrets
  - Liveness/Readiness probes usando Spring Actuator (`/actuator/health/liveness` y `/actuator/health/readiness`)
  - Recursos limitados (256Mi-512Mi RAM, 250m-500m CPU)

- **service.yaml**: Servicio NodePort en puerto 8080

### Scripts de automatización

Se proporcionan dos scripts en la raíz del proyecto para facilitar el despliegue y limpieza:

**k8s-deploy.sh**: Automatiza el despliegue completo:

- Verifica que estén instalados `minikube` y `kubectl`
- Inicia Minikube con driver Docker si no está corriendo
- Aplica los manifests en orden: Namespace → Secrets → PostgreSQL → API
- Espera a que cada componente esté disponible
- Abre un túnel para acceder a la API

**k8s-destroy.sh**: Limpia todos los recursos:

- Solicita confirmación antes de proceder
- Elimina todos los recursos del namespace
- Pregunta si desea detener Minikube

## 6. Consideraciones

Para no aumentar la complejidad del proyecto, se han dejado fuera ciertas funcionalidades que podrían ser interesantes para un sistema de este tipo en un entorno real, como puede ser Redis, test de integración con TestContainers, Swagger/OpenAPI, etc.
