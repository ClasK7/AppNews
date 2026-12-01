# AppNews — Noticias Institucionales UTEQ

Aplicación móvil Android en Kotlin para consultar **noticias**, **videos de YouTube** y **revistas** de la **Universidad Técnica Estatal de Quevedo (UTEQ)**, conectada a una base de datos en **Supabase** mediante PostgREST.

---

## Características principales

- **Tres secciones de contenido institucional:**
  - **Noticias:** consulta los últimos 10 registros ordenados por `fecha_publicacion` descendente, mostrando portada, categoría, titular y fecha.
  - **Videos:** consulta los últimos 10 registros de la tabla `videos_youtube` ordenados por `fecha_publicacion` descendente.
  - **Revistas:** consulta los últimos 10 registros ordenados por `anio` y `mes` descendente, con diseño de portada vertical.
- **Carga de imágenes optimizada:** renderizado de portadas remotas con **Glide**.
- **Apertura de enlaces:** acceso directo al contenido original (web, YouTube o revista) mediante `Intent(Intent.ACTION_VIEW)`.
- **Gestión segura de credenciales:** las claves de Supabase se inyectan en `BuildConfig` desde `local.properties`, archivo excluido del control de versiones en `.gitignore`.
- **Identidad visual UTEQ:** interfaz basada en la paleta institucional verde (`#15633C`, `#0D4A22`) y dorado (`#CA9E12`).

---

## Stack tecnológico

| Componente | Tecnología / Versión |
| --- | --- |
| Lenguaje | Kotlin (Java 11 target) |
| Android Gradle Plugin | `9.4.1` |
| Gradle Wrapper | `9.6.0` (Daemon JVM 25 vía Foojay) |
| SDK Android | `minSdk = 34` · `compileSdk = 37` · `targetSdk = 37` |
| UI | Android Views (XML), AppCompat `1.8.0`, Material Components `1.14.0`, ConstraintLayout `2.2.2` |
| Backend / Red | Supabase `postgrest-kt:2.1.3`, Ktor `ktor-client-android:2.3.8` |
| Serialización | `kotlinx-serialization-json:1.6.3` |
| Imágenes | Glide `4.16.0` |
| Pruebas | JUnit `4.13.2`, AndroidX JUnit `1.3.0`, Espresso `3.7.0` |

---

## Estructura del proyecto

```text
AppNews/
├── app/
│   ├── build.gradle.kts                     # Configuración del módulo, BuildConfig y dependencias
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml          # Permiso INTERNET y declaración de MainActivity
│       │   ├── java/com/example/appnews/
│       │   │   ├── MainActivity.kt          # Cliente Supabase, carga asíncrona y manejo de clics
│       │   │   ├── Adapters.kt              # NoticiaAdapter, VideoAdapter y RevistaAdapter
│       │   │   └── Models.kt                # Modelos @Serializable (Noticia, VideoYoutube, Revista)
│       │   ├── keepRules/
│       │   │   └── rules.keep               # Reglas R8 del proyecto
│       │   └── res/
│       │       ├── drawable/                # Fondos de tarjetas, encabezado, etiquetas y botones
│       │       ├── layout/                  # activity_main.xml, item_noticia.xml, item_revista.xml
│       │       ├── values/                  # app_colors.xml, colors.xml, strings.xml, themes.xml
│       │       └── values-night/            # themes.xml
│       ├── test/                            # Pruebas unitarias locales (JVM)
│       └── androidTest/                     # Pruebas instrumentadas (Espresso)
├── gradle/
│   ├── libs.versions.toml                   # Catálogo de versiones de Gradle
│   └── wrapper/                             # Configuración de Gradle Wrapper
├── build.gradle.kts
├── settings.gradle.kts
└── .gitignore
```

---

## Requisitos previos

- **Android Studio** reciente con soporte para AGP `9.4.1` y Android SDK 37.
- Dispositivo físico o emulador con **Android 14 (API 34) o superior**.
- Un proyecto activo en **Supabase** con las tablas configuradas y una clave pública (`anon`) con permisos de solo lectura.

---

## Configuración de Supabase

### 1. Credenciales locales (`local.properties`)

El archivo `local.properties` no se sube al repositorio. Crea o edita `local.properties` en la raíz del proyecto agregando tus credenciales de Supabase:

```properties
sdk.dir=RUTA_DE_TU_ANDROID_SDK
SUPABASE_URL=https://tu-proyecto.supabase.co
SUPABASE_KEY=tu_clave_anon_publica
```

`app/build.gradle.kts` lee `SUPABASE_URL` y `SUPABASE_KEY` y las expone en `BuildConfig.SUPABASE_URL` y `BuildConfig.SUPABASE_KEY`.

> **Seguridad:** usa únicamente la clave pública `anon` en el cliente Android y habilita políticas **Row Level Security (RLS)** de solo lectura (`SELECT`) en las tres tablas. Nunca incluyas claves `service_role` en la aplicación ni subas `local.properties` a GitHub.

### 2. Esquema esperado de tablas

La aplicación consulta tres tablas en Supabase con las siguientes columnas:

#### Tabla `noticias`
| Columna | Tipo esperado | Descripción |
| --- | --- | --- |
| `id` | `int` | Identificador único |
| `titulo` | `text` | Titular de la noticia |
| `categoria` | `text` | Etiqueta o categoría |
| `fecha_publicacion` | `text` / `date` | Fecha usada para ordenar descendentemente |
| `url` | `text` | Enlace al artículo completo |
| `imagen` | `text` | URL de la imagen de portada |

#### Tabla `videos_youtube`
| Columna | Tipo esperado | Descripción |
| --- | --- | --- |
| `id` | `int` | Identificador único |
| `titulo` | `text` | Título del video |
| `fecha_publicacion` | `text` / `date` | Fecha usada para ordenar descendentemente |
| `url` | `text` | Enlace del video en YouTube |
| `imagen` | `text` | URL de la miniatura/portada |

#### Tabla `revistas`
| Columna | Tipo esperado | Descripción |
| --- | --- | --- |
| `id` | `int` | Identificador único |
| `titulo` | `text` | Título de la edición |
| `anio` | `int` | Año de publicación (orden descendente) |
| `mes` | `int` | Mes de publicación (orden descendente) |
| `url` | `text` | Enlace a la revista |
| `imagen` | `text` | URL de la portada de la revista |

---

## Instalación y ejecución

1. **Clona el repositorio:**
   ```bash
   git clone https://github.com/ClasK7/AppNews.git
   cd AppNews
   ```

2. **Configura `local.properties`** en la raíz del proyecto con `SUPABASE_URL` y `SUPABASE_KEY` (ver sección anterior).

3. **Compila o ejecuta la aplicación:**
   - **Desde Android Studio:** abre la carpeta del proyecto, espera la sincronización de Gradle y pulsa **Run (`Shift + F10`)**.
   - **Desde terminal (Windows PowerShell):**
     ```powershell
     .\gradlew.bat assembleDebug
     ```
   - **Desde terminal (Linux / macOS):**
     ```bash
     ./gradlew assembleDebug
     ```

---

## Pruebas

Para ejecutar las pruebas unitarias locales:

```powershell
.\gradlew.bat testDebugUnitTest
```

Para ejecutar las pruebas instrumentadas (requiere emulador o dispositivo API 34+ conectado):

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

---

## Autor

**Kevin Vaca** — [github.com/ClasK7/AppNews](https://github.com/ClasK7/AppNews)
