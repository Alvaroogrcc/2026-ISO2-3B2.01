# Reunión 7 — Revisión del diseño de pruebas y cierre de la versión 1.0

**Fecha:** 11/12/2026 
**Duración aproximada:** 1 hora y 15 minutos  
**Asistentes:** Álvaro García Cámara, Raúl Arroyo Cañadas, Marcelino Izquierdo Molina, Abraham Escalona Seco de Herrera, Víctor Bravo Rojo y Juan Zopeque Ginés. Marcelino se ausenta en los últimos minutos.  
**Objetivo:** revisar y validar el diseño de pruebas de los 21 casos de uso, corregir la integración de la rama de pruebas y dejar preparada la release 1.0 para la entrega final.

## 1. Estado del proyecto y tareas pendientes

- Se repasa lo que queda por hacer: **revisar la refactorización de las pruebas**, **completar la documentación** y **sacar la release 1.0**.
- Se revisa también la lista de indicaciones de la profesora que Álvaro envió por WhatsApp:
  - Tareas con responsable e issue.
  - Autoevaluación de cada miembro, con horas reales frente a horas estimadas.
  - Actas.
- Se comprueba que ya están hechos:
  - Los diagramas de secuencia, con clases de interfaz, control y entidad.
  - El diagrama general de clases de análisis.
  - La página de informes de pruebas.
- Se compara la planificación con la realidad:
  - La iteración 3 estaba prevista para el **4 de diciembre** y terminó el **7**.
  - La iteración N estaba prevista entre el **7 y el 9** y terminó el **11**.
  - Aun así, el trabajo sigue dentro de plazo: la entrega es el **15 de diciembre**.
- Lo único que queda es terminar la revisión de la refactorización de pruebas y sacar la release 1.0.

## 2. Revisión del diseño de pruebas

Se revisan en pantalla compartida las **21 fichas** de `docs/testing/CU-NN-diseno-pruebas.md`.

### 2.1. Estado y validación

- Las fichas figuran como **PROPUESTA (IA)** y con la **validación humana pendiente**.
- Se acuerda cambiar el estado a **validada** y dejar constancia del revisor y del visto bueno de **Raúl**, responsable de calidad.
- La revisión se hace en la propia reunión, en grupo; no se aprueba ninguna ficha sin haberla leído.
- Al cerrar el acta, el campo de estado de las 21 fichas todavía no se ha actualizado; queda como tarea pendiente.

### 2.2. Contenido revisado

- **Unidades bajo prueba:** se revisa que la tabla indique unidad, método, parámetros, resultado y nivel.
- **Entradas y clases de equivalencia:** se revisan los valores representativos, los valores límite y el *error guessing*.
  - Se acepta que en entradas como el rol no hay un valor límite claro.
  - En fechas, el valor límite puede coincidir con la clase inválida; se deja justificado.
- **Estrategia de combinación:** se comprueba la tabla de casos y la verificación de Each-Use / Pair-Wise.
- **MC/DC:** no hay decisiones compuestas que exijan tablas de verdad; se acepta la justificación actual.
- **Resultados de ejecución:** hay que rellenar la tabla con el resultado real de las pruebas; no puede quedar vacía.
- **Formato:** las tablas se corrigen a mano en cada fichero; no se automatiza.

### 2.3. Reparto de la revisión

| Documentos | Revisor |
|---|---|
| CU-01 a CU-05 | Abraham |
| CU-06 a CU-10 | Raúl |
| CU-11 a CU-15 | Víctor y Juan |
| CU-16 a CU-21 | Álvaro y Marcelino |

- Cada bloque se revisa en pareja o individualmente y **Raúl da el visto bueno final** como responsable de calidad.
- La autoría de cada ficha recoge el revisor: “Revisado en Teams por el grupo (…), aprobado por Raúl”.

## 3. Cobertura, JUnit y entorno

- **Cobertura:** Víctor cuestiona el **60 %** que figura como umbral aplicable en las fichas: no queda claro si es lo que cubren las pruebas o el porcentaje recomendado.
  - Juan aclara que la cobertura **no se ha podido medir en local** y que debe comprobarse en el **CI**.
  - Se recuerda la indicación de la profesora: la cobertura se comprueba en el CI, no a mano.
  - El equipo da por bueno el contenido de las fichas, con las correcciones anotadas.
- **Java:** parte del equipo tiene **JDK 25**, con el que **JaCoCo no se ejecuta**. El proyecto fija **Java 21** en el POM; hay que unificar el entorno en Java 21.
- **JUnit:** se confirma que las pruebas usan **JUnit Jupiter** y **JUnit 6**, no JUnit 5. Se corrigen las referencias en `AGENTS.md`, `README.md` y `docs/testing/README.md`.
- **`agents.md`:** el de `main` no está actualizado; hay que actualizarlo o sobreescribirlo con la versión de `develop`.

## 4. Diagramas, wiki y actas

- Los diagramas de casos de uso y de secuencia ya están en `docs`; los hizo Marcelino y los subió Víctor.
- **En la wiki no están enlazados**: Marcelino no añadió el enlace. Se acuerda añadirlos ahora.
- También se añadirán en la wiki los enlaces a la **documentación de cliente y servidor**.
- Se revisa que no falten actas. Raúl se encarga de subir la transcripción y el resumen de esta reunión, como todas hasta ahora.

## 5. Ramas, hotfix y versiones

- La rama de pruebas se creó desde una **rama futura que no se debía usar**. Además, el cambio de estructura de archivos de Abraham provoca conflictos en **74 archivos** y la PR no se puede integrar tal cual.
- Se acuerda:
  - **No mergear** esa PR; se descarta y se cierra sin integrar.
  - Copiar su contenido a una **rama hotfix creada desde `main`**: `hotfix/v0.3.2`.
  - Mantener marcados los ficheros antiguos (los tres antiguos) hasta decidir su eliminación; no se borra nada sin revisar.
  - Sacar la **0.3.2** como hotfix y, cuando esté todo integrado, la **1.0**, que será la versión de la entrega final.
- Se mantiene la norma de **no borrar ramas sin consenso** y de revisar las PR antes de aceptarlas.
- Cada PR la aprueba otro miembro: nadie puede aprobar la suya propia. La protección de rama exige revisión.
- Las PR pendientes se revisan y aprueban en la propia reunión; después se integran.

## 6. Autoevaluación y entrega final

- Se completa la **autoevaluación** en la wiki a partir de la plantilla. Hay que incluir:
  - **Funciones desempeñadas** por cada miembro (por ejemplo, Juan: responsable de IA y revisión de la refactorización de pruebas; Raúl: calidad).
  - **Horas reales frente a horas estimadas**.
  - El grado de uso de **OpenCode/IA** en el proyecto.
- Se añade la relación de **tareas con responsable e issue**, para que la profesora vea el reparto real.
- Se comenta que la entrega de teoría requiere un **PDF por cada diseño de pruebas**, solo con la parte de diseño (sin código).
- La **entrega final es el 15 de diciembre**. La release 1.0 se cierra antes.
- Esta es la **última reunión** del proyecto; el seguimiento final se hace por Teams y WhatsApp.

## 7. Acuerdos

1. Revisar y validar las 21 fichas de diseño de pruebas con el reparto acordado y el visto bueno de Raúl.
2. Completar los valores de entrada, límites, *error guessing* y resultados de ejecución que falten.
3. Medir la cobertura en CI con Java 21; no en local con JDK 25.
4. Corregir las referencias a JUnit 5 y actualizar `agents.md` en `main`.
5. Enlazar en la wiki los diagramas de casos de uso y secuencia, y la documentación de cliente y servidor.
6. Cerrar sin mergear la PR de la rama antigua y pasar su contenido a `hotfix/v0.3.2`.
7. Sacar la 0.3.2 como hotfix y la 1.0 como versión de la entrega final.
8. Completar la autoevaluación con funciones, horas reales/estimadas y uso de IA.
9. Subir el acta de esta reunión y preparar la entrega del 15 de diciembre.



---
