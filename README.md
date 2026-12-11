# Gestor de Candidaturas v3.0

Aplicación de escritorio para registrar y seguir candidaturas laborales. Esta versión evoluciona la v2.0 sustituyendo la persistencia JDBC por **Hibernate/JPA con ORM**, amplía el modelo de datos con contactos y notas, e incorpora estadísticas y una interfaz JavaFX más completa.

Prototipo de diseño: https://www.figma.com/design/HECEbOoQ0EhoD2xgEMVDYP/Gestor_camdidaturas_HyJ?node-id=0-1&t=cd3ISSGQP5MxbuP9-1

## Autores y reparto de trabajo

| Autor | Parte del ejercicio | Trabajo realizado |
|---|---|---|
| **Jesús Pérez Martín** | Acceso a Datos | Configuración de Hibernate (`hibernate.cfg.xml` y `HibernateUtil`), mapeo ORM de las entidades, sustitución de JDBC por `EntityManager`, repositorios Hibernate, relaciones entre entidades, CRUD de contactos y notas, consultas HQL, estadísticas y gestión de transacciones. |
| **Hugo Roldán Moncayo** | Desarrollo de Interfaces | Vistas FXML con Scene Builder, controladores y eventos, navegación entre pantallas, pestañas de candidaturas/empresas/estadísticas, gestión visual de contactos y notas, integración con servicios y aplicación del estilo CSS. |

## Cambios respecto a v2.0

| v2.0 | v3.0 |
|---|---|
| Persistencia con JDBC (`Connection`, `PreparedStatement`) | Persistencia con Hibernate/JPA (`EntityManager`, HQL) |
| Configuración en `ConfiguracionBd`/`DataSource` | Configuración en `hibernate.cfg.xml` + `HibernateUtil` |
| Entidades POJO sin mapeo ORM | Entidades mapeadas con anotaciones JPA |
| Solo Empresa, Oferta y Entrevista | Se añaden `Contacto` y `Nota` como entidades |
| `notas` como campo de texto en Oferta | Notas como colección `@OneToMany` de `Nota` asociada a `Oferta` |
| Sin panel de estadísticas | Panel de estadísticas con gráficos JavaFX |
| Navegación básica entre vistas | Navegación con `TabPane` y vistas específicas de gestión |
| Estilo sin hoja CSS dedicada | Hoja de estilos `style.css` aplicada a las vistas |

## Funcionalidad

- **Listado** de ofertas en un `TableView` con empresa, título, estado, fecha de postulación y salario.
- **Alta, consulta y eliminación** de ofertas, con selección/alta de empresa asociada.
- **Detalle de oferta** con información completa, empresa, entrevistas y notas asociadas.
- **Cambio de estado** de la candidatura: PENDIENTE, ENTREVISTA, ACEPTADA o RECHAZADA.
- **Filtros combinables** por empresa, título, estado, salario mínimo/máximo y rango de fechas, con opción de quitar filtro.
- **Gestión de empresas** desde su propia pestaña, con alta y consulta de detalle.
- **Gestión de contactos** asociados a una empresa (listado y formulario de alta).
- **Gestión de entrevistas** asociadas a una oferta.
- **Gestión de notas** asociadas a una oferta, sustituyendo el antiguo campo de texto por registros independientes.
- **Panel de estadísticas** con gráficos:
  - ofertas por empresa,
  - porcentaje de aceptadas sobre el total,
  - ofertas agrupadas por mes de postulación.
- **CRUD completo** de empresas, ofertas, entrevistas, contactos y notas en la capa de servicios y repositorios.
- **Carga inicial de datos** desde `schema.sql` y `data.sql` cuando la base de datos está vacía.

## Tecnología

- **Java 27** y **Maven** (`pom.xml`).
- **JavaFX 26.0.2** (`javafx-controls`, `javafx-fxml`); vistas maquetadas con Scene Builder.
- **Hibernate ORM 7.4.13.Final** / **JPA** (`jakarta.persistence`, `EntityManager`) para el acceso a datos.
- **MySQL Connector/J** y base de datos MySQL.
- **Lombok 1.18.48** como procesador de anotaciones.
- Arquitectura multicapa: `presentation`, `controllers`, `common`, `business`, `data` y `exception`.
- Patrón **Repository** con implementaciones Hibernate, fachada `TrackerServiceFactory`, contexto compartido `AppContext`/`ContextKeys` y navegación centralizada en `SceneNavegator`.
- Transacciones explícitas con `TransaccionManager` (`begin`/`commit`/`rollback`) para operaciones que afectan a varias tablas.
- Consultas de listado y estadísticas mediante **HQL** y consultas nativas puntuales para la inicialización.
- Interfaz con `ObservableList`, bindings/propiedades de JavaFX y estilos en `style.css`.

## Base de datos

MySQL en `localhost:3307`, esquema `Candidaturas`. Tablas principales y relaciones:

```text
EMPRESA   (id, nombre, sector, web, fechaRegistro)
OFERTA    (id, id_empresa FK, titulo, descripcion, estado, fechaPostulacion, enlace, salario)
ENTREVISTA(id, id_oferta FK, fecha, tipo, notas, resultado)
CONTACTO  (id, id_empresa FK, nombre, cargo, email, telefono)
NOTA      (id, id_oferta FK, contenido, fecha)
```

Relaciones ORM:

- `Empresa` 1..N `Oferta`
- `Oferta` 1..N `Entrevista`
- `Oferta` 1..N `Nota`
- `Empresa` 1..N `Contacto`

Configuración y carga:

- `src/main/resources/hibernate.cfg.xml`: configuración de Hibernate, dialecto MySQL y mapeo de entidades.
- `src/main/resources/schema.sql`: creación del esquema y claves foráneas.
- `src/main/resources/data.sql`: datos iniciales.
- `HibernateUtil` inicializa la `SessionFactory`, inyecta las credenciales desde variables de entorno y ejecuta los scripts iniciales si la base de datos está vacía.
- Credenciales por variables de entorno: **`DB_USER`** y **`DB_PASSWORD`**.

## Ejecución

Requisitos: JDK 27, Maven y MySQL escuchando en el puerto 3307 con acceso a la base de datos `Candidaturas`.

Variables de entorno necesarias:

```text
DB_USER=<usuario_mysql>
DB_PASSWORD=<password_mysql>
```

También se puede ejecutar desde IntelliJ con la clase `com.tracker.presentation.Launcher` (que llama a `Application.launch(Aplicacion.class, args)`) o directamente `com.tracker.presentation.Aplicacion`, configurada como `mainClass` del plugin de JavaFX.

## Estructura del proyecto

```text
src/main/java/com/tracker
├── business
│   ├── ContactoService / ContactoServiceImpl
│   ├── EmpresaService / EmpresaServiceImpl
│   ├── EntrevistaService / EntrevistaServiceImpl
│   ├── EstadisticaService / EstadisticaServiceImpl
│   ├── NotaService / NotaServiceImpl
│   ├── OfertaService / OfertaServiceImpl
│   └── TrackerServiceFactory
├── common
│   ├── AppContext / ContextKeys
│   └── SceneNavegator
├── controllers
│   ├── AñadirContactoController / AñadirController / AñadirEntrevistaController
│   ├── CrearEmpresaController / DetallesController / EmpresaController
│   └── FiltroController / ListadoController
├── data
│   ├── config (HibernateUtil)
│   ├── entity (Contacto, Empresa, Entrevista, Nota, Oferta, Estado, DTOs y filtros)
│   ├── repository (interfaces y repositorios Hibernate)
│   ├── FuncionTransaccion
│   └── TransaccionManager
├── exception
│   ├── AccesoDatosException / ConfiguracionException
│   └── NoEncontradoException / TrackerException / ValidacionException
└── presentation
    ├── Aplicacion
    └── Launcher
src/main/resources
├── hibernate.cfg.xml
├── schema.sql / data.sql
├── style.css
└── com/tracker/views
    ├── main-view.fxml
    ├── nuevo-view.fxml
    ├── Candidatura-view.fxml
    ├── filtro-view.fxml
    ├── empresa-view.fxml
    ├── crearempresa-view.fxml
    ├── añadircontacto-view.fxml
    └── añadirentrevista-view.fxml
```

### Acceso a Datos (Jesús)

- Configuración de Hibernate mediante `hibernate.cfg.xml` y `HibernateUtil`.
- Mapeo ORM de entidades con anotaciones JPA (`@Entity`, `@Table`, `@Id`, `@Column`, `@ManyToOne`, `@OneToMany`, etc.).
- Sustitución de las operaciones JDBC por `EntityManager`.
- Relaciones ORM implementadas: Empresa-Oferta, Oferta-Entrevista, Oferta-Nota y Empresa-Contacto.
- Entidad `Contacto` con relación `@ManyToOne` hacia `Empresa`.
- Entidad `Nota` asociada a `Oferta`, sustituyendo el campo de texto por una colección `@OneToMany`.
- CRUD completo para contactos y notas.
- Estadísticas de negocio: ofertas por empresa, porcentaje de éxito por estado y ofertas agrupadas por mes de postulación.
- Consultas con HQL en los repositorios/servicios.
- Transacciones explícitas para operaciones compuestas.

### Desarrollo de Interfaces (Hugo)

- Interfaz JavaFX + Scene Builder basada en el prototipo Figma.
- `TabPane` principal con secciones de Candidaturas, Empresas y Estadísticas.
- Panel de estadísticas con gráficos JavaFX (`PieChart` y `StackedBarChart`).
- Gestión de contactos (listado y formulario) y de notas asociadas a ofertas.
- Listado y detalle de ofertas con `TableView`, formularios y controles de acción.
- Navegación entre pantallas mediante `FXMLLoader` y `SceneNavegator`.
- Estilo visual centralizado en `style.css`.
- Uso de `ObservableList` y componentes JavaFX para refrescar la interfaz con los datos cargados.
