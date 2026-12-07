# Módulo `servidor` — SESCAM

Dominio, reglas de negocio, persistencia en memoria y borde HTTP del sistema
integral de gestión de radiodiagnóstico e imagen médica.

## Arranque

Requiere **Java 21** y **Maven**. Desde la raíz del repositorio:

```bash
mvn -pl servidor -am package
java -jar servidor/target/servidor-1.22.0.jar --port=8080
```

El servidor expone `GET /health`, `POST /api/v1/sesiones` y la API en
`/api/v1`. También puede arrancarse desde el IDE con
`es.sescam.servidor.http.ServidorHttpMain`.

El **Administrador** de la demo asume también las funciones de Admisión
(CU-12 a CU-16), porque Admisión no tiene login propio en esta iteración.

La demo por consola `es.sescam.servidor.demo.DemoConsola` (en `src/test`) recorre
los CU y termina; no abre ningún puerto.

## Estructura

```
es.sescam.servidor
├── model/          entidades y enums del dominio
├── repository/     interfaces + implementaciones en memoria
├── service/        reglas de negocio
├── controller/     puerta de entrada de los servicios
├── seguridad/      SSO simulado, roles, permisos y autorización clínica
├── auditoria/      pistas de auditoría
├── integracion/    contratos, validadores y stubs (SSO, HCE, Admisión, RIS/PACS)
├── config/         ConfiguracionServidor (grafo de dependencias y datos demo)
└── http/           ServidorHttp, enrutador y contrato JSON
```

`ConfiguracionServidor` es el punto de composición que comparten la demo y el
servidor HTTP. Las implementaciones concretas se eligen solo ahí.

## Estado y limitaciones

- Persistencia en memoria: al terminar el proceso se pierden los datos.
- SSO, HCE, Admisión, RIS/PACS y notificaciones son stubs de la simulación.
- La API actual es un puente `POST /api/v1/{recurso}/{operacion}`; la migración a
  REST por recursos se hace CU a CU.

## Pruebas

```bash
mvn -pl servidor test
```

Las pruebas usan dobles y datos ficticios; no dependen de red ni de base de datos.
