# Proyecto final: punto de venta funcinal
[![Ant.yml](https://github.com/JesusLuis493/Punto-de-venta-mi-lupita/workflows/Java%20workflow%20CI/badge.svg)](https://github.com/JesusLuis493/Punto-de-venta-mi-lupita/actions)
![Java](https://img.shields.io/badge/Java-17.0.18-ED8B00?style=flat&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue?style=flat&logo=mysql&logoColor=white)
[![Shell Script](https://img.shields.io/badge/Shell-Bash-green.svg)](https://www.gnu.org/software/bash/)
![Apache NetBeans](https://img.shields.io/badge/NetBeans-Apache%20NetBeans-1B6AC6?style=flat&logo=apache-netbeans&logoColor=white)
![Linux](https://img.shields.io/badge/Linux-Ubuntu-E95420?style=flat&logo=ubuntu&logoColor=white)
![Git](https://img.shields.io/badge/Git-GitHub-181717?style=flat&logo=github&logoColor=white)
![CI/CD](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-2088FF?style=flat&logo=github-actions&logoColor=white)         

Sistema integral de gestión de punto de venta optimizado para comercios locales, desarrollado originalmente desde cero y completamente migrado en su versión 2.0.0 desde una arquitectura de escritorio Java Swing/Ant legacy a un ecosistema web moderno basado en **Java 17**, **Spring Boot 4**, **Spring Data JPA**, **Spring Security**, **Thymeleaf**, **Bootstrap 5** y **MySQL**.

Esta versión representa el hito final del proyecto final para las materias de Introducción a Bases de Datos, Tópicos Avanzados de Programación y Simulación de la carrera de Ingeniería en Sistemas.

--- 

## 📋 Tabla de Contenidos
- [Resumen de la Migración v1.0 vs v2.0.0](#-resumen-de-la-migración-v10-vs-v200)
- [Arquitectura y Stack Tecnológico](#-arquitectura-y-stack-tecnológico)
- [Módulos Principales del Sistema](#-módulos-principales-del-sistema)
- [Base de Datos: Procedimientos Almacenados y Triggers](#-base-de-datos-procedimientos-almacenados-y-triggers)
- [Diseño Visual e Identidad de Interfaz](#-diseño-visual-e-identidad-de-interfaz)
- [Requisitos Previos y Variables de Entorno](#-requisitos-previos-y-variables-de-entorno)
- [Instalación y Despliegue Paso a Paso](#-instalación-y-despliegue-paso-a-paso)
- [Estructura del Repositorio](#-estructura-del-repositorio)
- [Pruebas de Verificación y Deuda Técnica](#-pruebas-de-verificación-y-deuda-técnica)
- [Autor y Licencia](#-autor-y-licencia)

---

## 🔄 Resumen de la Migración v1.0 vs v2.0.0

La versión 1.0 del sistema dependía de una interfaz gráfica de escritorio con Java Swing, compilación mediante Apache Ant y acoplamiento directo entre pantallas y consultas SQL. La versión 2.0.0 recompone la arquitectura completa bajo el patrón MVC con Spring Boot 4, separando estrictamente la capa de persistencia, las reglas de negocio y las plantillas de presentación en HTML5/Thymeleaf.

| Dimensión | Versión 1.0 (Legacy Swing / Ant) | Versión 2.0.0 (Spring Boot 4 MVP) |
| :--- | :--- | :--- |
| **Arquitectura** | Escritorio Java Swing en 4 pantallas `Frm*` | Web MVC clásico (Spring Boot 4 WebMVC) |
| **Construcción y CI** | Apache Ant (`build.xml`) | Apache Maven (`mvnw` wrapper de Java 17) |
| **Persistencia** | Conexiones JDBC manuales en `Conexion.java` | Spring Data JPA / Hibernate con Lombok |
| **Seguridad** | Sin control de acceso ni cifrado de claves | Spring Security con BCrypt y roles por HTTP matchers |
| **Interfaz de Usuario** | Componentes Swing locales | HTML5, Thymeleaf, Bootstrap 5 y fuentes web |
| **Lógica de BD** | Operaciones CRUD básicas | 3 Procedimientos Almacenados + 1 Trigger protector |
| **Generación de Tickets** | Ventanas Swing no estandarizadas | Plantilla de recibo térmico con `window.print()` |

---

## 🧰 Arquitectura y Stack Tecnológico

El proyecto utiliza un stack moderno optimizado para entornos de ejecución eficientes y mantenibles, priorizando el principio KISS (Keep It Simple, Stupid) sin desperdiciar recursos del servidor.

### Componentes Core del Stack
- **Lenguaje de Programación**: Java 17 (OpenJDK 17.0.18+)
- **Framework Principal**: Spring Boot 4 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-thymeleaf`, `spring-boot-devtools`)
- **Motor de Base de Datos**: MySQL Server 8+ administrado con MySQL Workbench / MySQL Terminal
- **Mapeo Objeto-Relacional**: Hibernate / JPA con compatibilidad explícita de identificadores citados mediante backticks (`@Table(name="`NombreTabla`")`) para asegurar compatibilidad en entornos Linux con `lower_case_table_names=0`.
- **Diseño UI & Maquetación**: HTML5, Thymeleaf, Bootstrap 5 y CSS personalizado (`identidad.css`).
- **Control de Versiones**: Git (rama oficial de entrega: `feature/spring-boot-migration`, tagueada como `v2.0.0-spring-boot`).

---

## ⚙️ Módulos Principales del Sistema

El sistema se compone de 8 módulos funcionales interconectados que cubren la operación diaria de la tienda:

### 1. Usuarios y Seguridad
Gestión de autenticación basada en formularios y autorización por roles utilizando Spring Security y cifrado BCrypt.
- **Roles del Sistema**:
  - `ADMIN`: Acceso total al sistema, gestión de usuarios (`/usuarios/**`) y configuración del negocio (`/configuracion/**`).
  - `SUPERVISOR`: Acceso a operaciones de catálogo, inventario, compras, proveedores y reportes (`/productos/**`, `/inventario/**`, `/proveedores/**`, `/compras/**`, `/reportes/**`).
  - `CAJERO`: Acceso exclusivo al módulo de punto de venta y cobranza (`/`, `/venta/**`).
- **Control de Acceso Anónimo**: Acceso liberado exclusivamente a la pantalla de inicio de sesión (`/login`) y hojas de estilo públicas (`/css/**`).

### 2. Panel Principal (Dashboard)
Tarjeta estadística y panel de control central que despliega las ventas del día (`ventasHoy`), el ingreso acumulado (`totalHoy`), el listado de los 3 productos más vendidos y una tabla dinámica de **Deudores Pendientes** ordenada cronológicamente.

### 3. Productos Ampliado
Catálogo de mercancías extendido con categoría, código de barras, precio de venta y stock mínimo configuratorio. Incluye método de detección automática de productos con stock bajo (`tieneStockBajo`).

### 4. Punto de Venta (Carrito Transaccional)
Módulo transaccional de ventas en sesión (`CarritoItem` DTO) que ejecuta el cobro de mercancías:
- **Cálculo Transaccional**: Aplica un desglose de IVA del 16% sobre el subtotal.
- **Gestión de Deudores**: Si el monto recibido es menor al total de la venta (`montoRecibido < total`), el sistema genera automáticamente un registro en la tabla `Deudores` con el nombre del cliente y la diferencia en `Monto_pendiente`.
- **Descuento de Inventario**: Descuento automático de existencias en base de datos al confirmar la venta.
- **Emisión de Ticket**: Generación de recibo tipo miniprinter/térmico listo para impresión directa mediante controlador de navegador.

### 5. Control de Inventario
Módulo de ajuste y trazabilidad de existencias que registra operaciones de **ENTRADA** y **SALIDA** de almacén en la tabla `MovimientoInventario`. Rechaza automáticamente salidas que superen las existencias disponibles mediante validación previa en el servicio de negocio.

### 6. Proveedores y Compras
Gestión de proveedores comerciales y registro de compras institucionales (`Compra` relacionada mediante `@ManyToOne` con `Proveedor`), permitiendo incrementar automáticamente las existencias de productos al surtir pedidos.

### 7. Configuración del Negocio
Módulo singleton (registro fijo `id=1`) para la gestión de parámetros institucionales como el nombre de la tienda y el porcentaje informativo de impuestos (`ConfiguracionNegocio`).

### 8. Reportes y Exportación
Generador de analítica de negocio que consolida el ranking Top 10 de productos más vendidos y las ventas acumuladas en rangos de fechas seleccionables, con capacidad de exportación directa a formato CSV plano.

---

## 🗄️ Base de Datos: Procedimientos Almacenados y Triggers

En conformidad con las especificaciones técnicas del almacenamiento relacional, la base de datos `mydb` integra 3 procedimientos almacenados para análisis de información y 1 trigger preventivo a nivel de motor SQL.

> Las definiciones SQL se encuentran disponibles en el script `Scripts/Migraciones/09_procedimientos_trigger.sql`.

### Procedimientos Almacenados (Stored Procedures)

1. **`sp_ventas_por_rango(fecha_inicio, fecha_fin)`**
   - **Propósito**: Consulta y agrupa el volumen de ventas e ingresos totales diarios dentro de un intervalo temporal específico.
   - **Ejecución**: `CALL sp_ventas_por_rango('2026-12-01', '2026-12-31');`

2. **`sp_top_productos_vendidos(limite)`**
   - **Propósito**: Ejecuta una sentencia SQL dinámica para obtener el ranking de los N productos más vendidos en el sistema.
   - **Ejecución**: `CALL sp_top_productos_vendidos(5);`

3. **`sp_productos_stock_bajo()`**
   - **Propósito**: Retorna la lista de productos cuyas existencias actuales se encuentran por debajo o en el límite de su `stock_minimo`.
   - **Ejecución**: `CALL sp_productos_stock_bajo();`

### Trigger de Protección de Inventario

1. **`trg_valida_stock_no_negativo`**
   - **Momento y Evento**: `BEFORE UPDATE ON Productos`
   - **Función**: Verifica que ninguna operación directa o actualización de inventario deje la columna `Stock` con un valor negativo. En caso de detectarse un valor menor a 0, interrumpe la transacción emitiendo un error SQL con código `45000` (`ERROR 1644: Stock no puede quedar negativo`).

---

## 🎨 Diseño Visual e Identidad de Interfaz

La interfaz web fue rediseñada integralmente bajo un estilo técnico, limpio y amigable, utilizando una paleta corporativa neutra con acentos visuales y fuentes tipográficas de alta legibilidad:

- **Paleta de Colores**:
  - **Fondo Principal (Papel)**: `#F4F1EA` (marfil cálido)
  - **Texto Principal (Tinta)**: `#201D17`
  - **Texto Secundario (Tinta tenue)**: `#524F40` (relación de contraste validada > 4.5:1)
  - **Bordes y Divisores**: `#D6D0BF`
  - **Acento Técnico (Verde)**: `#3F6B2C` (utilizado en botones, enlaces activos y barras de navegación)
  - **Badge Monograma "JL"**: Fondo negro `#121310` con texto neón `#a3ff3d`
- **Tipografía**:
  - Encabezados, marcas y tablas: `IBM Plex Mono` (Google Fonts)
  - Cuerpo de texto y párrafos: `Lora` (Google Fonts)
- **Formato del Ticket**: Estilo recibo térmico angosto, monoespaciado, con divisores punteados y soporte de impresión limpia (`window.print()`).

---

## 📋 Requisitos Previos y Variables de Entorno

### Requisitos del Sistema
- **Java Development Kit (JDK)**: OpenJDK 17.0.18 o superior.
- **Gestor de Base de Datos**: MySQL Server 8.0+ en ejecución.
- **Herramienta de Control de Versiones**: Git 2.x+.

### Variables de Entorno Obligatorias
Por razones de seguridad, el archivo `application.properties` utiliza placeholders de variables de entorno para evitar almacenar contraseñas en texto plano dentro del repositorio.

Antes de iniciar la aplicación, configure en su terminal:

```bash
# Contraseña del usuario root o administrador de MySQL (Obligatoria)
export DB_PASSWORD='tu_password_mysql'

# Contraseña deseada para el usuario admin de la aplicación (Opcional, default: admin123)
export ADMIN_PASSWORD='tu_password_admin'
```

---

## 🚀 Instalación y Despliegue Paso a Paso

Siga estos pasos para clonar, configurar la base de datos y ejecutar el proyecto localmente.

### 1. Clonar el Repositorio y Seleccionar la Rama v2
```bash
git clone https://github.com/JesusLuis493/Punto-de-venta-mi-lupita.git
cd Punto-de-venta-mi-lupita
git checkout feature/spring-boot-migration
```

### 2. Configurar la Base de Datos en MySQL
Ejecute los scripts de migración ordenados secuencialmente en MySQL Terminal o MySQL Workbench sobre la base de datos `mydb`:

```bash
# Creación de esquema inicial y tablas base
mysql -u root -p < "Base de datos/PuntoDeVenta.sql"

# Aplicación secuencial de migraciones (Scripts/Migraciones/)
mysql -u root -p mydb < Scripts/Migraciones/01_fix_fk_detalles_venta.sql
mysql -u root -p mydb < Scripts/Migraciones/02_tabla_usuarios.sql
mysql -u root -p mydb < Scripts/Migraciones/03_productos_ampliado.sql
mysql -u root -p mydb < Scripts/Migraciones/04_venta_metodo_pago.sql
mysql -u root -p mydb < Scripts/Migraciones/05_fix_proveedores_autoincrement.sql
mysql -u root -p mydb < Scripts/Migraciones/06_tabla_compras.sql
mysql -u root -p mydb < Scripts/Migraciones/07_tabla_movimiento_inventario.sql
mysql -u root -p mydb < Scripts/Migraciones/08_tabla_configuracion_negocio.sql
mysql -u root -p mydb < Scripts/Migraciones/09_procedimientos_trigger.sql
```

### 3. Compilar y Ejecutar la Aplicación
Con las variables de entorno exportadas en la terminal:

```bash
# Otorgar permisos de ejecución al wrapper de Maven (Linux/macOS)
chmod +x mvnw

# Compilar y ejecutar la aplicación Spring Boot
./mvnw spring-boot:run
```

La aplicación iniciará en el puerto predeterminado **8080**. Acceda desde su navegador web a:
`http://localhost:8080/login`

**Credenciales Iniciales de Prueba**:
- **Administrador**: usuario `admin` | contraseña `$ADMIN_PASSWORD` (o `admin123`)
- **Cajero**: usuario `cajero1` | contraseña `tu_password` (insertado para pruebas)
- **Supervisor**: usuario `supervisor1` | contraseña `tu_password` (insertado para pruebas)

---

## 📂 Estructura del Repositorio

```
Punto-de-venta-mi-lupita/
├── .github/
│   └── workflows/          # Configuración CI/CD (GitHub Actions)
├── Base de datos/
│   ├── DiagramaER_BD_0.2.png
│   ├── PuntoDeVenta.mwr    # Modelo MySQL Workbench
│   └── PuntoDeVenta.sql    # DDL inicial del esquema
├── Scripts/
│   ├── Migraciones/        # Scripts SQL ordenados del 01 al 09
│   └── tests/              # Suites de pruebas en bash (Unit_test.sh, Suite_testing.sh)
├── docs/                   # Documentacion de arquitectura y recuentos de cierre
├── src/
│   ├── main/
│   │   ├── java/negocio_mi/lupita/
│   │   │   ├── config/     # SecurityConfig, DataSeedConfig, ProveedorConverter
│   │   │   ├── controller/ # Controladores Spring MVC (8 módulos)
│   │   │   ├── dto/        # CarritoItem y transferencia de datos
│   │   │   ├── entity/     # Entidades JPA (Producto, Venta, Usuario, etc.)
│   │   │   ├── repository/ # Repositorios Spring Data JPA
│   │   │   ├── security/   # UsuarioDetailsService
│   │   │   └── service/    # Capa de servicios y lógica transaccional
│   │   └── resources/
│   │       ├── static/css/ # identidad.css
│   │       ├── templates/  # Vistas HTML Thymeleaf por módulo
│   │       └── application.properties
│   └── test/               # Pruebas unitarias e integración de Spring
├── .gitignore
├── LICENSE
├── pom.xml                 # Configuración de dependencias Maven (Spring Boot 4)
└── README.md               # Documentación general del proyecto
```

---

## 🧪 Pruebas de Verificación y Deuda Técnica

### Verificaciones Integrales Confirmadas
1. **Arranque Limpio**: Verificación de validación estricta de esquema (`spring.jpa.hibernate.ddl-auto=validate`) sin errores al iniciar.
2. **Registro Transaccional y Deudores**: Confirmación del registro automático en la tabla `Deudores` ante pagos parciales en caja.
3. **Control de Acceso por Rol**: Verificación de bloqueo HTTP 403 para rutas administrativas intentadas por cuentas con rol `CAJERO`.
4. **Validación de Trigger SQL**: Comprobación del bloqueo inmediato de operaciones `UPDATE` que intenten fijar inventarios negativos (`ERROR 1644`).

### Deuda Técnica Mitigada
- **Workflow de CI/CD**: El archivo `.github/workflows/ant.yml` permanece como referencia histórica de la versión Ant; la compilación oficial se realiza mediante Maven wrapper (`mvnw`).
- **Historial de Commits**: Las credenciales de desarrollo expuestas en commits iniciales de prueba fueron invalidadas mediante rotación de contraseñas de MySQL y migración a variables de entorno.

---

## 👨‍💻 Autor y Licencia

- **Autor**: Jesús Luis | 4to Semestre - Ingeniería en Sistemas Computacionales
- **Licencia**: Este proyecto se distribuye bajo la licencia **MIT**. Consulte el archivo [LICENSE](LICENSE) para obtener más detalles.