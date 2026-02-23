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
Búsqueda sin resultados (Caso válido): Si el CIF existe pero el proveedor no tiene ninguna factura emitida en el rango de fechas solicitado, el sistema debe devolver una lista vacía con éxito, ya que no representa un error.

## 2. Diseño

Para dar solución a los requisitos analizados, el sistema se estructurará de la siguiente manera:

### 2.1. Diseño del Modelo de Datos

Necesitaremos dos entidades principales relacionadas entre sí (1 a Muchos):

1. Proveedor: Almacenará el cif (identificador único), nombre, email, codigo interno.
2. Factura: Almacenará el número de factura (identificador único), fecha, importe y una referencia al proveedor al que pertenece.

```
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

Para dar respuesta a los casos límite definidos en el análisis, se implementará una arquitectura de excepciones centralizada (@ControllerAdvice):

- ProveedorNoEncontradoException: Se traducirá automáticamente a un código HTTP 404 Not Found.
- IllegalArgumentException (Fechas inválidas/inconsistentes): Se traducirá a un código HTTP 400 Bad Request.
- En todos los casos de error, el sistema devolverá un JSON estandarizado con el timestamp, status y un message claro para el cliente.

### 2.4. Diseño del Cliente y Testing

Para cumplir con los requisitos de calidad, se incluirán Tests Unitarios que simularán las respuestas del servidor (mocks) para validar:

1. El correcto mapeo de los JSON a objetos Java en los casos de éxito (200 OK).
2. La correcta captura y gestión de errores cuando el servidor simule un 404 o un 400.

## 3. Implementación

### 1. Stack Tecnológico

Se va a usar:

- Java 8
- Gradle 8.14
- Spring boot 2.7.18
- PostgreSQL
- Docker
- Kubernetes

### 2. Dependencias de Spring Initialzr para cada proyecto

#### 1. supplier-invoice-api

Para este proyecto se va a incluir las siguientes dependencias:

- Spring Web: Para crear la API REST con Controllers y manejar HTTP requests/responses.
- Spring HATEOAS: Añade hipermedios a las respuestas REST, facilitando la navegación entre recursos relacionados.
- Spring Data JPA: Para interactuar con la BD de forma declarativa.
- PostgreSQL Driver: Driver JDBC para conectar a PostgreSQL la app.
- Testcontainers: Para verificar la conexión antes de hacer el build. Además, se puede utilizar para test de integración con una base de datos real.
- Spring Boot Actuator: Endpoints de salud/métricas.
- Lombok: Genera el código repetitivo para reducir el boilerplate.

#### 2. supplier-invoice-client

- Spring Web: Para consumir la API REST del servidor.
- OpenFeign: Para crear clientes REST declarativos en vez de imperativos como en RestTemplate.
