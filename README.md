# PokeDex
# 📱 PokéDex M3 — Spinner con Material Design 3 y Material You (Android / Java)

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white) ![Language](https://img.shields.io/badge/Language-Java-ED8B00?logo=openjdk&logoColor=white) ![UI](https://img.shields.io/badge/UI-Material%20Design%203%20%7C%20Material%20You-6750A4?logo=materialdesign&logoColor=white) ![Status](https://img.shields.io/badge/Sync-Offline--First%20%7C%20Live-006699)

Aplicación móvil desarrollada en **Java para Android** que implementa el componente `Spinner` con estilo **Material Design 3** (*Exposed Dropdown Menu*) y **Material You**, ofreciendo un catálogo interactivo de Pokémon con filtrado por tipo, regiones, búsqueda en tiempo real, favoritos y ficha detallada con estadísticas base.

---

## 📋 Datos Académicos

| Campo | Detalle |
| :--- | :--- |
| **Asignatura** | Diseño y Desarrollo de Interfaces Móviles |
| **Carrera** | Ingeniería en Sistemas Computacionales |
| **Institución** | Tecnológico de Estudios Superiores de Coacalco (TESOEM) |
| **Estudiante** | `[Tu Nombre Completo]` |
| **Grupo** | `[Tu Grupo]` |
| **Docente** | M. en S.C.D. Gustavo Moisés Romero González |

---

## 📖 Introducción

### Componente `Spinner` en Material Design 3

En Android, el `Spinner` permite seleccionar una opción dentro de un conjunto amplio manteniendo una interfaz limpia. Bajo **Material Design 3**, este componente adopta la estética de un *Exposed Dropdown Menu* (`Filtrar Tipo (Spinner M3)`), con bordes redondeados, ícono indicador de filtro, etiqueta flotante y adaptación automática a la paleta de **Material You**.

---

## ✨ Funcionalidades y Mejoras Implementadas

### 1. Interfaz Moderna con Material Design 3 y Material You

* **Barra superior interactiva:** Incluye el título **PokéDex M3**, botón para alternar la vista de cuadrícula y acceso directo a la sección de **Favoritos** (`♡`).
* **Tarjetas en cuadrícula con chips de tipo:** Cada Pokémon se presenta en una tarjeta con su número (`#001`), ilustración, botón de favorito y etiquetas de tipo elemental (*Grass*, *Poison*, *Fire*, *Flying*, etc.).
* **Ficha flotante detallada:** Al seleccionar un Pokémon se despliega una tarjeta modal con botón explícito de cierre (`✕`), botón de favorito, **Peso**, **Altura**, **Región** y barras visuales de **Estadísticas Base** (*HP, Ataque, Defensa, At. Esp., Def. Esp. y Velocidad*).

### 2. Filtrado Combinado: Spinner M3, Regiones y Buscador

* **Spinner M3 de Tipos (`Filtrar Tipo (Spinner M3)`):** Permite filtrar el catálogo por tipo elemental o mostrar `Todos`.
* **Chips de Regiones:** Barra horizontal deslizable para segmentar por generación (*Todas las Regiones*, *Kanto (Gen 1)*, *Johto (Gen 2)*, etc.).
* **Búsqueda en tiempo real y limpieza rápida:** Campo de búsqueda por **nombre o `#ID`** (por ejemplo, `"char"` mostrando *Charmander*, *Charmeleon* y *Charizard*), acompañado de un contador reactivo (`"3 Pokémon encontrados"`) y el botón **`Limpiar Filtros`**.

### 3. Sincronización y Estado de Conexión

* **Banner de estado en vivo:** Muestra el estado `"Servidor en Vivo (Sincronizado)"` junto con la fecha y hora exacta de la última actualización (`Última act: DD/MM/AAAA HH:MM:SS`).
* **Actualización bajo demanda:** Botón de recarga (`↻`) integrado en el banner para sincronizar nuevamente los datos y mostrar el estado de carga (`"Cargando Pokédex..."`).

---

## 🎨 Proceso de Diseño (UI/UX)

| Sketch Inicial | Wireframe (Baja Fidelidad) | Mockup (Alta Fidelidad) |
| :---: | :---: | :---: |
| ![Sketch Conceptual de la Interfaz](docs/imagenes/sketch_pokedex.jpg) | ![Wireframe Estructural](docs/imagenes/wireframe_pokedex.jpg) | ![Mockup de Alta Fidelidad](docs/imagenes/mockup_pokedex.jpg) |

---

## 📸 Capturas de la Aplicación (Emulador)

### A. Pantalla de Carga y Catálogo Principal

Estado inicial de sincronización y vista principal en cuadrícula mostrando los 151 Pokémon cargados con el `Spinner M3` de tipos y chips de regiones:

| Estado de Carga Inicial | Catálogo Principal (PokéDex M3) |
| :---: | :---: |
| ![Pantalla de Carga](docs/imagenes/captura_carga.png) | ![Catálogo Principal](docs/imagenes/captura_principal.png) |

### B. Ficha Detallada y Búsqueda en Tiempo Real

Tarjeta modal de `#001 Bulbasaur` con peso, altura, región y estadísticas base, junto con el filtrado en tiempo real por nombre (`"char"`) y la opción de limpiar filtros:

| Ficha Detallada con Estadísticas | Búsqueda y Limpieza de Filtros |
| :---: | :---: |
| ![Ficha Detallada Bulbasaur](docs/imagenes/captura_detalle.png) | ![Búsqueda en Tiempo Real](docs/imagenes/captura_busqueda.png) |

---

## 🏗️ Estructura del Proyecto

| Clase | Responsabilidad |
| :--- | :--- |
| `MainActivity.java` | Controlador principal de la UI. Gestiona el `Spinner M3`, chips de regiones, búsqueda en tiempo real, favoritos y la tarjeta modal de detalle. |
| `PokedexCache.java` | Gestor de persistencia local en `getCacheDir()` para almacenar el catálogo y los registros consultados. |
| `WikiDexCliente.java` | Cliente HTTP asíncrono encargado de la sincronización de datos. |
| `PokemonSpinnerAdapter.java` | Adaptador personalizado para los elementos del `Spinner` con estilo Material 3. |
| `Pokemon.java` / `DetallePokemon.java` | Modelos de datos que encapsulan la información básica, tipos y estadísticas base de cada Pokémon. |
