# Notas Técnicas - Punto de Venta Mi Lupita (v2.0.0-spring-boot)

## 📋 Tabla de Contenidos
- [1. Autenticación y Seguridad (Spring Security)](#1-autenticación-y-seguridad-spring-security)
- [2. Persistencia de Datos y Modelo JPA](#2-persistencia-de-datos-y-modelo-jpa)
- [3. Lógica Transaccional y Capa de Servicios](#3-lógica-transaccional-y-capa-de-servicios)
- [4. Capa de Controladores y Vistas Thymeleaf](#4-capa-de-controladores-y-vistas-thymeleaf)
- [5. Procedimientos Almacenados y Triggers en MySQL](#5-procedimientos-almacenados-y-triggers-en-mysql)

---

## 1. Autenticación y Seguridad (Spring Security)

En la versión 2.0.0, la autenticación ligera previa en Swing (credenciales en texto plano en `FrmLogin.java`) fue reemplazada completamente por un esquema seguro de producción basado en **Spring Security** y encriptación de contraseñas con **BCryptPasswordEncoder**.

### 1.1 Configuración de Seguridad (`SecurityConfig.java`)
El acceso al sistema se gestiona mediante reglas estrictas de autorización por roles (`ADMIN`, `SUPERVISOR`, `CAJERO`). Las contraseñas nunca se almacenan en texto plano y los archivos estáticos (`/css/**`) tienen acceso público para permitir que la pantalla de inicio de sesión cargue su diseño sin autenticación previa.

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login").permitAll()
                .requestMatchers("/css/**").permitAll()
                .requestMatchers("/usuarios/**").hasRole("ADMIN")
                .requestMatchers("/configuracion/**").hasRole("ADMIN")
                .requestMatchers("/productos/**", "/inventario/**", "/proveedores/**", 
                                 "/compras/**", "/reportes/**").hasAnyRole("ADMIN", "SUPERVISOR")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

### 1.2 Carga de Usuarios (`UsuarioDetailsService.java`)
La clase `UsuarioDetailsService` implementa `UserDetailsService` de Spring Security, actuando como puente entre la entidad `Usuario` de la base de datos y la interfaz `UserDetails` de Spring. Asigna el prefijo `ROLE_` a los roles del sistema (`ROLE_ADMIN`, `ROLE_SUPERVISOR`, `ROLE_CAJERO`).

### 1.3 Credenciales de Entorno
Para evitar la exposición de secretos en el control de versiones, la conexión y el usuario semilla inicial leen sus valores desde variables de entorno:
- `DB_PASSWORD`: Contraseña obligatoria de conexión a la base de datos MySQL.
- `ADMIN_PASSWORD`: Contraseña opcional para la creación del usuario inicial `admin` mediante `DataSeedConfig` (valor por defecto: `admin123`).

---

## 2. Persistencia de Datos y Modelo JPA

El acceso directo mediante `java.sql.Connection` y `DriverManager` fue sustituido por **Spring Data JPA / Hibernate**, utilizando repositorios que extienden `JpaRepository`.

### 2.1 Solución al Case-Sensitivity en Linux (Uso de Backticks)
En entornos Linux con MySQL (`lower_case_table_names = 0`), los nombres de las tablas discriminan mayúsculas y minúsculas. Dado que la estrategia predeterminada de Spring Boot (`SpringPhysicalNamingStrategy`) convierte los nombres de entidad a minúsculas, se implementó el uso explícito de comillas invertidas (backticks) en las anotaciones `@Table` y `@Column` para preservar la nomenclatura exacta de la base de datos.

```java
@Entity
@Table(name = "`Productos`")
@Getter @Setter
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "`id_Productos`")
    private Integer id;

    @Column(name = "`Producto`")
    private String nombre;

    @Column(name = "`Stock`")
    private Integer stock;

    @Column(name = "`Precio_venta`")
    private Double precioVenta;

    @Column(name = "`categoria`")
    private String categoria;

    @Column(name = "`codigo_barras`")
    private String codigoBarras;

    @Column(name = "`stock_minimo`")
    private Integer stockMinimo;
}
```

---

## 3. Lógica Transaccional y Capa de Servicios

Toda la lógica de negocio se centralizó en la capa de servicios mediante anotaciones `@Service` y `@Transactional`, garantizando la integridad relacional en operaciones compuestas.

### 3.1 Procesamiento de Ventas y Pagos Parciales (`VentaService.java`)
El método `registrarVenta` realiza en una única transacción:
1. Cálculo de subtotales por producto y aplicación del IVA fijo del 16%.
2. Actualización de inventario mediante la deducción de stock.
3. Registro de la cabecera en `Ventas` y los ítems en `Detalles_venta`.
4. Creación automática de un registro en `Deudores` si el monto recibido es menor al total de la venta (pago parcial), asignando el nombre capturado o el valor por defecto "Cliente sin nombre".

```java
@Service
public class VentaService {

    @Autowired
    private VentaRepository ventaRepository;
    @Autowired
    private DetalleVentaRepository detalleVentaRepository;
    @Autowired
    private ProductoService productoService;
    @Autowired
    private DeudorRepository deudorRepository;

    @Transactional
    public Venta registrarVenta(List<CarritoItem> items, Double montoRecibido, String clienteNombre, String metodoPago) {
        double subtotalVenta = 0.0;
        for (CarritoItem item : items) {
            subtotalVenta += item.getPrecio() * item.getCantidad();
            productoService.descontarStock(item.getProductoId(), item.getCantidad());
        }
        
        double totalConIva = subtotalVenta * 1.16;

        Venta venta = new Venta();
        venta.setFecha(new Date());
        venta.setMontoRecibido(montoRecibido);
        venta.setMetodoPago(metodoPago);
        venta = ventaRepository.save(venta);

        for (CarritoItem item : items) {
            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(productoService.buscarPorId(item.getProductoId()));
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(item.getPrecio());
            detalle.setSubtotal(item.getPrecio() * item.getCantidad());
            detalleVentaRepository.save(detalle);
        }

        if (montoRecibido < totalConIva) {
            Deudor deudor = new Deudor();
            deudor.setVenta(venta);
            deudor.setNombre(clienteNombre != null && !clienteNombre.isBlank() ? clienteNombre : "Cliente sin nombre");
            deudor.setMontoPendiente(totalConIva - montoRecibido);
            deudorRepository.save(deudor);
        }

        return venta;
    }
}
```

---

## 4. Capa de Controladores y Vistas Thymeleaf

La interfaz Swing antigua fue reemplazada por una aplicación web responsiva en **Thymeleaf**, **HTML5** y **Bootstrap 5**, aplicando una paleta de identidad visual técnica (marfil `#F4F1EA` y verde `#3F6B2C`).

### 4.1 Navegación Modular y Objetos de Sesión
- **`CarritoController`**: Utiliza un objeto de sesión DTO (`CarritoItem`) para permitir la adición, modificación y eliminación de productos antes de procesar el cobro.
- **`PanelController`**: Carga en el panel principal el resumen de ventas del día, el total generado, la lista de productos con stock bajo y los deudores pendientes (`DeudorRepository.findAll(Sort.by(DESC, "id"))`).
- **Ticket Térmico**: Renderizado en `venta/ticket.html` con un diseño autocontenido de estilo recibo impreso (monoespaciado y bordes punteados), ejecutable directamente mediante `window.print()`.

---

## 5. Procedimientos Almacenados y Triggers en MySQL

Para cumplir con los requerimientos analíticos y de protección a nivel de base de datos, se integraron objetos avanzados en MySQL en el script `Scripts/Migraciones/09_procedimientos_trigger.sql`.

### 5.1 Procedimientos Almacenados
- **`sp_ventas_por_rango(fecha_inicio, fecha_fin)`**: Consulta las ventas totales agrupadas por día en un rango de fechas.
- **`sp_top_productos_vendidos(limite)`**: Utiliza SQL dinámico para obtener los $N$ productos más vendidos sin problemas de parámetros en cláusulas `LIMIT`.
- **`sp_productos_stock_bajo()`**: Lista los productos cuyo stock actual es menor o igual a su `stock_minimo`.

### 5.2 Trigger Protector de Inventario (`trg_valida_stock_no_negativo`)
Para prevenir inconsistencias de sobreventa independientemente del cliente que modifique la base de datos, se añadió un trigger de validación `BEFORE UPDATE`:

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