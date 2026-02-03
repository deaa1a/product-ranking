# Product Ranking System

Sistema de ordenamiento de productos basado en criterios ponderados configurables

## Descripción

Este sistema permite ordenar productos según múltiples criterios con pesos configurables por el usuario. Utiliza el algoritmo Suma Ponderada Aditiva con normalización Min-Max para calcular un score final que determina el orden de los productos.

### Problema que resuelve

Mostrar productos ordenados, priorizando según criterios de negocio configurables.

El usuario puede configurar qué porcentaje de importancia tiene cada criterio (los porcentajes deben sumar 100).

### Criterios de Ordenamiento

El requerimiento original solicita dos criterios:

| Criterio | Descripción |
|----------|-------------|
| **SALES_UNITS** | Unidades vendidas del producto |
| **STOCK_RATIO** | Proporción de tallas disponibles (tallas con stock > 0 / total tallas) |

#### Criterio adicional: STOCK_TOTAL

- **STOCK_TOTAL** responde a la pregunta *"¿Cuánto inventario tenemos para vender?"*

Se implementó **STOCK_TOTAL** como criterio adicional, mostrando que nuevos criterios pueden ser incluidos

---

## Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| **Java** | 21 (OpenJDK) | Lenguaje principal |
| **Spring Boot** | 3.2.2 | Framework de aplicación |
| **Spring Data MongoDB** | 3.2.2 | Persistencia de datos |
| **MongoDB** | 7.0 | Base de datos NoSQL |
| **Gradle** | 8.5 | Build tool |
| **Spock Framework** | 2.4-M1 | Testing (Groovy) |
| **Testcontainers** | 1.19.3 | Contenedores para tests |
| **REST Assured** | 5.4.0 | Testing de APIs REST |
| **Docker Compose** | 3.8 | Orquestación de contenedores |

---

## Arquitectura

El proyecto implementa **Arquitectura Hexagonal** (Ports & Adapters) con tres capas:

```
src/main/java/com/glue/ranking/
├── domain/                    # Capa de Dominio
│   ├── model/                 # Entidades y Value Objects
│   ├── exception/             # Excepciones de dominio
│   └── port/                  # Puertos
│       ├── in/                # Puertos de entrada
│       └── out/               # Puertos de salida
├── application/               # Capa de Aplicación
│   └── usecase/               # Casos de uso
└── infrastructure/            # Capa de Infraestructura
    ├── adapter/
    │   ├── in/rest/           # Controladores REST
    │   │   └── dto/           # DTOs de request/response
    │   └── out/persistence/   # Implementación de repositorios
    ├── strategy/              # Estrategias de criterios
    └── config/                # Configuración de beans
```

### Principios aplicados

- **Dependency Inversion**: El dominio no depende de infraestructura
- **Single Responsibility**: Cada Use Case tiene un único método público (uan sola raz 'on para ser modificado)
- **Open/Closed**: Nuevos criterios se agregan sin modificar código existente (Strategy Pattern)
- **Rich Domain Model**: Entidades no anémicas

---

## Tipos de Tests

El proyecto incluye tres niveles de testing:

### 1. Tests Unitarios (Domain)

Prueban la lógica de negocio en entidades y value objects de forma aislada.

| Archivo | Qué prueba |
|---------|------------|
| `ProductSpec.groovy` | Cálculo de stockRatio, totalStock, métodos de mutación |
| `StockSpec.groovy` | Validaciones del value object Stock |
| `SortingWeightsSpec.groovy` | Validación de que los pesos sumen 100 |



### 2. Tests de Componente (Application)

Prueban los casos de uso con mocks de las dependencias.

| Archivo | Qué prueba |
|---------|------------|
| `SortProductsUseCaseSpec.groovy` | Algoritmo de ordenamiento completo |


### 3. Tests E2E (Infrastructure)

Prueban la aplicación completa con base de datos real (Testcontainers).

| Archivo | Qué prueba |
|---------|------------|
| `ProductCrudE2ESpec.groovy` | Endpoints CRUD (GET, POST, PUT) |
| `ProductSortingE2ESpec.groovy` | Endpoint de ordenamiento con diferentes pesos |


### Ejecutar tests

```bash
# Todos los tests
./gradlew test

# Solo tests unitarios
./gradlew test --tests "*Spec" --tests "!*E2ESpec"

# Solo tests E2E
./gradlew test --tests "*E2ESpec"
```

---

## Cómo Iniciar la Aplicación

### Prerequisitos

- Java 21+
- Docker y Docker Compose

### Paso 1: Levantar MongoDB con Docker Compose

```bash
docker-compose up -d
```

#### ¿Qué hace `init-mongo.js`?

Este script se ejecuta cuando el contenedor inicia por primera vez.


| ID | Producto | Ventas | Stock |
|----|----------|--------|-------|
| 1 | V-NECK BASIC SHIRT | 100 | S:4 / M:9 / L:0 |
| 2 | CONTRASTING FABRIC T-SHIRT | 50 | S:35 / M:9 / L:9 |
| 3 | RAISED PRINT T-SHIRT | 80 | S:20 / M:2 / L:20 |
| 4 | PLEATED T-SHIRT | 3 | S:25 / M:30 / L:10 |
| 5 | CONTRASTING LACE T-SHIRT | 650 | S:0 / M:1 / L:0 |
| 6 | SLOGAN T-SHIRT | 20 | S:9 / M:2 / L:5 |

### Paso 2: Iniciar la aplicación

```bash
./gradlew bootRun
```

La aplicación estará disponible en `http://localhost:8080`

### Paso 3: Probar la API

```bash
# Listar todos los productos
curl http://localhost:8080/api/products

# Ordenar productos (40% ventas, 30% ratio, 30% stock)
curl -X POST http://localhost:8080/api/products/sort \
  -H "Content-Type: application/json" \
  -d '{"criteria": {"SALES_UNITS": 40, "STOCK_RATIO": 30, "STOCK_TOTAL": 30}}'
```

---

## API Endpoints

### Productos

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/products` | Listar todos los productos |
| GET | `/api/products/{id}` | Obtener producto por ID |
| POST | `/api/products` | Crear nuevo producto |
| PUT | `/api/products/{id}` | Actualizar producto |
| POST | `/api/products/sort` | Ordenar productos por criterios |

### Ejemplo: Ordenar productos

**Request:**
```json
POST /api/products/sort
{
  "criteria": {
    "SALES_UNITS": 40,
    "STOCK_RATIO": 30,
    "STOCK_TOTAL": 30
  }
}
```

El response incluye toda la información del producto (`salesUnits`, `stocks`) para facilitar la verificación del ordenamiento.

### Criterios disponibles

| Criterio | Descripción |
|----------|-------------|
| `SALES_UNITS` | Unidades vendidas  |
| `STOCK_RATIO` | Proporción de tallas con stock  |
| `STOCK_TOTAL` | Total de unidades en inventario  |

---

## Algoritmo de Ordenamiento

El sistema utiliza **Simple Additive Weighting (SAW)** con normalización Min-Max:

1. **Calcular valores** de cada criterio para cada producto
2. **Obtener min/max** de cada criterio en el dataset
3. **Normalizar** valores al rango 0-1: `(valor - min) / (max - min)`
4. **Aplicar pesos**: `score = Σ(valor_normalizado × peso)`
5. **Ordenar** por score descendente

