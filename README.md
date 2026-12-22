# Ronda

[![CI](https://github.com/ipiseradev/Ronda/actions/workflows/ci.yml/badge.svg)](https://github.com/ipiseradev/Ronda/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F)
![Expo SDK 58](https://img.shields.io/badge/Expo-SDK%2058-000020)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-336791)

App para organizar juntadas de mate entre personas que no se conocen, siempre en lugares públicos.

> Estado: **API del MVP completa; app en desarrollo** (por ahora cuentas y rondas; faltan chat, perfil y moderación).
> Ver [ROADMAP.md](ROADMAP.md).

## Estructura

```
ronda/
├── mobile/     React Native + Expo + TypeScript (Expo Router, rutas en src/app/)
├── backend/    Java 21 + Spring Boot, Maven, Spring Security (JWT), Flyway
├── docs/       ADRs, modelo de datos y API
└── docker-compose.yml   PostgreSQL para desarrollo
```

Ambos lados se organizan **por funcionalidad**: `auth`, `rondas`, `chat`, `perfil`, `moderacion`.

- Backend: `backend/src/main/java/app/ronda/<módulo>/{controller,service,repository,dto,domain}`
- Mobile: `mobile/src/features/<módulo>/{screens,components,api}`. Los archivos de `mobile/src/app/` son rutas que solo reexportan pantallas.

## Requisitos (Windows 11)

| Herramienta | Versión | Instalación sugerida |
|---|---|---|
| Git | cualquiera | `winget install Git.Git` |
| JDK | 21 | `winget install EclipseAdoptium.Temurin.21.JDK` |
| Node.js | 22 LTS o superior | `winget install OpenJS.NodeJS.LTS` |
| Docker Desktop | con WSL 2 | `winget install Docker.DockerDesktop` |
| Expo Go | SDK 58 | En el celular, desde la tienda (o un emulador Android) |

Maven no hace falta: el proyecto trae el wrapper (`mvnw.cmd`).

## Cómo correrlo

Todos los comandos son para **PowerShell**, desde la raíz del repo.

### 1. Variables de entorno

```powershell
Copy-Item .env.example .env
Copy-Item mobile\.env.example mobile\.env
```

Editá `.env` y completá `DB_PASSWORD` y `JWT_SECRET` (mínimo 32 caracteres). Para generar uno:

```powershell
[Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Max 256 }))
```

`.env` nunca se sube al repo.

### 2. Base de datos

```powershell
docker compose up -d
docker compose ps        # postgres debe figurar como "healthy"
```

### 3. Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Spring lee el `.env` de la raíz automáticamente. Flyway aplica las migraciones al arrancar.

El perfil `dev` además:
- carga datos de prueba (`db/dev/R__datos_de_prueba.sql`): 4 rondas con las fechas renovadas en cada arranque y cuentas para entrar,
  como `organizador@ronda.dev`, `admin@ronda.dev` y `vecino1@ronda.dev`, todas con contraseña `ronda1234`;
- muestra el detalle de la base en `/actuator/health`.

Sin perfil (`.\mvnw.cmd spring-boot:run`) arranca con el esquema y los lugares iniciales, sin cuentas ni rondas.
Comprobación (en otra terminal):

```powershell
curl.exe http://localhost:8080/actuator/health
# {"status":"UP", ...}  (con perfil dev incluye "db": {"status":"UP", ...})
```

Salvo el registro, el login y Explorar, todo requiere JWT ([API](docs/api.md)).

Tests (necesitan Docker corriendo, porque levantan un Postgres con Testcontainers):

```powershell
.\mvnw.cmd verify    # "test" solo corre los unitarios
```

### 4. Mobile

```powershell
cd mobile
npm install
npx expo start
```

Escaneá el QR con Expo Go, o tocá `a` para abrir el emulador Android.
Si usás un celular físico, en `mobile\.env` cambiá `localhost` por la IP de tu PC (`ipconfig`).

Chequeos:

```powershell
npm run typecheck
npx expo-doctor
```

## Documentación

- [Cómo contribuir](CONTRIBUTING.md)
- [Decisiones de arquitectura](docs/adr/)
- [Modelo de datos](docs/modelo-datos.md)
- [API](docs/api.md)

## Problemas comunes en Windows

- **`mvnw.cmd` no encuentra Java:** definí `JAVA_HOME` apuntando al JDK 21 y reabrí la terminal.
- **Puerto 5432 ocupado** (Postgres instalado localmente): cambiá `DB_PORT` y el puerto de `DB_URL` en `.env`.
- **El celular no llega al backend:** permití Java en el Firewall de Windows para redes privadas.
- **Finales de línea:** `.gitattributes` los fija. Si `mvnw` falla en WSL con `\r`, ejecutá `git add --renormalize .`.
