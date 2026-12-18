# PokeDex
# 📱 Pokédex Android — Spinner con Material Design 3, Material You y WikiDex

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white) ![Language](https://img.shields.io/badge/Language-Java-ED8B00?logo=openjdk&logoColor=white) ![UI](https://img.shields.io/badge/UI-Material%20Design%203%20%7C%20Material%20You-6750A4?logo=materialdesign&logoColor=white) ![API](https://img.shields.io/badge/Data-WikiDex%20MediaWiki%20API-006699)

Aplicación móvil desarrollada en **Java para Android** que implementa el componente `Spinner` bajo los lineamientos de **Material Design 3** y **Material You**, consumiendo datos reales de los **1,025 Pokémon** directamente desde la API de **WikiDex** con arquitectura *Offline-First*.

---

## 📋 Datos Académicos

| Campo | Detalle |
| :--- | :--- |
| **Asignatura** | Diseño y Desarrollo de Interfaces Móviles |
| **Carrera** | Ingeniería en Sistemas Computacionales |
| **Institución** | Tecnológico de Estudios Superiores de Coacalco (TESOEM) |
| **Estudiante** | `Flores Cruz Juan Sebastian` |
| **Grupo** | `7S1` |
| **Docente** | M. en S.C.D. Gustavo Moisés Romero González |

---

## 📖 Introducción y Fuente de Datos

### Componente `Spinner` en Material Design 3

En Android, el `Spinner` permite seleccionar un valor dentro de un conjunto amplio manteniendo una interfaz limpia. En reposo muestra únicamente la opción activa y, al pulsarlo, despliega un menú flotante con el resto de alternativas. Con **Material Design 3**, adopta el estilo de *Exposed Dropdown Menu* con bordes redondeados, elevación controlada y adaptación automática a la paleta dinámica de **Material You**.

### Integración con WikiDex (MediaWiki API)

A diferencia de implementaciones convencionales con PokéAPI, esta app consume directamente `https://www.wikidex.net/api.php`:

* **Catálogo completo:** Consulta la categoría *"Pokémon"* dividida en 10 bloques generacionales en formato wikitexto y extrae el número nacional, nombre oficial y tipos elementales de los **1,025 Pokémon**.
* **Fichas detalladas:** Al seleccionar un ejemplar, solicita su descripción introductoria (*TextExtracts*) y su ilustración oficial (*PageImages*).

---

## ✨ Mejoras Implementadas

### 1. Interfaz Avanzada con Material Design 3 y Material You

* **Chips de tipo dinámicos:** Se utiliza un `ChipGroup` de Material 3 coloreado en tiempo de ejecución mediante roles semánticos (`colorPrimaryContainer`, `colorSecondaryContainer`, `colorTertiaryContainer`, `colorErrorContainer` y sus contrastes `colorOn*`) con `MaterialColors`. Esto asegura compatibilidad automática con **Modo Claro, Modo Oscuro y Material You**.
* **Cierre explícito en ficha flotante:** Se añadió un botón dedicado (`botonCerrarFicha`) dentro del `PopupWindow`, complementando el cierre al tocar fuera de la tarjeta.
* **Indicador reactivo de resultados:** La `MaterialToolbar` muestra en tiempo real el total de Pokémon filtrados (ej. *"151 Pokémon mostrados"*, *"1025 Pokémon en la Pokédex"*).

### 2. Filtrado por Generación y Búsqueda Cruzada

* **Selector de generaciones (`spinnerGeneracion`):** Permite segmentar la Pokédex Nacional en 10 opciones, desde *Todas las generaciones (1–1025)* hasta cada región individual (*1.ª Gen · Kanto* hasta *9.ª Gen · Paldea*).
* **Filtrado bidireccional en tiempo real:** Al cambiar la generación se actualiza el `PokemonSpinnerAdapter` mediante `notifyDataSetChanged()`. El buscador filtra únicamente dentro de la generación activa por nombre parcial o número nacional exacto.

### 3. Arquitectura *Offline-First* y Sincronización Manual

* **Persistencia local (`pokedex_cache.json`):** Serializa los 1,025 Pokémon en `getCacheDir()` junto con la fecha y hora de la última actualización.
* **Arranque sin conexión:** Al iniciar, la app lee directamente desde caché local sin consumir red, mostrando el estado `"Cargado desde caché local (1025 Pokémon) · Última act: DD/MM/AAAA HH:MM"`.
* **Caché de fichas visitadas:** Las descripciones e imágenes consultadas se almacenan en `getCacheDir()/fichas/` para reabrirlas sin Internet.
* **Actualización bajo demanda:** Un botón (`↻`) en la `MaterialToolbar` permite forzar una descarga fresca desde WikiDex.

---

## 📸 Capturas de Implementación (Emulador)

### Tema Claro, Modo Oscuro y Paleta Dinámica (Material You)

| Modo Claro (Material You) | Modo Oscuro (Paleta Alternativa) |
| :---: | :---: |
| ![Pantalla Principal Modo Claro](docs/imagenes/Index_claro.png) | ![Pantalla Principal Modo Oscuro](docs/imagenes/index_oscuro_alt.png) |

### Ficha Flotante (`PopupWindow`) con Chips Semánticos M3

| Tipo Planta (Contenedor Verde) | Tipo Fuego (Contenedor Rojo) |
| :---: | :---: |
| ![Ficha Tipo Planta](docs/imagenes/Pokemon_card1.png) | ![Ficha Tipo Fuego](docs/imagenes/Pokemon_card2.png) |

### Funcionamiento *Offline-First* (Sin Conexión)

| Carga de Lista sin Conexión | Apertura de Ficha sin Conexión |
| :---: | :---: |
| ![Lista Offline](docs/imagenes/Carga_lista_sinconexion.png) | ![Ficha Offline](docs/imagenes/Carga_card_sinconexion.png) |

---

## 🏗️ Arquitectura de Clases

| Clase | Responsabilidad |
| :--- | :--- |
| `MainActivity.java` | Controlador principal de la UI. Gestiona ambos `Spinner`, la búsqueda combinada, la carga de red/caché y la ficha flotante (`PopupWindow`). |
| `PokedexCache.java` | Gestor de persistencia en `getCacheDir()`. Serializa los 1,025 Pokémon en JSON y almacena fichas e imágenes consultadas. |
| `WikiDexCliente.java` | Cliente HTTP asíncrono para consumir la API de MediaWiki de WikiDex. |
| `PokemonSpinnerAdapter.java` | Adaptador personalizado que renderiza cada ítem del `Spinner` con formato `#0000 Nombre` y estilo Material 3. |
| `Pokemon.java` / `DetallePokemon.java` | Modelos de datos para representar las entidades Pokémon y sus fichas descriptivas. |
