# Sistema de Préstamo y Reserva de Equipos de Laboratorio

Aplicación web para consultar el catálogo de unidades de equipos tecnológicos de laboratorio universitario y gestionar el ciclo completo de solicitudes de préstamo/reserva (creación, aprobación/rechazo, cancelación, entrega y devolución).

## Stack y Arquitectura

- **Backend:** Java 21, Spring Boot 4.2, Maven, Spring Security (sesión server-side + CSRF), Spring Data JPA, Flyway.
- **Frontend:** React + TypeScript (Vite, `npm` con `package-lock.json`).
- **Base de datos:** PostgreSQL 16 (local con Docker Compose y pruebas aisladas con Testcontainers).
- **Arquitectura:** Hexagonal (`domain`, `ports`, `application`, `adapters`) + **Functional Core / Imperative Shell**.
- **Datos:** Exclusivamente sintéticos / de demostración (sin datos personales reales ni secretos versionados).

## Estructura del Repositorio

```text
sistema-prestamo-equipos-lab/
├── backend/                 # Proyecto Spring Boot + Maven
│   └── src/main/java/com/lab/prestamo_equipos_backend/
│       ├── domain/          # Functional Core (reglas puras sin framework)
│       ├── ports/           # Puertos de entrada y salida (in / out)
│       ├── application/     # Casos de uso
│       └── adapters/        # Web REST, Persistencia JPA y Seguridad
├── frontend/                # SPA React + TypeScript (Vite con proxy /api)
├── docs/                    # Documentación, requisitos y guía de creación
│   ├── creacion-proyecto.md # Cómo se generó el backend y el frontend
│   └── requisitos-proyecto.md
└── docker-compose.yml       # PostgreSQL local para desarrollo
```

> Para ver en detalle cómo se generó el backend desde Spring Initializr y el frontend con Vite, consulta [docs/creacion-proyecto.md](docs/creacion-proyecto.md).

---

## Prerrequisitos

- **Java JDK 21+** (el proyecto usa Maven Wrapper, no es obligatorio instalar Maven globalmente).
- **Node.js 20+** y **npm**.
- **Docker** y **Docker Compose** (para PostgreSQL local y Testcontainers).

---

## Ejecución Local

### 1. Levantar PostgreSQL con Docker

Desde la raíz del repositorio:

```bash
docker compose up -d
```

Verificar que el contenedor esté saludable (`healthy`):

```bash
docker compose ps
```

Para detener los contenedores (conservando los datos):

```bash
docker compose down
```

Para detener y borrar también el volumen de datos locales:

```bash
docker compose down -v
```

> **Credenciales locales por defecto (sintéticas, solo desarrollo):**
> - Host/Puerto: `localhost:5432`
> - Base de datos: `prestamo_lab`
> - Usuario: `lab_user`
> - Contraseña: `lab_dev_password`
>
> Pueden sobrescribirse mediante las variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD`.

---

### 2. Compilar, ejecutar y probar el Backend

Desde la carpeta `backend/`:

**Windows (PowerShell / CMD):**
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**
```bash
cd backend
./mvnw spring-boot:run
```

El backend queda disponible en `http://localhost:8080`.

**Comandos útiles de compilación y pruebas (Backend):**
```powershell
# Compilar código y pruebas
.\mvnw.cmd test-compile

# Ejecutar toda la suite de pruebas (requiere Docker activo para Testcontainers)
.\mvnw.cmd test
```

---

### 3. Instalar, ejecutar y compilar el Frontend

Desde la carpeta `frontend/`:

```bash
cd frontend
npm install
npm run dev
```

> **Nota en Windows PowerShell:** si PowerShell bloquea `npm.ps1`, ejecuta `npm.cmd install` y `npm.cmd run dev`.

El frontend queda disponible en `http://localhost:5173`. Todas las llamadas a `/api/...` se redirigen automáticamente al backend (`http://localhost:8080`) mediante el proxy configurado en `frontend/vite.config.ts`.

**Compilar versión de producción (verificación TypeScript + bundle):**
```bash
cd frontend
npm run build
```

---

## Flujo de Ramas para el Equipo

1. `main`: base estable inicial (y entregas validadas).
2. `develop`: rama de integración creada desde `main`.
3. Ramas de trabajo por módulo (desde `develop` con Pull Request hacia `develop`):
   - `feat/core`
   - `feat/persistence`
   - `feat/security-api`
   - `feat/frontend`
