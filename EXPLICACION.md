# Explicación Detallada - Proyecto Mapas y Navegación (Cajamarca)

Este proyecto ha sido diseñado siguiendo las mejores prácticas de desarrollo en Android con **Jetpack Compose**, organizando el código por pantallas y separando las responsabilidades.

---

## 1. Configuración del Entorno y Seguridad
### `libs.versions.toml` y `build.gradle.kts`
Se han configurado las dependencias esenciales para que el mapa funcione:
*   **maps-compose**: La librería oficial para integrar Google Maps en el paradigma declarativo de Compose.
*   **play-services-maps**: El motor central de Google Maps para Android.
*   **play-services-location**: Utilizada para acceder al GPS con alta precisión.

### `AndroidManifest.xml` (Permisos y API Key)
*   **Permisos de Ubicación**: Se añadieron `ACCESS_FINE_LOCATION` (GPS exacto) y `ACCESS_COARSE_LOCATION` (Ubicación por red). Sin estos, la función "Mi Ubicación" no funcionaría.
*   **API KEY**: Se registró la clave de API necesaria para autenticar la aplicación con los servidores de Google Maps y permitir la carga de los mapas.

---

## 2. Arquitectura y Organización de Pantallas
El proyecto se divide en la carpeta `ui/screens` para mantener la `MainActivity` limpia:

### A. Pantalla de Inicio (`HomeScreen.kt`)
Es la primera pantalla que ve el usuario. 
*   **Interfaz**: Utiliza un componente `Column` con `Arrangement.Center` y `Alignment.CenterHorizontally` para asegurar que los botones estén perfectamente centrados, independientemente del tamaño de la pantalla.
*   **Función**: Contiene dos botones que disparan eventos de navegación hacia el mapa, pasando la orden de qué ubicación mostrar.

### B. Pantalla del Mapa (`MapScreen.kt`)
Es el núcleo de la aplicación. Sus funciones principales son:
*   **Coordenadas fijas**: Se definieron las coordenadas exactas de la **Plaza de Armas de Cajamarca** (`-7.159, -78.517`).
*   **Gestión de Cámara (`cameraPositionState`)**: Controla qué parte del mundo se muestra. Se inicia mirando a Cajamarca con un nivel de zoom 15f (ideal para ver calles).
*   **Ubicación Real con Alta Precisión**: Se utiliza `getCurrentLocation` con `PRIORITY_HIGH_ACCURACY`. A diferencia de otros métodos, este fuerza al dispositivo a buscar la posición GPS exacta del usuario en ese instante.
*   **Gestión de Permisos**: Usa `rememberLauncherForActivityResult` para pedir permiso al usuario de forma segura y moderna.
*   **BackHandler (Botón Atrás)**: Detecta cuando el usuario presiona el botón de retroceso del celular para cerrar el mapa y regresar a la pantalla de botones (`HomeScreen`).

### C. El Marcador Rojo (Punto en el Mapa)
Para indicar la Plaza de Armas, se utilizó el componente `Marker` dentro del bloque de contenido de `GoogleMap`. Así es como funciona:
1.  **Componente `Marker`**: Es el encargado de dibujar el icono visual sobre el mapa. Por defecto, Google Maps utiliza el clásico pin de color rojo.
2.  **`state = rememberMarkerState(...)`**: Esta función es vital en Compose. Permite que el marcador "recuerde" su posición aunque la pantalla se gire o el mapa se mueva, evitando que el marcador desaparezca o se reinicie.
3.  **Coordenadas (`position`)**: Se le asigna el objeto `LatLng` con la latitud y longitud de la Plaza de Cajamarca.
4.  **Ventana de Información (`title` y `snippet`)**: Cuando el usuario toca el punto rojo, se despliega una pequeña etiqueta con el título "Plaza de Armas - Cajamarca" y una descripción breve, mejorando la experiencia del usuario.

### D. Actividad Principal (`MainActivity.kt`)
Actúa como el "Director de Orquesta":
*   **Estado de Navegación**: Utiliza una variable `currentScreen` para decidir si mostrar los botones o el mapa.
*   **Scaffold**: Maneja los márgenes del sistema (`Edge-to-Edge`) para que el contenido no se tape con la barra de estado o la de navegación.

---

## 3. Resumen de Flujo de Usuario
1.  **Inicio**: El usuario entra y ve dos botones centrados.
2.  **Opción Plaza**: Se abre el mapa y se muestra el marcador (punto rojo) en la Plaza de Cajamarca.
3.  **Opción Mi Ubicación**: El sistema verifica permisos. Si no los tiene, los pide. Si los tiene, detecta la posición GPS real en Cajamarca (o donde se encuentre el usuario) y centra el mapa ahí con un punto azul.
4.  **Regreso**: El usuario pulsa el botón físico de atrás y el sistema lo devuelve a la pantalla de los botones mediante el `BackHandler`.

---
*Nota: Este diseño garantiza que el código sea escalable, fácil de leer y cumpla con las políticas de privacidad de Android al gestionar los permisos correctamente.*
