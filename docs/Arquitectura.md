# Arquitectura del Sistema - Punto de Venta Mi Lupita (v2.0.0-spring-boot)

## 🎯 Visión General

El sistema **Punto de Venta Mi Lupita** fue migrado de una arquitectura monolítica legacy en Java Swing a un sistema web moderno, seguro y modular construido sobre **Spring Boot 4** y **MySQL 8.0**.

El diseño cumple con los siguientes criterios clave:
- **Arquitectura N-Capas Limpia**: Separación clara entre presentación, lógica de negocio, acceso a datos y seguridad.
- **Seguridad Basada en Roles (RBAC)**: Autenticación con Spring Security y encriptación BCrypt para roles `ADMIN`, `SUPERVISOR` y `CAJERO`.
- **Interfaz Web Responsiva**: Diseño amigable en HTML5, Bootstrap 5 y plantilla Thymeleaf adaptada con paleta técnica (marfil y verde).
- **Integridad de Base de Datos**: Mapeos JPA con soporte de case-sensitivity en Linux, procedimientos almacenados analíticos y trigger protector de stock.

---

## 📂 Estructura del Proyecto (Maven)

```
Punto-de-venta-mi-lupita/
├── .github/
│   └── workflows/                # Workflows de integración continua (CI/CD)
├── Base de datos/                # Diagramas E-R e imágenes de diseño
├── docs/                         # Documentación técnica y recuentos de proyecto
│   ├── Arquitectura.md
│   ├── Estado_actual.md
│   ├── Notas_Tecnicas.md
│   └── Configuracion_de_Base.md
├── Scripts/
│   └── Migraciones/              # Scripts SQL de migración (01 a 09)
│       ├── 01_fix_fk_detalles_venta.sql
│       ├── 02_tabla_usuarios.sql
│       ├── 03_productos_ampliado.sql
│       ├── 04_venta_metodo_pago.sql
│       ├── 05_fix_proveedores_autoincrement.sql
│       ├── 06_tabla_compras.sql
│       ├── 07_tabla_movimiento_inventario.sql
│       ├── 08_tabla_configuracion_negocio.sql
│       └── 09_procedimientos_trigger.sql
├── src/
│   ├── main/
│   │   ├── java/com/milupita/pos/
│   │   │   ├── config/           # SecurityConfig, DataSeedConfig, ProveedorConverter
│   │   │   ├── controller/       # Login, Panel, Producto, Carrito, Proveedor, Compra, Inventario, Configuracion, Reporte
│   │   │   ├── dto/              # CarritoItem (Objeto DTO de sesión)
│   │   │   ├── entity/           # Entidades JPA (Producto, Venta, DetalleVenta, Deudor, Usuario, Proveedor, Compra, etc.)
│   │   │   ├── repository/       # Repositorios Spring Data JPA
│   │   │   ├── security/         # UsuarioDetailsService
│   │   │   └── service/          # Servicios transaccionales y de reportes
│   │   └── resources/
│   │       ├── static/
│   │       │   └── css/          # identidad.css (Variables de paleta marfil/verde, tipografía IBM Plex Mono/Lora)
│   │       ├── templates/        # Vistas HTML5 Thymeleaf (login, panel, productos, venta, proveedores, compras, etc.)
│   │       └── application.properties
│   └── test/                     # Pruebas unitarias e integración JUnit 5
├── .gitignore
├── LICENSE
├── pom.xml                       # Archivo de construcción Maven (Spring Boot 4)
└── README.md
```

---

## 🏛️ Capas de la Arquitectura

```
 +-------------------------------------------------------+
 |                Capa de Presentación                   |
 |          (Thymeleaf + HTML5 + Bootstrap 5)            |
 +---------------------------+---------------------------+
                             |
                             v
 +-------------------------------------------------------+
 |                 Capa de Controladores                 |
 |                    (Spring MVC)                       |
 +---------------------------+---------------------------+
                             |
                             v
 +-------------------------------------------------------+
 |             Capa de Seguridad (RBAC)                  |
 |          (Spring Security + BCrypt)                   |
 +---------------------------+---------------------------+
                             |
                             v
 +-------------------------------------------------------+
 |            Capa de Lógica de Negocio                  |
 |           (Spring Services & DTOs)                    |
 +---------------------------+---------------------------+
                             |
                             v
 +-------------------------------------------------------+
 |             Capa de Acceso a Datos                    |
 |            (Spring Data JPA / Hibernate)              |
 +---------------------------+---------------------------+
                             |
                             v
 +-------------------------------------------------------+
 |                  Capa de Persistencia                 |
 |        (MySQL 8.0: Tablas, SPs y Triggers)           |
 +-------------------------------------------------------+
```

### 1️⃣ Capa de Presentación
- **Tecnologías**: HTML5, Thymeleaf, Bootstrap 5 y CSS personalizado (`identidad.css`).
- **Responsabilidad**: Interfaz amigable para el usuario final. Incluye panel tipo dashboard, formulario de punto de venta interactivo, gestión de catálogo e impresor de ticket térmico (`window.print()`).

### 2️⃣ Capa de Controladores (Spring MVC)
- **Tecnologías**: Anotaciones `@Controller`, `@GetMapping`, `@PostMapping`, `@ModelAttribute`.
- **Responsabilidad**: Recibir las peticiones HTTP, coordinar con la capa de servicios y retornar las vistas de Thymeleaf con los modelos cargados.

### 3️⃣ Capa de Seguridad (Spring Security)
- **Tecnologías**: `SecurityFilterChain`, `BCryptPasswordEncoder`, `UserDetailsService`.
- **Responsabilidad**: Proteger las rutas de la aplicación según el rol del usuario autenticado (`ADMIN`, `SUPERVISOR`, `CAJERO`), permitiendo acceso anónimo al login y recursos estáticos (`/css/**`).

### 4️⃣ Capa de Lógica de Negocio (Servicios)
- **Tecnologías**: Anotaciones `@Service`, `@Transactional`.
- **Responsabilidad**: Procesar reglas de negocio avanzadas. Ejecuta el registro transaccional de ventas, la deducción automática de stock, el cálculo de IVA (16%), la creación de deudores en pagos parciales y los ajustes de entrada/salida de inventario.

### 5️⃣ Capa de Acceso a Datos (Repositorios)
- **Tecnologías**: `Spring Data JPA`, `JpaRepository`, JPQL, `@Query`.
- **Responsabilidad**: Abstraer las operaciones CRUD y consultas complejas hacia la base de datos sin necesidad de escribir SQL manual repetitivo.

### 6️⃣ Capa de Persistencia y Base de Datos (MySQL)
- **Tecnologías**: MySQL 8.0, InnoDB Engine.
- **Responsabilidad**: Almacenamiento persistente en 9 tablas relacionales, 3 procedimientos almacenados para análisis de datos y 1 trigger de seguridad `BEFORE UPDATE` para evitar inventarios negativos.

---

## 🛠️ Stack Tecnológico

| Componente | Tecnología | Versión |
| :--- | :--- | :--- |
| **Lenguaje** | Java (OpenJDK) | 17.0.18+ |
| **Framework Principal** | Spring Boot | 4.x (`spring-boot-starter-webmvc`) |
| **Persistencia / ORM** | Spring Data JPA / Hibernate | 6.x |
| **Motor de Base de Datos**| MySQL | 8.0+ |
| **Seguridad** | Spring Security | 6.x / 7.x |
| **Motor de Plantillas** | Thymeleaf | 3.1+ |
| **Frontend Framework** | Bootstrap | 5.3 |
| **Gestor de Dependencias**| Maven | 3.8+ |

---

## 👨‍💻 Autor
Jesús Luis | Ingeniería en Sistemas

## 📝 Licencia
MIT License - Ver [LICENSE](LICENSE)