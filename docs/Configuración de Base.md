# Configuración de Base de Datos - Punto de Venta Mi Lupita (v2.0.0-spring-boot)

## 📋 Requisitos Previos
- **Motor de BD**: MySQL 8.0 o superior
- **JPA / ORM Driver**: `com.mysql.cj.jdbc.Driver` (`mysql-connector-j`)
- **Configuración recomendada de charset**: `utf8mb4` / `utf8mb4_unicode_ci`

---

## 🚀 Instalación y Despliegue

### Opción 1: Despliegue Completo desde Terminal (Esquema + Migraciones)

```bash
# 1. Crear la base de datos base
mysql -u root -p < schema.sql

# 2. Aplicar las migraciones secuenciales ejecutadas durante el proyecto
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

### Opción 2: Desde MySQL Workbench
1. Abre MySQL Workbench e inicia sesión en tu servidor local.
2. Abre y ejecuta `schema.sql` (`Ctrl + Shift + Enter`).
3. Abre y ejecuta secuencialmente los scripts dentro de `Scripts/Migraciones/` del `01` al `09`.

---

## 🗄️ Estructura de Tablas Actualizada (Versión 2.0.0)

La base de datos se conforma por **9 tablas relacionales**:

1. **`Productos`**: Inventario principal (`id_Productos`, `Producto`, `Stock`, `Precio_venta`, `Costo`, `categoria`, `codigo_barras`, `stock_minimo`).
2. **`Ventas`**: Registro de cabecera de ventas (`Id_Venta`, `Fecha`, `Descuento`, `Monto_resivido`, `Metodo_pago`).
3. **`Detalles_venta`**: Ítems de cada venta (`id_Detalles`, `id_Venta`, `id_Productos`, `Cantidad`, `Precio_unitario`, `Subtotal`).
4. **`Deudores`**: Control de clientes con saldo pendiente por ventas con pago parcial (`id_Deudores`, `id_Venta`, `Nombre`, `Monto_pendiente`).
5. **`Usuarios`**: Credenciales de acceso seguras con BCrypt y roles (`id_Usuario`, `username`, `password`, `rol`).
6. **`Proveedores`**: Datos de contacto de proveedores (`id_Proveedor`, `nombre`, `telefono`, `email`, `direccion`).
7. **`Compras`**: Registro de abastecimiento de mercancía (`id_Compra`, `id_Proveedor`, `fecha`, `total`).
8. **`MovimientoInventario`**: Auditoría de entradas y salidas de stock (`id_Movimiento`, `id_Producto`, `tipo`, `cantidad`, `fecha`, `motivo`).
9. **`ConfiguracionNegocio`**: Datos institucionales del negocio en modelo singleton (`id`, `nombre_negocio`, `rfc`, `direccion`, `telefono`, `impuesto_porcentaje`).

---

## 📦 Actualizaciones y Migraciones Realizadas Durante el Proyecto

A lo largo del proyecto se generaron y aplicaron los siguientes scripts en `Scripts/Migraciones/`:

- **`01_fix_fk_detalles_venta.sql`**: Corrección de claves foráneas e integridad referencial en los detalles de venta.
- **`02_tabla_usuarios.sql`**: Creación de la estructura para autenticación de usuarios y roles de Spring Security.
- **`03_productos_ampliado.sql`**: Adición de columnas `categoria`, `codigo_barras` y `stock_minimo` a la tabla `Productos`.
- **`04_venta_metodo_pago.sql`**: Adición del campo `Metodo_pago` en la tabla `Ventas`.
- **`05_fix_proveedores_autoincrement.sql`**: Corrección del autoincremento en la clave primaria de `Proveedores`.
- **`06_tabla_compras.sql`**: Estructura para la gestión de compras a proveedores.
- **`07_tabla_movimiento_inventario.sql`**: Estructura para el registro de movimientos de inventario.
- **`08_tabla_configuracion_negocio.sql`**: Tabla singleton para la configuración global del sistema.
- **`09_procedimientos_trigger.sql`**: Adición de procedimientos almacenados analíticos y trigger protector.

---

## ⚙️ Procedimientos Almacenados y Triggers Incorporados

### 1. Procedimientos Almacenados (`09_procedimientos_trigger.sql`)

- **`sp_ventas_por_rango(IN fecha_inicio DATE, IN fecha_fin DATE)`**  
  Consulta las ventas agrupadas por fecha en un rango específico.
  ```sql
  CALL sp_ventas_por_rango('2026-12-01', '2026-12-31');
  ```

- **`sp_top_productos_vendidos(IN limite INT)`**  
  Obtiene los $N$ productos más vendidos utilizando SQL dinámico para evitar restricciones de variables en la cláusula `LIMIT`.
  ```sql
  CALL sp_top_productos_vendidos(5);
  ```

- **`sp_productos_stock_bajo()`**  
  Lista todos los productos cuyo stock actual es igual o inferior al umbral configurado en `stock_minimo`.
  ```sql
  CALL sp_productos_stock_bajo();
  ```

### 2. Trigger Protector de Stock (`trg_valida_stock_no_negativo`)

Trigger de tipo `BEFORE UPDATE ON Productos` que impide que cualquier modificación manual o por aplicación deje el valor de `Stock` por debajo de cero, arrojando un error personalizado `SQLSTATE 45000`:

```sql
DELIMITER //
CREATE TRIGGER trg_valida_stock_no_negativo
BEFORE UPDATE ON Productos
FOR EACH ROW
BEGIN
    IF NEW.Stock < 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Error: El stock del producto no puede quedar en un valor negativo';
    END IF;
END //
DELIMITER ;
```

---

## 🔌 Conexión desde Spring Boot (`application.properties`)

La conexión a la base de datos utiliza variables de entorno para resguardar las credenciales:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mydb?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

Para arrancar la aplicación localmente, configure las variables de entorno en su terminal:

```bash
export DB_PASSWORD='tu_password_mysql'
export ADMIN_PASSWORD='tu_password_admin'
```

---

## 👨‍💻 Autor
Jesús Luis | Ingeniería en Sistemas

## 📝 Licencia
MIT License - Ver [LICENSE](LICENSE)