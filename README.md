# 🍔 Comidas Rápidas POS — Backend API REST

API REST desarrollada en **Java** y **Spring Boot** para la operación completa de un Punto de Venta (POS) de comidas rápidas: facturación fiscal, control transaccional de inventario, arqueo y cierre de caja diario, gestión de empleados, autenticación por roles y persistencia en **PostgreSQL**.

## 🚀 Características Principales

* **Autenticación y Autorización por Roles (Spring Security):**
  * `UserDetailsService` conectado a PostgreSQL con contraseñas cifradas (`BCryptPasswordEncoder`).
  * Perfiles **`ADMIN`** (productos, inventario, empleados, reportes y cierres de caja) y **`CAJERO`** (facturación, estados de pedido y descarga de recibos).
* **Control de Inventario / Stock Transaccional:**
  * Campo `stock` por producto con validación y descuento automático dentro de transacciones (`@Transactional`) al facturar cada orden, rechazando ventas con unidades insuficientes.
* **Facturación y Cálculo Fiscal Automatizado:**
  * Registro de cliente con **Cédula o NIT** (respaldo automático para *Consumidor Final*).
  * Cálculo automático de **descuento en efectivo (10%)**, **IVA (19%)** y **servicio voluntario opcional (10%)**.
* **Cierre y Arqueo de Caja Diario:**
  * Resumen automático de ventas del día separadas por medio de pago (`EFECTIVO` y `TARJETA`), IVA y servicio voluntario recaudado.
  * Registro histórico en `cierres_caja` comparando el efectivo esperado por sistema frente al efectivo físico contado (cuadre, sobrante o faltante).
* **Empleados, Métricas y Despliegue en Linux:**
  * Administración de cuentas de empleados, ranking de ventas por cajero y filtrado por rango de fechas (`LocalDate`).
  * Empaquetado híbrido sirviendo Angular desde `resources/static`, ejecutándose como servicio autónomo en **Raspberry Pi 5** mediante **`systemd`**.

## 🛠️ Stack Tecnológico

* **Lenguaje:** Java 17 / 21
* **Framework:** Spring Boot 4 (Spring Web, Spring Data JPA, Spring Security)
* **Base de Datos:** PostgreSQL
* **Construcción:** Maven
* **Infraestructura:** Linux (Raspberry Pi OS / Debian) + `systemd`

## 📡 Endpoints Principales

| Método | Endpoint | Rol | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/auth/login` | Autenticado | Valida credenciales y retorna usuario y rol activo. |
| `GET` | `/api/menu` | Autenticado | Lista productos con precio y `stock` disponible. |
| `POST` / `PUT` / `DELETE` | `/api/menu` y `/api/menu/{id}` | `ADMIN` | Crea, actualiza (precio y stock) o elimina productos. |
| `GET` / `POST` | `/api/pedidos` | Autenticado | Lista historial o factura descontando inventario y calculando IVA/servicio. |
| `PUT` | `/api/pedidos/{id}/estado` | Autenticado | Actualiza estado (`PENDIENTE`, `EN_PREPARACION`, `ENTREGADO`). |
| `GET` | `/api/caja/resumen` | `ADMIN` | Resumen diario de efectivo, tarjeta, IVA y servicio voluntario. |
| `POST` | `/api/caja/cierre?efectivoContado=` | `ADMIN` | Registra el arqueo y guarda la diferencia de caja. |
| `GET` | `/api/caja/cierres` | `ADMIN` | Consulta el historial de cierres diarios registrados. |
| `GET` | `/api/estadisticas` | Autenticado | Métricas globales y ranking de ventas por empleado. |
| `GET` | `/api/reportes?inicio=&fin=` | `ADMIN` | Reporte de pedidos e ingresos por rango de fechas. |
| `GET` / `POST` / `DELETE` | `/api/empleados` | `ADMIN` | Gestión de cuentas de empleados (`ADMIN` / `CAJERO`). |

## ⚙️ Ejecución Local

1. Clonar el repositorio `https://github.com`.
2. Crear la base de datos `comidasrapidas_db` en PostgreSQL y configurar `src/main/resources/application.properties`.
3. Ejecutar `./mvnw spring-boot:run`.
4. Credenciales iniciales automáticas: **`admin` / `admin123`** (`ADMIN`) y **`cajero` / `cajero123`** (`CAJERO`).

## 👨‍💻 Autor
**Edgar Rodríguez Jaimes** — Desarrollador Java Full Stack
