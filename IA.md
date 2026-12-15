# Declaración de uso de Inteligencia Artificial

> ⚠️ Este archivo se evalúa contra lo que expliques en la defensa (criterio I1).
> Lo marcado con **[COMPLETAR]** solo lo puedes escribir tú, con lo que realmente hiciste.
> Si el docente detecta una contradicción, I1 = 0.

## 1. Herramientas usadas y versión

| Herramienta | Versión | 
|---|---|
| Claude Code (app de escritorio de Claude, pestaña Code) | modelo Claude Opus 5.5 |
| **[COMPLETAR si usaste otra: ChatGPT, Copilot…]** | |

## 2. Para qué se usó

- Leer el enunciado del examen (PDF) y proponer la estructura del módulo del Tema 9.
- Generar el proyecto completo: `base.sql`, `bd.sql`, back Spring Boot (REST + SOAP + HttpSession),
  front React, colección de Insomnia, sobres SOAP y README.
- Probar los endpoints (curl) y el front en un navegador.

## 3. Prompts principales (copiados tal como se escribieron)

1. `ayudame a hacer esto mi tema es el numero 9 de Liga deportiva barrial: inscripción de jugadores`
   (adjuntando el PDF del examen)
2. A la pregunta de sobre qué proyecto base trabajar respondí: `crea uno completamente nuevo`
3. Segunda sesión (el mismo día), en orden:
   - `ayduame a hacer esto mi tema es el 9 de la liga barrial` (adjuntando otra vez el PDF; la IA encontró el proyecto ya generado y lo revisó)
   - `Sí, prepara Git`
   - `como creo el repositorio en mi git`
   - `mejora el diseño`
   - `agregale mas datos y que sean jugadores de diferentes equipos`
   - `hagamosle que cada equipo este separado y al mometo de seleccionar el equipo entre y podamos ver los jugadores`
   - `haz que sea un minimo de 5 jugadores y maximo 25`
   - `ponle tambien para crear equipos`
   - `si cumplimos con todos los requisitos que se nos piden?`
   - `Sí, súbelos`
   - `y q pongo?` (para completar este archivo)

## 4. Partes asistidas por IA

- La IA generó todo el código inicial del repositorio, tomando como referencia el estilo de mi
  proyecto de la Ferretería (parcial 2): HttpSession + interceptor, `ErrorResponse`→`ApiError`, jBCrypt, React + axios.
- En la segunda sesión la IA también:
  - creó el repositorio Git y separó los commits (base-examen, BD, REST, SOAP, front, docs) y la etiqueta `examen-final`;
  - rediseñó el front (`index.css`, login, listado y formulario) sin cambiar la lógica;
  - amplió la semilla de `bd.sql` a 39 jugadores (mínimo 5 por equipo);
  - agregó la vista de equipos (`EquipoLista`, `EquipoDetalle`) que reutiliza `GET /equipos` y `GET /jugadores`;
  - agregó crear equipos: `EquipoRequest`, `EquipoService.crear` (409 por nombre repetido), `POST /api/v1/equipos` y `EquipoFormulario`.

> Nota de transparencia: el proyecto base (login, conexión a PostgreSQL, front) también se generó el día del examen,
> y el commit `base-examen` se hizo después de las 10:00 (se ve en la hora de los commits).

## 5. Qué modifiqué del código generado (ejemplo concreto)

"Cambié el mensaje del 409 en `JugadorServiceImpl.validarCupo()`
para que muestre ..."* o *"Agregué la validación ... en `validarJugador.js`"*.

## 6. Cómo verifiqué que la solución es correcta

Verificaciones hechas durante la generación (curl contra el back levantado y PostgreSQL 18):

| Caso | Resultado obtenido |
|---|---|
| GET /api/v1/jugadores sin sesión | 401 |
| Login admin / dirigente / clave mala | 200 / 200 / 401 |
| POST con campos inválidos | 400 con un mensaje por campo |
| POST en *Los Pumas* (5/5) | 409 "El equipo Los Pumas ya tiene 5 de 5 jugadores…" |
| POST válido | 201 + `Location: /api/v1/jugadores/{id}` |
| Cédula repetida / camiseta repetida en el equipo | 409 / 409 |
| PUT cambiando a un equipo lleno | 409 |
| GET /api/v1/jugadores/999 · /abc | 404 · 400 |
| DELETE como dirigente / como admin | 403 / 204 |
| ?wsdl · SOAP JUG-0001 · SOAP JUG-9999 · SOAP sin credenciales | WSDL · datos reales · SOAP Fault · 401 |
| Front: formulario con errores | mensajes por campo y Guardar deshabilitado; el 409 del back se muestra |

Verificaciones de la segunda sesión (hechas por la IA y vistas en pantalla):

| Caso | Resultado obtenido |
|---|---|
| `mvnw compile` y `npm run build` | sin errores |
| `bd.sql` ejecutado con psql y conteo por equipo | 5/5, 7/11, 8/15, 9/20, 10/25 |
| POST /api/v1/equipos sin sesión · vacío y máximo 30 · "los pumas" · válido | 401 · 400 (2 mensajes) · 409 · 201 + Location |
| Front en el navegador: login, listado, equipos, detalle, formulario con equipo preseleccionado | correcto |

**[COMPLETAR]** con tus propias pruebas en Insomnia (`pruebas/insomnia-liga-barrial.json`), SoapUI y psql.

## 7. Error o limitación de la IA detectado y cómo lo corregí

cuando pedi que "mínimo 5 y máximo 25", la IA lo entendió como datos de prueba (completar la semilla) y no como una regla nueva
## 8. Qué decidí y escribí sin IA

(la vista por equipos, crear equipos)
