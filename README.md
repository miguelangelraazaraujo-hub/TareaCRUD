# CRUD MVC — JDBC + MariaDB + Swing

Aplicación de gestión de datos en Java implementada con el patrón **Modelo-Vista-Controlador**.  
Permite realizar operaciones CRUD completas sobre las entidades de una tienda (Clientes, Pedidos y Envíos) conectándose a una base de datos MariaDB mediante JDBC.

---

## Características

- Gestión completa de **Clientes, Pedidos y Envíos** (Create, Read, Update, Delete)
- Interfaz gráfica con **tres pestañas** independientes, una por entidad
- Tablas con selección de fila para cargar datos en el formulario de edición
- Combos de relación: selección de cliente al crear pedido, selección de pedido al crear envío
- **Integridad referencial** con CASCADE: borrar un cliente elimina sus pedidos y envíos
- Creación automática de la base de datos y tablas al primer arranque

---

## Tecnologías

| Elemento | Detalle |
|---|---|
| Lenguaje | Java 24 |
| GUI | Swing (JFrame, JTabbedPane, JTable, JComboBox) |
| Base de datos | MariaDB — BD `Tienda` |
| Acceso a datos | JDBC (`mariadb-java-client`) |
| Build | Apache Ant (NetBeans 27) |
| Patrón | MVC |

---

## Estructura del proyecto

```
src/crud/
├── CRUD.java                   # Punto de entrada — instancia y conecta MVC
├── modelo/
│   ├── Customer.java           # POJO Cliente
│   ├── Order.java              # POJO Pedido (incluye nombre de cliente via JOIN)
│   ├── Shipment.java           # POJO Envío
│   └── Modelo.java             # JDBC + CRUD para las 3 entidades
├── controlador/
│   └── Controlador.java        # Validación, delegación al Modelo, refresco de Vista
└── vista/
    └── VistaPrincipal.java     # JFrame con JTabbedPane (Clientes / Pedidos / Envíos)
```

---

## Esquema de base de datos

```
Customers (customer_id PK, customer_name CHAR 50)
    │
    └── Orders (order_id PK, customer_id FK, order_date DATE)
                    │
                    └── Shipments (shipment_id PK, order_id FK, shipment_date DATE)
```

La base de datos `Tienda` y sus tablas se crean automáticamente al primer arranque.

---

## Requisitos previos

- **Java 24+**
- **MariaDB** corriendo en `localhost:3306`
  - Usuario: `root`
  - La BD `Tienda` se crea sola al arrancar
- **Driver JDBC**: `mariadb-java-client.jar` añadido al classpath del proyecto

---

## Ejecución

Desde NetBeans 27: **F6** (Run Project).  
Desde línea de comandos:
```bash
ant clean build
java -cp dist/CRUD.jar:libs/mariadb-java-client.jar crud.CRUD
```

---

## Cómo usar

1. **Pestaña Clientes**: añade clientes con nombre → *Guardar*. Selecciona una fila para editar o borrar.
2. **Pestaña Pedidos**: selecciona el cliente del combo, introduce la fecha (AAAA-MM-DD) → *Guardar*.
3. **Pestaña Envíos**: selecciona el pedido del combo, introduce la fecha → *Guardar*.

> Borrar un cliente elimina automáticamente todos sus pedidos y envíos asociados (CASCADE).
