# AGENTS.md · Instrucciones para agentes de IA

**Proyecto:** Sistema Integral de Gestión de Radiodiagnóstico e Imagen Médica (SESCAM)  
**Asignatura:** Ingeniería del Software II · Grupo 3B2.01 · Curso 2026/2027  
**Metodología:** Proceso Unificado de Desarrollo (PUD), Git Flow, Maven multimódulo y Semantic Versioning.

Estas instrucciones son aplicables a OpenCode, GitHub Copilot y cualquier otro agente de IA que trabaje en este repositorio.

**Custodia:** Juan Zopeque (Responsable de IA).

Si alguna instrucción de este fichero entra en conflicto con lo solicitado expresamente por una persona, detente y pregunta antes de actuar.

---

# 1. Regla de oro

> El ingeniero diseña las interfaces; la IA implementa los contratos.

- Eres una herramienta de ejecución controlada, no quien toma las decisiones arquitectónicas.
- No cambies módulos, capas, tecnologías, contratos públicos ni dependencias sin autorización.
- No inventes requisitos, reglas de negocio ni criterios de aceptación.
- Si falta información para implementar un caso de uso, detente y explica qué decisión necesita tomar una persona.
- Prioriza cambios pequeños, concretos y fáciles de revisar.
- Respeta siempre el trabajo existente del equipo.

# 2. Alcance de cada tarea

- Trabaja exclusivamente sobre el caso de uso o la tarea indicada.
- No adelantes funcionalidades de otros casos de uso.
- No modifiques código ajeno a la tarea salvo que sea imprescindible y esté justificado.
- No realices refactorizaciones no solicitadas.
- No introduzcas abstracciones o patrones innecesarios.
- Antes de modificar un archivo, revisa su contenido y las clases relacionadas.
- No sobrescribas implementaciones existentes sin comprender previamente su funcionamiento.

# 3. Contexto del proyecto

El proyecto consiste en desarrollar un sistema integral para gestionar el Servicio de Radiodiagnóstico e Imagen Médica del SESCAM.

Tipos de usuario:

1. Pacientes.
2. Médicos.
3. Personal administrativo / Admisión.
4. Administradores del sistema.

Proceso principal:

El médico prescribe una prueba → Administración gestiona la cita → Se realiza la prueba → Se genera el informe correspondiente.

Integraciones previstas:

- SSO corporativo.
- Historia Clínica Electrónica (HCE).
- Gestión de pacientes y admisión.
- RIS/PACS.
- Estándares DICOM, HL7 y FHIR.

### 3.1 Metodología de desarrollo

El proyecto sigue el Proceso Unificado de Desarrollo (PUD):

- Dirigido por casos de uso.
- Iterativo e incremental.
- Centrado en la arquitectura.

Se mantienen las siguientes relaciones:

- Un requisito funcional corresponde a un caso de uso.
- Un caso de uso se desarrolla en una iteración.
- Los módulos Maven representan los componentes del sistema.

Consulta siempre el README, la planificación y las issues actuales para conocer el estado real del proyecto. No des por vigentes fechas o repartos antiguos sin comprobarlos.

# 4. Arquitectura del proyecto

## 4.1 Estructura actual

El repositorio está organizado en dos módulos Maven principales:

- `servidor/`
- `cliente/`

El POM raíz coordina ambos módulos.

No crees módulos adicionales ni cambies esta organización sin autorización.

## 4.2 Capas y responsabilidades

| Capa | Ubicación | Responsabilidad |
|---|---|---|
| `model` | Servidor | Representación de los datos del negocio |
| `repository` | Servidor | Almacenamiento y recuperación de datos |
| `service` | Servidor | Reglas de negocio y orquestación |
| `controller` | Servidor | Entrada de operaciones y delegación |
| `view` | Cliente | Presentación y recogida de información |
| `controller` | Cliente | Comunicación entre vista y API |
| `Api` / `ApiClient` | Cliente | Comunicación con el servidor |
| `DTO` | Cliente | Transferencia de datos |

## 4.3 Reglas arquitectónicas

1. Programa contra interfaces, no contra implementaciones concretas.
2. La vista no accede directamente a servicios ni repositorios.
3. Los controladores no acceden directamente a repositorios.
4. El cliente no importa clases internas del servidor.
5. Evita dependencias cíclicas.
6. Inyecta dependencias mediante constructores.
7. Mantén la lógica de negocio independiente de los frameworks.
8. Respeta las implementaciones de persistencia existentes.
9. No añadas bases de datos ni tecnologías nuevas por iniciativa propia.

## 4.4 Contratos transversales

Se deben respetar especialmente:

- `Auditoria`: registro de accesos a información clínica.
- `ServicioAutenticacionSSO`: autenticación.
- `ControlAcceso`: comprobación de permisos.
- `Usuario` y `Rol`: identificación y autorización.

Excepciones comunes:

- `EntidadNoEncontrada`.
- `ValidacionIncorrecta`.
- `AccesoDenegado`.

No inventes excepciones nuevas cuando exista una excepción común adecuada.

## 4.5 Gobierno de interfaces

- No cambies firmas públicas sin autorización.
- No elimines métodos utilizados por otros componentes.
- No renombres valores de enumeraciones compartidas.
- No modifiques campos de DTO sin aprobación.
- Toda interfaz debe conservar su documentación Javadoc de contrato.

Las decisiones arquitectónicas corresponden al responsable de arquitectura.

# 5. Calidad del software

El desarrollo debe aplicar el enfoque Quality by Design y considerar ISO/IEC 25010.

Características prioritarias:

- Seguridad.
- Adecuación funcional.
- Eficiencia del desempeño.
- Fiabilidad.
- Mantenibilidad.

### 5.1 Requisitos no funcionales relevantes

| RNF | Implicación |
|---|---|
| RNF-SEG-01 | Todas las operaciones comprueban los permisos del usuario. |
| RNF-SEG-02 | Todo acceso a datos clínicos debe quedar auditado. |
| RNF-SEG-03 | Se respeta la autenticación SSO y la gestión de sesiones. |
| RNF-SEG-04 | No se introducen secretos ni dependencias vulnerables. |
| RNF-FUN-01 | Cada caso de uso debe disponer de pruebas asociadas. |
| RNF-FUN-02 | Las integraciones deben respetar los esquemas correspondientes. |
| RNF-FUN-03 | Se validan los atributos necesarios del catálogo de pruebas. |
| RNF-EF-01 | Las operaciones de agenda y listas de espera deben cumplir el objetivo de p95 inferior a 2 segundos. |
| RNF-EF-02 | El visor de imágenes no debe bloquear la interfaz. |

### 5.2 Umbrales de calidad

- Cobertura de sentencias igual o superior al 80 % en casos de uso prioritarios.
- Cobertura de sentencias igual o superior al 60 % en el resto.
- Complejidad ciclomática máxima de 10 por método.
- Duplicación inferior al 3 %.
- Análisis estático y formateador sin avisos.

### 5.3 Definition of Done

Una tarea no se considera terminada hasta que:

1. Cumple los criterios de aceptación.
2. Dispone de pruebas automáticas adecuadas.
3. Se respetan los permisos y la auditoría.
4. No introduce vulnerabilidades ni secretos.
5. Cumple los umbrales de calidad aplicables.
6. Mantiene actualizada la documentación correspondiente.
7. Se encuentra preparada para su revisión mediante Pull Request.

# 6. Configuración y Git Flow

| Rama | Origen | Destino | Uso |
|---|---|---|---|
| `main` | — | — | Producción |
| `develop` | `main` | — | Integración |
| `feature/CU-NN-nombre` | `develop` | `develop` | Desarrollo de un caso de uso |
| `release/X.Y.Z` | `develop` | `main` y `develop` | Preparación de versiones |
| `hotfix/vX.Y.Z` | `main` | `main` y `develop` | Correcciones urgentes |

Reglas:

- Nunca hagas commits directamente en `main` o `develop`.
- No realices `force push`.
- No apruebes ni fusiones Pull Requests.
- Utiliza Conventional Commits.
- Los commits deben referenciar la issue correspondiente.
- No desactives comprobaciones de CI para conseguir que una integración pase.
- Respeta Semantic Versioning y las versiones actuales de los POM.
- **Versiones con snapshot en desarrollo:** `develop` usa `-SNAPSHOT` (`0.3.1-SNAPSHOT` en el padre y `1.22.0-SNAPSHOT` en los módulos). Cada módulo sube **+1 MINOR por cada caso de uso** que lo modifique; el `pom` padre refleja la versión del producto y sube una MINOR al cerrar cada iteración/release. La rama `release/X.Y.Z` elimina el sufijo `-SNAPSHOT` y fija la versión publicada.

# 7. Cómo trabajar una issue

1. Lee la issue completa.
2. Identifica el caso de uso y sus criterios de aceptación.
3. Comprueba los contratos e interfaces existentes.
4. Consulta la documentación relacionada.
5. Comprueba la rama de trabajo.
6. Implementa únicamente lo solicitado.
7. Escribe y ejecuta las pruebas correspondientes.
8. Ejecuta `mvn clean verify`.
9. Comprueba que no se han introducido regresiones.
10. Resume los cambios, las decisiones tomadas y los aspectos pendientes.

# 8. Prohibiciones

Nunca debes:

- Hacer commits o push directamente a `main` o `develop`.
- Aprobar o fusionar Pull Requests.
- Modificar interfaces públicas sin autorización.
- Añadir dependencias o frameworks por iniciativa propia.
- Introducir datos clínicos reales en pruebas o registros.
- Omitir controles de acceso o auditoría.
- Debilitar pruebas existentes para conseguir que pasen.
- Eliminar aserciones significativas.
- Utilizar `@Disabled` para ocultar errores.
- Inventar criterios de aceptación.
- Marcar como validado un documento que todavía no ha revisado una persona.
- Crear documentación sin comprobar que corresponde al funcionamiento real del sistema.

# 9. Convenciones de código

- Java 21.
- Codificación UTF-8.
- Nombres de clases, métodos y variables en español, siguiendo el código existente.
- Javadoc y mensajes de commit en español.
- Paquetes `es.sescam.servidor.*` y `es.sescam.cliente.*`.
- Una clase pública por archivo.
- Evita los imports con comodines.
- Mantén la validación de entrada en la capa correspondiente, siguiendo la arquitectura.
- Los mensajes de error no deben revelar información clínica.

# 10. Responsabilidades del equipo

| Responsabilidad | Responsable |
|---|---|
| Requisitos y casos de uso | Marcelino Izquierdo |
| Visto bueno de requisitos | Álvaro García |
| Arquitectura e interfaces | Víctor Bravo |
| Calidad y pruebas | Raúl Arroyo |
| Gestión de configuración | Abraham Escalona |
| Agentes de IA y este fichero | Juan Zopeque |
| Coordinación y documentación | Álvaro García |

No tomes decisiones que correspondan a los responsables anteriores.

# 11. Documentación de referencia

Antes de realizar cambios, consulta los documentos existentes y utiliza siempre la versión vigente.

Referencias principales:

- `README.md`: contexto general del proyecto y ejecución.
- `DECISIONS.md`: decisiones arquitectónicas.
- `PLAN.md`: planificación, cuando esté disponible.
- `CONTEXT.md`: contexto para el desarrollo guiado por especificación, cuando esté disponible.
- Wiki de GitHub: requisitos, casos de uso, actas, calidad y planificación.
- `docs/`: documentación técnica y material del proyecto.

No inventes el contenido de documentos que no encuentres.

---

# 12. Diseño y documentación de pruebas (Tema 04)

Esta sección establece el procedimiento obligatorio para diseñar, documentar, implementar y ejecutar pruebas en el proyecto.

Complementa la sección 5 (Calidad), pero no la sustituye.

**Ninguna prueba debe implementarse sin haber elaborado previamente su correspondiente diseño y documentación.**

El diseño generado por IA es una propuesta que debe revisar y validar una persona, especialmente Raúl Arroyo, responsable de calidad.

Si existen ambigüedades en los requisitos o criterios de aceptación, detente y pregunta. No inventes comportamientos esperados.

## 12.1. Principios fundamentales (T.04.01)

### Objetivo de las pruebas

El objetivo de las pruebas es encontrar defectos, no demostrar que el programa funciona.

Trabaja con mentalidad destructiva:

- Busca situaciones en las que el sistema pueda fallar.
- Identifica entradas incorrectas.
- Analiza los valores límite.
- Comprueba las restricciones del negocio.
- Examina las interacciones entre parámetros.
- Considera los estados previos del sistema.

### Principio MINIMAX

Se busca obtener la máxima eficacia en la detección de defectos utilizando el menor número razonable de casos de prueba.

Por tanto:

- No generes casos repetidos.
- No generes combinaciones indiscriminadamente.
- No utilices valores aleatorios sin justificación.
- Prioriza escenarios que puedan detectar defectos reales.
- Justifica siempre las decisiones tomadas.

### Terminología

Mantén la siguiente distinción:

- Error: equivocación humana.
- Defecto: imperfección introducida en el software.
- Fallo: comportamiento observable que se desvía de lo requerido.

### Estructura de un caso de prueba

Cada caso debe contener:

1. Identificador único.
2. Objetivo.
3. Precondiciones.
4. Valores de entrada.
5. Acciones.
6. Resultado esperado.
7. Postcondiciones.

El resultado esperado debe estar justificado mediante un requisito o criterio de aceptación.

Nunca obtengas el resultado esperado ejecutando el código y copiando su salida.

## 12.2. Niveles de prueba aplicados a nuestra arquitectura (T.04.02)

| Nivel | Tipo de caja | Qué se prueba | Colaboradores | Ubicación |
|---|---|---|---|---|
| Unitaria | Blanca | Una clase o método individual | Dobles de interfaces | `servidor/src/test/java` o `cliente/src/test/java` |
| Integración | Negra / blanca | Comunicación entre varias unidades | Implementaciones reales en memoria y stubs | Módulo correspondiente |
| Sistema | Negra | Comportamiento del sistema completo | Aplicación completa | Pruebas de integración global |
| Aceptación | Negra | Criterios de aceptación de un caso de uso | Pila completa del sistema | Módulo correspondiente |

### Pruebas unitarias

Comprueban el comportamiento individual de:

- Servicios.
- Repositorios.
- Controladores.
- Modelos.
- Componentes del cliente.

Utiliza dobles de prueba cuando sea necesario:

- Repositorios falsos.
- Auditorías espía.
- API falsas.
- Vistas espía.

El objetivo es aislar el componente bajo prueba.

### Pruebas de integración

Comprueban la interacción entre varias unidades.

Ejemplos:

- Controller → Service → Repository.
- Controller del cliente → ApiClient → View.

Utiliza implementaciones reales en memoria y stubs para integraciones externas.

### Pruebas de sistema

Comprueban el comportamiento global:

- Seguridad.
- Rendimiento.
- Recuperación.
- Integraciones.
- Resistencia.
- Comunicación entre cliente y servidor.

### Pruebas de aceptación

Comprueban que el sistema satisface los criterios de aceptación del caso de uso.

Los escenarios deben redactarse utilizando Given-When-Then:

- Given: situación inicial.
- When: acción realizada.
- Then: resultado esperado.

Cada criterio de aceptación debe tener cobertura mediante uno o varios casos de prueba.

## 12.3. Procedimiento obligatorio de diseño

Antes de escribir cualquier prueba, sigue este procedimiento.

### Paso 1. Identificación de las unidades bajo prueba

Para cada operación pública:

- Identifica la clase y el método.
- Consulta su firma.
- Identifica los parámetros.
- Identifica el valor devuelto.
- Identifica las excepciones posibles.
- Identifica los efectos secundarios.

### Paso 2. Identificación de entradas

No consideres únicamente los parámetros del método.

También debes identificar los estados que afectan al comportamiento:

- Estado de las entidades.
- Contenido del repositorio.
- Usuario autenticado.
- Rol del usuario.
- Permisos.
- Estado de las citas.
- Fechas y horas.
- Estado de los colaboradores.

Cada elemento que pueda modificar el resultado debe considerarse una entrada del diseño.

### Paso 3. Clases de equivalencia (T.04.04)

Divide el dominio de cada entrada en clases de equivalencia.

Las clases deben ser:

- Disjuntas.
- Representativas.
- Justificadas.
- Separadas entre válidas e inválidas.

Ejemplo:

| Entrada | Clase | Descripción |
|---|---|---|
| ID | EQ1 | Identificador nulo |
| ID | EQ2 | Identificador negativo |
| ID | EQ3 | Identificador inexistente |
| ID | EQ4 | Identificador existente |
| ID | EQ5 | Identificador existente pero asociado a un estado incompatible |

No copies este ejemplo sin adaptarlo a la operación real.

### Paso 4. Selección de valores

Para cada clase de equivalencia selecciona valores concretos.

Debes considerar:

**Valores representativos:**
- Un representante de cada clase válida.
- Un representante de cada clase inválida.

**Valores límite:**
- Límites inferiores.
- Límites superiores.
- Valores inmediatamente anteriores y posteriores cuando corresponda.

Se distinguen dos niveles:

- Límite ligero: límites de las clases y valores adyacentes de clases vecinas.
- Límite pesado: añade valores interiores inmediatamente próximos al límite cuando el riesgo lo justifique.

El límite pesado debe priorizarse en operaciones críticas, por ejemplo:

- Fechas y horas.
- Solapamientos de agenda.
- Permisos.
- Consentimiento informado.
- Duraciones.
- Restricciones de seguridad.

**Conjetura de errores (Error Guessing):**

Incluye situaciones que, por experiencia, pueden producir defectos.

Utiliza el catálogo de la sección 12.7.

### Paso 5. Identificación de clases de salida

Identifica todos los resultados posibles:

- Operación realizada correctamente.
- Operación rechazada.
- Excepciones.
- Cambios de estado.
- Efectos secundarios.
- Registros de auditoría.
- Notificaciones cuando correspondan.

Cada clase de salida relevante debe quedar cubierta por uno o varios casos.

### Paso 6. Elección de la estrategia de combinación

Selecciona obligatoriamente una de estas dos estrategias:

- Each-Use.
- Pair-Wise.

La elección depende del contexto del caso de uso y debe justificarse.

Consulta la sección 12.4.

### Paso 7. Generación de casos

Genera los casos utilizando los valores seleccionados.

Cada caso debe contener:

- Entradas concretas.
- Precondiciones.
- Acciones.
- Resultado esperado.
- Postcondiciones.
- Objetivo de la prueba.

### Paso 8. Análisis de decisiones

Si existen condiciones compuestas, analiza sus decisiones y aplica MC/DC cuando corresponda.

Consulta la sección 12.8.

### Paso 9. Validación humana

La documentación debe marcarse como:

`PROPUESTA (IA)`

No marques una ficha como validada sin revisión humana.

### Paso 10. Implementación y ejecución

Una vez validado el diseño:

1. Implementa las pruebas.
2. Relaciona cada prueba con su identificador documental.
3. Ejecuta las pruebas.
4. Corrige los defectos encontrados.
5. Comprueba la cobertura.
6. Actualiza el informe con los resultados reales.

---

## 12.4. Estrategias de combinación de valores (T.04.05)

Las únicas estrategias de generación permitidas son **Each-Use y Pair-Wise**.

No utilices otras estrategias de combinación.

La elección debe realizarse teniendo en cuenta el número de entradas, sus clases de equivalencia, las dependencias entre ellas y el riesgo de las interacciones.

### 12.4.1. Each-Use (Each Choice)

**Objetivo:** garantizar que cada valor seleccionado de cada entrada aparece al menos una vez en el conjunto de pruebas.

Características:

- Cada valor de cada parámetro debe aparecer en algún caso.
- No garantiza que todas las combinaciones entre parámetros estén cubiertas.
- Permite reducir considerablemente el número de pruebas.
- Es apropiado cuando las entradas son relativamente independientes.

El número mínimo teórico de casos para cubrir todos los valores seleccionados es el tamaño de la lista de valores más larga, siempre que sea posible combinarlos sin restricciones.

Ejemplo:

| Caso | Entrada A | Entrada B | Entrada C |
|---|---|---|---|
| TC-01 | A1 | B1 | C1 |
| TC-02 | A2 | B2 | C2 |
| TC-03 | A3 | B1 | C3 |

Comprobación:

- A1, A2 y A3 aparecen.
- B1 y B2 aparecen.
- C1, C2 y C3 aparecen.

Todos los valores seleccionados quedan cubiertos.

**Cuándo utilizarlo:**

- Casos de uso de complejidad baja o media.
- Entradas que presentan poca dependencia entre sí.
- Operaciones sencillas.
- Cuando las interacciones entre parámetros no representan un riesgo significativo.

### 12.4.2. Pair-Wise

**Objetivo:** garantizar que todas las parejas posibles de valores de cada par de entradas aparecen al menos una vez en el conjunto de pruebas.

Características:

- Considera las interacciones entre dos entradas.
- Detecta defectos derivados de combinaciones de parámetros.
- Es más exhaustivo que Each-Use.
- Requiere comprobar la cobertura de todos los pares.

Para cada pareja de entradas A y B, deben aparecer todas las combinaciones posibles de sus valores seleccionados.

Si A tiene 3 valores y B tiene 2, deben aparecer las 6 parejas:

| Pareja | Valor A | Valor B |
|---|---|---|
| 1 | A1 | B1 |
| 2 | A1 | B2 |
| 3 | A2 | B1 |
| 4 | A2 | B2 |
| 5 | A3 | B1 |
| 6 | A3 | B2 |

Cuando existan más de dos entradas, deben comprobarse todas las parejas de parámetros:

- A-B.
- A-C.
- B-C.
- Y así sucesivamente.

No basta con comprobar únicamente los dos parámetros que tengan más valores.

**Cuándo utilizarlo:**

- Casos de uso con varias entradas que interactúan.
- Casos de uso de prioridad alta.
- Operaciones con reglas de negocio condicionadas por varios parámetros.
- Operaciones donde las combinaciones puedan provocar errores.
- Operaciones con diferentes roles, estados, permisos o restricciones.

### 12.4.3. Criterio de selección

Utiliza esta tabla como orientación:

| Contexto del caso de uso | Estrategia recomendada |
|---|---|
| Operación sencilla con entradas independientes | Each-Use |
| Operación de complejidad baja | Each-Use |
| Operación con varias entradas relacionadas | Pair-Wise |
| Operación con reglas condicionadas por diferentes parámetros | Pair-Wise |
| Caso de uso prioritario con interacciones relevantes | Pair-Wise |
| Operación con estados, roles y permisos combinados | Pair-Wise |

La prioridad no debe ser el único criterio. Analiza las reglas reales del caso de uso.

Si existen dos entradas con una interacción especialmente importante, Pair-Wise puede ser más apropiado incluso cuando el número de entradas sea reducido.

### 12.4.4. Tratamiento de valores inválidos

Los valores inválidos se tratarán de forma independiente.

Reglas obligatorias:

1. No mezcles varios valores inválidos en un mismo caso salvo que el requisito exija comprobar expresamente esa combinación.
2. Para comprobar una validación, utiliza un único valor inválido y mantén válidas las demás entradas.
3. Documenta qué validación se pretende comprobar.
4. Identifica la excepción esperada.
5. Si existe un orden de validación, comprueba su comportamiento.

Los valores inválidos no deben introducirse indiscriminadamente en la generación combinatoria de valores válidos.

### 12.4.5. Restricciones entre entradas

Algunas combinaciones pueden ser imposibles o carecer de sentido.

Por ejemplo:

- Un usuario no puede tener un rol que no exista.
- Una cita cancelada no puede encontrarse simultáneamente en estado realizada.
- Una fecha de finalización no puede preceder a una fecha de inicio cuando el requisito lo prohíba.

Cuando existan restricciones:

- Identifícalas.
- Justifica las combinaciones imposibles.
- Exclúyelas de la generación.
- No las cuentes como parejas válidas pendientes de cubrir.
- Comprueba que la exclusión no oculta escenarios que deberían producir un error.

### 12.4.6. Verificación de cobertura

La comprobación de la estrategia es obligatoria.

**Para Each-Use:**

Incluye una tabla que demuestre que cada valor seleccionado aparece al menos una vez.

**Para Pair-Wise:**

Incluye una tabla de cobertura de parejas.

Debe comprobarse que cada combinación válida de valores de cada pareja de entradas aparece al menos una vez.

Puedes utilizar cálculos manuales o un pequeño script auxiliar para verificarlo.

Si utilizas un script:

- Inclúyelo o explica cómo reproducirlo.
- Indica las entradas y restricciones.
- Explica el criterio de cobertura.
- Muestra el resultado de la comprobación.

No declares una cobertura completa basándote únicamente en que la tabla parece correcta.

---

## 12.5. Catálogo de conjeturas de error (Error Guessing)

Analiza los siguientes casos cuando sean aplicables.

| Categoría | Situaciones que deben considerarse |
|---|---|
| Identificadores | `null`, cero, negativo, inexistente, eliminado |
| Cadenas | Vacía, espacios, longitud excesiva, acentos, caracteres especiales |
| DNI | Vacío, formato incorrecto, duplicado |
| Fechas | Pasadas, actuales, futuras, cambio de mes, cambio de año, año bisiesto |
| Horas | `00:00`, `23:59`, fuera de jornada |
| Agenda | Misma hora, hora adyacente, solapamiento parcial, cita contenida en otra |
| Estados | Transición imposible, operación repetida, estado incompatible |
| Seguridad | Usuario nulo, sin rol, rol insuficiente, rol incorrecto |
| Colecciones | Vacía, un elemento, muchos elementos |
| Concurrencia | Dos operaciones sobre el mismo recurso |
| Auditoría | Falta de registro, usuario incorrecto, acción incorrecta |
| Mensajes | Información clínica expuesta en errores |

No es necesario incluir todas las situaciones en todos los casos de uso.

Selecciona únicamente las que tengan sentido para la operación analizada y justifica las exclusiones relevantes.

---

## 12.6. Cobertura de pruebas (T.04.03)

La cobertura permite evaluar qué partes del código han sido ejecutadas durante las pruebas.

### Cobertura de sentencias

Es la métrica principal.

Umbrales:

- CU prioritarios: mínimo 80 %.
- Resto de CU: mínimo 60 %.

### Cobertura de decisiones

Comprueba que cada decisión del programa se evalúa tanto a verdadero como a falso.

### Cobertura de condiciones

Comprueba que las condiciones individuales de las decisiones compuestas se evalúan adecuadamente.

### MC/DC

Se debe analizar cuando existan decisiones compuestas relevantes.

Cada condición debe demostrar que puede modificar por sí misma el resultado de la decisión.

### Herramientas de medición

Antes de utilizar una herramienta de cobertura:

1. Comprueba los POM actuales.
2. Identifica qué herramientas están realmente configuradas.
3. Consulta cómo se generan los informes.
4. No presupongas que una dependencia o plugin está instalado.
5. No añadas herramientas ni modifiques la configuración Maven sin autorización.

Si JaCoCo está configurado, utiliza los informes generados por él.

Si no está configurado, informa de esta limitación y solicita autorización antes de introducirlo.

La cobertura de sentencias, decisiones y MC/DC debe diferenciarse claramente.

Una cobertura elevada no demuestra que el programa esté libre de defectos.

No escribas pruebas sin aserciones significativas únicamente para aumentar el porcentaje.

---

## 12.7. Documentación de diseño de pruebas

Toda la documentación de diseño debe almacenarse en:

`docs/testing/`

Esta carpeta contendrá un informe independiente por cada caso de uso para el que se diseñen pruebas.

Estructura:

```text
docs/
└── testing/
    ├── CU-01-diseno-pruebas.md
    ├── CU-02-diseno-pruebas.md
    ├── CU-03-diseno-pruebas.md
    ├── ...
    └── MATRIZ-TRAZABILIDAD.md
```

Los ejemplos anteriores son orientativos. Solo deben crearse los informes de los casos de uso que realmente se hayan analizado.

No generes informes vacíos para casos de uso que todavía no se hayan probado.

### 12.7.1. Contenido obligatorio de cada informe

Cada documento debe contener:

1. Identificación del caso de uso.
2. Requisitos y criterios de aceptación relacionados.
3. Pseudocódigo o descripción de la lógica relevante.
4. Identificación de las unidades bajo prueba.
5. Entradas y estados relevantes.
6. Clases de equivalencia.
7. Valores representativos y límites.
8. Conjetura de errores.
9. Estrategia de combinación seleccionada.
10. Cálculos de generación de casos.
11. Tabla completa de casos de prueba.
12. Justificación de resultados esperados.
13. Análisis de decisiones y MC/DC.
14. Comprobación de cobertura.
15. Registro de ejecución.

### 12.7.2. Plantilla obligatoria

Utiliza esta plantilla como estructura de cada informe.

```markdown
# CU-NN · Nombre del caso de uso — Diseño de pruebas

**Estado:** PROPUESTA (IA) / VALIDADA
**Responsable de validación:** Pendiente / Nombre
**Fecha:** DD/MM/AAAA
**Autoría:** Equipo / Agente IA
**Trazabilidad:** RF-NN · CU-NN · RNF relacionados

---

## 1. Descripción del caso de uso

Explicación breve de la funcionalidad que se va a probar.

Indicar:
- Actor principal.
- Objetivo.
- Precondiciones.
- Flujo principal.
- Flujos alternativos.
- Excepciones.
- Criterios de aceptación.

## 2. Pseudocódigo

Representación simplificada de la lógica que se está analizando.

Debe reflejar las reglas reales del requisito.

No inventar condiciones ni comportamientos.

## 3. Unidades bajo prueba

| Unidad | Método | Parámetros | Resultado | Nivel |
|---|---|---|---|---|
| | | | | |

## 4. Identificación de entradas

| Entrada | Descripción | Valores o estados posibles |
|---|---|---|
| | | |

Incluir tanto parámetros como estados de las entidades
y colaboradores que afecten al resultado.

## 5. Clases de equivalencia y valores seleccionados

| Entrada | Clases de equivalencia | Valores representativos | Valores límite | Error Guessing |
|---|---|---|---|---|
| | | | | |

Justificar las clases y los valores elegidos.

## 6. Estrategia de combinación

**Estrategia seleccionada:** Each-Use / Pair-Wise.

**Justificación:**

Explicar por qué esta estrategia es la más apropiada
para las características del caso de uso.

**Valores utilizados:**

Enumerar los valores seleccionados de cada entrada.

**Cálculos:**

Mostrar los cálculos necesarios para justificar
el número de casos generados.

**Restricciones:**

Indicar combinaciones imposibles y su justificación.

**Verificación de cobertura:**

Demostrar que se cumplen las garantías de la estrategia.

## 7. Tabla de casos de prueba

| ID | Objetivo | Precondiciones | Entradas | Acciones | Resultado esperado | Postcondiciones |
|---|---|---|---|---|---|---|
| TC-CU-NN-01 | | | | | | |

Cada fila representa un caso de prueba independiente.

## 8. Verificación de Each-Use / Pair-Wise

Si se utiliza Each-Use:

| Entrada | Valor seleccionado | Caso(s) donde aparece | Cubierto |
|---|---|---|---|
| | | | Sí / No |

Si se utiliza Pair-Wise:

| Pareja de entradas | Valores combinados | Caso(s) donde aparece | Cubierto |
|---|---|---|---|
| | | | Sí / No |

Indicar el total de parejas que deben cubrirse,
las cubiertas y las exclusiones justificadas.

## 9. Cobertura de decisiones y MC/DC

Identificar las decisiones y condiciones relevantes.

Incluir tablas de verdad cuando corresponda.

Indicar los casos que cubren cada decisión y condición.

Si no aplica, justificarlo.

## 10. Cobertura de código

**Umbral aplicable:** 80 % / 60 %.

| Métrica | Resultado | Umbral | Cumplido |
|---|---|---|---|
| Sentencias | | | |
| Decisiones | | | |
| Condiciones / MC/DC | | | |

Indicar la herramienta y el método de medición.

## 11. Resultados de ejecución

| ID | Resultado obtenido | Resultado esperado | Estado | Observaciones |
|---|---|---|---|---|
| | | | | |

## 12. Conclusiones

- Casos diseñados.
- Cobertura conseguida.
- Defectos encontrados.
- Aspectos pendientes.
- Limitaciones.
- Recomendaciones.

---

**Validación humana:** Pendiente / Validado por __________
**Fecha de validación:** __________
```

### 12.7.3. Identificación de los casos de prueba

Cada caso debe tener un identificador único:

`TC-CU-NN-XX`

Ejemplos:

- `TC-CU-13-01`
- `TC-CU-13-02`
- `TC-CU-13-03`

Estos identificadores deben coincidir entre:

- El informe Markdown.
- El nombre descriptivo de la prueba automatizada.
- La matriz de trazabilidad.

En JUnit utiliza `@DisplayName` para identificar los casos.

Ejemplo:

```java
@DisplayName("TC-CU-13-01 - Asignar cita correctamente")
@Test
void asignarCitaCorrectamente() {
    // Implementación de la prueba
}
```

Cuando varios casos únicamente cambien sus valores de entrada, puedes utilizar `@ParameterizedTest`, manteniendo un identificador individual para cada escenario.

### 12.7.4. Matriz de trazabilidad

Mantén un documento:

`docs/testing/MATRIZ-TRAZABILIDAD.md`

Debe relacionar:

| RF | CU | Módulo | Criterio de aceptación | ID de prueba | Clase de test | Método |
|---|---|---|---|---|---|---|
| RF-NN | CU-NN | servidor/cliente | CA-1 | TC-CU-NN-01 | | |

Actualízala cuando se incorpore o modifique la cobertura de un caso de uso.

La trazabilidad debe permitir identificar qué requisito se prueba, mediante qué caso y en qué clase y método está implementado.

---

## 12.8. Análisis de decisiones y MC/DC

Cuando una operación contenga decisiones compuestas, identifica sus condiciones individuales.

Ejemplo:

```java
if (usuarioValido && tienePermiso && citaPendiente) {
    // Operación
}
```

Identifica:

- A = usuario válido.
- B = tiene permiso.
- C = cita pendiente.

La decisión es:

`A && B && C`

Debes elaborar una tabla de verdad:

| A | B | C | Resultado |
|---|---|---|---|
| V | V | V | V |
| F | V | V | F |
| V | F | V | F |
| V | V | F | F |

Después identifica los casos necesarios para demostrar que cada condición puede modificar independientemente el resultado.

No confundas:

- Cobertura de sentencias.
- Cobertura de decisiones.
- Cobertura de condiciones.
- MC/DC.

Son criterios diferentes.

Si una regla contiene varias condiciones, documenta el análisis y justifica los casos seleccionados.

Si no existen decisiones compuestas relevantes, indica expresamente que MC/DC no aplica.

---

## 12.9. Implementación de las pruebas

Una vez validado el diseño:

### Tecnología

Utiliza:

- Java 21.
- Maven.
- JUnit Jupiter, según las dependencias declaradas en los POM actuales.

No añadas dependencias sin autorización.

### Ubicación

Las pruebas automatizadas deben estar en los módulos correspondientes:

```text
servidor/src/test/java/
cliente/src/test/java/
```

Respeta los paquetes y convenciones del código existente.

### Reglas de implementación

1. Un caso de prueba debe tener un objetivo claro.
2. Utiliza nombres descriptivos.
3. Mantén la relación con el identificador documental.
4. Prepara los estados iniciales necesarios.
5. Comprueba tanto los resultados como los efectos secundarios.
6. Verifica las excepciones esperadas.
7. No compartas estados entre pruebas de forma que puedan contaminarse.
8. Utiliza dobles para aislar dependencias cuando sea necesario.
9. No utilices red ni datos clínicos reales.
10. No modifiques el código de producción para hacer que una prueba pase sin justificarlo.

### Oráculo de prueba

El resultado esperado debe derivarse de:

- Requisitos.
- Criterios de aceptación.
- Reglas de negocio documentadas.
- Contratos de las interfaces.

Nunca debe derivarse de ejecutar previamente el código.

---

## 12.10. Ejecución y cierre

Una vez implementadas las pruebas:

1. Ejecuta las pruebas individuales.
2. Ejecuta la suite del módulo.
3. Ejecuta `mvn clean verify` desde la raíz.
4. Comprueba que no existen regresiones.
5. Registra los resultados.
6. Mide la cobertura disponible.
7. Identifica los escenarios no cubiertos.
8. Actualiza el informe de diseño.
9. Actualiza la matriz de trazabilidad.
10. Deja constancia de los defectos encontrados.

Si una prueba falla:

- Analiza el motivo.
- Comprueba si el defecto está en la implementación o en el diseño.
- No modifiques el resultado esperado para hacerla pasar.
- Si el requisito es ambiguo, pregunta antes de cambiar el oráculo.

---

## 12.11. Autocomprobación de mutantes (T.04.06)

En servicios prioritarios, identifica entre 3 y 5 mutaciones plausibles.

Ejemplos:

- Cambiar `<` por `<=`.
- Invertir una condición.
- Eliminar una comprobación de permisos.
- Eliminar una llamada a auditoría.
- Devolver un estado incorrecto.

Comprueba que al menos una prueba detectaría cada mutación.

Documenta:

| Mutación | Caso de prueba que la detecta | Resultado |
|---|---|---|
| | | |

No incorpores herramientas de mutación ni dependencias adicionales sin autorización.

---

## 12.12. Instrucción de trabajo para generar un diseño de pruebas

Cuando recibas la tarea de diseñar las pruebas de un caso de uso, sigue esta instrucción:

**PROMPT DE TRABAJO OBLIGATORIO**

Analiza exclusivamente el caso de uso solicitado y diseña sus pruebas siguiendo todas las normas de la sección 12 de este AGENTS.md.

Antes de generar casos de prueba:

1. Consulta los requisitos y criterios de aceptación reales del caso de uso.
2. Examina la implementación y las interfaces relacionadas.
3. Identifica las operaciones, parámetros y estados relevantes.
4. Identifica las clases de equivalencia válidas e inválidas.
5. Selecciona valores representativos, límites y situaciones de error.
6. Identifica las posibles salidas y excepciones.
7. Selecciona Each-Use o Pair-Wise según la complejidad y las interacciones del caso de uso.
8. Justifica expresamente la estrategia elegida.
9. Calcula el número de casos y comprueba la cobertura de valores o parejas.
10. Analiza las decisiones compuestas y MC/DC cuando corresponda.

Genera un único informe Markdown para el caso de uso en:

`docs/testing/CU-NN-diseno-pruebas.md`

El informe debe seguir íntegramente la plantilla de la sección 12.7.

**Requisitos de calidad del documento:**

- No omitas cálculos.
- No inventes requisitos.
- No inventes valores esperados.
- No utilices resultados obtenidos ejecutando el código como oráculo.
- No generes casos duplicados.
- No mezcles varios valores inválidos en un mismo caso sin justificación.
- No incluyas combinaciones imposibles como combinaciones válidas.
- No afirmes que Each-Use está completo sin comprobar todos sus valores.
- No afirmes que Pair-Wise está completo sin verificar todas las parejas.
- No confundas el número mínimo teórico de casos con el número real de casos necesarios.
- No utilices estrategias distintas de Each-Use y Pair-Wise.
- No implementes pruebas todavía si el diseño no ha sido validado.

La documentación debe ser comprensible para una persona que no haya participado en su elaboración.

Las tablas deben estar completas, los cálculos deben poder reproducirse y cada resultado esperado debe estar justificado.

Si falta información, existen contradicciones o no puedes determinar el resultado esperado, detente y pregunta.

Al terminar, informa de:

- Archivos creados o modificados.
- Estrategia seleccionada.
- Justificación.
- Número de casos generados.
- Comprobación de cobertura de la estrategia.
- Decisiones pendientes.
- Aspectos que necesitan validación humana.

---

## 12.13. Prohibiciones específicas durante el testing

Queda expresamente prohibido:

- Diseñar pruebas sin consultar previamente los requisitos.
- Implementar pruebas sin disponer de su ficha de diseño.
- Utilizar combinaciones sin justificar.
- Generar pruebas únicamente para aumentar el número de tests.
- Dar por completa una cobertura que no se ha comprobado.
- Inventar resultados esperados.
- Modificar requisitos para adaptarlos al código.
- Cambiar contratos para conseguir que pasen las pruebas.
- Eliminar pruebas que detecten defectos.
- Marcar como validada una propuesta de IA sin revisión humana.
- Guardar los informes de testing fuera de `docs/testing/`.
- Crear varios informes para el mismo caso de uso sin una razón justificada.
- Utilizar estrategias de combinación diferentes de Each-Use y Pair-Wise.

**Un caso de uso no se considera completamente documentado para testing hasta que dispone de su informe, sus cálculos, sus tablas, su justificación y la correspondiente validación humana.**

