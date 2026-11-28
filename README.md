# FerreGest - Sistema Web de Gestión e Inventario

[![Java](https://img.shields.io/badge/Java-17%2B-blue.svg)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Apache%20Maven-3.8%2B-C71A36.svg)](https://maven.apache.org/)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-5.8.11-6DB33F.svg)](https://spring.io/projects/spring-security)
[![JSF](https://img.shields.io/badge/JSF-2.3%20Mojarra-E76F00.svg)](https://javaee.github.io/javaserverfaces-spec/)
[![JAX-RS](https://img.shields.io/badge/JAX--RS-Jersey%202.35-red.svg)](https://eclipse-ee4j.github.io/jersey/)
[![Docker](https://img.shields.io/badge/Docker%20Compose-Ready-2496ED.svg)](https://www.docker.com/)
[![Tests](https://img.shields.io/badge/JUnit%205-9%20Passing-brightgreen.svg)](https://junit.org/junit5/)

**FerreGest** es una plataforma integral para la gestión comercial y de inventario de una ferretería desarrollada para la asignatura **Desarrollo de Aplicaciones Web con Frameworks (DWF901)** en la **Universidad Don Bosco (UDB)**. El proyecto ha evolucionado a lo largo de cuatro fases arquitectónicas:

- **Fase 1 (Sprint 1)**: Patrón MVC con Servlets, JSP/JSTL y JDBC nativo.
- **Fase 2 (Sprint 2)**: Migración a **JavaServer Faces (JSF 2.3 + Facelets + AJAX)** con persistencia **JPA 2.2 / Hibernate 5.6** y contenedor CDI (**Weld**).
- **Fase 3 (Sprint 3)**: Construcción de una **API REST desacoplada** con **JAX-RS (Jersey 2.35)** y **Jackson** para serialización JSON, junto con un **Cliente Externo independiente** construido con HTML5, Bootstrap 5 y **Vanilla JavaScript (Fetch API)**.
- **Fase 4 (Sprint 4 - Actual)**: 
  - **Seguridad y Control de Acceso:** Integración de **Spring Security 5.8** con autenticación basada en roles (`ROLE_ADMIN` y `ROLE_VENDEDOR`), encriptación de credenciales con **BCrypt**, exclusión explícita de seguridad para no romper la API REST ni el cliente SPA, y resolución de conflictos CSRF con AJAX de JSF.
  - **Módulo de Reportes e Inteligencia de Negocio:** Consultas JPQL agregadas (`ReporteDAO`), cálculo de valoración total de inventario, detección de stock crítico parametrizable y desglose por categorías, expuestos en JSF (`reportes.xhtml`) y vía endpoints REST (`/api/reportes/**`).
  - **Rediseño Visual Integral (UI/UX):** Nueva estética corporativa Slate/Navy/Indigo, pantalla de inicio de sesión con *glassmorphism* y botones de relleno rápido para pruebas docentes, panel dashboard con KPIs interactivos y vista optimizada para impresión en papel/PDF.
  - **Calidad y Pruebas Unitarias:** Cobertura de pruebas unitarias automatizadas con **JUnit 5**.

---

## 🏛️ Arquitectura y Tecnologías

| Capa | Tecnología / Herramienta | Versión / Implementación |
| :--- | :--- | :--- |
| **Lenguaje y Build** | Java SE / Apache Maven | Java 17+, Maven 3.8+ (`WAR`) |
| **Seguridad y Roles (Fase 4)** | Spring Security + Spring Core | 5.8.11 / 5.3.31 (BCrypt 10 rondas, DelegatingFilterProxy) |
| **Vista Servidor (Fase 2 y 4)** | JSF + Facelets + CDI | Mojarra 2.3.9 + Weld 3.1.9 (Bootstrap 5.3 + Bootstrap Icons) |
| **Persistencia y ORM** | JPA 2.2 + Hibernate Core | Hibernate 5.6.15.Final + MySQL Connector/J 8.0 |
| **API REST (Fase 3 y 4)** | JAX-RS 2.1 (Jersey) + Jackson | Jersey 2.35 + `jersey-media-json-jackson` |
| **Cliente Web Externo** | SPA Desacoplada | HTML5 + CSS3 + Bootstrap 5.3 + Vanilla JS (Fetch API) |
| **Pruebas Unitarias (Fase 4)**| JUnit Jupiter | JUnit 5.10.2 + Surefire 3.2.5 |
| **Contenedores y Despliegue** | Docker & Docker Compose | Tomcat 9.0-jdk17 (`javax.*`) + MySQL 8.0 |

---

## 🔐 Seguridad y Control de Acceso (Fase 4)

La seguridad está implementada mediante **Spring Security**, integrando autenticación por base de datos y autorización condicional basada en roles.

### Credenciales de Prueba (Para Evaluación Docente)

El sistema incluye cuentas precargadas en la base de datos con contraseñas seguras bajo algoritmo BCrypt:

| Usuario | Contraseña | Rol Asignado | Permisos y Alcance en el Sistema |
| :--- | :--- | :--- | :--- |
| **`admin`** | `admin123` | `ROLE_ADMIN` | **Acceso Total:** Crear, editar y eliminar productos/categorías, visualizar reportes financieros y KPIs completos. |
| **`vendedor`** | `vendedor123` | `ROLE_VENDEDOR` | **Operativo (Solo Consulta):** Visualización de inventario, stock y reportes. Los botones de nuevo, editar y eliminar se ocultan automáticamente en la interfaz. |

> 💡 **Tip para la Evaluación:** La pantalla de login (`login.xhtml`) cuenta con una sección de **"Relleno Rápido de Prueba"** con botones de 1 clic para cargar instantáneamente las credenciales de Administrador o Vendedor sin necesidad de escribirlas manualmente.

### Matriz de Permisos por Rol

| Módulo / Vista | Ruta Web | `ROLE_ADMIN` | `ROLE_VENDEDOR` | Anónimo (No Autenticado) |
| :--- | :--- | :---: | :---: | :---: |
| **Pantalla de Login** | `/login.xhtml` | Permitido | Permitido | Permitido |
| **Dashboard y KPIs** | `/index.xhtml` | Lectura Completa | Lectura Completa | Redirección 302 a Login |
| **Catálogo de Productos**| `/productos.xhtml` | CRUD Completo | Solo Consulta (Lectura) | Redirección 302 a Login |
| **Gestión de Categorías**| `/categorias.xhtml` | CRUD Completo | Solo Consulta (Lectura) | Redirección 302 a Login |
| **Módulo de Reportes** | `/reportes.xhtml` | Lectura e Impresión | Lectura e Impresión | Redirección 302 a Login |
| **API REST (Fase 3 y 4)**| `/api/**` | Permitido (Sin sesión) | Permitido (Sin sesión) | **Permitido (100% Abierto)** |
| **Cliente SPA Externo** | `/cliente/**` | Permitido | Permitido | **Permitido (100% Abierto)** |

### Compatibilidad con API REST y AJAX de JSF
- **Exclusión de Seguridad:** `SecurityConfig` ignora explícitamente las rutas `/api/**` y `/cliente/**` en `WebSecurity.ignoring()`, asegurando que clientes como Postman, Apidog, aplicaciones móviles o la SPA JS no requieran cookies de sesión ni sean interceptadas.
- **Protección CSRF y AJAX:** CSRF fue deshabilitado para evitar conflictos de token en los componentes interactivos de JSF (`<f:ajax>`, `<p:dialog>`, modales de creación/edición).

---

## 📊 Módulo de Reportes e Inteligencia de Negocio (Fase 4)

El módulo de reportes permite auditar el estado del inventario y evaluar métricas financieras clave.

### Características de la Interfaz (`reportes.xhtml`)
1. **Tarjetas Métricas (KPIs):**
   - **Valor Total del Inventario:** Cálculo dinámico en dólares mediante agregación JPQL `SUM(p.precio * p.stock)`.
   - **Unidades Físicas en Almacén:** Total de unidades acumuladas en stock.
   - **Alertas de Stock Bajo:** Cantidad de productos cuya existencia está por debajo del umbral crítico.
   - **Total de Artículos y Categorías Activas.**
2. **Filtro Interactivo de Stock Bajo:** Permite al usuario ajustar el umbral numérico (por defecto 15 unidades) y refrescar la tabla al instante con AJAX.
3. **Desglose Financiero por Categoría:** Tabla detallada que totaliza la cantidad de artículos y el valor monetario acumulado por cada categoría.
4. **Modo de Impresión (@media print):** Botón *"Imprimir / Guardar PDF"* con hoja de estilos optimizada que oculta barras de navegación, botones y fondos innecesarios para entregar un documento formal.

### Endpoints REST de Reportes (`/api/reportes`)

| Método HTTP | Endpoint | Descripción | Códigos HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/reportes/resumen` | Retorna el consolidado general de inventario (totales, valoración monetaria y desglose). | `200 OK`, `500 Error` |
| `GET` | `/api/reportes/stock-bajo` | Lista de productos con stock crítico (parámetro opcional `?umbral=10`). | `200 OK`, `500 Error` |
| `GET` | `/api/reportes/desglose-categorias`| Desglose de artículos y valoración monetaria agrupado por categoría. | `200 OK`, `500 Error` |

#### Ejemplo de Respuesta JSON (`GET /api/reportes/resumen`)
```json
{
  "totalProductos": 5,
  "totalCategorias": 5,
  "totalStockUnidades": 530,
  "valorTotalInventario": 4825.0,
  "valorTotalInventarioFormateado": "$4,825.00",
  "totalStockBajo": 1,
  "desgloseCategorias": [
    {
      "categoriaId": 1,
      "categoriaNombre": "Herramientas Manuales",
      "cantidadProductos": 2,
      "valorTotal": 1295.0,
      "valorTotalFormateado": "$1,295.00"
    },
    {
      "categoriaId": 2,
      "categoriaNombre": "Materiales de Construcción",
      "cantidadProductos": 1,
      "valorTotal": 1700.0,
      "valorTotalFormateado": "$1,700.00"
    }
  ]
}
```

---

## 🌐 Documentación de la API REST General (Fase 3)

Configuración base: `@ApplicationPath("/api")` en `RestConfig.java`. Todos los endpoints cuentan con cabeceras CORS (`Access-Control-Allow-Origin: *`) configuradas mediante `CorsFilter`.

### 1. Categorías (`/api/categorias`)
- `GET /api/categorias`: Lista todas las categorías.
- `GET /api/categorias/{id}`: Detalle de categoría por ID.
- `GET /api/categorias/{id}/productos`: Productos pertenecientes a la categoría.
- `POST /api/categorias`: Crear nueva categoría (valida duplicados).
- `PUT /api/categorias/{id}`: Modificar categoría existente.
- `DELETE /api/categorias/{id}`: Eliminar categoría (desvincula productos con `SET NULL`).

### 2. Productos (`/api/productos`)
- `GET /api/productos`: Lista de productos (filtros `?categoriaId=` y `?buscar=`).
- `GET /api/productos/{id}`: Detalle de producto por ID.
- `POST /api/productos`: Crear producto (`precio > 0`, `stock >= 0`).
- `PUT /api/productos/{id}`: Actualizar producto.
- `DELETE /api/productos/{id}`: Eliminar producto.

---

## 🧪 Pruebas Unitarias (JUnit 5)

El proyecto cuenta con una suite de pruebas unitarias automatizadas que garantizan la estabilidad de los módulos críticos:

```bash
mvn test
```

### Casos de Prueba Cubiertos:
1. **`com.ferregest.security.SecurityAuthTest`**:
   - `testBCryptHashingMatch`: Verifica la coincidencia y robustez de claves con BCrypt.
   - `testBCryptGeneratesDifferentSalts`: Comprueba que dos hashes de la misma clave generen salts distintos.
   - `testRolAdminHasExpectedRoleName`: Valida la nomenclatura estándar `ROLE_ADMIN`.
   - `testRolVendedorHasExpectedRoleName`: Valida la nomenclatura estándar `ROLE_VENDEDOR`.
   - `testUsuarioEntityAssociation`: Asegura la correcta asociación JPA entre Usuario y Rol.
2. **`com.ferregest.dto.ReporteDTOTest`**:
   - `testCalculoValorTotalInventario`: Valida los acumuladores de valoración y stock físico.
   - `testFormateoMonetarioDolar`: Verifica el formato estándar de divisas (`$X,XXX.XX`).
   - `testCategoriaReporteDTOCalculo`: Prueba los agregados individuales por categoría.
   - `testProductosStockBajoList`: Valida el filtrado y llenado de la lista de alertas.

---

## 🚀 Guía de Instalación y Despliegue

### Opción A: Despliegue Rápido con Docker Compose (Recomendado)

El proyecto incluye un entorno preconfigurado con Tomcat 9 (JDK 17) y MySQL 8:

1. **Iniciar los Contenedores:**
   ```bash
   docker compose up -d
   ```
2. **Compilar y Recargar el WAR:**
   ```bash
   mvn clean package -DskipTests
   docker compose restart tomcat
   ```
3. **Acceder a la Aplicación:**
   - **Login JSF:** [http://localhost:8080/ferregest/login.xhtml](http://localhost:8080/ferregest/login.xhtml)
   - **Dashboard Principal:** [http://localhost:8080/ferregest/index.xhtml](http://localhost:8080/ferregest/index.xhtml)
   - **Módulo de Reportes:** [http://localhost:8080/ferregest/reportes.xhtml](http://localhost:8080/ferregest/reportes.xhtml)
   - **Cliente SPA Externo:** [http://localhost:8080/ferregest/cliente/index.html](http://localhost:8080/ferregest/cliente/index.html)
   - **Resumen REST:** [http://localhost:8080/ferregest/api/reportes/resumen](http://localhost:8080/ferregest/api/reportes/resumen)

### Opción B: Despliegue Local Manual (Tomcat y MySQL en Host)

1. **Base de Datos:**
   - Importar el script `database/ferregest.sql` en tu servidor MySQL local.
   - Configurar usuario y contraseña en `src/main/resources/META-INF/persistence.xml` y `src/main/resources/db.properties`.
2. **Empaquetado:**
   ```bash
   mvn clean package
   ```
3. **Despliegue:**
   - Copiar el archivo generado `target/ferregest.war` en el directorio `webapps/` de tu instalación de Apache Tomcat 9.0.

---

## 📁 Colecciones de Pruebas API

- **Apidog / OpenAPI:** En la raíz del proyecto se incluyen los archivos `FerreGest_Apidog_Collection.json` y `FerreGest_OpenAPI.json` listos para ser importados en Apidog o Swagger Editor.
- **Postman:** Archivo `ferregest_postman_collection.json` disponible en la raíz para ejecutar pruebas automáticas de regresión sobre todos los métodos HTTP.

---

## 👥 Equipo de Desarrollo (Team 6 - DWF901)

- **Cristian Bermúdez** (`BC161897@alumno.udb.edu.sv`) — *Integrador de Código, Arquitectura de Seguridad Spring Security, Módulo de Reportes, Rediseño UI/UX y Pruebas Unitarias.*
- **Equipo DWF901 — Universidad Don Bosco (Ciclo 2 - 2026)**
