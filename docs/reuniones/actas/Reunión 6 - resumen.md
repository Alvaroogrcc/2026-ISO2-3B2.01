# Reunión 6 — Organización de la implementación

**Fecha:** 21/11/2026  
**Duración aproximada:** 45 minutos  
**Asistentes:** Álvaro García Cámara, Raúl Arroyo Cañadas, Marcelino Izquierdo Molina, Abraham Escalona Seco de Herrera, Víctor Bravo Rojo y Juan Zopeque Ginés.  
**Objetivo:** revisar la propuesta de arquitectura para la implementación, crear el archivo de contexto para los agentes, reorganizar las APIs por recurso y fijar el contrato de errores, la seguridad y el versionado antes de empezar los casos de uso.

## 1. Módulos Maven y rama para los agentes

- Se revisa la estructura Maven del proyecto. En el panel aparecen el proyecto raíz **radiodiagnóstico**, **cliente** y **servidor**; cliente y servidor tienen su propio `pom.xml`.
- Abraham propone crear una rama específica para dejar las instrucciones y el plan de los agentes, y evitar que hagan cambios raros.
- Se crea una rama de documentación a partir de `develop` para añadir `agents.md`.
- El archivo debe ir en la **raíz del repositorio**. Se crea por error dentro de `cliente` y se mueve a su sitio, debajo del `README`.
- El archivo recoge el contexto del proyecto y las reglas que deben seguir los agentes.
- Se hace el commit “creación archivo agents”, se publica la rama y se abre una **pull request**.
- La protección de rama exige revisión, así que la PR queda bloqueada hasta que alguien la revisa y la aprueba. Finalmente se mergea.

## 2. Revisión de la propuesta de arquitectura

Se repasa punto por punto una propuesta de implementación y se decide qué aplicar.

### 2.1 Una API por recurso

- Actualmente existen `ApiClient` y `ApiClientRest`, que centralizan toda la comunicación con el servidor.
- Se acuerda sustituirlos por **una interfaz o contrato por recurso**: `ApiCita`, `ApiPaciente`, `ApiDoctor`, `ApiAdministrador`, etc.
- Motivos:
  - Evitar que los 21 casos de uso choquen en un mismo archivo.
  - Respetar la **segregación de interfaces** de SOLID.
  - Aislar los fallos: si falla el API de citas, el resto puede seguir funcionando.
- Cada recurso debe poder comunicarse con el servidor por su cuenta, sin pasar todo por una única fachada.

### 2.2 Entidad Solicitud y modelo de datos

- Falta una entidad para **solicitar una prueba**. La usan los casos de uso 6, 7, 8, 13 y 15; si no se define, cada grupo la inventa por su lado.
- El médico es quien realiza la prueba.
- La agenda no lleva estado propio: se reduce a si tiene cita o no.
- El enunciado separa la prescripción del médico de la cita que gestiona administración.
- `EstadoCita` ya existe en el código, aunque hay que comprobar que está bien integrado.
- Se propone una clase **Persona** de la que heredan **Paciente** y **Doctor**, con un identificador común. Se debate si debe ser una decisión funcional o de diseño.

### 2.3 Contrato de errores

- Se proponen excepciones comunes desde la iteración 0: **entidad no encontrada** (404), **validación incorrecta** (400) y **acceso denegado** (403).
- Un **contrato de errores único** permite que el cliente interprete cualquier caso de uso. Es barato ahora y caro de homogeneizar después.
- `obtenerCita` devuelve `null` si la cita no existe y el controlador lo trata como nulo, mientras que los errores van por `ApiException`. Es ambiguo: un `null` puede significar “no existe” o “algo ha fallado”.
- Se acuerda que el **404 del servidor se convierta en `ApiException`** con un código específico, por ejemplo “Cita no encontrada”, y que **no se devuelvan `null`**.
- La regla se aplica a los tres recursos y a todos los casos de uso. 

### 2.4 Integración continua y documentación

- Se plantea un **CI**:
  - En la iteración 0: GitHub Actions con `mvn verify` en cada pull request a `develop` o `main`, y protección de rama que exija el check en verde.
  - Más adelante: ArchUnit, cobertura de interacción y escaneo de dependencias.
- Sin CI no se puede cumplir el requisito de “CI en verde”.
- El resto se escalona porque el calendario deja poco margen; los umbrales de cobertura se recalibrarán después de la iteración 1.
- La documentación se hará con **Javadoc**.
- Se comprueba que `context.md` y `decisions.md` ya existen; no hace falta `plan.md`, porque las decisiones están en `DECISIONS.md`. `agents.md` se añade como contexto para los agentes.

## 3. Refactorización de las APIs

- En `cliente/src/servicios` se crean APIs por entidad: `ApiCita`, `ApiPaciente` y `ApiDoctor`, cada una con su cliente.
- Se eliminan `ApiClient` y `ApiClientRest`, marcados como **deprecated/legacy** y que ya no usa nadie.
- Se añade el enum **`RolSolicitante`** y la clase **`Solicitante`**, con DNI y rol, para saber quién realiza la petición.
- Hay que **replicar las APIs en el servidor**: los recursos viven en el servidor y el cliente es solo la interfaz.
- La fachada de `ApiClient` ya estaba hecha y se da por terminada.
- Quedan operaciones que el cliente pide y el servidor todavía no ofrece:
  - Obtener las citas de un paciente no tiene operación equivalente.
  - `CitaService` del servidor solo tiene `crear`, `obtenerPorId` y `listar`.
  - Se acuerda que esto se resuelva en el caso de uso correspondiente.

## 4. Seguridad, identidad y permisos

- Usar solo el **ID** permite que un cliente pida los datos de otro paciente. El **DNI** se propone como identificador único, ya que el nombre y los apellidos se pueden repetir.
- Se acuerda que las implementaciones reciban una **credencial o token** al construirse y que el servidor compruebe los permisos. Eso debe quedar escrito en el contrato.
- `listarPacientes` devuelve datos privados de todos los pacientes. El contrato debe definir **qué roles pueden llamarlo**: administrador o médico, pero no un paciente.
- Se debate si estas reglas van en cada caso de uso o en el contrato general. Se acuerda dejarlas en el **contrato** para no repetirlas, aunque las interfaces se puedan seguir ajustando.
- Lo más importante es controlar **qué interfaz puede invocar cada operación** y evitar que otras interfaces accedan a lo que no les corresponde.

## 5. Versionado

Se mantiene el versionado semántico:

| Tipo de cambio | Versión | Ejemplo |
|---|---|---|
| Corrección de un error sin tocar interfaces | **Parche** (0.0.x) | Corregir un fallo interno |
| Añadir algo sin romper lo existente | **Menor** (0.x.0) | Nuevo método o nuevo caso de uso |
| Cambiar o quitar algo que otros usan | **Mayor** (x.0.0) | Cambiar la firma de `CitaService.crear` o quitar un valor de `EstadoCita` |

- La versión mayor solo se publica cuando se saca el producto.
- Se llegará a la **1.0** cuando funcionen los **tres módulos**; mientras tanto se usarán versiones 0.1, 0.2, etc.
- Añadir casos de uso **no** es un cambio mayor: es incrementar funcionalidad sobre lo que ya existe.
- Se sube la **0.0.1** como base del proyecto.

## 6. Interfaz gráfica y pruebas

- Álvaro pregunta cómo se ejecuta la aplicación y si hace falta una interfaz gráfica para ver las funcionalidades.
- Se aclara que las funcionalidades son internas y se validan con **tests**; no hace falta una pestaña visual para cada una.
- Se propone usar **Java Swing**, con una interfaz por funcionalidad y un test común antes de cerrar la iteración. La interfaz debe compilar y no se debe invertir tiempo en estética.
- No se fija una decisión única: se acepta avanzar con Swing de forma sencilla y revisar la interfaz al final de la iteración.
- El **Javadoc** es obligatorio mientras se hace el código.

## 7. Reparto, pull requests y seguimiento

- El reparto de casos de uso está en **`DECISIONS.md`**.
- Raúl, Abraham y Marcelino tienen los casos de uso **9, 6 y 12**, uno cada uno.
- Se revisan y mergean las pull requests de `agents.md` y de las APIs. La protección de rama obliga a revisar antes de aceptar.
- Se acuerda **no borrar** la rama de Juan, para poder seguir modificando cosas desde ella si hace falta.
- Para medir los tiempos de entrega se propone contar los **commits** de esta semana y la anterior. Marcelino se encarga de hacerlo.
- Una vez aceptada la pull request, cada miembro debe ponerse con su recurso.

## 8. Acuerdos

1. Crear `agents.md` en la raíz desde una rama basada en `develop` y mergearlo mediante pull request.
2. Sustituir `ApiClient` y `ApiClientRest` por una API por recurso, tanto en el cliente como en el servidor.
3. Crear la entidad **Solicitud** para solicitar pruebas y reutilizarla en los casos de uso 6, 7, 8, 13 y 15.
4. Unificar el contrato de errores con 400, 403 y 404 mediante `ApiException`, sin devolver `null` para “no encontrado”.
5. Comprobar identidad y permisos con token y DNI, y definir en el contrato qué rol puede llamar a cada operación.
6. Aplicar CI escalonado con GitHub Actions y `mvn verify` desde la iteración 0.
7. Documentar con Javadoc y mantener `context.md`, `decisions.md` y `agents.md`.
8. Usar versionado semántico: parche para errores, menor para funcionalidades y mayor para cambios que rompen.
9. Implementar la interfaz con Java Swing de forma sencilla y validar con tests, sin invertir en estética.
10. Medir el esfuerzo con los commits de la semana y repartir los casos de uso según `DECISIONS.md`.

---

