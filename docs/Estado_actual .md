# Estado Actual del Proyecto - Punto de Venta Mi Lupita

**Versión:** v2.0.0-spring-boot  
**Estado:** Finalizado y listo para entrega / exposición  
**Tag Git:** `v2.0.0-spring-boot` en rama `feature/spring-boot-migration`  
**Fecha:** Diciembre 2026  

---

## 📋 Resumen Ejecutivo

El proyecto **Punto de Venta Mi Lupita** ha concluido con éxito su proceso de migración tecnológica desde la versión monolítica legacy en Java Swing/Ant hacia una plataforma web completa en **Spring Boot 4**, **Spring Security**, **Thymeleaf** y **MySQL 8.0**. 

Se han construido, probado y verificado el **100% de los 8 módulos funcionales** requeridos en el alcance del proyecto MVP, junto con la incorporación de objetos avanzados en MySQL (procedimientos almacenados y triggers) exigidos para la evaluación final.

---

## 🛠️ Evolución del Desarrollo por Etapas

### 1️⃣ Semanas 1 y 2: Fundamentos y Seguridad
- **Depuración Legacy**: Eliminación del código Swing desactualizado (`FrmLogin.java`, `FrmInterfazVentas.java`, etc.).
- **Migración a Spring Boot 4**: Configuración de dependencias Maven (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-thymeleaf`).
- **Remediación de Seguridad**: Eliminación de contraseñas expuestas en texto plano. Implementación de variables de entorno (`DB_PASSWORD`, `ADMIN_PASSWORD`) y hashing de contraseñas con **BCrypt**.

### 2️⃣ Semana 3: Core del Punto de Venta y Fix Linux
- **Fix de Case-Sensitivity en MySQL/Linux**: Corrección del error `SchemaManagementException: missing table` provocado por `lower_case_table_names = 0` en Linux mediante el uso explícito de comillas invertidas (backticks) en las anotaciones `@Table(name = "\`Nombre\`")` y `@Column(name = "\`Campo\`")`.
- **Módulo de Productos Ampliado**: Incorporación de campos `categoria`, `codigo_barras` y `stock_minimo`.
- **Punto de Venta & Carrito**: Objeto DTO en sesión (`CarritoItem`), cálculo de IVA (16%), deducción automática de stock y generación de ticket de compra imprimible vía `window.print()`.
- **Panel Principal**: Dashboard con tarjetas de estadísticas (ventas del día, total generado, top productos y lista de deudores).

### 3️⃣ Semana 4: Módulos Complementarios e Identidad Visual
- **Módulos Finalizados**:
  - **Proveedores y Compras**: Gestión de proveedores y registro de compras con actualización automática de stock.
  - **Inventario**: Ajustes manuales de entrada/salida de stock con validación de disponibilidad.
  - **Configuración**: Configuración general del negocio (singleton).
  - **Reportes**: Generación de reportes de ventas por rango de fechas, top productos y exportación a formato CSV.
- **Rediseño Visual & Fix de Assets**: Aplicación de la plantilla responsiva Bootstrap 5 con paleta técnica marfil/verde (`identidad.css`). Solución al error de bloqueo anónimo en Spring Security añadiendo `.requestMatchers("/css/**").permitAll()`.

### 4️⃣ Bloque de Cierre: Verificación Integrada y Base de Datos Avanzada
- **Verificación de Pagos Parciales**: Confirmación del flujo de venta donde un pago inferior al total genera automáticamente una entrada en la tabla `Deudores` con el monto pendiente correcto.
- **Control de Acceso RBAC**: Confirmación de la restricción de rutas según el rol del usuario (`ADMIN`, `SUPERVISOR`, `CAJERO`), verificando que los cajeros tengan acceso bloqueado (HTTP 403) en rutas administrativas.
- **Procedimientos Almacenados y Trigger**: Creación y verificación en MySQL del script `09_procedimientos_trigger.sql` (commit `f835b02`).

---

## 📊 Estado de Cobertura de los 8 Módulos MVP

| # | Módulo | Estado | Descripción de Implementación |
| :-: | :--- | :-: | :--- |
| **1** | **Usuarios y Seguridad** | ✅ Completado | Autenticación BCrypt, gestión de roles (`ADMIN`, `SUPERVISOR`, `CAJERO`) y vistas protegidas. |
| **2** | **Panel Principal** | ✅ Completado | Dashboard interactivo con resumen diario, alertas de stock bajo y tabla de deudores. |
| **3** | **Productos Ampliado** | ✅ Completado | Catálogo completo con categorías, códigos de barras y umbrales de stock mínimo. |
| **4** | **Punto de Venta** | ✅ Completado | Carrito de compras en sesión, procesamiento transaccional, pago parcial y ticket imprimible. |
| **5** | **Inventario** | ✅ Completado | Entradas/salidas de stock con registro de movimientos y rechazo de salidas inválidas. |
| **6** | **Proveedores y Compras** | ✅ Completado | Registro de proveedores, compras de reabastecimiento e incremento automático de stock. |
| **7** | **Configuración** | ✅ Completado | Parámetros del negocio guardados en entidad singleton (`id=1`). |
| **8** | **Reportes** | ✅ Completado | Consultas analíticas de ventas y top productos con exportación de datos a CSV. |

---

## 🗄️ Estado de Objetos en Base de Datos (MySQL)

- **`sp_ventas_por_rango(fecha_inicio, fecha_fin)`**: ✅ Operativo (consulta ventas agrupadas por fecha).
- **`sp_top_productos_vendidos(limite)`**: ✅ Operativo (consulta Top N productos vía SQL dinámico).
- **`sp_productos_stock_bajo()`**: ✅ Operativo (lista productos con `Stock <= stock_minimo`).
- **`trg_valida_stock_no_negativo`**: ✅ Operativo (bloquea cualquier `UPDATE` que deje el stock en valores negativos con error `45000`).

---

## ⚖️ Deuda Técnica Consciente y Aceptada

Los siguientes ítems constituyen deuda técnica consciente que no bloquea la entrega académica ni la presentación del sistema:

1. **Workflow de GitHub Actions (Ant vs Maven)**: El archivo `.github/workflows/ant.yml` permanece desactualizado de la fase previa Ant. Se decidió conscientemente no modificarlo para priorizar la entrega funcional del sistema.
2. **Historial de Git con Credencial Expuesta (Commit `f16d946`)**: La contraseña expuesta en el historial antiguo fue rotada inmediatamente en la base de datos real. El riesgo práctico está mitigado y la limpieza de historial se pospone a una versión post-entrega.
3. **Unificación de Contraseñas en Entorno Local**: Durante las pruebas locales de desarrollo se utilizó el mismo valor para `DB_PASSWORD` y `ADMIN_PASSWORD`.

---

## 👨‍💻 Autor
Jesús Luis | Ingeniería en Sistemas

## 📝 Licencia
MIT License - Ver [LICENSE](LICENSE)