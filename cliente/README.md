# Módulo `cliente` — SESCAM

Aplicación de escritorio (Swing) del sistema integral de gestión de
radiodiagnóstico e imagen médica.

## Arranque

Requiere **Java 21** y **Maven**. Desde la raíz del repositorio:

```bash
mvn -pl cliente -am package
java -jar cliente/target/cliente-1.22.0.jar http://localhost:8080
```

Por defecto usa `http://localhost:8080`. El servidor debe estar arrancado.

## Estructura

```
es.sescam.cliente
├── ClienteMain.java  ventana principal y cableado
├── controller/       controladores de presentación
├── model/            DTO del contrato JSON
├── service/
│   ├── api/          interfaces *ApiClient
│   ├── auth/         Solicitante, Sesion y RolSolicitante
│   ├── error/        ApiError y ApiException
│   └── http/         ApiClienteProxy y SesionCliente
└── view/
    ├── contratos/    interfaces *View
    └── componentes/  LoginDialog, PanelFuncionalidad,
                       TablaResultados y VistaTexto
```

Los dobles de prueba (`*ApiClientDemo`, `*ViewImpl`, `*ViewSwing`) están en
`cliente/src/test/java/es/sescam/cliente/soporte/`.

El cliente **no** importa clases del servidor: intercambia DTO por JSON. El token
SSO viaja en `Authorization: Bearer <token>`.

El login muestra los tres usuarios de prueba agrupados por rol. Tras entrar, la
ventana principal solo muestra las pestañas y acciones permitidas para ese rol.
Los listados se muestran en tabla y el detalle en texto.

Los `*ApiClientDemo` que quedan en `src/test` son dobles de prueba sin red. La
aplicación usa `ApiClienteProxy`.

## Pruebas

```bash
mvn -pl cliente test
```

Las pruebas no abren ventanas ni usan red real.
