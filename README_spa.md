<!-- =============================================================================
HYDRA-UMC-WATCH - Wear OS companion: status cards, haptic alerts and a voice relay
Copyright (C) JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
GPL-3.0-or-later - see LICENSE
============================================================================= -->

<p align="center">
  <img src="images/HYDRA_UMC_BANNER.svg" alt="HYDRA-UMC-WATCH banner" width="100%">
</p>

# ⌚ HYDRA-UMC-WATCH

<p align="center"><a href="README.md">🇺🇸 English</a> | 🇪🇸 <b>Español</b> | <a href="README_fra.md">🇫🇷 Français</a> | <a href="README_ita.md">🇮🇹 Italiano</a> | <a href="README_deu.md">🇩🇪 Deutsch</a> | <a href="README_zho.md">🇨🇳 简体中文</a> | <a href="README_jpn.md">🇯🇵 日本語</a> | <a href="README_por.md">🇵🇹 Português</a></p>

### ⌚ Compañero para Wear OS: tarjetas de estado, alertas hápticas y relé de voz (sin E-STOP inalámbrico)

<p align="center">
  <img src="https://img.shields.io/badge/License-GPL%203.0--or--later-blue.svg" alt="GPL 3.0 or later">
  <img src="https://img.shields.io/badge/Platform-Wear%20OS-4285F4.svg" alt="Platform">
  <img src="https://img.shields.io/badge/Feature-Voice%20%26%20haptics-blue.svg" alt="Feature">
  <img src="https://img.shields.io/badge/Tests-224%20passing-2ea44f.svg" alt="Tests">
  <img src="https://img.shields.io/badge/Version-0.3.9-0f6cbd.svg" alt="Version">
  <img src="https://img.shields.io/badge/Maturity-functional-0F6CBD.svg" alt="Maturity">
</p>

---

> **Estado de seguridad física y de ciberseguridad:** este ecosistema no es un sistema de seguridad certificado. Todavía no existe una ruta de E-STOP por hardware, ni límites ni enclavamientos aplicados por el firmware; los comandos de movimiento solo han movido máquinas reales en una impresora 3D y en una máquina de pick and place (no en una CNC ni en un láser), y ninguna parada de aquí es una función de seguridad; las imágenes de firmware se comprueban con CRC-32 y una firma Ed25519, y una compilación de versión rechaza las claves de desarrollo publicadas (los cargadores de URTC detrás del relé ya no usan una clave compartida: la placa principal verifica un registro Ed25519 contra una tabla de claves públicas, y una placa de expansión instala una imagen solo cuando la placa principal le ha confirmado esa imagen exacta); TLS y TLS mutuo son opcionales y están desactivados por defecto; aún no se ha poblado ni probado ninguna placa propia. Lee la [línea base de seguridad](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/SECURITY_BASELINE.md) y el [modelo de amenazas](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/THREAT_MODEL.md) antes de fiarte de cualquier afirmación de aquí para la seguridad de una persona.

---

## 📋 De un vistazo

| | |
|---|---|
| Versión | `0.3.9` |
| Madurez | Funcional |
| Tests | 224 (`./gradlew testDebugUnitTest`) |
| Tecnología | Kotlin / Wear OS |
| Destino | Un reloj Wear OS (emparejado con el teléfono) |
| En hardware real | Solo simulado: probado con emuladores, dobles de prueba o simuladores; no consta ninguna ejecución en hardware real para esta versión |

**Ir a:** [Resumen](#-resumen) · [Arquitectura](#-arquitectura) · [Seguridad y protección](#-seguridad-y-protección) · [Inicio rápido](#-inicio-rápido) · [Pruebas](#-pruebas) · [Estructura del repositorio](#-estructura-del-repositorio) · [Proyectos relacionados](#-proyectos-relacionados)

## 🚦 Estado del proyecto

Cada línea es una parte de este repositorio y la luz dice hasta dónde llega hoy. Se escribe con lo que el repositorio puede demostrar (pruebas, compilaciones, ejecuciones), no con lo previsto.

🟢 Hecho y verificado · 🟡 Funciona, con límites conocidos · 🟠 Hecho a medias o sin verificar · 🔴 Sin hacer o sin funcionar

| Área | Estado | Qué significa aquí |
|---|---|---|
| Software | 🟡 | Funciona para su propósito principal; la comprobación de honestidad de este README lista lo que aún falta |
| Pruebas | 🟢 | 224 pruebas automáticas, ejecutadas en cada cambio |
| Hardware real | 🟠 | Solo simulado: probado con emuladores, dobles de prueba o simuladores; no consta ninguna ejecución en hardware real para esta versión |
| Interfaz y protocolos | 🟡 | Las rutas o los mensajes que ofrece están documentados y probados con un cliente; aún no los han usado todos los clientes |
| Integración | 🟠 | Sus mensajes y rutas se comprueban contra los contratos compartidos del SDK; no ha funcionado junto con el equipo real |
| Seguridad | 🟡 | El control de acceso, los límites de entrada o las firmas están implementados y probados en un ordenador; nadie ajeno al proyecto los ha revisado |
| Despliegue | 🟠 | Con cada release se publica un APK firmado; no consta ninguna instalación en un móvil o reloj para esta versión |
| Actualizaciones | 🟠 | Se actualiza instalando el APK firmado de la release; la actualización de una app instalada no consta en un dispositivo |
| Parada y seguridad | 🟠 | El camino de parada y sus límites están implementados y probados con simuladores; nunca han funcionado en una máquina real, y esto no es un sistema de seguridad certificado |
| Idiomas y accesibilidad | 🟡 | La interfaz y su ayuda están en ocho idiomas; el uso con teclado y lector de pantalla no se ha probado |
| Documentación | 🟢 | README en ocho idiomas, comprobado contra el manifiesto en cada cambio |

## 🎯 Resumen

**HYDRA-UMC-WATCH** es el acompañante de muñeca para el operario de planta. Muestra información de estado y alertas de un vistazo en la muñeca y retransmite breves turnos de voz a través del teléfono emparejado. No es un dispositivo de seguridad: no tiene E-STOP inalámbrico y todavía no se ha ejecutado en un reloj físico.

Construido como una app Wear OS independiente (Kotlin + Jetpack Compose para Wear), reutilizando el mismo toolchain Gradle/Kotlin que el repositorio hermano HYDRA-UMC-ANDROID-CONTROL en vez de introducir uno nuevo.

### Características Clave:
* ✅ **Real v0 - patrones hápticos y protocolo de sincronización:** `haptics/HapticPatterns.kt` define un patrón de vibración real y distinto por severidad de alerta (Crítica/Advertencia/Info); `protocol/SyncMessage.kt` define y (de)serializa las formas reales de los mensajes `EStopCommand`/`Alert` del flujo de sincronización SERVER<->WATCH de abajo. Ambos son Kotlin puro, testeable - no necesitan hardware de reloj, emulador, ni un WebSocket abierto para ejecutarse ni testearse.
* 🛑 **E-STOP físico: el reloj solo confirma y avisa (decidido)** — el reloj no tiene botón de parada propio y nunca para nada por sí mismo. Cuando el SERVER informa de que se ha pulsado un E-STOP físico, el reloj lo muestra como alerta Crítica con su propia vibración. El mensaje `EStopCommand` queda como tipo de protocolo que nada envía: la app lo interpreta y lo ignora.
* 📳 **Alertas Hápticas** — patrones de vibración diferenciados para distintos tipos de alerta (Crítica, Advertencia, Info), reproducidos a través del servicio real `Vibrator`/`VibratorManager` de Android. *(implementado - `haptics/HapticAlertPlayer.kt`; aún sin verificar en un dispositivo Wear OS real, igual que el resto de esta app.)*
* 🎙️ **Voz** — pulsar para hablar: solicitud explícita del permiso `RECORD_AUDIO`, el intent de reconocimiento de voz del sistema (`RecognizerIntent`) para la transcripción, la transcripción retransmitida a HYDRA-UMC-ANDROID-CONTROL como un mensaje de sync `voice_turn` acotado, y una respuesta local por `TextToSpeech` en el reloj. *(implementado - `MainActivity.kt`; la voz nunca puede accionar un robot directamente, ver Arquitectura más abajo y [docs/VOICE_AI_PROTOCOL.md](docs/VOICE_AI_PROTOCOL.md) para el flujo completo de mensajes y el límite de seguridad.)*
* ⌚ **Estado de un Vistazo** — un botón **Actualizar estado** retransmite una petición de estado acotada a HYDRA-UMC-ANDROID-CONTROL a través del Data Layer emparejado; la tarjeta `system_status` recibida se muestra con un indicador "último conocido - puede estar desactualizado" en cuanto queda obsoleta. *(implementado - `MainActivity.kt`/`WatchRelayTransport.requestSystemStatus()`; basado en solicitud a través del relay del teléfono, no un socket directo reloj-servidor, y aún sin verificar en un dispositivo Wear OS real.)*
* 📊 **El estado de seguridad del servidor, solo lectura:** el teléfono asociado puede enviar lo que dicen las opciones de seguridad del servidor y su historial de conexiones (las opciones con un valor que rebaja la protección, las fijadas por el entorno, los clientes activos y los inicios de sesión fallidos). El reloj lo muestra en su idioma; no tiene forma de cambiar nada, y ni habla ni vibra. Véase `docs/SERVER_SECURITY_STATUS.md`. Un botón **Seguridad del servidor** se lo pide al teléfono asociado.
* 🔐 **JWT Auth** — emparejamiento basado en JWT con HYDRA-UMC-SERVER. *(planeado.)*
* ✅ **Toolchain Wear OS independiente** — una app real de Gradle/Kotlin/Compose para Wear que compila un APK de depuración funcional. *(implementado — ver COMPILACIÓN Y EJECUCIÓN abajo)*
* 🔁 **Política de Reconexión del Relay** — `transport/RelayRetryPolicy.kt` es una política real y pura de backoff exponencial para un envío de relay fallido (p. ej. sin teléfono emparejado todavía), con un límite máximo de retraso acotado; un reintento pendiente se cancela sin más en cuanto se cierra la pantalla, sin llegar nunca a dispararse contra una actividad ya destruida. *(implementado)*
* 🧭 **Selección de nodo verificada por companion** — `WatchRelayTransport` envía mediante una consulta real a `CapabilityClient` (`hydra_umc_phone_companion`, declarada en el propio `res/values/wear.xml` de HYDRA-UMC-ANDROID-CONTROL), nunca `connectedNodes.firstOrNull()` - un segundo nodo conectado sin la app companion instalada nunca puede elegirse por accidente; se prefiere un nodo cercano (directamente alcanzable por Bluetooth) frente a uno retransmitido por la nube cuando hay más de uno válido. *(implementado - `pickCompanionNode()`)*
* 🗂️ **Caché de Último Estado Conocido** — `transport/LastKnownStateCache.kt` rastrea la obsolescencia real del último estado/alerta retransmitido, de modo que uno antiguo nunca se muestra como actual. *(implementado)*
* 📥 **Buzón del relé** — `transport/RelayInbox.kt`: en Wear OS la pantalla se destruye en cuanto se baja la muñeca, y una respuesta que llegaba entonces no tenía receptor y se perdía. El servicio de escucha ahora guarda los mensajes más recientes (como mucho 8, ninguno de más de 10 minutos) y la pantalla los muestra al crearse de nuevo, sin hablarlos ni vibrar. *(implementado; no probado en un reloj real)*
* 🔔 **Último estado guardado, pantalla ambiente y notificación** — `transport/LastRelayStore.kt` guarda en el reloj la última respuesta o estado con el instante en que llegó; una pantalla creada después lo muestra ya marcado «último dato conocido: puede estar desactualizado» con la misma regla que uno en vivo, y el botón de voz sigue retenido hasta oír de nuevo al teléfono. Un mensaje que llega sin pantalla se muestra además como notificación (`transport/RelayNotifier.kt`: siempre una respuesta, un estado solo si no es nominal, y solo si el operador permitió las notificaciones en Wear OS 4 y posteriores, que se piden una vez). Con el reloj en modo ambiente la pantalla dibuja solo el último estado, si está desactualizado y la hora, sin botones. *(implementado; no probado en un reloj real. El tile de la entrada siguiente lee el mismo estado guardado.)*
* 🚨 **Alertas enviadas por el teléfono** — el teléfono reenvía una `alert` por `/hydra-umc/alert/v1`; el reloj la valida, vibra según la gravedad y la muestra marcada como caducada cuando supera `alerts.stale_after_s`. Una alerta crítica es además una notificación que permanece hasta abrirla (`transport/AlertPolicy.kt`, `transport/AlertNotifier.kt`); una de aviso solo si no hay pantalla; una informativa nunca. Se activa con `alerts.enabled` en `app/src/main/assets/watch.cfg`. *(implementado y comprobado en una JVM normal; el emisor en el teléfono y los eventos del servidor aún no están escritos; no probado en un reloj real.)*
* 🫀 **Presencia del operario (hombre muerto), desactivada por defecto** — con `presence.enabled = true` un botón arranca un servicio en primer plano que envía un `presence_heartbeat` cada `presence.interval_s` segundos con un número creciente, y uno último con el estado `left` cuando el operario la termina a propósito (`transport/PresenceHeartbeatPolicy.kt`, `transport/PresenceHeartbeatService.kt`). Lo que hace un latido perdido (bajar velocidad, pausar) lo decide el servidor, nunca el reloj. *(implementado en el reloj, como reenvío opcional en el teléfono y como regla opcional del servidor, ambos apagados por defecto; no probado en un reloj real.)*
* ✌️ **Confirmación en dos pasos de una orden de voz, desactivada por defecto** — con `confirm.enabled = true`, una respuesta que pide confirmación y trae un token se ofrece como botón: la primera pulsación lo arma, una segunda (no antes de `confirm.min_gap_ms`, no después de `confirm.second_tap_window_s`) envía un `voice_confirm` una sola vez, sin reintentos (`transport/TwoStepConfirmation.kt`). El token vive solo en la memoria de la pantalla, como mucho `confirm.max_validity_s`, y nunca se guarda. El teléfono debe tener sesión y la reserva del robot, o no ocurre nada. *(la parte del reloj está implementada; el reenvío de la confirmación en el teléfono y en el servidor aún no está escrito.)*
* 🕘 **Complicación con los robots en marcha o la alarma** — `complication/RobotsComplicationService.kt` pone en una esfera el número de robots en marcha, o `!` mientras hay una alarma activa, y `?` cuando el último estado supera `complication.stale_after_s`; nunca inventa una cifra si el teléfono no la da (`robotsRunning` y `alarmActive` del estado). *(implementada; la app del teléfono envía esos dos campos con el estado que retransmite; no probada en un reloj real.)*
* 🧩 **Tile con el último estado** — `tile/RobotsTileService.kt` dibuja el mismo resumen que la complicación (robots en marcha, `!` si hay alarma, `?` cuando el estado supera `complication.stale_after_s`, `-` cuando el teléfono no lo ha dicho) a partir del estado guardado en el reloj, se redibuja al llegar un estado nuevo y un toque solo abre la app; `tile.enabled` en `watch.cfg` lo desactiva. *(implementado; compilado en la ejecución manual del workflow; no probado en un reloj real.)*
* 🌐 **Interfaz en 8 idiomas** — `app/src/main/res/values-xx/strings.xml` para inglés, español, francés, alemán, italiano, japonés, chino y portugués, elegido automáticamente según el idioma del sistema del reloj; `LocalizedStringsTest` comprueba que cada archivo de idioma tenga exactamente las claves y los especificadores de formato del inglés, de modo que una cadena que falte o un marcador roto haga fallar la compilación en lugar de aparecer en la muñeca. *(implementado)*

## 🧩 Papel en HYDRA-UMC

**HYDRA-UMC-WATCH** es el acompañante Wear OS de las aplicaciones de control de HYDRA-UMC: muestra el último estado conocido del sistema con su antigüedad, reproduce una vibración distinta para cada gravedad de alerta y retransmite una petición de voz por el teléfono emparejado. No guarda ninguna credencial del servidor y no ofrece parada de emergencia inalámbrica.

> **Plataforma:** donde este README dice CM5, se refiere al banco piloto que funciona hoy; la plataforma objetivo de HYDRA-UMC es una NVIDIA Jetson Orin NX de 16 GB, un diseño que no se ha construido ni probado.

## 🏛️ Arquitectura

<p align="center">
  <img src="images/architecture.svg" alt="HYDRA-UMC-WATCH architecture" width="100%">
</p>

<details>
<summary>Versión en texto del diagrama (Mermaid)</summary>

```mermaid
flowchart LR
    SERVER["HYDRA-UMC-SERVER"] --> WS["Sincronización WebSocket"]
    WS --> WATCH["HYDRA-UMC-WATCH"]
    SERVER -- E-STOP físico pulsado --> WATCH
    SERVER -- Alerta Crítica --> WATCH
    WATCH -- Retroalimentación Háptica --> OPERATOR["Operario de Planta"]
```

</details>

### FLUJO DE SINCRONIZACIÓN DEL WEARABLE

*Arquitectura objetivo una vez exista un WebSocket directo con el Server. El
camino real y testeado hoy pasa por el teléfono emparejado: Watch -> Data
Layer -> HYDRA-UMC-ANDROID-CONTROL -> HYDRA-UMC-SERVER/Voice UI autenticado,
y de vuelta - ver Arquitectura más abajo y
[docs/VOICE_AI_PROTOCOL.md](docs/VOICE_AI_PROTOCOL.md) para ese flujo real
de extremo a extremo. El reloj nunca guarda una credencial del Server por sí
mismo; un WebSocket directo Watch-Server siguen siendo trabajo futuro condicionado al hardware. El reloj nunca para nada por sí mismo: solo confirma o avisa de un E-STOP físico.*

### ARQUITECTURA Y DECISIONES DE DISEÑO

* **Por qué es una app Wear OS independiente, no una función de la app de teléfono.** Un reloj corre su propio proceso independiente en su propio sistema operativo - no puede ser simplemente un modo de interfaz de HYDRA-UMC-ANDROID-CONTROL, necesita su propio manifiesto, su propia compilación, y su propia interfaz (mucho más limitada) para estado de un vistazo.
* **Por qué `minSdk 30` (Wear OS 3), menor que el propio minSdk de la app de teléfono.** Esto apunta deliberadamente a la generación actual de hardware Wear OS 3+, no a dispositivos Wear OS 2 antiguos - a diferencia de HYDRA-UMC-ANDROID-CONTROL, que soporta teléfonos más viejos, una app de reloj complementaria tiene una base realista de hardware que soportar mucho más estrecha.
* **Por qué los patrones hápticos y el protocolo de sincronización llegan antes que la conexión WebSocket.** Definir las formas de onda de vibración y las formas de los mensajes que ambos lados deben acordar es trabajo real en Kotlin puro - no necesita un socket abierto, un servidor emparejado ni un reloj físico para escribirse ni testearse. Abrir esa conexión de verdad es lo siguiente.
* **Por qué la política de reconexión y la caché de último estado conocido son módulos puros propios, no código en línea dentro de `WatchRelayTransport`.** Ambas son clases Kotlin reales y desacopladas (`RelayRetryPolicy`, `LastKnownStateCache`) testeables en una JVM sencilla sin reloj, emulador ni teléfono emparejado - el mismo estándar que ya fijaron `HapticPatterns.kt`/`SyncMessage.kt`. `WatchRelayTransport` en sí sigue siendo la pieza delgada, necesariamente Android, que realmente programa un reintento o registra un mensaje recibido, no el lugar donde vive la lógica matemática de la política subyacente.
* **Por qué un estado cacheado obsoleto se marca, no se oculta.** Ocultar por completo un estado antiguo dejaría la pantalla del reloj en blanco justo cuando la conexión con el teléfono es inestable - el verdadero momento de riesgo. Mostrarlo claramente marcado como "último conocido - puede estar desactualizado" mantiene al operario informado sin dejar que una lectura de minutos de antigüedad pase como una en vivo.
* **Cómo encaja en el resto del ecosistema.** Hace pareja con HYDRA-UMC-ANDROID-CONTROL y HYDRA-UMC-IOS-CONTROL como complemento de un vistazo, en la muñeca - no un sustituto de ninguna de las dos, sino una superficie de estado rápido.

### ACTUALIZACIONES SIN GOOGLE PLAY

Este proyecto no se distribuye a través de Google Play. El camino repetible
de actualización es un APK de GitHub Release instalado por ADB:

```bash
# desde la raíz del proyecto, con el reloj emparejado y Wireless debugging activo
update-from-github.bat    # Windows
./update-from-github.sh   # Linux / macOS / WSL
```

El script lee `releases/latest` de GitHub, exige una etiqueta estable
`vMAJOR.MINOR.PATCH`, comprueba la versión ya instalada, pide confirmación
explícita del operario, y luego descarga e invoca `adb install -r`. Nunca
toca la versión del repositorio, el manifiesto ni `CHANGELOG.md`. También se
documenta una instalación manual, de mejor esfuerzo (abrir el APK descargado
con el instalador de paquetes directamente en el reloj) para dispositivos
sin un camino ADB utilizable. Ver
[docs/GITHUB_ADB_UPDATES.md](docs/GITHUB_ADB_UPDATES.md) para el
procedimiento completo, el nombre exigido del APK de release, y la
configuración de firma de release.

`HYDRA-UMC-ANDROID-CONTROL` puede avisar al operario de que existe una
nueva versión del reloj una vez que el mensaje de estado de versión del
companion esté conectado — es solo informativo y nunca puede instalar nada
en el reloj por sí mismo. Ver
[docs/COMPANION_VERSION_PROTOCOL.md](docs/COMPANION_VERSION_PROTOCOL.md)
para esa forma de mensaje.

## 🖼️ Capturas de pantalla

Capturadas en un banco de pruebas con datos de ejemplo inventados y sin ninguna instalación real detrás.

<p align="center">
  <img src="images/screenshots/home.png" alt="Primera pantalla" width="100%">
</p>

<p align="center"><em>La primera pantalla de la app en un emulador de Wear OS, todavía sin emparejar con un servidor.</em></p>

## 🔒 Seguridad y protección

| Amenaza | Defensa | Dónde |
|---|---|---|
| Otra aplicación o el teléfono de un desconocido enviando mensajes al reloj | El relé usa la capa de datos de Wear OS, que solo lleva tráfico entre APK con el mismo nombre de paquete y certificado de firma; el destino se elige con una consulta de capacidad, nunca adivinando un nodo conectado | `WatchRelayTransport.kt` |
| Un reloj robado o perdido que da acceso al servidor | El reloj nunca guarda una credencial del servidor: la aplicación del teléfono emparejado se autentica y el reloj solo retransmite mensajes de protocolo acotados | `SyncMessage.kt`, `docs/VOICE_AI_PROTOCOL.md` |
| Una acción ofrecida cuando el teléfono está fuera de alcance, que luego falla | Sin un mensaje reciente del teléfono acompañante se retiene la acción que pasa por él; una actualización nunca se bloquea, porque así se obtiene el latido, y un estado antiguo se muestra marcado como antiguo, no oculto | `CriticalActionGate.kt`, `LastKnownStateCache.kt` |

**Lo que nunca hace:** actuar como parada de emergencia. Un botón de parada de emergencia inalámbrico y un enlace directo con el servidor son trabajo futuro que necesita hardware.

## 🚀 Inicio rápido

Requiere el SDK de Android con un JDK que acepte el contenedor de Gradle incluido, y un reloj o emulador con Wear OS 3 o superior.

```bash
./build.sh               # Linux, macOS (build.bat on Windows)
./run.sh                 # installs the debug app on the connected watch and starts it
./update-from-github.sh  # installs the newest release by ADB, without Google Play
```

## 🧪 Pruebas

224 pruebas automáticas se ejecutan con `./gradlew testDebugUnitTest`. No necesitan hardware ni nada fuera de esta máquina.

El CI ejecuta `HYDRA_UMC_CI=1 python tools/ci_validate.py`, que comprueba el manifiesto, los documentos, los ocho README y las imágenes.

## 🏗️ Compilación y publicación

Requiere JDK 21, el Android SDK (`local.properties` → `sdk.dir`, ignorado por git — apunta a tu propia instalación del SDK) y un dispositivo o emulador Wear OS para `run`.

```bash
# Linux/macOS
chmod +x gradlew   # una sola vez
./build.sh
./run.sh            # necesita un dispositivo/emulador Wear OS conectado

# Windows
build.bat
run.bat
```

`build` nunca cambia la versión (solo `python tools/hydra_project_tool.py bump` la sube), corre la suite de tests JUnit real (`haptics`, `protocol`, `transport`), y compila el APK de depuracion en `app/build/outputs/apk/debug/app-debug.apk` - todo en una sola invocación de Gradle (los scripts aún pasan `-PhydraUmcReadOnly=true`, pero ya no tiene efecto: la compilación de Gradle nunca cambia la versión). `run` instala el APK via `gradlew installDebug` y lanza `MainActivity` con `adb`.

Ejemplo real - los dos scripts de incremento de versión los ejecuta el comando `bump` explícito y también corren de forma independiente (cambian los ficheros de versión al ejecutarse):

```bash
python3 bump_manifest_version.py   # p.ej. "HYDRA-UMC version: v0.1.2 -> v0.1.3"
python3 bump_version_code.py       # p.ej. "versionCode: 12 -> 13"
```

## 📂 Estructura del repositorio

<p align="center">
  <img src="images/repository-structure.svg" alt="Repository structure of HYDRA-UMC-WATCH" width="100%">
</p>

<details>
<summary>Versión en texto del árbol</summary>

```text
HYDRA-UMC-WATCH/
├── tools/                                código fuente
│   ├── build_test.py                     Chequeo de CI sin mutación: verificación de contrato + assembleDebug
│   ├── ci_validate.py                    Validación de manifiesto/CHANGELOG/docs usada por CI
│   ├── verify_paired_relay_contract.py   Chequeo estático del límite de seguridad Data Layer Watch<->Android Control
│   ├── _doc_policy.py                    Reglas de documentación compartidas por la familia (copia de la de HYDRA-UMC-SDK, mantenida en sincronía)
│   ├── _readme_parity.py                 Comprobación de que los ocho README comparten estructura (copia de la de HYDRA-UMC-SDK, mantenida en sincronía)
│   ├── hydra_project_tool.py             Los mismos comandos en todos los repositorios: validate, test, ci, version, status, bump
│   └── extra_build_steps.py              Los pasos de compilación propios de este repositorio además de la prueba de compilación compartida (sus tests unitarios)
├── app/
├── gradle/
├── docs/                                 Documentación y protocolos de seguridad
├── images/                               Banner y capturas del README
├── .github/                              flujo de CI y plantillas de incidencias
├── build.gradle.kts                      Build raíz de Gradle
├── settings.gradle.kts                   Cableado de módulos
├── gradlew / gradlew.bat                 Lanzador del Gradle wrapper
├── hydra-umc.project.json                Manifiesto del ecosistema (versión, metadatos de build/salud)
├── keystore.properties.example           Plantilla para la config de firma de release ignorada por git
├── bump_manifest_version.py              Incrementa major/minor/patch + el manifiesto, a la vez
├── bump_version_code.py                  Incremento del contador versionCode de Android (solo lo ejecuta el comando `bump` explícito)
├── build.sh / build.bat                  Valida y compila (compilar nunca cambia la versión)
├── build-test.sh / build-test.bat        Envoltorio sin mutación para tools/build_test.py
├── run.sh / run.bat                      Ejecución real: gradlew installDebug + lanzamiento adb
├── CHANGELOG.md                          qué cambió en cada versión
├── test.sh                               ejecuta las pruebas
├── update-from-github.bat                instala la última versión por ADB
└── update-from-github.sh                 instala la última versión por ADB
```

</details>

## 🗺️ Hoja de ruta y límites conocidos

**Límites conocidos hoy**

**Real hoy:** reproducción local de alertas mediante el servicio Android `Vibrator`, permiso explícito de micrófono y reconocimiento de voz del sistema, transcripción visible y texto a voz local; además de mensajes tipados y probados para `voice_turn`, `assistant_reply`, `system_status`, `EStopCommand`, `Alert` y el estado de versión del compañero. El transporte oficial Wear OS Data Layer reenvía turnos de voz limitados y solicitudes de estado mediante HYDRA-UMC-ANDROID-CONTROL al Server autenticado y Voice UI.

**Límite de integración:** la app Android emparejada conserva el JWT cifrado del Server; Server conserva el token de Voice UI. Data Layer exige el mismo nombre de paquete y certificado de firma en ambas APK. La voz nunca puede accionar directamente un robot; una respuesta relacionada con movimiento debe pedir confirmación y el E-STOP físico permanece independiente.

**Pendiente:** validación de emparejamiento, transporte de radio, micrófono/altavoz y estado extremo a extremo en un Wear OS real; la telemetría CM5 en vivo sigue siendo trabajo separado condicionado por hardware.

## 🌍 Idiomas

Este README y los documentos del repositorio existen en ocho idiomas: inglés, español, alemán, francés, italiano, japonés, chino y portugués (Portugal). Se escriben a la vez y el CI comprueba que los ocho ficheros tengan las mismas secciones y los mismos enlaces.

## 🔗 Proyectos relacionados

Este proyecto es parte del ecosistema de robótica HYDRA-UMC del mismo autor (JuanenRac / Electro Hobby 3D). Vale la pena conocerlo, ya que una petición podría en realidad ser sobre alguno de estos en vez de sobre este repositorio.

**Directamente Relacionados**
- **[HYDRA-UMC-ANDROID-CONTROL](https://github.com/JuanenRac/HYDRA-UMC-ANDROID-CONTROL)** — app nativa de control para Android con inicio de sesión biométrico y un compañero Wear OS emparejado — la app compañera con la que se empareja este dispositivo vestible.
- **[HYDRA-UMC-IOS-CONTROL](https://github.com/JuanenRac/HYDRA-UMC-IOS-CONTROL)** — app de control para iOS/iPadOS (SwiftUI) con sincronización en tiempo real por WebSocket — la app compañera con la que se empareja este dispositivo vestible.
- **[HYDRA-UMC-VOICE-UI](https://github.com/JuanenRac/HYDRA-UMC-VOICE-UI)** — front-end de voz real (VAD + analizador de intención) con un relé a Watch acotado y con confirmación — envía los mensajes voice_turn que este dispositivo vestible muestra como alertas hápticas.

**También Forma Parte del Ecosistema**

*Hardware y Plataforma Base*
- **[HYDRA-UMC](https://github.com/JuanenRac/HYDRA-UMC)** — el diseño de la placa madre del brazo robótico: host NVIDIA Jetson Orin NX + STM32H757 de doble núcleo (la CM5 queda como banco piloto), pensado para coordinar hasta 8 brazos herramienta por CAN-OTA/SPI-OTA (firmware en fase temprana; todavía no hay ninguna placa poblada).
- **[HYDRA-UMC-OS](https://github.com/JuanenRac/HYDRA-UMC-OS)** — capa de producto reproducible sobre Raspberry Pi OS para el CM5: agente de solo lectura, config/perfiles validados, aprovisionamiento WiFi de primer contacto.
- **[HYDRA-UMC-SDK](https://github.com/JuanenRac/HYDRA-UMC-SDK)** — el contrato JSON-Schema compartido y la barrera de software de puerta de trabajos contra la que cada bridge valida sus comandos (no es una función de seguridad certificada).
- **[HYDRA-UMC-CONNECTOR-HUB](https://github.com/JuanenRac/HYDRA-UMC-CONNECTOR-HUB)** — registro declarativo y validador de manifiestos de adaptador para conectores de máquinas externas; extiende la propia idea de contrato del SDK a máquinas externas sin sustituir a los proyectos de pasarela industrial.

*Backend Central y Clientes*
- **[HYDRA-UMC-SERVER](https://github.com/JuanenRac/HYDRA-UMC-SERVER)** — el backend headless real (REST/WebSocket) con el que habla de verdad cada cliente de control.
- **[HYDRA-UMC-STUDIO](https://github.com/JuanenRac/HYDRA-UMC-STUDIO)** — panel de control web con visualización 3D multi-robot en tiempo real.
- **[HYDRA-UMC-SUITE](https://github.com/JuanenRac/HYDRA-UMC-SUITE)** — centro de mando de enjambre de escritorio (PySide6) para varios servidores a la vez, empaquetado como ejecutable independiente.
- **[HYDRA-UMC-DSI](https://github.com/JuanenRac/HYDRA-UMC-DSI)** — interfaz táctil nativa para la pantalla táctil DSI de 7" a bordo, embebida en el propio CM5.
- **[HYDRA-UMC-EDITOR-URDF](https://github.com/JuanenRac/HYDRA-UMC-EDITOR-URDF)** — creador/editor gráfico de URDF de escritorio que envía los modelos terminados al propio catálogo de STUDIO.
- **[HYDRA-UMC-EDITOR-STL](https://github.com/JuanenRac/HYDRA-UMC-EDITOR-STL)** — editor de escritorio de modelos STL, que transforma/reemplaza/quita/añade piezas reales en el mismo catálogo de modelos que también edita HYDRA-UMC-EDITOR-URDF.
- **[HYDRA-UMC-BRIDGE-AMR](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-AMR)** — barrera de coordinación para flotas AGV/AMR mediante un publicador MQTT VDA 5050 (probado solo contra una flota emulada).
- **[HYDRA-UMC-BRIDGE-CNC](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-CNC)** — coordinador de alto nivel para celdas CNC con acceso a estado/bytes de control GRBL (probado solo contra un emulador).
- **[HYDRA-UMC-BRIDGE-DROIDS](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-DROIDS)** — barrera de coordinación para droides con patas/humanoides, con un emisor de comandos para Boston Dynamics Spot (probado solo contra un emulador).
- **[HYDRA-UMC-BRIDGE-LASER](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-LASER)** — coordinador de celdas láser que lee 3 señales GPIO de llave/carcasa/enclavamiento (probado solo contra un chip simulado; no puede armar ni disparar un láser).
- **[HYDRA-UMC-BRIDGE-OPENPNP](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-OPENPNP)** — coordinador de alto nivel seguro para el flujo de placas de pick-and-place OpenPnP.
- **[HYDRA-UMC-BRIDGE-PRINTER3D](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-PRINTER3D)** — barrera de coordinación segura para impresoras 3D Moonraker/Klipper, con comandos de trabajo reales y controlados.
- **[HYDRA-UMC-BRIDGE-ROS2](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-ROS2)** — coordinador con un transporte ROS 2 rclpy importado de forma perezosa (todavía no ejecutado contra una instalación de ROS 2).
- **[HYDRA-UMC-BRIDGE-UAV](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-UAV)** — barrera de coordinación para UAV equipados con cámara, con un emisor de comandos MAVLink (probado solo contra un emulador).

*Plataforma de Herramientas URTC*
- **[URTC](https://github.com/JuanenRac/URTC)** — firmware para la placa física del Universal Robot Tool Controller, más de 25 perfiles de herramienta por bus CAN.
- **[URTC-FLASHER](https://github.com/JuanenRac/URTC-FLASHER)** — herramienta de escritorio con GUI para flashear placas URTC, CAN-OTA más SWD/JTAG de chip completo.
- **[URTC-TESTER](https://github.com/JuanenRac/URTC-TESTER)** — herramienta de escritorio de diagnóstico CAN-bus en vivo para placas URTC, un panel por perfil de herramienta.
- **[URTC-WEB-STUDIO](https://github.com/JuanenRac/URTC-WEB-STUDIO)** — alternativa basada en navegador a URTC-TESTER mediante la Web Serial API, sin instalación local.
- **[URTC-GATEWAY](https://github.com/JuanenRac/URTC-GATEWAY)** — pasarela delante del bus CAN de URTC: lista de identificadores permitidos, límite de tasa y clave de sesión; software probado en ordenador, aún no en un bus real.

*Nodo IA de Visión (Hailo-8)*
- **[HYDRA-UMC-VISION-NODE](https://github.com/JuanenRac/HYDRA-UMC-VISION-NODE)** — nodo de integración para el pipeline de visión Hailo-8, con una comprobación real de disponibilidad de hardware por etapa.
- **[HYDRA-UMC-DETECTION-HEF](https://github.com/JuanenRac/HYDRA-UMC-DETECTION-HEF)** — registro real de modelos compilados con verificación de carga segura por arquitectura Hailo/checksum.
- **[HYDRA-UMC-VISION-STREAMER](https://github.com/JuanenRac/HYDRA-UMC-VISION-STREAMER)** — generador real de pipeline GStreamer + config MediaMTX, con una frontera de integración HailoRT real.
- **[HYDRA-UMC-VISUAL-SERVOING-API](https://github.com/JuanenRac/HYDRA-UMC-VISUAL-SERVOING-API)** — ley de corrección Position-Based Visual Servoing con autorización condicionada al estado de zona; todavía sin estimación de pose por cámara.
- **[HYDRA-UMC-SAFETY-ZONES](https://github.com/JuanenRac/HYDRA-UMC-SAFETY-ZONES)** — lógica v0 de invasión de zona, vigencia de calibración y solicitud de E-STOP que toma las posiciones de los objetos de un fichero; ningún detector la alimenta y todavía no hay un E-STOP físico conectado.

*Nodo IA Cognitivo (Hailo-10)*
- **[HYDRA-UMC-COGNITIVE-NODE](https://github.com/JuanenRac/HYDRA-UMC-COGNITIVE-NODE)** — nodo de integración para el pipeline cognitivo Hailo-10 (orquestación de LLM/VLA/voz).
- **[HYDRA-UMC-VLA-ENGINE](https://github.com/JuanenRac/HYDRA-UMC-VLA-ENGINE)** — codificación/decodificación real de tokens de acción y generación de trayectoria para un modelo Vision-Language-Action.
- **[HYDRA-UMC-SEMANTIC-PLANNER](https://github.com/JuanenRac/HYDRA-UMC-SEMANTIC-PLANNER)** — descomposición real de tareas basada en reglas y recuperación semántica de errores sobre códigos de error del MCU.
- **[HYDRA-UMC-DOCS-QA](https://github.com/JuanenRac/HYDRA-UMC-DOCS-QA)** — búsqueda real de documentos TF-IDF (solo librería estándar) sobre los propios documentos Markdown de este ecosistema.
- **[HYDRA-UMC-LOCAL-TECHNICIAN](https://github.com/JuanenRac/HYDRA-UMC-LOCAL-TECHNICIAN)** — técnico de mantenimiento con IA local y con puertas de política para el propio ecosistema - observa, diagnostica y propone arreglos; los dos niveles de riesgo más altos están deliberadamente sin implementar todavía.

*Orquestación y Enjambre*
- **[HYDRA-UMC-ORCHESTRATOR](https://github.com/JuanenRac/HYDRA-UMC-ORCHESTRATOR)** — nodo de integración con un contrato real de informe de salud gRPC/Protobuf y una máquina de estados de misión.
- **[HYDRA-UMC-JOB-DISPATCHER](https://github.com/JuanenRac/HYDRA-UMC-JOB-DISPATCHER)** — cola de trabajos real basada en prioridad con deduplicación, sobre una API HTTP real.
- **[HYDRA-UMC-NODE-HEALING](https://github.com/JuanenRac/HYDRA-UMC-NODE-HEALING)** — watchdog de salud de flota real basado en gRPC, con reintento/backoff y detección de discrepancia de identidad.
- **[HYDRA-UMC-PATH-PLANNER-3D](https://github.com/JuanenRac/HYDRA-UMC-PATH-PLANNER-3D)** — planificador de rutas 3D real basado en RRT, con validación real de colisión de obstáculos/espacio de trabajo.
- **[HYDRA-UMC-SWARM-SYNC](https://github.com/JuanenRac/HYDRA-UMC-SWARM-SYNC)** — sincronización de estado real mediante CRDT LWW-Element-Map, con pruebas de propiedades para convergencia multi-celda.

*Gemelo Digital y Simulación*
- **[HYDRA-UMC-TWIN](https://github.com/JuanenRac/HYDRA-UMC-TWIN)** — nodo de integración para el motor de gemelo digital, con un contrato real de sincronización por compatibilidad de versión.
- **[HYDRA-UMC-HIL-BRIDGE](https://github.com/JuanenRac/HYDRA-UMC-HIL-BRIDGE)** — enrutador hardware-in-the-loop con un enclavamiento de software por colisión entre simulación y hardware real (probado sin hardware real).
- **[HYDRA-UMC-PHYSICS-REPLICA](https://github.com/JuanenRac/HYDRA-UMC-PHYSICS-REPLICA)** — cinemática directa real y validación de límites articulares sobre un subconjunto real de URDF.
- **[HYDRA-UMC-SYNTHETIC-DATA-GEN](https://github.com/JuanenRac/HYDRA-UMC-SYNTHETIC-DATA-GEN)** — generador real de escenas 2D procedurales con exportación de anotaciones YOLO/COCO.

*Datos y Analítica*
- **[HYDRA-UMC-DATALAKE](https://github.com/JuanenRac/HYDRA-UMC-DATALAKE)** — almacén de series temporales real respaldado por sqlite3, con una API HTTP real de ingesta/consulta.
- **[HYDRA-UMC-ANOMALY-DETECTOR](https://github.com/JuanenRac/HYDRA-UMC-ANOMALY-DETECTOR)** — detector de anomalías real basado en FFT + línea base estadística, con monitorización de deriva.
- **[HYDRA-UMC-PRODUCTION-REPORTS](https://github.com/JuanenRac/HYDRA-UMC-PRODUCTION-REPORTS)** — cálculo real de OEE/disponibilidad sobre el histórico de DATALAKE, con exportación CSV reproducible.
- **[HYDRA-UMC-TELEMETRY-COLLECTOR](https://github.com/JuanenRac/HYDRA-UMC-TELEMETRY-COLLECTOR)** — pipeline real de ingesta CAN/WebSocket hacia DATALAKE, con deduplicación por secuencia.

*Pasarela Industrial*
- **[HYDRA-UMC-GATEWAY-INDUSTRIAL](https://github.com/JuanenRac/HYDRA-UMC-GATEWAY-INDUSTRIAL)** — nodo de integración que retransmite a protocolos industriales, con una capa real de lista blanca de comandos/contrapresión.
- **[HYDRA-UMC-OPCUA-SERVER](https://github.com/JuanenRac/HYDRA-UMC-OPCUA-SERVER)** — espacio de direcciones OPC-UA real, verificado con una sesión de cliente real del protocolo binario.
- **[HYDRA-UMC-MQTT-BROKER](https://github.com/JuanenRac/HYDRA-UMC-MQTT-BROKER)** — broker MQTT real con autenticación por cliente opcional y ACL de tópicos.
- **[HYDRA-UMC-MTCONNECT-ADAPTER](https://github.com/JuanenRac/HYDRA-UMC-MTCONNECT-ADAPTER)** — endpoints XML reales `/probe` y `/current` de MTConnect, con salida en modo degradado.

*Herramientas Complementarias y Operaciones del Ecosistema*
- **[HYDRA-UMC-DASHBOARD-AI](https://github.com/JuanenRac/HYDRA-UMC-DASHBOARD-AI)** — paneles de Resúmenes Inteligentes y Resaltado de Anomalías sobre DATALAKE/ANOMALY-DETECTOR, con un respaldo estadístico honesto.
- **[HYDRA-UMC-TOOL-CLI](https://github.com/JuanenRac/HYDRA-UMC-TOOL-CLI)** — CLI de flota con un contrato real y estable de códigos de salida, cliente real y en vivo de la propia API de HYDRA-UMC-SERVER.
- **[URTC-SMART-RACK](https://github.com/JuanenRac/URTC-SMART-RACK)** — firmware para un rack de montaje de placas con decodificación real de ID de herramienta y lógica de precalentamiento Smart Idle.
- **[URTC-VISION-TOOL](https://github.com/JuanenRac/URTC-VISION-TOOL)** — firmware más un compañero de visión real en Python para un cabezal de inspección térmica/RGB.
- **[HYDRA-UMC-UPDATER](https://github.com/JuanenRac/HYDRA-UMC-UPDATER)** — herramienta administrativa de escritorio que descubre, clona y actualiza cada repositorio de este ecosistema.
- **[HYDRA-UMC-OS-REBUILDER](https://github.com/JuanenRac/HYDRA-UMC-OS-REBUILDER)** — herramienta de escritorio Windows/Linux que construye una imagen de la CM5 lista para grabar, precargada con las versiones más actuales del ecosistema, con configuración de primer arranque de Wi-Fi/usuario/SSH al estilo de Raspberry Pi Imager.
- **[HYDRA-UMC-OPS-AGENT](https://github.com/JuanenRac/HYDRA-UMC-OPS-AGENT)** — coordinador de incidencias de mantenimiento: un rol edge de bajo privilegio recopila un snapshot de inventario/salud saneado, un rol control-plane lo renderiza de solo lectura y pide a un proveedor de IA que sugiera un diagnóstico - nunca aplica un parche ni despliega nada.
- **[HYDRA-UMC-DEV-SERVER](https://github.com/JuanenRac/HYDRA-UMC-DEV-SERVER)** — host de desarrollo reproducible (Raspberry Pi 5 / CM5) que almacena el código del ecosistema y ejecuta tareas acotadas de compilación/pruebas bajo una cola duradera; un rol de desarrollo dedicado, explícitamente distinto de un CM5 operativo.

## 📚 Documentación

Dónde leer más:

* [Base de seguridad del ecosistema](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/SECURITY_BASELINE.md)
* [Modelo de amenazas del ecosistema](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/THREAT_MODEL.md)
* [Historial de cambios de este repositorio](CHANGELOG.md)
* [Licencia de este repositorio](LICENSE.md)

## 🤝 Contribuir y comunidad

* Antes de un pull request ejecuta `HYDRA_UMC_CI=1 py -3 tools/ci_validate.py` (o `HYDRA_UMC_CI=1 python3 tools/ci_validate.py`): debe imprimir `CI_VALIDATION=PASS`. No ejecutes `build.sh` ni `build.bat` para esta comprobación; compilar no es comprobar.
* Los ocho README se escriben desde una sola fuente en HYDRA-UMC-DOCS; no los edites a mano. Cambia la fuente y vuelve a escribirlos con `tools/make_readmes.py`.
* No afirmes en un README lo que no se ha ejecutado: di «simulado» o «sin probar en hardware» cuando esa sea la verdad.
* Mira [CONTRIBUTING.md](CONTRIBUTING.md), el [código de conducta](CODE_OF_CONDUCT.md), [SECURITY.md](SECURITY.md) y [SUPPORT.md](SUPPORT.md).

## 👤 AUTOR

**JuanenRac (Electro Hobby 3D)** · electrohobby3d@gmail.com

## 📜 LICENCIA

GPL-3.0-or-later - [LICENSE](LICENSE).
