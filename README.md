# RSU Ciudadano

Aplicación Android para que los ciudadanos consulten la programación de recolección de residuos sólidos urbanos, sigan el recorrido del camión recolector y califiquen el servicio.

Desarrollada en **Kotlin** con **Jetpack Compose** y **Material 3**. Se conecta a una API de **Laravel** y muestra mapas con **osmdroid** y cartografía de **Esri**.

## Funcionalidades

- Registro e inicio de sesión de ciudadanos.
- Selección de zona de atención desde una lista o detección mediante GPS.
- Consulta de programaciones por zona, con filtros por mes y año.
- Detalle del servicio: horario, vehículo, conductor y ayudantes.
- Seguimiento del camión en el mapa, con consultas al servidor cada 5 segundos mientras el recorrido está en curso.
- Historial de recorridos y calificación del servicio con estrellas y comentario opcional.
- Consulta del perfil y cambio de zona.

## Requisitos

- [Git](https://git-scm.com/downloads) para clonar el repositorio.
- [Android Studio](https://developer.android.com/studio) compatible con las versiones declaradas en el proyecto.
- Android SDK Platform **37**, Android SDK Build-Tools y Android SDK Platform-Tools, instalados desde **SDK Manager**.
- **JDK 25**, según la configuración de `gradle/gradle-daemon-jvm.properties`.
- Un emulador o teléfono con **Android 7.0 (API 24)** o superior. Para las funciones GPS, utiliza un dispositivo o una imagen de emulador con Google Play services.
- Conexión a Internet para descargar dependencias y cargar los mapas.
- El backend Laravel del sistema, con su base de datos configurada y la API de ciudadanos disponible.

### Versiones declaradas en el repositorio

| Componente | Versión |
| --- | --- |
| Android Gradle Plugin | 9.5.3 |
| Gradle Wrapper | 9.6.0 |
| Kotlin | 2.2.10 |
| Jetpack Compose BOM | 2026.02.01 |
| SDK de compilación / SDK objetivo | 37 / 37 |
| SDK mínimo | 24 |
| JDK del proceso de Gradle | 25 |

Estas versiones se encuentran en `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, `gradle/gradle-daemon-jvm.properties` y `app/build.gradle.kts`.

La compatibilidad del código Java está configurada en Java 11; el proceso de Gradle solicita JDK 25. Gradle puede localizar o descargar el JDK solicitado mediante la [configuración de JVM del daemon](https://docs.gradle.org/current/userguide/gradle_daemon.html#sec:daemon_jvm_criteria).

## Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/zeta143/movil_usuario.git
cd movil_usuario
```

### 2. Abrir y configurar el proyecto

1. Abre Android Studio y selecciona **Open**.
2. Selecciona la carpeta `movil_usuario`, que contiene `settings.gradle.kts`.
3. En **SDK Manager**, instala Android SDK Platform 37 y las herramientas indicadas en los requisitos. Acepta las licencias que se soliciten.
4. Revisa la configuración de **Gradle JDK** y la disponibilidad de JDK 25.
5. Sincroniza el proyecto con **Sync Project with Gradle Files** y espera a que termine la descarga de dependencias.

El repositorio incluye Gradle Wrapper, por lo que puedes utilizar los comandos `gradlew` sin instalar Gradle por separado.

Android Studio normalmente genera `local.properties` con la ubicación del SDK. Si necesitas crearlo manualmente, coloca un archivo con este nombre en la raíz del proyecto y ajusta la ruta a tu equipo. Ejemplo para Windows:

```properties
sdk.dir=C:/Users/TU_USUARIO/AppData/Local/Android/Sdk
```

`local.properties` está excluido de Git porque contiene una ruta propia de cada equipo.

### 3. Preparar el backend

**Este repositorio contiene la aplicación Android. El backend Laravel se instala y configura por separado.** Sigue las instrucciones de ese proyecto para instalar sus dependencias, configurar su archivo `.env` y preparar la base de datos.

La aplicación espera una API con el prefijo `/api/ciudadano`. Antes de ejecutarla, asegúrate de que el backend tenga las rutas de ciudadanos y las zonas de atención cargadas.

Si el backend ya está instalado y utiliza el servidor de desarrollo de Laravel, ejecútalo desde la raíz de ese proyecto:

```bash
php artisan serve --host=0.0.0.0 --port=8000
```

Mantén esa terminal abierta mientras utilizas la aplicación. En el navegador del computador, comprueba que esta dirección responda con JSON y una propiedad `zonas`:

```text
http://127.0.0.1:8000/api/ciudadano/zonas
```

### 4. Configurar la dirección de la API

Abre [`ApiCiudadano.kt`](app/src/main/java/com/example/rsu_ciudadano/data/network/ApiCiudadano.kt) y revisa la constante `API_BASE`:

```kotlin
private const val API_BASE = "http://10.0.2.2:8000/api/ciudadano"
```

#### Emulador de Android Studio

Utiliza el valor anterior cuando el backend se ejecute en el mismo computador, en el puerto 8000. La dirección `10.0.2.2` permite acceder al equipo anfitrión desde el emulador; `localhost` dentro del emulador apunta al propio dispositivo virtual. Consulta la [documentación de red del emulador](https://developer.android.com/studio/run/emulator-networking-address).

#### Teléfono físico

1. Conecta el teléfono y el computador a la misma red local.
2. Obtén la dirección IPv4 del computador. En Windows puedes consultarla con `ipconfig`.
3. Sustituye `10.0.2.2` por esa dirección. Por ejemplo, si la IP del computador es `192.168.1.100`:

   ```kotlin
   private const val API_BASE = "http://192.168.1.100:8000/api/ciudadano"
   ```

4. Comprueba que el backend escuche en `0.0.0.0` y que el firewall permita conexiones al puerto 8000 desde la red local.
5. Recompila e instala la app después de cambiar la constante.

Si utilizas un servidor remoto, configura su URL y conserva el prefijo `/api/ciudadano` según las rutas del backend.

### 5. Ejecutar la aplicación

**Con emulador:** crea o inicia un dispositivo virtual desde **Device Manager**, selecciónalo en Android Studio y ejecuta el módulo `app` con **Run**.

**Con teléfono:** activa las opciones de desarrollador y la depuración USB, conecta el dispositivo, autoriza la conexión y selecciónalo como destino de **Run**.

Para utilizar la detección de zona por GPS, activa la ubicación y concede el permiso solicitado por la aplicación. En el emulador puedes establecer una ubicación desde sus controles extendidos.

### 6. Primer uso

1. Abre **RSU_Ciudadano**.
2. Registra un ciudadano con DNI de 8 dígitos, nombres, apellidos, correo, contraseña de al menos 6 caracteres y una zona. También puedes iniciar sesión con una cuenta existente del backend.
3. Consulta las programaciones de tu zona.
4. Abre el detalle de una programación para acceder al seguimiento cuando tenga un recorrido asociado.
5. Al finalizar el recorrido, envía tu calificación del servicio.

La información disponible depende de los datos registrados en el backend: zonas, programaciones, vehículos y recorridos.

## Generar e instalar el APK desde terminal

Ejecuta los comandos desde la raíz del proyecto, con el SDK y Java configurados. Para iniciar el Wrapper desde terminal, `JAVA_HOME` debe apuntar a un JDK válido o el comando `java` debe estar disponible en `PATH`.

### Windows (PowerShell)

```powershell
.\gradlew.bat assembleDebug
```

### Linux o macOS

```bash
chmod +x gradlew
./gradlew assembleDebug
```

El APK de depuración se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Para compilar e instalar directamente en un único dispositivo o emulador conectado:

```powershell
# Windows
.\gradlew.bat installDebug
```

```bash
# Linux o macOS
./gradlew installDebug
```

## Estructura principal

```text
app/src/main/
├── AndroidManifest.xml          # Permisos y actividad de inicio
├── java/com/example/rsu_ciudadano/
│   ├── MainActivity.kt          # Navegación y estado de sesión
│   ├── data/model/             # Modelos de datos
│   ├── data/network/           # Conexión con la API Laravel
│   ├── ui/components/          # Componentes compartidos y mapa
│   ├── ui/screens/             # Autenticación, programaciones y recorridos
│   ├── ui/theme/               # Tema visual
│   └── util/                   # Formatos y utilidades
└── res/                        # Recursos Android
```

## Solución de problemas

| Problema | Qué revisar |
| --- | --- |
| `SDK location not found` | Abre el proyecto con Android Studio o configura `sdk.dir` en `local.properties`. |
| Falta Android SDK Platform 37 | Instala la plataforma desde SDK Manager y vuelve a sincronizar. |
| Error de Java o de JVM de Gradle | Revisa la disponibilidad de JDK 25, la configuración de Gradle y `JAVA_HOME` si utilizas terminal. |
| No se descargan Gradle, plugins o dependencias | Comprueba la conexión, el modo sin conexión de Gradle y el acceso a los repositorios. Revisa las versiones declaradas en los archivos de configuración. |
| No se pudo conectar con el servidor | Comprueba que Laravel esté activo, la URL `API_BASE`, el puerto y la conectividad desde el dispositivo. |
| La lista de zonas aparece vacía | Comprueba `/api/ciudadano/zonas` y los datos del backend. Reinicia la app después de corregir la conexión, ya que las zonas se cargan al iniciar. |
| No se obtiene la ubicación | Activa el GPS, concede el permiso de ubicación y comprueba Google Play services o la ubicación simulada del emulador. |
| El mapa no carga | Comprueba el acceso a Internet y al servicio de mapas de Esri. |
| No aparecen programaciones o seguimiento | Revisa que existan datos para la zona del ciudadano y que la programación tenga un recorrido asociado. |
