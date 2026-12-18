# 📱 Práctica de Interfaces Móviles: PokéDex M3 (Android Studio)

![Android](https://img.shields.io/badge/Platform-Android-green.svg) ![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg) ![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg) ![Material3](https://img.shields.io/badge/Design-Material3%20%26%20Material%20You-orange.svg) ![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Repository-brightgreen.svg)

---

## 📌 Resumen del Proyecto

Este repositorio contiene la solución completa a la **Práctica de Interfaces Móviles**, consistente en el diseño, arquitectura, maquetado e implementación en **Android Studio** de una aplicación **PokéDex Móvil de Última Generación**, construida con **Jetpack Compose**, **Material 3 / Material You**, **Retrofit** y una arquitectura **Offline-First**.

---

## 🎯 Fases del Desarrollo

### 1️⃣ Fase de Investigación y Arquitectura

* **Patrón Arquitectónico**: MVVM (Model-View-ViewModel) + Repository Pattern (Fuente Única de Verdad).
* **Estrategia de Datos**: Offline-First / Cache-First con actualización reactiva mediante `StateFlow` y Corrutinas de Kotlin.
* **Stack Tecnológico**:
  * **Lenguaje**: Kotlin 2.2.10
  * **UI Toolkit**: Jetpack Compose + Material 3 + Material You (Dynamic Colors)
  * **Red**: Retrofit 2.11.0 + OkHttp Logging Interceptor
  * **Imágenes**: Coil Compose 2.7.0 (Carga asíncrona de sprites vectoriales e imágenes oficiales)
  * **Persistencia & Caché**: `SharedPreferences` + `Gson` (`PokemonCacheManager`) + Colección local precargada de respaldo.

#### Diagrama de Arquitectura (Mermaid)

```mermaid
graph TD
    A[PokeAPI Servidor REST] <-->|Retrofit / OkHttp| B[PokemonRepository]
    C[PokemonCacheManager Disk Cache] <-->|JSON / SharedPreferences| B
    B -->|Flow / StateFlow| D[PokemonViewModel]
    D -->|StateFlow / UI State| E[PokedexHomeScreen / Jetpack Compose UI]
    E -->|User Events| D
```

---

### 2️⃣ Bocetos (Sketches - Baja Fidelidad)

#### Vista Principal (Listado y Filtros)

```
+---------------------------------------------------+
|  [O] PokéDex M3                     [:::]  [<3]   |
+---------------------------------------------------+
|  [ Cloud Icon ] Servidor en Vivo / Offline        |
+---------------------------------------------------+
|  [Q] Buscar por nombre o #ID...                   |
+---------------------------------------------------+
|  [v] Filtrar Tipo (Spinner M3: Todos/Fuego/Agua)  |
+---------------------------------------------------+
|  (X) Todas  ( ) Kanto  ( ) Johto  ( ) Hoenn       |
+---------------------------------------------------+
|  40 Pokémon encontrados                           |
+-----------------------------------+---------------+
|  +-----------------------------+  | +-----------+ |
|  | #001                   [<3] |  | | #004 [<3] | |
|  |       (  Bulbasaur  )       |  | | (Charmander)| |
|  |    [Planta]  [Veneno]       |  | |  [Fuego]  | |
|  +-----------------------------+  | +-----------+ |
+-----------------------------------+---------------+
```

#### Vista de Detalle (Modal Dialog / Bottom Sheet)

```
+---------------------------------------------------+
|  #001                             [<3]  [ X ]     |
|              (  BULBASAUR ARTWORK  )              |
|                    Bulbasaur                      |
|                [Planta]  [Veneno]                 |
|  +---------------------------------------------+  |
|  |  Peso: 6.9 kg | Altura: 0.7 m | Región: Kanto|  |
|  +---------------------------------------------+  |
|  Estadísticas Base:                               |
|  HP        [45 ] [===============>           ]    |
|  Ataque    [49 ] [================>          ]    |
|  Defensa   [49 ] [================>          ]    |
|  Velocidad [45 ] [===============>           ]    |
+---------------------------------------------------+
```

---

### 3️⃣ Esquemas Estructurales (Wireframes)

* **TopAppBar**: Título centrado con ícono distintivo PokéBall M3, botón selector de vista (Cuadrícula/Lista) y conmutador de favoritos.
* **Header de Estado de Caché**: Tarjeta con elevación tonal que despliega el estado de conectividad (Servidor vs Caché Local) y hora exacta de sincronización.
* **Barra de Búsqueda Reactiva**: `OutlinedTextField` con bordes redondeados (16.dp), ícono de lupa y botón para limpiar texto.
* **Spinner M3 de Tipos**: `ExposedDropdownMenuBox` con indicador de color por elemento.
* **Fila de Chips de Regiones**: `LazyRow` con `FilterChip` seleccionables.
* **Cuadrícula Adaptable**: `LazyVerticalGrid` de 2 columnas o `LazyColumn` según preferencia del usuario.

---

### 4️⃣ Maquetado Visual (Mockups)

* **Paleta de Colores Material 3 / Material You**:
  * Fuego: `#FFFF5722`
  * Agua: `#FF2196F3`
  * Planta: `#FF4CAF50`
  * Eléctrico: `#FFFFEB3B`
  * Psíquico: `#FFE91E63`
  * Veneno: `#FF9C27B0`
* **Tipografía**: Material Theme Typography (HeadlineMedium, TitleLarge, LabelMedium).
* **Formas y Elevación**: Corner Radius 16.dp a 24.dp, Tonal Elevation 2.dp - 6.dp.

---

## 🚀 3 Propuestas de Mejora Implementadas

### 💡 Mejora 1: Interfaz de Usuario Moderna con Material 3 y Material You

* **Implementación**:
  * Cambio dinámico de diseño entre **Cuadrícula (Grid 2 columnas)** y **Lista Detallada** mediante un botón en la barra superior.
  * Insignias de tipo (`PokemonTypeBadge`) con esquemas de color personalizados para cada elemento (Fuego, Agua, Planta, Eléctrico, etc.).
  * Diálogo modal de detalle con **barras de estadísticas animadas** (`LinearProgressIndicator` con animación de progreso progresivo de 0 a valor real).
  * Integración total con tokens Material 3 (TopAppBar, Surface, Cards, Scaffolds).

### 💡 Mejora 2: Filtrado Avanzado de Búsquedas y Llenado Dinámico del Spinner

* **Implementación**:
  * **Spinner M3 (`ExposedDropdownMenuBox`) poblado dinámicamente**: Extrae automáticamente los tipos de Pokémon existentes en el dataset cargado sin codificar opciones fijas a mano.
  * Búsqueda en tiempo real por **Nombre o Número de PokéDex (#ID)**.
  * Chips de filtro por **Región / Generación** (Kanto Gen 1, Johto Gen 2, Hoenn Gen 3, etc.).
  * Filtro exclusivo de **Pokémon Favoritos**.
  * Botón de "Limpiar Filtros" cuando no hay coincidencias o para restablecer la vista rápida.

### 💡 Mejora 3: Estrategia de Caché Local Offline-First y Sincronización Servidor-Cliente

* **Implementación**:
  * **Persistencia Local (`PokemonCacheManager`)**: Guarda en memoria interna los datos traídos de PokéAPI junto a la fecha y hora de última sincronización.
  * **Soporte Offline 100%**: Si el usuario no tiene conexión a internet o el servidor falla, la app carga inmediatamente los datos guardados en caché o un catálogo offline integrado.
  * **Botón de Recarga / Sincronización Manual**: Permite refrescar los datos desde el servidor bajo demanda e invalidar la caché antigua.
  * **Banner Indicador de Fuente**: Notifica en pantalla si la información proviene de "Servidor en Vivo" o de "Caché Local Offline".
  * **Persistencia de Favoritos**: Marca y guarda Pokémon favoritos localmente en el dispositivo.

---

## 📸 Capturas de Pantalla (Implementación)

| Carga Inicial (Sincronizando) | Vista Principal (Cuadrícula M3) |
| :---: | :---: |
| <img src="https://github.com/Sebastian1123/PokeDex/blob/main/imagenes/Captura%20de%20pantalla%202026-12-18%20010911.png?raw=true" width="260" alt="Carga Inicial"> | <img src="https://github.com/Sebastian1123/PokeDex/blob/main/imagenes/Captura%20de%20pantalla%202026-12-18%20010932.png?raw=true" width="260" alt="Vista Principal"> |

| Ficha de Detalle y Estadísticas Base | Búsqueda en Tiempo Real y Limpiar Filtros |
| :---: | :---: |
| <img src="https://github.com/Sebastian1123/PokeDex/blob/main/imagenes/Captura%20de%20pantalla%202026-12-18%20010942.png?raw=true" width="260" alt="Ficha de Detalle"> | <img src="https://github.com/Sebastian1123/PokeDex/blob/main/imagenes/Captura%20de%20pantalla%202026-12-18%20011023.png?raw=true" width="260" alt="Búsqueda Filtrada"> |

---

## 📂 Estructura del Código Fuente

```text
com.example.a3ra/
├── MainActivity.kt                       # Entrypoint con _3RATheme y ViewModel scope
├── data/
│   ├── local/
│   │   └── PokemonCacheManager.kt        # Gestión de caché local SharedPreferences/JSON y timestamps
│   ├── model/
│   │   └── PokemonModels.kt              # Entidades del dominio, enums de tipo/región y DTOs de Retrofit
│   ├── remote/
│   │   └── PokeApiService.kt             # Cliente Retrofit e interfaz REST para PokéAPI
│   └── repository/
│       └── PokemonRepository.kt          # Repositorio (Offline-First, sincronización y favoritos)
├── ui/
│   ├── components/
│   │   └── PokedexComponents.kt          # Cards M3, Badges de Tipo, Spinner M3, StatBars y Dialog Detalle
│   ├── screens/
│   │   └── PokedexHomeScreen.kt          # Pantalla principal (Stateless PokedexContent + PokedexHomeScreen)
│   ├── theme/
│   │   ├── Color.kt                      # Paleta de colores Material 3
│   │   ├── Theme.kt                      # Tema Material 3 / Material You
│   │   └── Type.kt                       # Tipografía
│   └── viewmodel/
│       └── PokemonViewModel.kt           # StateFlow, lógica de búsqueda, filtrado y UI State
```

---

## 📋 Instrucciones para Entrega y Registro

1. **Subir a GitHub**:
   * Subir el código fuente completo a un repositorio **público** de GitHub.
2. **Entregar Documentación**:
   * Este archivo `README.md` incluye toda la investigación, arquitectura, bocetos, wireframes, mockups y las 3 propuestas de mejora.
3. **Registro en Google Sheets**:
   * Dejar el registro del enlace del repositorio público en el archivo de Google Sheets en la pestaña correspondiente a su grupo.

---

*Desarrollado como Proyecto Individual para la Práctica de Interfaces Móviles.*
