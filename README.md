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

---

## Uso Auditado de IA

### Rol de la IA

Durante el desarrollo se utilizó un asistente de IA estrictamente como copiloto de apoyo técnico para acelerar el scaffolding inicial, redactar borradores de pruebas y documentación, contrastar contratos entre capas y diagnosticar incidencias puntuales de entorno (como la migración de anotaciones de prueba en Spring Boot 4.2 y colisiones de puertos en Windows). La definición de la arquitectura, el criterio técnico, el manejo del flujo Git y la verificación final de cada entregable mediante compilación y ejecución de pruebas fueron dirigidos y validados por el equipo desarrollador.

### Evolución

- **Base reproducible:** Se partió de Spring Initializr (Spring Boot 4.2, Java 21, Maven, Flyway, Testcontainers) y Vite + React + TypeScript con proxy `/api`, junto con `docker-compose.yml` para PostgreSQL 16.
- **Desarrollo modular en paralelo:** El proyecto se dividió en 4 ramas con carpetas exclusivas (`feat/core`, `feat/security-api`, `feat/persistence` y `feat/frontend`) para aislar el *Functional Core* de los adaptadores y la interfaz.
- **Validación incremental y depuración:** Se completó la matriz de 6 niveles de pruebas (32/32 en verde contra PostgreSQL real vía Testcontainers) y se resolvieron ajustes específicos de Spring Boot 4.2 (`@WebMvcTest`, `@DataJpaTest`), ejecución de `npm.cmd` en PowerShell y colisión del puerto `5432`.
- **Integración y sincronización:** Tras fusionar los Pull Requests, se sincronizaron `main` y `develop` verificando ausencia de diferencias (`git diff main develop`) y ejecución local completa.

### Control de decisiones

| Tema | Sugerencia de la IA | Decisión (Aceptada / Ajustada / Rechazada) | Criterio aplicado |
|---|---|---|---|
| Arquitectura hexagonal y seguridad CSRF | Mantener `domain/` sin Spring/JPA, sesión server-side con renovación CSRF y proxy `/api` en Vite | **Aceptada** | Garantiza cumplimiento estricto de `NFR-04`, `NFR-05` y `NFR-14`, validado con 32 pruebas automatizadas y `npm run build`. |
| Continuidad entre `feat/core` y `feat/security-api` | Pausar el desarrollo de controladores hasta completar el PR #1 en `develop` | **Ajustada** | Se integró `feat/core` directamente con `git merge` en la rama de trabajo para avanzar sin bloqueos y evitar conflictos `add/add` de copias manuales. |
| Control de archivos internos (`docs/`) | Versionar todos los documentos de planificación dentro de `docs/` | **Ajustada** | Se conservó `docs/` en `.gitignore` para mantener limpio el repositorio público y dejar únicamente la documentación oficial en `README.md`. |
| Colisión en puerto `5432` (PostgreSQL local vs Docker) | Cambiar el puerto por defecto del proyecto a `5433` en Docker y `application.properties` | **Rechazada** | Se detuvo el servicio local de PostgreSQL en Windows para preservar el puerto estándar `5432` sin alterar la configuración del repositorio. |
