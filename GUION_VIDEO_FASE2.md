# Guion de Grabación: Explicación Técnica - Fase 2 (JSF y CDI)
**Proyecto:** FerreGest  
**Materia:** Desarrollo Web con Frameworks (DWF)  
**Expositor:** Cristian Bermúdez  
**Rol:** Integrante - Team 6  
**Duración aproximada:** 4:30 a 5:30 minutos  

---

## 📋 Preparación previa a la grabación

### 1. Orden de pestañas sugerido en el editor:
Tener abiertas las pestañas en este orden para navegar fluidamente de izquierda a derecha:
1. `pom.xml`
2. `src/main/webapp/WEB-INF/beans.xml`
3. `src/main/webapp/WEB-INF/web.xml`
4. `src/main/java/com/ferregest/bean/CategoriaBean.java`
5. `src/main/java/com/ferregest/bean/ProductoBean.java`
6. `src/main/java/com/ferregest/validator/PrecioValidator.java`
7. `src/main/java/com/ferregest/validator/StockValidator.java`
8. `src/main/java/com/ferregest/converter/CategoriaConverter.java`
9. `src/main/webapp/test.xhtml`

### 2. Configuración del editor:
- Tamaño de fuente cómodo (120% a 130% de zoom) para que el código y anotaciones sean legibles en el video.

---

## 🎬 Guion Paso a Paso

---

### Acto 1: Introducción y Contexto
- **Tiempo estimado:** `0:00 - 0:45`
- **En pantalla:** Pantalla general del proyecto o vista de la estructura de paquetes en el IDE.
- **Acción:** Hablar de frente a la cámara o con el IDE de fondo.

> *"Hola a todos, mi nombre es Cristian Bermúdez, integrante del equipo 6 en la materia de Desarrollo Web con Frameworks.*
> 
> *En este video les voy a presentar en detalle la arquitectura y los componentes técnicos que implementé para la **Fase 2** de nuestro proyecto **FerreGest**.*
> 
> *En esta etapa, el objetivo fundamental fue realizar la transición desde el modelo tradicional de Servlets y JSP hacia el framework de componentes **JavaServer Faces (JSF)** con inyección de dependencias mediante **CDI**, asegurando una arquitectura robusta, modular y con una clara separación de responsabilidades."*

---

### Acto 2: Configuración del Contenedor (Weld + CDI en Tomcat)
- **Tiempo estimado:** `0:45 - 1:45`
- **En pantalla:** Abrir `pom.xml`, luego pasar a `beans.xml` y `web.xml`.
- **Acción:** Resaltar con el cursor la dependencia de `weld-servlet` y el listener en `web.xml`.

> *"Para comenzar, debemos considerar el entorno de despliegue. Como estamos utilizando **Apache Tomcat**, que es un contenedor de servlets estándar y no un servidor de aplicaciones Java EE completo, carece de soporte nativo para CDI.*
> 
> *Para habilitarlo:*
> 1. *En el **`pom.xml`**, integramos la dependencia de **Weld Servlet**. Con esto dotamos a Tomcat de un motor CDI completo que nos permite emplear anotaciones como `@Named` y gestionar alcances como `@ViewScoped`.*
> 2. *Creamos el archivo descriptor **`beans.xml`** en la carpeta `WEB-INF`, lo cual activa el escaneo automático y la inyección de dependencias.*
> 3. *En el **`web.xml`**, configuramos el **`FacesServlet`** mapeado al patrón `*.xhtml` para interceptar las peticiones JSF, y añadimos el listener `org.jboss.weld.environment.servlet.Listener` para sincronizar el ciclo de vida de Weld con el arranque del servidor."*

---

### Acto 3: Controladores JSF (Managed Beans)
- **Tiempo estimado:** `1:45 - 3:00`
- **En pantalla:** `CategoriaBean.java` y `ProductoBean.java`.
- **Acción:** Mostrar las anotaciones de clase `@Named` y `@ViewScoped`, el método `@PostConstruct` y las operaciones CRUD.

> *"Una vez listo el motor, pasamos a la capa de controladores con los Managed Beans: **`CategoriaBean`** y **`ProductoBean`**.*
> 
> *Ambos beans cuentan con dos anotaciones clave:*
> - *`@Named`: Permite que la vista XHTML interactúe directamente con sus propiedades y métodos a través de Expression Language.*
> - *`@ViewScoped`: Mantiene el estado del bean en memoria mientras el usuario interactúa con la misma vista, ideal para operaciones dinámicas y formularios interactivos sin sobrecargar la sesión HTTP global.*
> 
> *Dentro de la implementación:*
> - *Usamos un método con **`@PostConstruct`** para inicializar los DAOs y cargar la lista de registros en cuanto se crea la vista.*
> - *Implementamos los métodos del ciclo CRUD: `guardar()`, `editar()`, `eliminar()` y `limpiar()`.*
> - *Hacemos uso de **`FacesContext`** y **`FacesMessage`** para enviar retroalimentación inmediata al usuario sobre el resultado de cada operación."*

---

### Acto 4: Validadores Personalizados
- **Tiempo estimado:** `3:00 - 3:45`
- **En pantalla:** `PrecioValidator.java` y `StockValidator.java`.
- **Acción:** Resaltar `@FacesValidator` y el bloque `throw new ValidatorException(...)`.

> *"Para asegurar la integridad de los datos antes de que lleguen a la capa DAO o a la base de datos, construimos validadores personalizados integrados al ciclo de vida de JSF.*
> 
> - *Primero, **`PrecioValidator`**, registrado como `@FacesValidator("precioValidator")`. Este componente intercepta el valor enviado en el formulario y valida que el precio de venta sea un valor positivo estrictamente mayor que cero. Si el usuario ingresa un valor no válido o negativo, se dispara una `ValidatorException` mostrando un mensaje de error claro en el componente `<h:message>`.*
> - *Segundo, **`StockValidator`**, que garantiza que las existencias del inventario correspondan a números enteros iguales o mayores a cero, previniendo stocks negativos."*

---

### Acto 5: Convertidor de Entidades (`CategoriaConverter`)
- **Tiempo estimado:** `3:45 - 4:30`
- **En pantalla:** `CategoriaConverter.java`.
- **Acción:** Señalar los métodos `getAsObject()` y `getAsString()`.

> *"Otro reto fundamental en aplicaciones basadas en componentes es el enlace de entidades complejas en selectores como `<h:selectOneMenu>`.*
> 
> *Para resolver esto implementamos **`CategoriaConverter`**, anotado con `@FacesConverter(value = "categoriaConverter", forClass = Categoria.class)`.*
> 
> *Este convertidor cumple una función bidireccional:*
> - *En **`getAsString`**: Extrae el ID numérico del objeto `Categoria` para renderizar el valor del elemento `<option>` en el HTML final.*
> - *En **`getAsObject`**: Cuando el formulario se envía, recibe ese ID como texto, consulta el `CategoriaDAO` y reconstituye la instancia completa de `Categoria`.*
> 
> *De este modo, `ProductoBean` recibe directamente el objeto `Categoria` asociado, sin necesidad de parseos manuales en el controlador."*

---

### Acto 6: Validación en Vivo con `test.xhtml` y Cierre
- **Tiempo estimado:** `4:30 - 5:15`
- **En pantalla:** `test.xhtml` (código en el editor y/o vista renderizada en el navegador).
- **Acción:** Mostrar cómo se articulan los tags `<h:form>`, `<h:inputText>`, `<f:validator>` y `<h:selectOneMenu>`.

> *"Finalmente, para comprobar la integración de todos estos módulos, diseñé la vista **`test.xhtml`**.*
> 
> *En esta página validamos el ciclo completo de JSF:*
> 1. *La resolución correcta de los beans con CDI.*
> 2. *La intercepción y mensajes en vivo de los validadores de precio y stock.*
> 3. *La selección reactiva de categorías mediante el convertidor.*
> 
> *Con esta base técnica, logramos dejar la arquitectura de la Fase 2 completamente funcional, desacoplada y lista para soportar las vistas finales de FerreGest.*
> 
> *Muchas gracias por su atención."*

---

## 💡 Recomendaciones para la Exposición
- **Ritmo constante:** Respira entre cada acto y usa las transiciones de pestañas para marcar las pausas naturales.
- **Puntero activo:** Cuando menciones una anotación (`@Named`, `@FacesValidator`, `@ViewScoped`), señálala brevemente con el cursor del mouse.
- **Claridad técnica:** Los términos clave a pronunciar con claridad son: *Weld, CDI, Managed Beans, ViewScoped, ValidatorException, Converter y FacesServlet*.
