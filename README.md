# Biblioteca Design Patterns

## 🏛️ Sistema de Gestión de Biblioteca con Patrones de Diseño

Una aplicación completa en **Java 21** con **Spring Boot** que implementa un sistema de gestión de biblioteca, demostrando **8 patrones de diseño fundamentales** en un contexto real y práctico.

## 🎯 Características Principales

- ✅ **8 Patrones de Diseño** implementados y integrados
- ✅ **Java 21** con características modernas
- ✅ **Spring Boot 3.2.0** con arquitectura MVC
- ✅ **Base de datos H2** en memoria
- ✅ **API REST** completa y documentada
- ✅ **Principios SOLID** y Clean Code
- ✅ **Demostración automática** al iniciar
- ✅ **Interfaz web** con documentación interactiva

## 🚀 Tecnologías Utilizadas

```
Java 21               - Lenguaje principal
Spring Boot 3.2.0     - Framework de aplicación
Spring Data JPA       - Persistencia de datos
H2 Database           - Base de datos en memoria
Maven                 - Gestión de dependencias
Spring Validation     - Validación de datos
SLF4J                 - Sistema de logging
```

## 🎨 Patrones de Diseño Implementados

### 1. **Singleton** 🔒
- **Clase:** `DatabaseConnection`
- **Propósito:** Garantiza una única instancia de conexión a la base de datos
- **Uso:** Gestión centralizada de recursos de base de datos

### 2. **Factory Method** 🏭
- **Clases:** `FiccionFactory`, `NoFiccionFactory`
- **Propósito:** Crea diferentes tipos de libros sin especificar clases exactas
- **Uso:** Creación polimórfica de libros según el tipo

### 3. **Abstract Factory** 🏗️
- **Clases:** `LibroFisicoFactory`, `LibroDigitalFactory`
- **Propósito:** Crea familias de objetos relacionados
- **Uso:** Generación de libros físicos vs digitales con características específicas

### 4. **Builder** 🔧
- **Clase:** `LibroBuilder`
- **Propósito:** Construye objetos complejos paso a paso
- **Uso:** Creación flexible de libros con múltiples configuraciones

### 5. **Strategy** 🎯
- **Clases:** `SearchContext`, `TitleSearchStrategy`, `AuthorSearchStrategy`
- **Propósito:** Define algoritmos intercambiables
- **Uso:** Diferentes estrategias de búsqueda (título, autor, descripción)

### 6. **Observer** 👁️
- **Clases:** `BookSubject`, `PrestamoObserver`, `InventoryObserver`
- **Propósito:** Notifica cambios automáticamente
- **Uso:** Notificaciones cuando se prestan/devuelven libros

### 7. **Decorator** 🎨
- **Clases:** `PrestamoDecorator`, `ReservationDecorator`
- **Propósito:** Añade funcionalidades dinámicamente
- **Uso:** Agrega capacidades de préstamo a libros existentes

### 8. **Chain of Responsibility** ⛓️
- **Clases:** `ValidationChain`, `TitleValidator`, `AuthorValidator`
- **Propósito:** Procesa solicitudes a través de una cadena
- **Uso:** Validación secuencial de datos de libros

### 9. **Adapter** 🔌 *(Bonus)*
- **Clase:** `LegacyLibroAdapter`
- **Propósito:** Permite integración con sistemas legacy
- **Uso:** Adaptación de libros de sistemas antiguos

## 🏗️ Arquitectura del Proyecto

```
src/main/java/com/bp/biblioteca/
├── adapter/          # Patrón Adapter
├── builder/          # Patrón Builder
├── chain/           # Chain of Responsibility
├── config/          # Configuración Spring
├── controller/      # REST Controllers
├── decorator/       # Patrón Decorator
├── demo/           # Demostración automática
├── exception/      # Manejo de excepciones
├── factory/        # Factory Patterns
│   ├── abstractfactory/
│   └── method/
├── model/          # Entidades del dominio
│   ├── enums/
│   └── interfaces/
├── observer/       # Patrón Observer
├── repository/     # Acceso a datos
├── service/        # Lógica de negocio
├── singleton/      # Patrón Singleton
└── strategy/       # Patrón Strategy
    └── search/
```

## 🚀 Instalación y Ejecución

### Prerrequisitos
- Java 21 o superior
- Maven 3.8+

### Pasos para ejecutar

1. **Clonar el repositorio**
   ```bash
   git clone <repository-url>
   cd DesignPatterns
   ```

2. **Compilar el proyecto**
   ```bash
   mvn clean compile
   ```

3. **Ejecutar la aplicación**
   ```bash
   mvn spring-boot:run
   ```

4. **Acceder a la aplicación**
   - **Aplicación principal:** http://localhost:8080/biblioteca
   - **H2 Console:** http://localhost:8080/biblioteca/h2-console
   - **API REST:** http://localhost:8080/biblioteca/libros

### Configuración de H2 Database Console
```
JDBC URL: jdbc:h2:mem:biblioteca
User Name: sa
Password: (dejar vacío)
```

## 📚 API REST Endpoints

### Gestión de Libros

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/biblioteca/libros` | Obtener todos los libros |
| `POST` | `/biblioteca/libros` | Crear un nuevo libro |
| `GET` | `/biblioteca/libros/buscar?query={term}&strategy={type}` | Buscar libros |
| `POST` | `/biblioteca/libros/{id}/prestar` | Prestar un libro |
| `POST` | `/biblioteca/libros/{id}/devolver` | Devolver un libro |
| `GET` | `/biblioteca/estadisticas` | Obtener estadísticas |

### Ejemplos de Uso

#### Crear un libro
```bash
curl -X POST http://localhost:8080/biblioteca/libros \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "1984",
    "autor": "George Orwell",
    "tipo": "FICCION",
    "formato": "FISICO",
    "descripcion": "Novela distópica clásica"
  }'
```

#### Buscar libros por título
```bash
curl "http://localhost:8080/biblioteca/libros/buscar?query=1984&strategy=titulo"
```

#### Prestar un libro
```bash
curl -X POST http://localhost:8080/biblioteca/libros/1/prestar \
  -H "Content-Type: application/json" \
  -d '{
    "usuario": "Juan Pérez",
    "diasPrestamo": 14
  }'
```

## 🎯 Principios de Diseño Aplicados

### SOLID Principles
- **SRP:** Cada clase tiene una responsabilidad única
- **OCP:** Extensible sin modificar código existente
- **LSP:** Los subtipos son intercambiables
- **ISP:** Interfaces específicas y cohesivas
- **DIP:** Dependencias hacia abstracciones

### Clean Code
- Nombres descriptivos y significativos
- Métodos pequeños y enfocados
- Comentarios explicativos apropiados
- Manejo consistente de errores
- Arquitectura limpia y mantenible

## 🎭 Demostración Automática

Al iniciar la aplicación, se ejecuta automáticamente una demostración completa que:

1. Muestra cada patrón de diseño en acción
2. Demuestra la integración entre patrones
3. Crea datos de ejemplo
4. Ejecuta operaciones representativas
5. Muestra logs detallados del proceso

Observa la consola para ver la demostración paso a paso.

## 🧪 Ejemplos de Uso de Patrones

### Singleton Pattern
```java
// Obtener la única instancia de conexión
DatabaseConnection connection = DatabaseConnection.getInstance();
String info = connection.getConnectionInfo();
```

### Factory Method Pattern
```java
// Crear libro usando Factory Method
LibroFactory factory = new FiccionFactory();
Libro libro = factory.createLibro("1984", "Orwell", FormatoLibro.FISICO);
```

### Builder Pattern
```java
// Construir libro complejo con Builder
Libro libro = LibroBuilder.builder()
    .titulo("Don Quijote")
    .autor("Cervantes")
    .ficcion(FormatoLibro.FISICO)
    .descripcion("Obra clásica española")
    .isbn("978-84-376-0494-7")
    .build();
```

### Strategy Pattern
```java
// Buscar usando diferentes estrategias
SearchContext context = new SearchContext();
List<Libro> results = context.search("Orwell", libros, "autor");
```

### Observer Pattern
```java
// Los observers se notifican automáticamente
bibliotecaService.prestarLibro(libroId, "usuario", 30);
// PrestamoObserver e InventoryObserver reciben notificaciones
```

### Decorator Pattern
```java
// Decorar libro con funcionalidad de préstamo
PrestamoDecorator decoratedBook = new PrestamoDecorator(libro);
decoratedBook.prestar("Juan Pérez", 14);
```

## 📊 Funcionalidades del Sistema

### Gestión de Libros
- ✅ Agregar libros con validación completa
- ✅ Buscar libros por título, autor o descripción
- ✅ Listar todos los libros disponibles
- ✅ Categorización por tipo (ficción/no ficción)
- ✅ Soporte para formatos físico y digital

### Sistema de Préstamos
- ✅ Prestar libros a usuarios
- ✅ Devolver libros prestados
- ✅ Seguimiento de fechas de préstamo
- ✅ Notificaciones automáticas de cambios de estado
- ✅ Validación de disponibilidad

### Monitoreo y Estadísticas
- ✅ Estadísticas de inventario en tiempo real
- ✅ Seguimiento de actividad de préstamos
- ✅ Reportes de uso del sistema
- ✅ Observadores para diferentes métricas

## 🔧 Configuración y Personalización

### Archivo de Propiedades
```properties
# Configuración de la aplicación
spring.application.name=biblioteca-design-patterns

# Base de datos H2
spring.datasource.url=jdbc:h2:mem:biblioteca
spring.h2.console.enabled=true

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true

# Servidor
server.port=8080
server.servlet.context-path=/biblioteca
```

### Logging
El sistema incluye logging detallado que muestra:
- Creación de objetos con patrones de diseño
- Ejecución de estrategias de búsqueda
- Notificaciones del patrón Observer
- Validaciones de la cadena de responsabilidad
- Operaciones de base de datos

## 🎓 Valor Educativo

Este proyecto está diseñado como una herramienta de aprendizaje que demuestra:

1. **Implementación práctica** de patrones de diseño
2. **Integración efectiva** entre diferentes patrones
3. **Aplicación de principios SOLID** en código real
4. **Arquitectura limpia** y mantenible
5. **Uso moderno de Java y Spring Boot**

Cada patrón se implementa de manera funcional y práctica, no como ejemplos teóricos, mostrando su valor real en aplicaciones de producción.

## 🤝 Contribución

Este proyecto está abierto a mejoras y extensiones. Algunas ideas para contribuir:

- Agregar más estrategias de búsqueda
- Implementar nuevos decoradores
- Extender la cadena de validación
- Agregar más observadores
- Mejorar la interfaz web
- Agregar pruebas unitarias

## 📝 Licencia

Este proyecto es de código abierto y está disponible bajo la licencia MIT.

## 🙏 Agradecimientos

Proyecto desarrollado como demostración educativa de patrones de diseño aplicados en un contexto real usando tecnologías modernas de Java y Spring Boot.

---

**¡Explora, aprende y disfruta descubriendo cómo los patrones de diseño pueden mejorar tu código!** 🚀