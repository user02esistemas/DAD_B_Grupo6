# 🏪 Sistema POS Distribuidas (PAF Web & Desktop Client)

[![Java Version](https://img.shields.io/badge/Java-17%20%2F%2024-orange.svg)](https://www.oracle.com/java/)
[![Database](https://img.shields.io/badge/Database-SQL%20Server-red.svg)](https://www.microsoft.com/sql-server)
[![Web Container](https://img.shields.io/badge/Server-Apache%20Tomcat%2010%2B-blue.svg)](https://tomcat.apache.org/)
[![Build Tool](https://img.shields.io/badge/Build-Apache%20Ant-green.svg)](https://ant.apache.org/)

Este proyecto es un **Sistema de Punto de Venta (POS)** robusto y multi-módulo desarrollado para entornos empresariales distribuidos. Permite administrar de manera unificada el inventario, las ventas, las compras, los proveedores, los clientes, las devoluciones y la generación de reportes analíticos con control estricto de accesos.

---

## 🏗️ Arquitectura del Sistema

El sistema implementa una arquitectura desacoplada en tres componentes clave, lo que facilita el despliegue tanto en la web como en terminales de escritorio locales compartiendo la misma capa de lógica de negocio y persistencia de datos.

```mermaid
graph TD
    subgraph Servidor de Base de Datos
        DB[(SQL Server DB: sistema_pos_tecno_web)]
    end

    subgraph Capa de Negocio y Persistencia
        Backend[Pos_Backent - Biblioteca de Clases]
        Backend -->|Conexión JDBC Directa| DB
    end

    subgraph Clientes Distribuidos
        Web[Pos_Front - JSP/Servlets Web App]
        Swing[Post_Front_JFrame - Swing Desktop Client]
        
        Web -.->|Depende de| Backend
        Swing -.->|Depende de| Backend
    end
    
    Tomcat((Servidor Tomcat 10+))
    Web -->|Desplegado en| Tomcat
```

### 📦 Módulos Principales:

1. **`Pos_Backent` (Biblioteca Core)**:
   * Contiene los objetos de transferencia de datos (DTOs), el acceso a la base de datos (DAOs) mediante JDBC nativo, utilidades criptográficas y de validación, y los servicios principales de negocio.
   * Compila como un archivo JAR (`Pos_Backent.jar`) para ser reutilizado por los clientes Web y de Escritorio.
   
2. **`Pos_Front` (Cliente Web MVC)**:
   * Aplicación web desarrollada con tecnología JSP y Servlets (Jakarta EE 10).
   * Utiliza TailwindCSS para el diseño dinámico y moderno del Panel de Control, SweetAlert2 para interacciones agradables y Chart.js para visualización de métricas en tiempo real.
   * Protegida por filtros de seguridad avanzados a nivel de sesión (autenticación), sistema de permisos detallados por URL, prevención de ataques CSRF y codificación UTF-8.

3. **`Post_Front_JFrame` (Cliente Swing de Escritorio)**:
   * Cliente pesado Java Swing enfocado en operaciones de punto de venta rápido.
   * Diseñado con un look & feel profesional, integrando paneles de gestión modular para ventas rápidas, compras, inventario, devoluciones y reportes directamente en terminales locales de caja.

---

## 📂 Estructura de Directorios

A continuación se detalla la estructura simplificada del espacio de trabajo:

```text
Distribuidas/
├── README.md                                  # Este documento
├── Pos_Backent/                               # Módulo Backend & Acceso a Datos
│   ├── database/                              # Scripts SQL de base de datos
│   │   ├── sistema_pos_tecno_web.sql          # Esquema inicial e índices
│   │   ├── seeders_completo.sql               # Datos iniciales de catálogo
│   │   └── actualizar_hashes.sql              # Hashes de contraseñas de demostración
│   ├── src/
│   │   ├── db.properties                      # Archivo de configuración JDBC
│   │   └── com/pos/
│   │       ├── PosBackend.java                # Clase principal de prueba de conexión
│   │       ├── config/                        # Configuración de base de datos
│   │       ├── dao/                           # Interfaces e Implementaciones de DAO (JDBC)
│   │       ├── dto/                           # Objetos de Transferencia de Datos (DTO)
│   │       ├── enums/                         # Estados y métodos de pago
│   │       ├── exception/                     # Excepciones personalizadas del sistema
│   │       ├── service/                       # Servicios de negocio (Lógica de negocio)
│   │       └── util/                          # Validaciones, Tokens y Encriptación (BCrypt)
│   └── build.xml                              # Buildscript de Ant para el Backend
│
├── Pos_Front/                                 # Módulo Frontend Web (JSP / Servlets)
│   ├── src/java/com/pos/web/
│   │   ├── config/                            # Asignación de rutas y permisos requeridos
│   │   ├── filter/                            # Filtros de codificación, sesión, permisos y CSRF
│   │   ├── listener/                          # Inicializador del contexto de aplicación
│   │   └── servlet/                           # Servlets controladores de la aplicación
│   ├── web/
│   │   ├── assets/                            # Hojas de estilo y scripts frontend
│   │   ├── WEB-INF/
│   │   │   ├── web.xml                        # Descriptor de despliegue Jakarta
│   │   │   └── views/                         # Vistas JSP estructuradas por módulos
│   │   └── index.jsp                          # Redirección de bienvenida
│   └── build.xml                              # Buildscript de Ant para la aplicación Web
│
└── Post_Front_JFrame/                         # Módulo Frontend Desktop (Java Swing)
    ├── src/post_front_jframe/
    │   ├── Post_Front_JFrame.java             # Clase principal (Punto de entrada de escritorio)
    │   ├── MainFrame.java                     # Ventana principal del panel modular
    │   ├── UITheme.java                       # Configuración visual de colores, fuentes y gradientes
    │   └── *Panel.java                        # Módulos del sistema (VentaPanel, CompraPanel, etc.)
    └── build.xml                              # Buildscript de Ant para el Cliente Swing
```

---

## 🗄️ Modelo de Base de Datos (SQL Server)

La persistencia se implementa en **Microsoft SQL Server**. El script principal de base de datos se ubica en [sistema_pos_tecno_web.sql](file:///c:/Users/ASUS/Desktop/Distribuidas/Pos_Backent/database/sistema_pos_tecno_web.sql) y consta de 15 tablas organizadas jerárquicamente para garantizar la integridad referencial y de auditoría:

* **Usuarios e Identidad**:
  * `users`: Almacena información de empleados, correos y contraseñas cifradas en BCrypt.
  * `roles` & `permissions`: Tablas manuales para emular la biblioteca de permisos de Laravel (Spatie).
  * `model_has_roles`, `model_has_permissions` & `role_has_permissions`: Tablas intermedias de asociación.
* **Inventario**:
  * `categorias`: Agrupaciones del catálogo de productos.
  * `unidades_medida`: Unidades métricas (Unidad, Kilogramo, Litro, etc.) que definen si un producto permite decimales.
  * `productos`: Datos de catálogo, códigos de barras, precio de venta, precio de compra referencial y stock actual.
* **Proveedores y Clientes**:
  * `tipo_proveedors` & `provedors`: Entidades de aprovisionamiento de stock.
  * `clientes`: Personas o empresas receptoras de ventas.
* **Operaciones Comerciales**:
  * `compras` & `detalle_compras`: Registro del inventario entrante y costos asociados.
  * `ventas` & `detalle_ventas`: Transacciones financieras, métodos de pago e impuestos.
  * `devoluciones` & `detalle_devoluciones`: Control de mercancías devueltas y reembolsos.
* **Configuraciones**:
  * `configuracions`: Datos globales de la empresa (Nombre, RUC/Dirección, Tasa de Impuesto/IGV, etc.).

*Nota: Para optimizar el rendimiento de búsquedas en grandes volúmenes de datos, el script incluye índices específicos en columnas críticas como `codigo_barras`, `estado`, `fecha`, y llaves foráneas frecuentes.*

---

## 🔒 Control de Seguridad y Permisos

El sistema incorpora un robusto esquema de seguridad multinivel:

1. **Cifrado de Contraseñas (BCrypt)**:
   * Utiliza la biblioteca jBCrypt configurada con un factor de costo 10 en [PasswordUtil.java](file:///c:/Users/ASUS/Desktop/Distribuidas/Pos_Backent/src/com/pos/util/PasswordUtil.java), asegurando total compatibilidad con sistemas modernos.
2. **Filtros de Seguridad Web**:
   * [EncodingFilter.java](file:///c:/Users/ASUS/Desktop/Distribuidas/Pos_Front/src/java/com/pos/web/filter/EncodingFilter.java): Fuerza el formato UTF-8 para evitar problemas de codificación de caracteres.
   * [AuthFilter.java](file:///c:/Users/ASUS/Desktop/Distribuidas/Pos_Front/src/java/com/pos/web/filter/AuthFilter.java): Intercepta solicitudes para garantizar que sólo usuarios autenticados accedan a recursos privados, con exclusión inteligente para recursos estáticos y APIs de login.
   * [PermissionFilter.java](file:///c:/Users/ASUS/Desktop/Distribuidas/Pos_Front/src/java/com/pos/web/filter/PermissionFilter.java): Cruza la ruta actual con el mapeo definido en [PermisosMap.java](file:///c:/Users/ASUS/Desktop/Distribuidas/Pos_Front/src/java/com/pos/web/config/PermisosMap.java) y evalúa si el usuario autenticado tiene el permiso correspondiente asignado en la base de datos.
   * [CsrfFilter.java](file:///c:/Users/ASUS/Desktop/Distribuidas/Pos_Front/src/java/com/pos/web/filter/CsrfFilter.java): Genera y valida tokens aleatorios por cada sesión para proteger peticiones POST/PUT/DELETE de falsificación de solicitudes del lado del cliente.

---

## 🚀 Guía de Instalación y Despliegue

### Requisitos Previos
* **Java Development Kit (JDK)** versión 17 o superior.
* **Microsoft SQL Server** y un gestor como SQL Server Management Studio (SSMS).
* **Apache Tomcat 10+** (para el despliegue del módulo web).
* **Apache Ant** (integrado en NetBeans o instalado en el sistema).

---

### Paso 1: Configurar la Base de Datos
1. Abra su cliente de SQL Server y ejecute el script de creación del esquema: [sistema_pos_tecno_web.sql](file:///c:/Users/ASUS/Desktop/Distribuidas/Pos_Backent/database/sistema_pos_tecno_web.sql).
2. Opcionalmente, cargue la información de catálogo ejecutando: [seeders_completo.sql](file:///c:/Users/ASUS/Desktop/Distribuidas/Pos_Backent/database/seeders_completo.sql).
3. Asegúrese de aplicar los hashes de contraseñas correctos ejecutando: [actualizar_hashes.sql](file:///c:/Users/ASUS/Desktop/Distribuidas/Pos_Backent/database/actualizar_hashes.sql).

---

### Paso 2: Configurar las Credenciales JDBC
Edite el archivo de propiedades del backend en [db.properties](file:///c:/Users/ASUS/Desktop/Distribuidas/Pos_Backent/src/db.properties):
```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=sistema_pos_tecno_web;encrypt=true;trustServerCertificate=true
db.username=TU_USUARIO_SQL
db.password=TU_CONTRASENA_SQL
```

---

### Paso 3: Compilar y Empaquetar
1. **Compilar el Backend**:
   * Abra el proyecto `Pos_Backent` en NetBeans y ejecute **Clean and Build**, o use Ant en la terminal:
     ```bash
     cd Pos_Backent
     ant clean jar
     ```
   * Esto generará el archivo `dist/Pos_Backent.jar`.

2. **Copiar Dependencias**:
   * Copie el archivo `Pos_Backent.jar` recién compilado en la carpeta de dependencias del cliente web: `Pos_Front/lib/`.
   * En caso de requerir reconstrucción local en el cliente Swing, verifique que `Pos_Backent.jar` se asocie en la ruta classpath como se detalla en `project.properties`.

3. **Compilar y Desplegar el Web Front (`Pos_Front`)**:
   * Ejecute la compilación del módulo web:
     ```bash
     cd Pos_Front
     ant clean dist
     ```
   * Despliegue el archivo `dist/Pos_Front.war` en su contenedor Apache Tomcat 10.

4. **Ejecutar el Cliente Swing (`Post_Front_JFrame`)**:
   * Puede ejecutar la aplicación de escritorio directamente desde NetBeans o con la terminal:
     ```bash
     cd Post_Front_JFrame
     ant run
     ```

---

## 🔑 Credenciales de Acceso (Pruebas)

El sistema incluye cuentas iniciales preconfiguradas con diferentes roles y permisos:

| Email | Contraseña | Rol asignado | Permisos Principales |
| :--- | :--- | :--- | :--- |
| **`admin@prueba.com`** | `admin` | **Administrador** | Acceso total a configuraciones, usuarios, reportes e inventario. |
| **`manager@prueba.com`** | `manager` | **Supervisor** | Listados de inventario, compras, reportes de dashboard. |
| **`sales@prueba.com`** | `sales` | **Cajero / Ventas** | Crear ventas, productos, clientes y devoluciones. |

---

## 🛠️ Tecnologías y Librerías Utilizadas

* **Lenguaje principal**: Java 17+
* **Framework Web**: Servlets y JSPs (Jakarta Servlet API 6.0 / JSTL 3.0)
* **Persistencia**: JDBC Directo (con Pool o DriverManager a SQL Server)
* **Base de Datos**: Microsoft SQL Server JDBC Driver (`mssql-jdbc`)
* **Seguridad**: Cifrado BCrypt (`jbcrypt`)
* **Presentación Web**: TailwindCSS, FontAwesome, SweetAlert2, Chart.js
* **Generación de Reportes PDF**: OpenPDF (`openpdf.jar`)
* **Serialización de Datos**: Gson (`gson.jar`) para respuestas JSON en `ApiServlet`
