# Plan de Pruebas Integral de Software (IEEE 829)
## TodoStock Mobile — Sistema de Gestión de Inventarios

> **Documento:** Plan de Pruebas Integral de Software (Master Test Plan)  
> **Identificador:** `PDP-TODOSTOCK-01`  
> **Estándar:** Adaptación de IEEE 829-2008 / ISO/IEC/IEEE 29119 e ISTQB  
> **Proyecto:** TodoStock App Móvil — ISPC 2026 (Proyecto Integrador ABP II)  
> **Repositorio Oficial:** [ISPC-WEB-2025/TodoStock-AppMovil](https://github.com/ISPC-WEB-2025/TodoStock-AppMovil)  
> **Backend Centralizado:** Django REST Framework (`https://todostock.alwaysdata.net/api/`)  
> **Responsable de QA / Autor del Plan:** Miguel Flores (@mikefink22)  
> **Rama de Trabajo:** `feature/miguel_flores-TK80`  
> **Issue Asociada:** [#69 [ENABLER-QA] Suite de pruebas automatizadas, pipeline CI/CD e informe de accesibilidad](https://github.com/ISPC-WEB-2025/TodoStock-AppMovil/issues/69)  
> **Épica de Automatización:** [#200 [MIN-AUT] Mínimos de automatización Sprint 2](https://github.com/ISPC-WEB-2025/TodoStock-AppMovil/issues/200)

---

## Control de Versiones

| Versión | Fecha | Autor / Responsable | Descripción de Cambios |
| :---: | :---: | :---: | :--- |
| **v1.0** | 15/09/2026 | Equipo TodoStock | **Línea base Sprint 1:** Planificación de pruebas iniciales de navegabilidad de Activities, validación de formularios aislados (datos mock) y casos de prueba manuales. |
| **v2.0** | 11/10/2026 | Miguel Flores (@mikefink22) | **Incremento Integral Sprint 2:** Formalización bajo estándar IEEE 829. Incorporación de conexión real con API REST Alwaysdata, autenticación JWT y control por roles, cobertura integral del módulo Registro (validaciones robustas, DNI y edad mínima 18 años), incorporación de la suite de Mínimos de Automatización (`AUT-UNIT`, `AUT-NET`, `AUT-UI`, `ACC`), protocolo formal de ciclo de vida de defectos y nueva **Matriz de Ejecución Cruzada reasignada** (nadie ejecuta su propio código). |
| **v3.0** | *Roadmap* | Equipo TodoStock | **Planificación Sprints 3 y 4:** Ampliación a 15+ tests unitarios con JaCoCo, integración MockWebServer avanzada (`takeRequest`, timeouts), Postman + Newman en CI/CD, Espresso con Idling Resources, UI Automator y pruebas E2E con Appium. |

---

## 1. Introducción y Propósito

Este documento define el **Plan de Pruebas** para la aplicación móvil **TodoStock Mobile**, desarrollada en Android nativo (Java) y conectada al backend en Django REST Framework.

El objetivo es dejar definidos los niveles de prueba, el alcance funcional y no funcional, los criterios de aceptación y suspensión, la matriz de riesgos y la asignación de tareas del equipo para validar el producto durante los Sprints 0, 1, 2 y los ciclos siguientes (Sprints 3 y 4).

### Organización de la Documentación de QA
La documentación de pruebas se organiza en tres espacios:
1. **Plan de Pruebas (`docs/PLAN_DE_PRUEBAS.md`):** Qué se prueba, cómo, con qué herramientas, quién ejecuta cada módulo y bajo qué criterios se aprueba.
2. **Planilla de Casos de Prueba (Google Sheets / [Testing-y-Calidad](https://github.com/ISPC-WEB-2025/TodoStock-AppMovil/wiki/Testing-y-Calidad)):** Detalle paso a paso de cada caso (`TC-XX-##`) y registro de resultados con evidencias.
3. **Tablero Kanban y Wiki de GitHub:** Seguimiento del sprint, historias de usuario y ciclo de vida de los bugs reportados.

> **Nota sobre la plantilla inicial:** La pestaña *"Ejemplo Test Case Asistencia Te..."* de la planilla compartida corresponde al ejemplo inicial provisto por la cátedra. A partir del Sprint 2 se dejó de usar y se reemplazó por las pestañas por módulo del proyecto (Login, Registro, Movimientos, Sucursales, Productos, Stock, Contacto y Seguridad), usando la nomenclatura `TC-XX-##` vinculada a las Historias de Usuario.

---

## 2. Alcance de las Pruebas (Test Scope)

El alcance se fue ampliando en cada sprint:

```
[Sprint 0 & 1: Mocks y Navegación] ──▶ [Sprint 2: API Real, JWT, Registro y Mínimos Automatización] ──▶ [Sprints 3 & 4: CI/CD, E2E y Cobertura]
```

### 2.1 Elementos dentro del Alcance (In-Scope)

#### A. Sprint 0 y Sprint 1 (Línea Base Histórica)
* Validación de navegabilidad entre Activities y coherencia de retorno al presionar el botón *"Atrás"*.
* Formularios funcionales con validaciones locales y datos mock (Login sin API, Selección de Sucursales mock, Movimientos en memoria).
* Pruebas exploratorias y de usabilidad en dispositivos físicos y emuladores.

#### B. Sprint 2 (Ciclo Activo en Ejecución — Cierre 13/10)
* **Autenticación y Menú por Roles (US01 / #55):**
  * Login contra API REST (`POST /api/usuarios/login/`) recibiendo Access y Refresh JWT, con diferenciación de respuestas HTTP `403` por `motivo` (`pendiente_aprobacion` vs. `cuenta_desactivada`, #334).
  * Almacenamiento seguro del token en `EncryptedSharedPreferences` (`SesionManager`), con opción "Recordar mi sesión" (#332).
  * Inyección automática del header `Authorization: Bearer <token>` mediante `AuthInterceptor`.
  * Diferenciación de vistas en Menú Principal según rol (`Administrador` vs. `Empleado`).
  * Cierre de sesión seguro con invalidación de estado local y borrado de tokens.
* **Selección de Sucursal y Persistencia (US02 / #56):**
  * Consumo del listado real desde la API (`GET /api/sucursales/`).
  * Traspaso del ID de sucursal activa vía `Intent` hacia las pantallas dependientes.
* **Consulta de Stock y Alerta Visual (US03 / #57):**
  * Listado de stock en tiempo real por sucursal seleccionada (`GET /api/stock/?sucursal_id=X`).
  * Detección visual y resaltado de productos que se encuentren por debajo del umbral mínimo de existencia.
* **Formulario de Contacto y Soporte (US04 / #58):**
  * Envío de mensajes de soporte vinculados a la API (`POST /api/contacto/`).
* **Gestión y Catálogo de Productos (US05 & US09 / #59, #63):**
  * Alta de productos contra la API (restringida a Administradores).
  * Validación de unicidad de código de producto y campos obligatorios.
* **Movimientos de Stock Atómicos y Nuevas Operaciones (US06 / #60 / TK115, TK116, TK117, TK118):**
  * Registro transaccional entre sucursales (`POST /api/inventario/movimientos/`).
  * Ampliación funcional: Ingreso de mercadería (Entrada a Casa Central, ADR-0005), Salida por venta mostrador y Registro de merma o rotura de stock.
  * Selector de producto con buscador integrado en vivo (`AutoCompleteTextView` con filtrado dinámico por nombre y código).
  * Validaciones de negocio: sucursal origen distinta a destino (traslados), producto seleccionado, control de stock disponible en origen para salidas/mermas/traslados, y cantidad estrictamente entera mayor a cero (`> 0`).
  * Cobertura de pruebas formal: casos `TC-MOV-001` a `TC-MOV-011` y suite unitaria `MovimientoRequestTest` (`AUT-UNIT-05`).
* **Registro de Usuarios y Reglas de Negocio (US07 / #61):**
  * Alta de cuenta en estado `Pendiente de aprobación` (`POST /api/usuarios/registro/`).
  * Validaciones de cliente y servidor: nombre válido (mínimo 6 caracteres), email corporativo no duplicado, DNI numérico válido (7 u 8 dígitos).
  * Política de contraseñas robustas: mínimo 9 caracteres, combinando letras, números y caracteres especiales sin espacios.
  * **Regla de Edad Mínima (#221):** Validación estricta que exige ser mayor o igual a 18 años para solicitar cuenta.
* **Legislación y Protección de Datos Personales (US11 / #67):**
  * Lectura y aceptación obligatoria de Términos y Condiciones y Política de Privacidad antes del registro.
  * Funcionalidad de autoservicio *"Darme de baja"* (`DELETE /api/usuarios/me/`) con confirmación modal de baja definitiva, anonimización de datos personales y deslogueo (#334).
* **Ciberseguridad y Auditoría (RNF-SEG / #68):**
  * Casos de prueba `TC-SEG-01` a `TC-SEG-05`: expiración de sesión, fortaleza de contraseñas, control de accesos (401/403), protección contra fuerza bruta y registro en tabla `LogAuditoria`.
* **Mínimos indispensables de Automatización (Épica #200 / MIN-AUT):**
  * `AUT-UNIT-01..04`: Tests unitarios locales en JVM con JUnit 4, Mockito y patrón AAA.
  * `AUT-NET-01..02`: Pruebas de integración de repositorio con `MockWebServer` (códigos 200 y 500).
  * `AUT-UI-01..03`: Test instrumentado de UI con Espresso y patrón Screen Object en un flujo crítico.
  * `ACC-01..02`: Chequeos de accesibilidad con `AccessibilityChecks.enable()` y reporte con Accessibility Scanner.

### 2.2 Elementos Fuera de Alcance Inmediato (Pospuestos para Sprints 3 y 4)
Siguiendo las pautas oficiales del documento de cátedra (*Mínimos de Automatización*), se posponen para etapas posteriores:
* Integración continua automática con ejecución de instrumentados en GitHub Actions (`CI-01..03`).
* Automatización de pruebas end-to-end con **Appium** sobre el APK instalado.
* Pruebas de interacción a nivel de sistema operativo y diálogos nativos con **UI Automator**.
* Sincronización asíncrona avanzada con `IdlingResource` (en Sprint 2 las esperas se resuelven de forma determinística; fallas intermitentes de red se aíslan con `MockWebServer` o se reportan como bug).
* Cobertura completa de código con JaCoCo (meta de 15+ tests unitarios).

---

## 3. Estrategia y Pirámide de Pruebas

La estrategia se basa en la pirámide de automatización de pruebas de software, priorizando la ejecución de pruebas rápidas, desacopladas y determinísticas en la base:

```
                  / \
                 /   \      UI & Accesibilidad (Espresso + Screen Objects + Scanner)
                / E2E \     ────────────────────────────────────────────────────────
               /       \    Integración y Red (MockWebServer 200/500 + Postman API)
              /  INTEG  \   ────────────────────────────────────────────────────────
             /           \  Pruebas Unitarias Locales (JUnit 4 + Mockito + Patrón AAA)
            /   UNITARIA  \ [Validador con Límite/Equivalencia + ViewModel con Mocks]
           /_______________\
```

### 3.1 Nivel 1: Pruebas Unitarias Locales (`AUT-UNIT-01` a `AUT-UNIT-04`)
* **Ubicación:** `app/src/test/java/com/ispc/todostock/` (corren en la JVM local de desarrollo, ultra-rápidas, sin necesidad de emulador ni red).
* **Diseño obligatorio (Patrón AAA):** Todos los tests estructurados con bloques explícitos:
  ```java
  // Arrange (Preparación del escenario y datos)
  // Act (Ejecución del método o lógica bajo prueba)
  // Assert (Comprobación determinística de resultados)
  ```
* **Nomenclatura:** Formato estandarizado `condicion_resultadoEsperado` (ej. `password_valorLimiteDeLongitud_rechaza8YAcepta9`).
* **Técnicas de Caja Negra / Diseño aplicadas:**
  * **Partición en Clases de Equivalencia:** Clases válidas e inválidas para cada campo (sin letra, sin número, sin símbolo especial, etc.).
  * **Análisis de Valores Límite (BVA):** Contraseña (8 rechaza, 9 acepta), DNI (6 rechaza, 7/8 acepta, 9 rechaza), Nombre (5 rechaza, 6 acepta), Fecha de nacimiento (hoy acepta, mañana rechaza), Edad (cumple 18 hoy acepta, cumple 18 mañana rechaza), Cantidad de movimiento (0 rechaza, 1 acepta).
* **Alcance de Clases Planificado:**
  * `ValidadoresTest.java`: Batería de pruebas unitarias sobre la clase `Validadores` cubriendo contraseñas, DNI, fecha, edad mínima (18 años) y cantidades/sucursales de movimientos (`AUT-UNIT-01`, `AUT-UNIT-03`, `AUT-UNIT-04`).
  * `StockItemTest.java` (`AUT-UNIT-02` / #114): Suite de pruebas unitarias locales con patrón AAA sobre el cálculo de stock bajo (`stockMinimo > 0 && cantidad <= stockMinimo`), umbrales de alerta visual y mapeo de `StockSucursalDto` a `StockItem`.
  * `LoginViewModelTest.java` (`AUT-UNIT-02` / #202): Caso feliz (credenciales correctas emiten estado `Exito`) y caso de error (credenciales inválidas emiten estado `Error`), aislando el repositorio con `@Mock` y verificando `LiveData` y llamadas de comportamiento (`verify`).
  * `SesionManagerTest.java` (#332): Tests unitarios locales en JVM con JUnit 4, Mockito y patrón AAA que validan la expiración de tokens JWT, la preferencia "Recordar mi sesión" (`true`/`false`), la compatibilidad de `guardarSesion(datos)` y la limpieza en `cerrarSesion()`.
  * `MovimientoRequestTest.java` (`AUT-UNIT-05` / #302): Suite de pruebas unitarias locales en JVM con JUnit 4 y patrón AAA que valida la correcta construcción y serialización JSON de los payloads de `MovimientoRequest` (Traslado, Entrada/Ingreso, Salida/Venta, Salida/Merma) y partición de equivalencia/valores límite en cantidad.
  * `BajaDeProductoTest.java` (`AUT-UNIT-06` / #319): Suite de pruebas unitarias locales con patrón AAA que valida la detección de la marca `[INACTIVO]` y la exclusión de productos inactivos en selectores de movimientos.
  * `MascaraFechaWatcherTest.java` (#325): Suite de pruebas unitarias locales en JVM con JUnit 4 y patrón AAA que valida el formateo interactivo de fecha (`dd/MM/yyyy`), la inserción automática y borrado seguro de barras separadoras sin bucles, la normalización de texto pegado y el truncado a 10 caracteres.
  * `UsuarioDtoTest.java` (#334): Suite de pruebas unitarias locales en JVM con JUnit 4 y patrón AAA que valida la clasificación de los 4 estados del ciclo de vida del usuario (`activo`, `pendiente`, `inactivo` y `anonimizado`) y el fallback con `fecha_baja`.
  * `ErrorApiParserTest.java` (#335): Suite de pruebas unitarias locales en JVM con JUnit 4 y patrón AAA que valida el desempaquetado del objeto `"detalle"` en respuestas HTTP `400`/`403`, el fallback a claves en raíz, la prioridad de mensajes específicos y la normalización de mensajes de duplicados.

### 3.2 Nivel 2: Integración de Red y Contratos API (`AUT-NET-01` y `AUT-NET-02`)
* **Herramienta:** `MockWebServer` (Square).
* **Regla de Oro:** **Nunca se ejecutan tests unitarios ni de integración contra la red real o servidores en producción.**
* **Casos mandatorios:**
  1. **Respuesta HTTP 200 (Mock exitoso):** Simula una respuesta JSON válida del backend y comprueba que Retrofit y Gson deserialicen correctamente las entidades del modelo.
  2. **Respuesta HTTP 500 (Manejo de error de servidor):** Simula un error interno del servidor y valida que la capa de repositorio capture la excepción adecuadamente sin provocar un *crash* (ANR o excepción no controlada).
  3. **Respuestas HTTP 403 diferenciadas y filtros de consulta (`AuthRepositoryTest.java` y `UsuarioApiServiceTest.java` / #334):** Verifica la distinción de `motivo` en `403` de login (`pendiente_aprobacion`, `cuenta_desactivada` y fallback) y el envío de filtros `?estado=activos` / `?estado=pendientes` con campos nullables.

### 3.3 Nivel 3: Pruebas de API Backend (Caja Negra Independiente)
* **Herramienta:** Colecciones de Postman ejecutadas contra el backend desplegado en Alwaysdata.
* **Cobertura:** Endpoint de registro (`/api/usuarios/registro/`), endpoints de autenticación JWT (`/api/usuarios/login/`), productos, sucursales y movimientos.
* **Validación de respuestas:** Códigos de estado HTTP (200, 201, 400, 401, 403, 500) y estructura del cuerpo JSON.

### 3.4 Nivel 4: Pruebas de Interfaz de Usuario (UI) Instrumentadas (`AUT-UI-01` a `AUT-UI-03`)
* **Ubicación:** `app/src/androidTest/java/com/ispc/todostock/`.
* **Herramienta:** AndroidX Test, Espresso y `ActivityScenarioRule`.
* **Arquitectura Screen Object (Page Object Model - POM):**
  * Los selectores (`R.id`) son estrictamente privados dentro del Screen Object correspondiente (ej. `LoginScreen.java`).
  * Los métodos exponen intenciones de negocio: `escribirEmail(String email)`, `escribirPassword(String pass)`, `presionarIngresar()`.
  * La navegación devuelve la instancia de la pantalla resultante (ej. `MenuPrincipalScreen`).
  * El código del test no contiene llamadas directas a `onView(...)` ni `withId(...)`.
* **Regla de sincronización:** **Prohibido el uso de `Thread.sleep()`**.

### 3.5 Nivel 5: Accesibilidad (`ACC-01` y `ACC-02`)
* **Detección Automática (`ACC-01`):** Invocación de `AccessibilityChecks.enable()` en el bloque `@BeforeClass` del test de Espresso. Evalúa automáticamente en cada interacción contrastes de color, tamaños de áreas táctiles mínimas (48x48 dp) y descripciones de contenido (`contentDescription`).
* **Auditoría con Scanner (`ACC-02`):** Recorrido manual con la app **Accessibility Scanner** de Google sobre las 3 pantallas principales (Login, Menú y Movimientos/Registro), reportando hallazgos como Issues en GitHub con etiqueta `accesibilidad`.

### 3.6 Nivel 6: Pruebas Manuales Funcionales y de Seguridad
* Pruebas de caminos felices y negativos en emulador `Pixel_6_API_33`.
* Ejecución de casos específicos de ciberseguridad (`TC-SEG-01` a `TC-SEG-05`).

---

## 4. Criterios de Aceptación, Suspensión, Reanudación y Salida

### 4.1 Estados de Evaluación de Casos de Prueba (Estándar ISTQB)
* **`PASS` (Aprobado):** El resultado obtenido en la ejecución coincide en su totalidad con el resultado esperado (incluyendo lógica funcional y presentación de UI).
* **`FAIL` (Fallido):** Se observa cualquier discrepancia funcional, error de cálculo o defecto visual respecto al comportamiento esperado. **Obligatorio: vincular el ID de Bug correspondiente (ej. `Bug-Log-01`, `Bug-CP-01`).**
* **`BLOCKED` (Bloqueado):** El caso no puede ejecutarse debido a una falla previa o a la indisponibilidad de una precondición técnica externa (ej. endpoint no desplegado o tabla de auditoría en desarrollo).
* **`NOT RUN` (No ejecutado):** Caso diseñado y planificado que aún no ha iniciado su ejecución en el sprint.

### 4.2 Criterios de Suspensión de Pruebas
El ciclo de pruebas se suspenderá temporalmente si ocurre alguna de las siguientes condiciones:
1. Errores críticos de compilación en Android Studio Giraffe que impidan generar el build de pruebas.
2. Inestabilidad severa o caída total del backend desplegado sin disponibilidad de entorno local alternativo.
3. Defecto bloqueante en el flujo inicial de Login que impida el acceso a las demás pantallas del sistema.

### 4.3 Criterios de Reanudación
Las pruebas se reanudan cuando:
1. Se publica un Pull Request con el fix que resuelve el error bloqueante y es mergeado a `develop`.
2. Se restablece la conectividad con la API o se configura el fallback local en `local.properties`.

### 4.4 Criterios de Salida / Aprobación del Sprint (Exit Criteria)
Para dar por concluido el ciclo de pruebas del Sprint 2 se exige:
* 100% de los casos de prueba funcionales planificados ejecutados y registrados en la planilla.
* Al menos 6 tests unitarios locales en verde con patrón AAA (`AUT-UNIT-01..04`), verificables mediante el reporte HTML local de Gradle (`testDebugUnitTest`).
* Al menos 2 tests con `MockWebServer` (200 y 500) en verde (`AUT-NET-01..02`).
* 1 flujo crítico automatizado en Espresso con Screen Object y chequeos de accesibilidad activos (`AUT-UI-01..03` y `ACC-01`).
* Al menos 2 hallazgos de accesibilidad documentados como Issue con captura (`ACC-02`).
* Todos los defectos clasificados como Críticos o Altos corregidos o formalmente documentados con plan de contingencia aceptado.

### 4.5 Versionado, Trazabilidad Histórica y Re-ejecuciones entre Sprints
Para mantener el historial completo de pruebas cuando un caso se vuelve a ejecutar:
1. **No borrar ejecuciones previas:** Nunca se sobrescriben ni eliminan filas anteriores. Cada corrida queda registrada en la planilla con su fecha, resultado, estado original y evidencias.
2. **Registro de re-ejecuciones:** Al volver a probar un caso en otro sprint (regresión) o después de corregir un bug, se agrega una fila nueva conservando el ID base e indicando el intento o sprint (ej. `(segundo intento)`).
3. **Referencia al intento anterior:** En las observaciones de la nueva fila se referencia el intento previo y el Issue del bug corregido, indicando si el cambio resolvió el problema.

---

## 5. Protocolo de Gestión y Ciclo de Vida de Defectos (Bug Lifecycle)

Para evitar sesgos, quien programa un cambio no valida sus propias correcciones:

```mermaid
flowchart LR
    A([Falla detectada]) --> B[Crear Issue 'bug']
    B --> C[Fix en branch]
    C --> D[PR -> 'Testing QA']
    D --> E[Reverificación QA]
    E -->|Pasa| F[PASS -> 'Done']
    E -->|Falla| G['In Progress']
    G --> C
    F -.-> H([Regresión])
```

### Reglas Operativas Fundamentales:
1. **Un bug, un Issue:** Cada defecto detectado se reporta individualmente en GitHub Issues con la etiqueta `bug`, indicando pasos de reproducción, resultado esperado vs. obtenido, componente afectado y el ID del caso (`TC-XX-##`).
2. **Prohibición de auto-cierre:** **Quien programa la solución técnica NO cierra el Issue.** Al completar el código y crear el Pull Request, el desarrollador mueve la tarjeta en el Kanban a la columna **`Testing (QA)`**.
3. **Reverificación por el tester original:** El integrante que detectó el bug y ejecutó el caso originalmente es quien vuelve a correr la prueba.
4. **Cierre:** Si la prueba pasa, el tester actualiza el estado a `PASS` en la planilla, adjunta la evidencia, actualiza la Matriz de Trazabilidad (RTM) y mueve el Issue a **`Done`**.
5. **Regresión:** Después de cada corrección confirmada, se vuelven a ejecutar los casos relacionados del mismo módulo para verificar que el cambio no rompió otra funcionalidad.

---

## 6. Entornos de Prueba, Herramientas y Requisitos

### 6.1 Hardware y Emulación
* **Dispositivo Virtual Principal:** AVD `Pixel_6_API_33` (Android 13.0, Tiramisu, API Level 33, arquitectura x86_64).
* **Dispositivos Físicos:** Celulares Android con versiones entre Android 7.0 (API 24 - minSdk) y Android 14 (API 34) con depuración USB habilitada.

### 6.2 Entorno de Desarrollo y Configuración
* **IDE Oficial:** Android Studio Giraffe (2022.3.1).
* **Java Development Kit:** JDK 17 provisto por la instalación de Giraffe (**no usar JDK 21 del sistema operativo**).
* **Gradle / Build Tools:** Gradle 8.0 y Android Gradle Plugin (AGP) 8.1.1 (versiones fijadas, sin actualizar para evitar roturas de compatibilidad).
* **Animaciones:** Desactivadas en tests instrumentados vía configuración Gradle (`testOptions { animationsDisabled = true }`).

### 6.3 Infraestructura de Red y Backend
* **Servidor Central (Producción):** `https://todostock.alwaysdata.net/api/` (disponible públicamente vía HTTPS con certificado SSL/TLS).
* **Servidor Local (Desarrollo / Contingencia):** Django corriendo en `http://127.0.0.1:8000/`, accesible desde el emulador Android mediante la IP alias `http://10.0.2.2:8000/` configurada en `local.properties`.

### 6.4 Herramientas de Calidad y Software de Soporte
* **Frameworks de Testing:** JUnit 4.13.2, Mockito Core 4.11.0, MockWebServer (OkHttp 4.12.0), AndroidX Test Core, Espresso Core 3.5.1, Espresso Accessibility.
* **Inspección de Accesibilidad:** Google Accessibility Scanner app y Accessibility Testing Framework.
* **Pruebas de Red y API:** Postman v10 / Newman CLI.
* **Gestión y Control de Versiones:** Git, GitHub CLI (`gh`), GitHub Projects (Kanban de 5 columnas: Product Backlog, ToDo, In Progress, Testing (QA), Done).

---

## 7. Recursos, Roles y Matriz de Ejecución Cruzada

Para dar cumplimiento a las buenas prácticas de QA y a la consigna académica, el equipo implementa **testeo cruzado estricto**: ningún desarrollador ejecuta las pruebas manuales o de interfaz de la funcionalidad que programó.

### 7.1 Equipo de Pruebas y Responsabilidades Principales
* **Miguel Flores (@mikefink22):** Autor de pruebas de sesión, interceptor HTTP y menú por rol (`TK05`, `TK06`, `TK07`, `TK48`). Diseño de caso de seguridad `TC-SEG-01` (`TK55`). Ejecutor cruzado en `TK85`.
* **Aylén Bartolino Luna (@AylenBL8):** Scrum Master. Autora de validaciones y tests unitarios de Registro y Movimientos (`TK60`, `TK34`, `TK47`). Diseño de caso de seguridad `TC-SEG-05` (`TK59`). Ejecutora cruzada en `TK89`.
* **Virginia García (@virginia-garcia):** Autora de pruebas de stock por sucursal y alerta de umbral (`TK16`, `TK17`). Diseño de caso de seguridad `TC-SEG-03` (`TK57`). Ejecutora cruzada en `TK87`.
* **Pedro González (@PedroGonzalez1212):** Autor de pruebas de alta de producto y contacto (`TK23`, `TK42`). Diseño de caso de seguridad `TC-SEG-04` (`TK58`). Ejecutor cruzado en `TK88`.
* **Candelaria Barjollo (@candebar):** Autora de pruebas de selección de sucursales y perfil (`TK12`, `TK94`, `TK95`). Diseño de caso de seguridad `TC-SEG-02` (`TK56`). Ejecutora cruzada en `TK86`.
* **Octavio Arnaudo (@OctavioArnaudo):** QA & Documentación. Gestión de actas, RTM y enlace de evidencias en Wiki.

### 7.2 Matriz Oficial de Asignación y Ejecución Cruzada (Sprint 2 - Modificada el 11/10)

| Tarea de Ejecución | Responsable QA Asignado | Módulo / Casos de Prueba a Ejecutar | Desarrollador del Código (Aislado de la prueba) |
|---|---|---|---|
| **TK85 (Issue #138)** | **Miguel Flores** | `TC-SSUC-01` (Listado sucursales)<br>`TC-STK-01` (Stock real por sucursal)<br>`TC-MOV-004` (Cantidad negativa en movimiento)<br>`TC-MOV-005` (Campo cantidad vacío) | Candelaria Barjollo (Sucursal)<br>Virginia García (Stock)<br>Aylén Bartolino (Movimientos) |
| **TK86 (Issue #139)** | **Candelaria Barjollo** | `TC-MOV-001` (Movimiento válido)<br>`TC-MOV-006` (Producto no seleccionado)<br>`TC-REG-03` (Registro con datos válidos en UI)<br>`TC-REG-04` (Registro con contraseñas no coincidentes) | Aylén Bartolino (Movimientos y Registro) |
| **TK87 (Issue #140)** | **Virginia García** | `TC-L-01` (Validación campos vacíos Login)<br>`TC-L-02` (Login exitoso hacia menú)<br>`TC-MOV-002` (Origen y destino iguales)<br>`TC-MOV-003` (Cantidad igual a cero)<br>Reverificación de bug `Bug-Log-01` (`TK92`) | Miguel Flores (Login)<br>Aylén Bartolino (Movimientos) |
| **TK88 (Issue #141)** | **Pedro González** | `TC-L-03` (Persistencia y botón atrás)<br>`TC-L-04` (Validación contraseña corta)<br>`TC-REG-01` (Registro con email duplicado en UI)<br>`TC-REG-02` (Registro con menor de 18 años en UI) | Miguel Flores (Login)<br>Aylén Bartolino (Registro) |
| **TK89 (Issue #142)** | **Aylén Bartolino Luna** | `TC-CP-01` (Validación campos en Carga Producto)<br>`TC-C-01` (Envío de formulario Contacto)<br>`TC-SSUC-02` (Navegación con parámetro Intent)<br>`TC-STK-02` (Alerta visual bajo umbral)<br>Reverificación de bug `Bug-CP-01` (`TK93`) | Pedro González (Producto y Contacto)<br>Candelaria Barjollo (Sucursal)<br>Virginia García (Stock) |

---

## 8. Matriz de Gestión de Riesgos y Contingencias

| ID | Riesgo Identificado | Prob. | Impacto | Estrategia de Mitigación y Contingencia |
| :---: | :--- | :---: | :---: | :--- |
| **R01** | **Módulo Registro sin cobertura funcional en cliente** | Baja | Alta | **Estrategia de mitigación:** Establecer cobertura en tres niveles en el diseño: suite de pruebas unitarias sobre `Validadores`, especificación de pruebas de integración de API en Postman y planificación de casos de interfaz asignados a Candelaria y Pedro (`TC-REG-01..04`). |
| **R02** | **Intermitencia o fallos de red en pruebas automatizadas (*flakiness*)** | Media | Alta | **Mitigado:** Prohibición absoluta de conectar tests automatizados locales a la red real. Aislamiento determinístico con `MockWebServer` para respuestas HTTP 200 y 500 (`AUT-NET-01/02`). |
| **R03** | **Discrepancia en reglas de validación entre Django y la App Móvil** | Media | Media | **Mitigado:** Espejado de validaciones en clase `Validadores.java` (longitud de contraseña 9+, formato DNI 7/8 dígitos y edad mínima de 18 años calculada con fecha de referencia). Pruebas de API contra backend desplegado para validar coherencia en códigos de error HTTP 400. |
| **R04** | **Indisponibilidad del servidor en la nube Alwaysdata durante pruebas** | Baja | Media | **Mitigado:** Configuración de fallback documentada en `README.md` y `local.properties`: levantar backend Django localmente y conectar el emulador mediante `http://10.0.2.2:8000/`. |
| **R05** | **Sesgo del desarrollador al evaluar su propio código** | Alta | Alta | **Mitigado:** Aplicación estricta de la Matriz de Ejecución Cruzada (`TK85` a `TK89`). Ningún integrante ejecuta pruebas de funcionalidades que haya programado. |
| **R06** | **Inconsistencia de estados de prueba con defectos de UI conocidos** | Media | Media | **Mitigado:** Adopción estricta del criterio ISTQB: casos con fallos visuales (`TC-L-01` y `TC-CP-01`) no se marcan como `PASS`, sino como `FAIL` vinculados a sus respectivos reportes de bug (`Bug-Log-01` y `Bug-CP-01`), cerrándose únicamente tras la reverificación del fix. |

---

## 9. Entregables de Calidad y Matriz de Trazabilidad (RTM)

### 9.1 Entregables Comprometidos
1. **Plan de Pruebas de Software (Este documento):** Publicado en repositorio (`docs/PLAN_DE_PRUEBAS.md`) y en la Wiki del proyecto.
2. **Planilla de Casos de Prueba Actualizada:** Planilla con estructura modular y columnas obligatorias:
   * `Historia de Usuario y Criterio de Aceptación (HU / CA)`
   * `Identificador del Caso (TC-XX-##)`
   * `Capa de Prueba (Unitaria, Red, UI, API, Manual)`
   * `ID de Test Automatizado (Clase#método)`
   * `Etiquetas / @TAGS` (#Funcionales, #CajaNegra, #ValorLimite, etc.)
   * `Precondiciones, Pasos y Datos de Prueba`
   * `Resultado Esperado, Obtenido y Estado (PASS / FAIL / BLOCKED)`
   * `Bug ID Asociado y Enlace de Evidencia`
3. **Reportes de Automatización:**
   * Reporte HTML generado localmente por Gradle para tests unitarios: `app/build/reports/tests/testDebugUnitTest/index.html`.
   * Reporte HTML de tests instrumentados Espresso: `app/build/reports/androidTests/connected/index.html`.
4. **Evidencias Gráficas y Audiovisuales:** Capturas y grabaciones en video alojadas en la Wiki (`Testing-y-Calidad`) vinculadas a cada caso de prueba.
5. **Informe de Accesibilidad:** Hallazgos detectados con Accessibility Scanner documentados con capturas y clasificados por severidad.

### 9.2 Matriz de Trazabilidad Resumida (Historias de Usuario vs. Casos de Prueba)

| Historia de Usuario (HU) | Criterio de Aceptación (CA) | Tareas (TK) | Casos de Prueba / Tests Automatizados Asociados |
|---|---|---|---|
| **US01: Login y Menú** | Credenciales válidas acceden según rol; datos vacíos bloquean; diferenciación `403` por motivo; opción "Recordar mi sesión" controla persistencia; cierre de sesión borra token. | TK05, TK07, TK48, TK92, #332, #334 | `TC-L-01`, `TC-L-02`, `TC-L-03`, `TC-L-04`<br>`LoginViewModelTest` (`AUT-UNIT-02`)<br>`AuthRepositoryTest` (`403` por motivo)<br>`SesionManagerTest`<br>Espresso Login Flow (`AUT-UI-01`) |
| **US02: Sucursales** | Listado real desde API; selección transfiere ID por Intent. | TK12 | `TC-SSUC-01`, `TC-SSUC-02` |
| **US03: Stock** | Stock en tiempo real; alerta visual si está bajo el umbral. | TK16, TK17, TK61 | `TC-STK-01`, `TC-STK-02`<br>`StockItemTest` (`AUT-UNIT-02`) |
| **US04: Contacto** | Formulario valida y envía mensaje exitosamente a soporte. | TK42 | `TC-C-01` |
| **US05 & US09: Productos** | Solo Admin da de alta/edita/elimina; código único; campos obligatorios; exclusión de inactivos. | TK23, TK38, TK39, TK93, TK122 | `TC-CP-01`, `TC-CP-02`<br>`BajaDeProductoTest` (`AUT-UNIT-06`) |
| **US06: Movimientos** | Traslado atómico (origen != destino); Ingreso restringido a Casa Central; Salida por venta; Mermas/Roturas; cantidad > 0 y stock suficiente; buscador integrado de producto; exclusión de inactivos. | TK27, TK115, TK116, TK117, TK118, TK122 | `TC-MOV-001` a `TC-MOV-011`<br>`MovimientoRequestTest` (`AUT-UNIT-05`)<br>`BajaDeProductoTest` (`AUT-UNIT-06`)<br>`ValidadoresTest#cantidadValida`<br>`ValidadoresTest#origenYDestinoDistintos` |
| **US07: Registro** | Alta con cuenta pendiente; DNI 7/8 dígitos; password robusta; mayor de 18 años; máscara y validación temprana de fecha. | TK34, TK35, TK47, TK60, #325 | `TC-REG-API-01..05`<br>`ValidadoresTest` (15 tests de contraseñas, DNI, fecha y edad)<br>`MascaraFechaWatcherTest` (10 tests de máscara y formato)<br>`TC-REG-EDAD-01..02`<br>`TC-REG-01..04` |
| **US08: Gestión de usuarios** | Listado filtrado por estado (`activos`/`pendientes`); exclusión de anonimizados; edición, baja administrativa y mapeo de errores `400` (`detalle`) por campo. | TK37, TK109, #334, #335 | `UsuarioDtoTest`<br>`UsuarioApiServiceTest`<br>`ErrorApiParserTest` |
| **US11: Legislación** | Términos obligatorios antes de registro; opción 'Darme de baja' definitiva con anonimización de datos personales, borrado de sesión y auditoría. | TK52, #334 | `TC-SEG-05` (Parte 1 y 2) |
| **RNF-SEG: Seguridad** | Expiración de token; protección fuerza bruta; tabla LogAuditoria. | TK46, TK49, TK51 | `TC-SEG-01`, `TC-SEG-02`, `TC-SEG-03`, `TC-SEG-04`, `TC-SEG-05` |

### 9.3 Especificación de Casos de Prueba: Módulo Movimientos Ampliado (Sprint 2 / TK118)

| Identificador | Nombre / Objetivo | Tipo Movimiento | Precondición y Datos de Prueba | Resultado Esperado | Capa y Automatización Asociada |
|---|---|---|---|---|---|
| **`TC-MOV-008`** | **Ingreso de mercadería válido (Entrada)** | Ingreso (`Entrada`) | Sesión activa de Administrador. Sucursal Casa Central preseleccionada por ADR-0005. Seleccionar producto del catálogo y cantidad entera > 0 (ej. 20). | Petición `POST /api/inventario/movimientos/` con payload `tipo="Entrada"`, `id_suc_destino=null`, `motivo="Ingreso de mercadería"`. Respuesta HTTP 201/200, modal de confirmación exitoso y actualización de stock. | Unitaria (`MovimientoRequestTest#ingreso_generaPayloadEntradaSinDestino`) + Manual UI. Programado Espresso para Sprint 3. |
| **`TC-MOV-009`** | **Salida de mercadería por venta de mostrador** | Venta (`Salida`) | Sesión activa (Admin o Empleado). Sucursal con stock disponible. Seleccionar producto con stock suficiente (ej. disp. 10) y cantidad 3. | Petición `POST /api/inventario/movimientos/` con payload `tipo="Salida"`, `motivo="Venta en mostrador"`. Descuento atómico de 3 unidades en el stock de la sucursal y diálogo de venta registrada. | Unitaria (`MovimientoRequestTest#venta_generaPayloadSalidaSinDestinoYMotivoVenta`) + Manual UI. Programado Espresso para Sprint 3. |
| **`TC-MOV-010`** | **Registro de merma o rotura de stock** | Merma (`Salida`) | Sesión activa. Sucursal origen seleccionada. Seleccionar producto y cantidad averiada/rota (ej. 1). | Petición `POST /api/inventario/movimientos/` con payload `tipo="Salida"`, `motivo="Merma o rotura de stock"`. Descuento de stock en la sucursal y feedback visual de merma registrada. | Unitaria (`MovimientoRequestTest#merma_generaPayloadSalidaSinDestinoYMotivoMerma`) + Manual UI. Programado Espresso para Sprint 3. |
| **`TC-MOV-011`** | **Rechazo de salidas o mermas que superan stock disponible** | Venta / Merma / Traslado | Sucursal con producto seleccionado que posee existencia N (ej. 5). Ingresar cantidad N+1 (ej. 6). | Validación preventiva en cliente antes de enviar: bloqueo de solicitud con error visual en `TextInputLayout` ("La cantidad supera el stock disponible en el origen (5)"). Si el backend responde 400 (`stock_disponible`), extracción de mensaje de error y actualización automática de la lista. | Unitaria (`MovimientoRequestTest#cantidadValida_valoresLimite_comportamientoEsperado`) + Manual UI. Programado MockWebServer para Sprint 3. |

---

## 10. Roadmap de Evolución y Escalabilidad (Sprints 3 y 4)

A continuación se resumen los próximos pasos planificados para QA en los siguientes sprints:

```mermaid
timeline
    title Roadmap de Calidad (TodoStock Mobile)
    Sprint 1 : Navegabilidad básica : Mocks de datos : Pruebas manuales exploratorias
    Sprint 2 : API REST centralizada : JWT y Roles : Mínimos de Automatización (JUnit + MockWebServer + Espresso + Scanner) : Matriz de Ejecución Cruzada
    Sprint 3 : Ampliar a 15+ tests unitarios : Métricas de cobertura con JaCoCo : MockWebServer avanzado (takeRequest/404/timeouts) : Postman + Newman CLI : Pipeline CI en GitHub Actions (CI-01)
    Sprint 4 : Pruebas de sistema con UI Automator (Permisos) : Pruebas E2E sobre APK con Appium : Auditoría manual TalkBack completa : Pipeline instrumentado en emuladores (CI-02/03)
```

### 10.1 Sprint 3: Ampliar y Estabilizar
* **Ampliación de Cobertura Unitaria:** Extender los tests unitarios a 15 o más casos, incorporando medición de cobertura de líneas y ramas mediante el plugin **JaCoCo**.
* **Tests Unitarios de Capa de Datos:** Implementar las tareas planificadas `#TK62` (tests unitarios de repositorios con dobles de prueba), `#TK63` (tests unitarios de sesión, token y `AuthInterceptor`) y `#TK61` (stock bajo umbral y DTO mappers).
* **MockWebServer Exhaustivo:** Incorporar verificación de peticiones salientes (`server.takeRequest()`), simulación de errores HTTP 404 Not Found, respuestas JSON malformadas y latencias artificiales de timeout.
* **Automatización de API con Newman:** Integrar las colecciones de Postman para su ejecución headless mediante **Newman**.
* **Integración Continua (CI):** Implementar el primer workflow de GitHub Actions que ejecute automáticamente `./gradlew testDebugUnitTest` ante cada Push o Pull Request hacia `develop`.
* **Idling Resources:** Migrar las esperas asíncronas de Espresso hacia `CountingIdlingResource` para evitar falsos positivos por latencia de red.
* **Automatización de UI y Contratos para Movimientos (TK118 / Roadmap):** Automatización de pruebas de interfaz con Espresso (Screen Object) para ventas e ingresos; integración de red con `MockWebServer` para respuestas 201 y 400 (`stock_disponible` / Casa Central); y pruebas de contrato Postman/Newman para nuevos tipos de movimientos.

### 10.2 Sprint 4: Sistema, E2E y Accesibilidad Completa
* **Pruebas de Sistema con UI Automator (`AUT-SYS-01/02`):** Automatizar la interacción con diálogos del sistema operativo (permisos de notificaciones o almacenamiento).
* **Pruebas End-to-End con Appium (`AUT-E2E-01`):** Diseñar y ejecutar una suite de pruebas smoke sobre el archivo binario empaquetado (APK en release) probando la app como usuario final en caja negra.
* **Auditoría Integral de Accesibilidad:** Ejecución de checklist manual exhaustivo con lector de pantalla **TalkBack**, verificación de fuentes escalables (`sp`), contraste WCAG AA/AAA y soporte en múltiples orientaciones.
* **Pipeline CI/CD Completo (`CI-02/03`):** Pipeline automatizado que levante emuladores Android en runner para ejecutar tests instrumentados de Espresso, publicar reportes HTML como artefactos y validar compilación final de release.
