# Liga Deportiva Barrial · Inscripción de jugadores (Tema 9)

Examen final · Lenguajes de Programación II · ITQ

| Capa | Tecnología |
|---|---|
| Back | Spring Boot 3.5 (Java 21), Spring Data JPA, Bean Validation, HttpSession + BCrypt (jBCrypt), Apache CXF (JAX-WS) |
| BD | PostgreSQL (`liga_barrial`) |
| Front | React 19 + Vite + axios + react-router |

## Estructura

```
liga-barrial/
├── base.sql                 tabla usuarios (proyecto base: login)
├── bd.sql                   tablas del tema: equipo y jugador + semilla (5 equipos y 39 jugadores, mínimo 5 por equipo)
├── back/  edu.uio.ligabarrial
│   ├── comun/               ApiError, GlobalExceptionHandler, excepciones
│   ├── auth/                login con HttpSession, AuthInterceptor (401/403), BCrypt
│   └── jugador/             MÓDULO DEL EXAMEN
│       ├── Jugador, Equipo                    entidades
│       ├── JugadorRequest / JugadorResponse   DTO de entrada y salida
│       ├── JugadorController                  REST /api/v1/jugadores (delgado)
│       ├── JugadorService(+Impl)              regla de negocio (409)
│       ├── JugadorRepository, EquipoRepository
│       ├── EquipoController                   GET/POST /api/v1/equipos (select y crear equipo)
│       └── soap/                              consultarJugadorPorCodigo (JAX-WS)
├── front/src/pages/jugadores/                 listado + formulario reactivo
├── pruebas/                 colección Insomnia + sobres SOAP
├── README.md
└── IA.md
```

## Cómo levantarlo

1. **Base de datos** (pgAdmin o psql):
   ```sql
   CREATE DATABASE liga_barrial;   -- conectado a "postgres"
   ```
   Luego, conectado a `liga_barrial`, ejecutar **`base.sql`** y después **`bd.sql`**.
   ```powershell
   & "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -d liga_barrial -f base.sql
   & "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -d liga_barrial -f bd.sql
   ```
2. **Back** (puerto 8080). La clave de postgres por defecto es `1234`; si es otra, cambiar
   `back/src/main/resources/application.properties` o definir `DB_PASSWORD`.
   ```powershell
   cd back; .\mvnw.cmd spring-boot:run
   ```
3. **Front** (puerto 5173):
   ```powershell
   cd front; npm install; npm run dev
   ```
   Abrir http://localhost:5173

## Usuarios de prueba

| Usuario | Contraseña | Rol | Puede |
|---|---|---|---|
| `admin` | `Admin2026` | ADMINISTRADOR | todo, incluido **eliminar** |
| `dirigente` | `Dirigente2026` | DIRIGENTE | listar, ver, crear, editar · DELETE → **403** |

## API REST (`/api/v1/jugadores`)

| Método | Ruta | Respuestas |
|---|---|---|
| GET | `/api/v1/jugadores` | 200 |
| GET | `/api/v1/jugadores/{id}` | 200 · 404 |
| POST | `/api/v1/jugadores` | **201 + Location** · 400 · 409 |
| PUT | `/api/v1/jugadores/{id}` | 200 · 400 · 404 · 409 |
| DELETE | `/api/v1/jugadores/{id}` | **204** · 404 · **403** (no admin) |
| GET | `/api/v1/equipos` | 200 (para el select, con `inscritos`) |
| GET | `/api/v1/equipos/{id}` | 200 · 404 |
| POST | `/api/v1/equipos` | 201 + Location · 400 (nombre vacío, máximo fuera de 5..25) · 409 (nombre repetido) |

Todas responden **401** sin sesión. Los errores usan `ApiError`:
`{"status":409,"mensaje":"...","errores":{"campo":"mensaje"},"fecha":"..."}`.

Ejemplo de cuerpo:
```json
{ "codigo": "JUG-0006", "nombre": "Pedro Toapanta", "cedula": "1767890123",
  "fechaNacimiento": "2001-05-05", "numeroCamiseta": 11, "estado": "HABILITADO", "equipoId": 2 }
```

## Regla de negocio (409)

> No se puede inscribir un jugador en un equipo que ya tiene `max_jugadores`.

- Está en `JugadorServiceImpl.validarCupo()` → `ReglaNegocioException` → **409**.
- Se aplica al **crear** y al **editar cuando el jugador cambia de equipo**.
- El equipo se lee con `SELECT ... FOR UPDATE` (`findByIdParaInscribir`) para que dos inscripciones
  simultáneas no superen el cupo.
- Además: código, cédula y (equipo, camiseta) repetidos → 409.
- Última barrera: UNIQUE/CHECK de PostgreSQL → `DataIntegrityViolationException` → **409** (no 500).

**Para probarlo:** el equipo *Los Pumas* tiene máximo 5 y la semilla ya le inscribe 5 jugadores.

## SOAP

- WSDL: http://localhost:8080/ws/jugadores?wsdl
- Operación: `consultarJugadorPorCodigo(codigo)` → llama al **mismo** `JugadorService.buscarPorCodigo()` que usa REST.
- Código inexistente → **SOAP Fault** `JugadorNoEncontrado`.
- Autenticación: **Basic Auth** (`admin / Admin2026`) o sesión activa; sin credenciales → 401.
  El `?wsdl` es público para poder importarlo.

En **SoapUI**: *New SOAP Project* → pegar la URL del WSDL → en la petición, pestaña *Auth* → *Basic*,
usuario `admin`, clave `Admin2026`, marcar *Authenticate pre-emptively*. Sobres listos en `pruebas/`.

## Pruebas

- **Insomnia**: *Import* → `pruebas/insomnia-liga-barrial.json`. Primero ejecutar un *Login*
  (Insomnia guarda la cookie JSESSIONID) y luego el resto. Incluye los casos inválidos (400, 401, 403, 404, 409)
  y las llamadas SOAP.
- Si pruebas crear/eliminar varias veces, vuelve a ejecutar `bd.sql` para dejar la semilla original.

## Guion para la defensa

1. Login como `admin` → listado → **Inscribir** jugador en *Deportivo Chimbacalle* (201) → **Editar** (200) → **Eliminar** (204).
2. **400**: en el formulario el botón Guardar se deshabilita con errores; en Insomnia "400 - campos inválidos".
3. **409**: inscribir en *Los Pumas (5/5 · LLENO)* → aparece el mensaje del back.
4. **401**: Insomnia → *Logout* y luego *Listar jugadores*.
5. **403**: login como `dirigente` → *Eliminar jugador* en Insomnia.
6. **SOAP**: `JUG-0001` (datos reales) y `JUG-9999` (SOAP Fault).
