# Documentación del Proyecto LevelUp

## Descripción General
LevelUp es una plataforma de comercio electrónico diseñada para la venta de hardware y periféricos gaming de alta gama. El proyecto consta de un backend robusto en Spring Boot y un frontend moderno en React con TypeScript.

## Tecnologías Utilizadas

### Backend
*   **Framework**: Spring Boot
*   **Lenguaje**: Java
*   **Base de Datos**: PostgreSQL (configurado con JPA/Hibernate)
*   **Seguridad**: Spring Security con JWT (JSON Web Tokens) para autenticación y autorización.
*   **Build Tool**: Maven

### Frontend
*   **Framework**: React
*   **Lenguaje**: TypeScript
*   **Estilos**: CSS Modules / CSS Vanilla (Diseño responsivo y moderno)
*   **Estado**: Context API (UserContext, CartContext)
*   **HTTP Client**: Axios
*   **Build Tool**: Vite

---

## Arquitectura del Backend

### Controladores (Controllers)
*   `AuthController`: Maneja el registro y el inicio de sesión de usuarios, emitiendo tokens JWT.
*   `ProductController`: Gestiona las operaciones CRUD de productos. Protegido para que solo ADMINs puedan crear/editar/eliminar.
*   `CartController`: Gestiona el carrito de compras del usuario (agregar, eliminar items).
*   `UserController`: Maneja la información del perfil de usuario.

### Modelos (Entities)
*   `User`: Representa a los usuarios del sistema (Clientes y Administradores).
*   `Product`: Representa los artículos en venta. Incluye campos como `nombreproducto`, `precioproducto`, `categoria`, y `imagenUrl`.
*   `Cart` / `CartItem`: Representa los items seleccionados por el usuario para la compra.

### Seguridad
*   Implementación de `JwtAuthenticationFilter` para interceptar y validar peticiones.
*   Configuración de `SecurityFilterChain` para definir rutas públicas (`/auth/**`, `/api/products` (GET)) y privadas.
*   Roles: `USER` y `ADMIN`.

---

## Arquitectura del Frontend

### Páginas Principales
*   **Home**: Página de inicio con diseño "Premium Static" (Fondo oscuro, tipografía elegante, sin animaciones pesadas).
*   **Products**: Catálogo de productos con filtrado por categoría y búsqueda. Diseño en grilla de 2 columnas.
*   **Login / Register**: Formularios de autenticación con validación y manejo de errores.
*   **Cart**: Vista del carrito de compras con resumen de precios y control de cantidad.
*   **Community / Blog**: Secciones informativas y de comunidad (implementadas como placeholders funcionales).

### Componentes Clave
*   `ProductCard`: Tarjeta de presentación de producto. Muestra imagen, precio y botones de acción (Agregar al carrito / Editar si es admin).
    *   *Mejora reciente*: Diseño compacto, fondo negro, imágenes ajustadas (`object-fit: contain`).
*   `CartItem`: Elemento individual en la lista del carrito.
*   `Navbar`: Barra de navegación responsive con detección de estado de usuario (Login/Logout).
*   `ProductForm`: Formulario modal para crear o editar productos (Solo Admin).

### Gestión de Estado
*   `UserContext`: Almacena la información del usuario autenticado y su token.
*   `CartContext`: Gestiona el estado global del carrito (items, total) y sincroniza con el backend.

---

## Funcionalidades Implementadas

1.  **Autenticación y Seguridad**:
    *   Registro de nuevos usuarios.
    *   Login seguro con retorno de Token JWT.
    *   Persistencia de sesión en el frontend.

2.  **Gestión de Productos**:
    *   Listado completo de productos.
    *   Filtrado por categorías (Procesadores, Tarjetas Gráficas, Periféricos, etc.).
    *   Búsqueda por nombre.
    *   **Admin**: Crear, Editar y Eliminar productos.
    *   **Imágenes**: Soporte para URLs de imágenes. Se implementó un `DataInitializer` en el backend para asignar imágenes por defecto según la categoría si no existen.

3.  **Carrito de Compras**:
    *   Agregar productos desde el catálogo.
    *   Visualizar items en el carrito con sus imágenes.
    *   Ajustar cantidades o eliminar items.
    *   Cálculo automático del total.

4.  **Diseño y UI/UX**:
    *   **Home Page**: Evolución del diseño pasando por "Space", "Grid & Glow", "Aurora", hasta llegar al diseño final **"Static Premium"** (Minimalista, colores de marca, sin distracciones).
    *   **Estética**: Uso de paleta de colores oscura (`#000000`) con acentos en Azul Eléctrico (`#1E90FF`) y Verde Neón (`#39FF14`).
    *   **Tipografía**: Uso de fuentes `Orbitron` (títulos) y `Roboto` (cuerpo) para un look tech/gaming.

---

## Historial de Cambios Recientes
*   **Backend**: Agregado campo `imagenUrl` a la entidad `Product`. Creación de script de inicialización de datos.
*   **Frontend**:
    *   Rediseño total del Home (múltiples iteraciones).
    *   Ajuste de `ProductCard` para layout de 2 columnas y tamaño compacto.
    *   Integración de imágenes en tarjetas de producto y items del carrito.
    *   Corrección de estilos globales para unificar el fondo negro.
