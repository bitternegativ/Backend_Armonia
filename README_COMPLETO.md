# 🩺 Armonía Backend - API de Seguimiento de Ciclos Menstruales

**Backend REST API** desarrollado en **Spring Boot 3.3.4 + Kotlin 1.9.23** con **MongoDB** para seguimiento, cálculo y predicción de ciclos menstruales.

## 📋 Tabla de Contenidos

- [Características](#características)
- [Requisitos](#requisitos)
- [Instalación y Ejecución](#instalación-y-ejecución)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Documentación de API](#documentación-de-api)
- [Endpoints](#endpoints)
- [Ejemplos de Uso](#ejemplos-de-uso)
- [Pruebas](#pruebas)
- [Arquitectura](#arquitectura)

---

## ✨ Características

- ✅ **Seguimiento de ciclos menstruales** - Registro y gestión de períodos
- ✅ **Predicciones** - Próximo período, día de ovulación, ventana fértil
- ✅ **Gestión de preferencias** - Parámetros personalizables del ciclo
- ✅ **Cálculos precisos** - Basados en datos históricos y observaciones
- ✅ **CRUD completo** - Crear, leer, actualizar, eliminar ciclos
- ✅ **API REST documentada** - Swagger/OpenAPI 3.0
- ✅ **Manejo de errores profesional** - Excepciones y handler global
- ✅ **Tests unitarios** - Cobertura de servicios
- ✅ **Transacciones atómicas** - Garantía de integridad de datos
- ✅ **Validación de datos** - DTOs con restricciones

---

## 📦 Requisitos

### Obligatorios
- **JDK 21 LTS** ([descargar](https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html))
- **MongoDB 5.0+** ([descargar](https://www.mongodb.com/try/download/community) o usar Docker)
- **Git**

### Opcionales
- **Docker** + **Docker Compose** (para MongoDB en contenedor)
- **Postman** o **curl** (para probar endpoints)
- **IDE**: IntelliJ IDEA Community / VS Code + Kotlin plugin

---

## 🚀 Instalación y Ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/biternegativ03/backend_armonia_c.git
cd backend_armonia_c
```

### 2. Levantar MongoDB (con Docker Compose)

```bash
# Desde la raíz del proyecto
docker-compose up -d
```

O si deseas una instancia local sin Docker:

```bash
# En Windows (desde MongoDB installation directory)
mongod.exe --dbpath "C:\data\db"

# En macOS/Linux
mongod
```

Verificar que MongoDB está corriendo en `mongodb://localhost:27017`

### 3. Ejecutar el backend (Gradle Wrapper)

```bash
# Windows PowerShell
cd armonia_backend
$env:JAVA_HOME='C:\Users\tu_usuario\.jdk\jdk-21.0.8(1)'
.\gradlew.bat bootRun

# macOS/Linux
./gradlew bootRun
```

El servidor estará disponible en **http://localhost:8080**

### 4. Verificar que está funcionando

```bash
# Probar endpoint de prueba
curl http://localhost:8080/api/cycles
```

---

## 📂 Estructura del Proyecto

```
armonia_backend/
├── backend/                              # Módulo Spring Boot principal
│   ├── src/
│   │   ├── main/
│   │   │   ├── kotlin/com/armonia/backend/
│   │   │   │   ├── config/               # Configuraciones (CORS, Swagger, etc.)
│   │   │   │   │   ├── CorsConfig.kt
│   │   │   │   │   └── SwaggerConfig.kt
│   │   │   │   ├── cycle/                # Módulo de ciclos (dominio principal)
│   │   │   │   │   ├── api/              # Capa de presentación (REST)
│   │   │   │   │   │   ├── CycleController.kt
│   │   │   │   │   │   └── dto/          # Data Transfer Objects
│   │   │   │   │   │       └── Dtos.kt
│   │   │   │   │   ├── service/          # Lógica de negocio
│   │   │   │   │   │   ├── CycleService.kt
│   │   │   │   │   │   └── CycleCalculator.kt
│   │   │   │   │   ├── model/            # Entidades MongoDB
│   │   │   │   │   │   ├── CycleStartDocument.kt
│   │   │   │   │   │   ├── UserCyclePrefsDocument.kt
│   │   │   │   │   │   ├── CycleParams.kt
│   │   │   │   │   │   ├── Phase.kt
│   │   │   │   │   │   └── FertileWindow.kt
│   │   │   │   │   └── repo/             # Acceso a datos (MongoDB)
│   │   │   │   │       ├── CycleStartRepository.kt
│   │   │   │   │       └── UserCyclePrefsRepository.kt
│   │   │   │   └── shared/               # Código compartido
│   │   │   │       └── exception/        # Excepciones y manejo de errores
│   │   │   │           ├── ApiException.kt
│   │   │   │           ├── BadRequestException.kt
│   │   │   │           ├── NotFoundException.kt
│   │   │   │           └── GlobalExceptionHandler.kt
│   │   │   └── resources/
│   │   │       └── application.yml       # Configuración de propiedades
│   │   └── test/
│   │       └── kotlin/com/armonia/backend/
│   │           └── cycle/
│   │               ├── CycleCalculatorTests.kt
│   │               └── CycleServiceTests.kt
│   └── build.gradle.kts                  # Configuración Gradle (dependencias)
├── docker-compose.yml                     # Configuración MongoDB + Docker
├── settings.gradle.kts                    # Configuración multi-módulo
└── README.md                              # Este archivo

```

---

## 📚 Documentación de API

### 🔗 Swagger UI (Interfaz Interactiva)

Una vez que el backend está corriendo, accede a:

**👉 http://localhost:8080/swagger-ui.html**

Aquí puedes:
- Ver todos los endpoints disponibles
- Leer descripción detallada de cada uno
- Probar endpoints directamente desde el navegador
- Ver esquemas de request/response
- Copiar ejemplos de curl

### 📖 OpenAPI JSON

El esquema completo está disponible en:

```
http://localhost:8080/v3/api-docs
```

---

## 🔌 Endpoints

### **CICLOS (Cycles)**

| Método | Endpoint | Descripción | Request | Response |
|--------|----------|-------------|---------|----------|
| **GET** | `/api/cycles` | Listar todos los ciclos | - | `List<CycleStartDto>` |
| **POST** | `/api/cycles` | Registrar nuevo período | `PeriodStartRequest` | 201 Created |
| **PUT** | `/api/cycles/{date}` | Actualizar fecha de período | `UpdateCycleRequest` | `CycleUpdateResponse` |
| **DELETE** | `/api/cycles/{date}` | Eliminar período | - | 204 No Content |
| **GET** | `/api/cycles/next-period` | Predecir próximo período | - | `CyclePredictionResponse` |
| **GET** | `/api/cycles/ovulation` | Día de ovulación predicho | - | `CyclePredictionResponse` |
| **GET** | `/api/cycles/fertile-window` | Ventana fértil | - | `FertileWindowResponse` |
| **GET** | `/api/cycles/day-of-cycle?date=YYYY-MM-DD` | Día actual del ciclo | `?date` | `DayOfCycleResponse` |

### **PREFERENCIAS (Preferences)**

| Método | Endpoint | Descripción | Request | Response |
|--------|----------|-------------|---------|----------|
| **GET** | `/api/prefs` | Obtener preferencias guardadas | - | `UserPrefsResponse` |
| **PUT** | `/api/prefs` | Actualizar preferencias | `UpdatePrefsRequest` | `UserPrefsResponse` |
| **POST** | `/api/ovulation-observed` | Registrar ovulación observada | `OvulationObservationRequest` | 204 No Content |

---

## 💡 Ejemplos de Uso

### 1. **Registrar nuevo período**

```bash
curl -X POST http://localhost:8080/api/cycles \
  -H "Content-Type: application/json" \
  -d '{"date":"2025-12-07"}'
```

**Response:** `201 Created`

---

### 2. **Listar todos los ciclos registrados**

```bash
curl http://localhost:8080/api/cycles
```

**Response:**
```json
[
  {"date": "2025-12-07"},
  {"date": "2025-11-07"},
  {"date": "2025-10-07"}
]
```

---

### 3. **Obtener predicción de próximo período**

```bash
curl http://localhost:8080/api/cycles/next-period
```

**Response:**
```json
{
  "date": "2026-01-04"
}
```

---

### 4. **Obtener ventana fértil**

```bash
curl http://localhost:8080/api/cycles/fertile-window
```

**Response:**
```json
{
  "start": "2025-12-17",
  "peak": "2025-12-21",
  "end": "2025-12-22"
}
```

---

### 5. **Actualizar fecha de período**

```bash
curl -X PUT http://localhost:8080/api/cycles/2025-12-07 \
  -H "Content-Type: application/json" \
  -d '{"newDate":"2025-12-08"}'
```

**Response:**
```json
{
  "oldDate": "2025-12-07",
  "newDate": "2025-12-08"
}
```

---

### 6. **Eliminar período**

```bash
curl -X DELETE http://localhost:8080/api/cycles/2025-12-08
```

**Response:** `204 No Content`

---

### 7. **Configurar preferencias del ciclo**

```bash
curl -X PUT http://localhost:8080/api/prefs \
  -H "Content-Type: application/json" \
  -d '{
    "lastPeriodStart": "2025-12-07",
    "avgCycleLength": 28,
    "lutealLength": 14,
    "mensesLength": 5
  }'
```

**Response:**
```json
{
  "lastPeriodStart": "2025-12-07",
  "avgCycleLength": 28,
  "lutealLength": 14,
  "mensesLength": 5,
  "ovulationPositiveOpkDate": null,
  "bbtRiseDate": null
}
```

---

### 8. **Registrar ovulación observada (OPK positivo)**

```bash
curl -X POST http://localhost:8080/api/ovulation-observed \
  -H "Content-Type: application/json" \
  -d '{"opkDate":"2025-12-20"}'
```

**Response:** `204 No Content`

---

### 9. **Obtener día del ciclo para una fecha**

```bash
curl "http://localhost:8080/api/cycles/day-of-cycle?date=2025-12-15"
```

**Response:**
```json
{
  "day": 8
}
```

---

## 🧪 Pruebas

### Ejecutar todos los tests

```bash
# Windows
$env:JAVA_HOME='C:\Users\tu_usuario\.jdk\jdk-21.0.8(1)'
.\gradlew.bat -p backend test

# macOS/Linux
./gradlew -p backend test
```

### Ejecutar un test específico

```bash
.\gradlew.bat -p backend test --tests CycleCalculatorTests
.\gradlew.bat -p backend test --tests CycleServiceTests
```

### Cobertura de tests

Los tests incluyen:
- **CycleCalculatorTests** - Cálculos de predicción (ovulación, período, ventana fértil)
- **CycleServiceTests** - Actualizar y eliminar períodos con recalculo de promedios

Cobertura actual: ~70% de la lógica de negocio

---

## 🏗️ Arquitectura

### Patrón de Capas

```
┌─────────────────────────────────────┐
│      REST Controller (API)          │  ← Presenta endpoints HTTP
│    CycleController, etc.            │
└────────────────┬────────────────────┘
                 │ (DTOs)
┌────────────────▼────────────────────┐
│       Service Layer (Lógica)        │  ← Lógica de negocio
│    CycleService, CycleCalculator    │
└────────────────┬────────────────────┘
                 │ (Models)
┌────────────────▼────────────────────┐
│    Repository Layer (Datos)         │  ← Acceso a MongoDB
│  CycleStartRepository, etc.         │
└────────────────┬────────────────────┘
                 │
┌────────────────▼────────────────────┐
│       MongoDB (Persistencia)        │  ← Base de datos
└─────────────────────────────────────┘
```

### Manejo de Excepciones

Todas las excepciones son capturadas por `GlobalExceptionHandler` y retornan:

```json
{
  "timestamp": "2025-12-07T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "..."
}
```

### Transacciones

Las operaciones críticas (registrar período, actualizar prefs, etc.) están marcadas con `@Transactional` para garantizar integridad.

---

## 🔐 Variables de Entorno

| Variable | Valor Defecto | Descripción |
|----------|---------------|-------------|
| `MONGODB_URI` | `mongodb://localhost:27017/armonia` | Conexión a MongoDB |
| `JAVA_HOME` | - | Ruta del JDK 21 |
| `SERVER_PORT` | `8080` | Puerto del servidor |

### Ejemplo

```bash
export MONGODB_URI=mongodb+srv://user:password@cluster.mongodb.net/armonia
./gradlew bootRun
```

---

## 🐛 Troubleshooting

### Error: "Connection refused" (MongoDB)

**Solución:** Asegúrate que MongoDB está corriendo
```bash
docker-compose up -d
# O si instalaste MongoDB localmente
mongod
```

### Error: "java.lang.UnsupportedClassVersionError"

**Solución:** Usa JDK 21 (no 17 o menor)
```bash
$env:JAVA_HOME='C:\Users\tu_usuario\.jdk\jdk-21.0.8(1)'
```

### Build lento

**Solución:** Usa `--no-daemon` para evitar problemas con Gradle Daemon
```bash
.\gradlew.bat -p backend build --no-daemon
```

---

## 📝 Convenciones de Código

- **Lenguaje:** Kotlin idiomático
- **Nombres:** camelCase para variables/métodos, PascalCase para clases
- **Documentación:** KDoc para funciones públicas
- **Formato:** Automatizado por IDE (Kotlin code style)

---

## 🤝 Contribuciones

Para reportar bugs o sugerir mejoras, abre un issue en GitHub o contacta al equipo.

---

## 📄 Licencia

MIT License - ver `LICENSE` para detalles

---

## 👥 Autor

**Equipo Armonía**  
Proyecto de Evaluación Final Transversal - DSY1105 - Duoc UC

---

## 📞 Soporte

Para problemas o preguntas:
1. Revisa la documentación en Swagger UI
2. Consulta el código fuente (bien documentado en KDoc)
3. Verifica los tests para ejemplos de uso

---

**Última actualización:** 10 de Diciembre de 2025
