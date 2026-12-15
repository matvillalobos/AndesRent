# AndesRent

Aplicación de escritorio para gestionar el arriendo de equipos de montaña (carpas, mochilas y bicicletas).
Permite registrar equipos asociados a un cliente, calcular el valor del arriendo, controlar su estado
y consultar todo desde una tabla con búsqueda y filtros.

**Integrantes:** (completar con los nombres del equipo)

## Tecnologías

- Java 17
- JavaFX 21 (interfaz gráfica con FXML y CSS)
- Maven
- SQLite (driver `sqlite-jdbc`)

## Cómo ejecutarlo

1. Tener instalado JDK 17 o superior y Maven.
2. Clonar el repositorio y abrirlo en IntelliJ IDEA.
3. Dejar que Maven descargue las dependencias.
4. Ejecutar la clase `com.andesrent.Launcher`, o desde la terminal: `mvn javafx:run`.

La base de datos (`andesrent.db`) se crea sola la primera vez que se ejecuta el programa, junto con sus
tablas y tres clientes de prueba. No hay que instalar ni configurar ningún servidor.

## Funcionalidades

- Registrar, editar y eliminar equipos desde un formulario en una vista secundaria.
- Asociar cada equipo a un cliente existente o registrar uno nuevo en el mismo formulario.
- Subir y visualizar una imagen de cada equipo (máximo 2 MB).
- Tabla principal con código, tipo, cliente, estado y valor del arriendo.
- Búsqueda en tiempo real por código, nombre o RUT del cliente, combinada con filtro por tipo.
- Avance de estado: Reservado → En arriendo → Devuelto. No se puede retroceder, y un equipo
  devuelto ya no se puede editar ni eliminar.
- Indicadores permanentes: cantidad de equipos y valor total de los arriendos.
- Filas de la tabla con un color distinto según el estado.

## Reglas de negocio

| Tipo      | Código  | Valor del arriendo                                   |
|-----------|---------|------------------------------------------------------|
| Carpa     | CA0000  | $6.000 por día + $1.500 por cada persona de capacidad |
| Mochila   | MO0000  | $3.000 por día + $5.000 si tiene más de 60 litros     |
| Bicicleta | BI0000  | $10.000 por día + $6.000 si tiene suspensión doble    |

Los días de arriendo van de 1 a 30. El código de cada equipo no se repite ni se puede modificar.

## Arquitectura

El proyecto sigue el patrón MVC, con una capa de persistencia basada en DAO y Repository.

```
src/main/java/com/andesrent
├── model        Equipo (abstracta), Carpa, Mochila, Bicicleta, Cliente, Estado, Inspeccionable
├── controller   MainController, EquipoFormController
├── repository   EquipoRepository (única clase que usan los controladores)
├── dao          Interfaces ClienteDAO y EquipoDAO, sus implementaciones y ConexionBD
├── exception    ValidacionException, DatosException
├── util         Validador, Mensajes, Estilos
├── MainApp      Inicia la aplicación
└── Launcher     Punto de entrada para generar el .jar

src/main/resources/com/andesrent
├── view         MainView.fxml, EquipoForm.fxml
└── css          estilos.css
```

## Base de datos

El esquema está en `database/andesrent.sql`. Las tablas son `cliente`, `equipo` (datos comunes) y
`carpa`, `mochila`, `bicicleta` (datos propios de cada tipo, relacionadas con `equipo` por su código).
Todas las consultas usan sentencias parametrizadas.
