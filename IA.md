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
3. **[COMPLETAR con los prompts que uses después]**

## 4. Partes asistidas por IA

- La IA generó todo el código inicial del repositorio, tomando como referencia el estilo de mi
  proyecto de la Ferretería (parcial 2): HttpSession + interceptor, `ErrorResponse`→`ApiError`, jBCrypt, React + axios.

## 5. Qué modifiqué del código generado (ejemplo concreto)

**[COMPLETAR]** — Ejemplo de formato: *"Cambié el mensaje del 409 en `JugadorServiceImpl.validarCupo()`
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

**[COMPLETAR]** con tus propias pruebas en Insomnia (`pruebas/insomnia-liga-barrial.json`), SoapUI y psql.

## 7. Error o limitación de la IA detectado y cómo lo corregí

**[COMPLETAR]** con un error real que hayas encontrado tú. Tiene que ser verdadero: en la defensa te lo pueden pedir.

## 8. Qué decidí y escribí sin IA

**[COMPLETAR]** (por ejemplo: el tema y el proyecto base, la configuración de mi PostgreSQL, las pruebas,
los commits, y los cambios que hagas a mano).
