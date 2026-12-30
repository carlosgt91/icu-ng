#import "@preview/polylux:0.4.0": *
#import "formatting.typ": *

#show: userguide.with(
   plugin-name: "ICU NG",
   plugin-version: "1.2.10",
   platform: "ATAK",
   platform-version: "5.9.0",
)

#tak-slide[
= Qué es ICU NG
#toolbox.side-by-side(columns: (1fr, 8fr))[
#image("plugin_icon.png", width: 90%)
][
ICU NG emite la cámara del dispositivo (vídeo y audio) a un servidor de vídeo por
RTSP, RTSPS o SRT, con telemetría KLV (MISB ST 0601), y la anuncia en el mapa para
que el resto de ATAK la vea desde el Reproductor de video con tu callsign.

Son dos piezas que se instalan juntas:
- *Plugin ICU NG* (dentro de ATAK): el botón REC del mapa, el panel de ajustes y el
  anuncio del vídeo.
- *App ICU NG Capture*: hace la emisión. Sigue emitiendo con la pantalla apagada o
  con otra app delante, algo que un plugin no puede hacer por sí solo.

Sin ICU NG Capture el plugin emite él mismo, pero el vídeo se para al apagar la
pantalla.
]
]

#tak-slide[
= Instalación
+ Instala *ICU NG Capture* y después el plugin *ICU NG*.
+ Abre ICU NG Capture una vez desde el cajón de apps y acepta los permisos de
  cámara, micrófono y notificaciones. (Si no, los pide la primera vez que emitas.)
+ Abre ATAK y carga el plugin en Plugins si lo pide.
+ Abre el panel de ICU NG: bajo el estado debe decir
  _"Emite ICU NG Capture · sigue con la pantalla apagada"_. Si dice
  _"Emite el plugin"_, ATAK no ha encontrado la app: reinstálala y reinicia ATAK.

#toolbox.side-by-side(columns: (1fr, 1fr))[
  #image("2.png", width: 95%)
][
  El panel se abre desde el menú de herramientas de ATAK (_ICU NG_) o manteniendo
  pulsado el botón REC del mapa.
]
]

#tak-slide[
= Emitir desde el mapa: el botón REC
#toolbox.side-by-side(columns: (1fr, 1fr, 5fr))[
  #image("1.png", width: 95%)
][
  #image("4b.png", width: 80%)
][
- *Toque*: empieza o para la emisión con los ajustes guardados, sin abrir el panel.
- *Mantener pulsado y soltar*: abre el panel.
- *Mantener pulsado y arrastrar*: mueve el botón a cualquier punto del mapa.
  La posición se recuerda.

Estados:
- Anillo blanco: detenido.
- Anillo ámbar: conectando (o reconectando).
- Anillo rojo con el punto parpadeando: emitiendo.
- Si falla (URL mal escrita, servidor caído, credenciales), aparece un aviso con
  el motivo.
]
]

#tak-slide[
= El panel
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("3.png", width: 100%)
][
- *Vista previa* de la cámara (también mientras emite). Sin emitir, se pausa al
  minuto para ahorrar batería; toca la imagen para reanudarla.
- *Estado* y quién emite (ICU NG Capture o el plugin).
- *Cámara*: trasera, frontal, USB o *Red (RTSP)*. Se puede cambiar emitiendo, sin cortar.
- *Foto* (en la vista previa): coloca el fotograma actual en el mapa, como un marcador en tu posición con la imagen adjunta. Abre el marcador para verla o enviarla.
- *Calidad*: resolución, fps, bitrate, micrófono, grabación.
- *Configuración*: conexión con el servidor y KLV.
- *Emitir / Detener*.

Todo se guarda al momento: el botón REC emite con lo que tenga el panel.
]
]

#tak-slide[
= Conexión y KLV
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("3b.png", width: 100%)
][
El botón *Configuración* abre:
- *Protocolo y URL* del servidor: `rtsp://`, `rtsps://` o `srt://`. Con SRT seleccionado, `udp://host:port` envía sin servidor, *sin cifrar*.
- *QR*: lee la URL del servidor de un código QR.
- *KLV*: envía la telemetría con el vídeo. Debajo: clasificación, país (tres letras, p. ej. ESP) e ID de misión (si lo dejas vacío, es tu callsign con la fecha UTC, p. ej. ALFA-1-20261031), que van en cada paquete.

_Atrás_ vuelve a la vista previa.
]
]

#tak-slide[
= Calidad
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("5.png", width: 100%)
][
El botón *Calidad* abre:
- *Resolución*: 480p, 720p o 1080p.
- *FPS*: 15, 24 o 30.
- *Bitrate*: _Auto_ (según resolución) o fijo, de 0,5 a 6 Mbps.
- *Bitrate adaptativo*: si la red no da para más (VPN, datos móviles), baja la
  calidad en vez de cortarse, y la sube cuando mejora.
- *Micrófono*: desactivado envía silencio.

Resolución y fps se aplican al empezar a emitir. Bitrate, adaptativo y micrófono
cambian al momento, también en plena emisión.

*Perfil de poco ancho de banda* pone de un toque 480p, 15 fps, 250 kbps y sin audio, para
enlaces débiles de radio o satélite (emitiendo, solo cambian bitrate y audio).
]
]

#tak-slide[
= Con la pantalla apagada
#toolbox.side-by-side(columns: (1fr, 1fr))[
  #image("6.png", width: 100%)
][
Mientras emite, ICU NG Capture muestra esta notificación fija. La emisión sigue:
- con la pantalla apagada o el dispositivo en el bolsillo,
- con otra app delante,
- incluso si ATAK se cierra (al volver a abrirlo, el plugin la retoma).

*Detener* en la notificación para la emisión desde cualquier sitio.

Si el servidor se cae o se pierde la red, la app reintenta cada pocos segundos y
vuelve a emitir sola cuando hay conexión.
]
]

#tak-slide[
= El vídeo en el mapa y la telemetría KLV
- Mientras emites (RTSP o SRT), el resto de usuarios de ATAK ven tu vídeo en el
  *Reproductor de video*, con tu *callsign* como nombre. RTSPS no se anuncia: ATAK no
  sabe abrir ese tipo de enlace.
- En tu marcador aparece un *cono* que muestra hacia dónde mira la cámara: tan ancho como su
  campo de visión y tan largo como la distancia al punto al que mira. Los demás
  usuarios de ATAK también lo ven. Sin KLV (cámara USB o KLV desactivado) sigue
  tu dirección de marcha; con la frontal apunta hacia atrás.
- *KLV (MISB ST 0601)*, más de dos veces por segundo: tu posición y altitud, hacia dónde
  apunta la cámara (rumbo e inclinación, de los sensores del dispositivo), su campo
  de visión, el punto del terreno al que mira y, si la cámara mira hacia abajo, las
  cuatro esquinas del encuadre sobre el terreno. Los visores compatibles (el propio
  ATAK, entre otros) lo muestran sobre el vídeo y en el mapa, y pueden proyectar
  ("planchar") el vídeo sobre el mapa.
- Por SRT el KLV viaja dentro del MPEG-TS, sincronizado con el vídeo (MISB ST 1402). Por RTSP/RTSPS viaja como una pista RTP aparte (RFC 6597).
- *UDP plano* (`udp://`, unicast o multicast, `?ttl=` por defecto 16) lleva el mismo MPEG-TS que SRT, sin retransmisión. A los demás usuarios de ATAK solo se les ofrece el vídeo cuando la dirección es multicast.
- Con *cámara USB* o con la *fuente de red* no se envía KLV: no se sabe hacia dónde apunta.
- *STANAG 4609*: el KLV incluye el conjunto mínimo de metadatos MISB ST 0902 completo, con el marcado de seguridad (MISB ST 0102: clasificación y país), el ID de misión y un identificador estable de la cámara y del teléfono (MISB ST 1204), y cada fotograma lleva su hora UTC (MISB ST 0604), para que los receptores puedan sincronizar imagen y telemetría.
]

#tak-slide[
= Cámara USB y configuración por QR
#toolbox.side-by-side(columns: (1fr, 1fr))[
*Cámara USB (UVC)*

Conecta la cámara, elige _USB_ en el panel y emite. La primera vez Android pide
permiso para que ICU NG Capture use esa cámara. Si se conecta después de empezar,
la imagen aparece sola al enchufarla.

Con *Emitir al conectar una cámara USB* (Preferencias de herramientas → ICU NG, desactivado por defecto), al enchufar la cámara empieza la emisión.
][
*QR del servidor*

El botón *QR* (en _Configuración_) lee la URL del servidor de un código QR (por ejemplo, el que genera
el servidor de vídeo) y rellena protocolo, URL y, en SRT, el passphrase:

`rtsp://[usuario:clave@]host:puerto/ruta`

`rtsps://[usuario:clave@]host:puerto/ruta`

`srt://host:puerto?streamid=publish:ruta`

Un QR de _ver_ (`read:`) vale también: ICU NG siempre publica.
]
]

#tak-slide[
= Fuente de red (RTSP)
#toolbox.side-by-side(columns: (1fr, 1fr))[
*Vídeo de otro equipo*

Elige _Red (RTSP)_ en el panel y escribe la dirección de un stream RTSP de la red
local, por ejemplo la emisión WiFi de unas gafas FPV:

`rtsp://goggles.local:8554/hdzero`

ICU NG reproduce ese stream y lo emite a tu servidor como si fuera una cámara: el
vídeo aparece en tu propio marcador y en la lista de vídeos del servidor.
][
*Conviene saber*

- Lo más sencillo: el equipo se une a la zona WiFi del propio móvil. El móvil lo
  ve directamente y sigue usando los datos móviles para el servidor.
- Si la fuente aún no está o se corta, ICU NG reintenta cada pocos segundos.
- La emite el propio plugin, también con ICU NG Capture instalada.
- Sin KLV: la posición que se muestra es la del operador.
]
]

#tak-slide[
= Grabación, gestor de vídeo y configuración por fichero
- *Grabar también en el teléfono* (en _Calidad_, solo con ICU NG Capture instalada):
  cada emisión se guarda además en _Movies/ICU NG_, accesible por USB y desde un gestor de ficheros. La grabación no se corta
  aunque se caiga la red: solo se reconecta el envío. Con los _metadatos KLV_ activados, el fichero es un MPEG-TS
  (`.ts`) que lleva el KLV, para herramientas STANAG 4609 y el reproductor de video de ATAK; si están desactivados, un MP4.
- *Publicar en el gestor de vídeo del TAK Server* (en _Calidad_, activado por
  defecto): mientras emites, tu vídeo aparece en el gestor de vídeo del servidor,
  para que el puesto de mando vea todos los vídeos activos en un solo sitio. Al
  parar queda como inactivo. Solo con conexión TLS al servidor.
- *Si se cae la conexión*, el plugin reintenta solo (a los 2, 4, 8, 16 s y luego
  cada 30 s) hasta que pulses _Detener_.
- *Configuración por fichero `.pref`*: todos los ajustes del panel se pueden
  repartir con un `.pref` (Gestor de importación, paquete de datos o MDM). Se
  aplican al momento, sin reiniciar ATAK. Plantilla y claves en el repositorio:
  `docs/PREF_FILE.md`.
]

#tak-slide[
= Problemas frecuentes
- *El panel dice "Emite el plugin"*: ATAK no ve ICU NG Capture. Instálala (o
  reinstálala) y reinicia ATAK.
- *"No se pudo abrir ICU NG Capture"*: la app se ha desinstalado o no responde.
  Ábrela una vez desde el cajón de apps.
- *Se queda en ámbar*: el servidor no contesta y el plugin sigue reintentando. Revisa la URL, la red o la VPN.
- *"Error de autenticación"*: usuario o clave de la URL incorrectos.
- *"ICU NG Capture no tiene permiso de cámara"*: Ajustes de Android → Apps → ICU NG Capture →
  Permisos.
- *Sin KLV en el receptor*: comprueba que la casilla KLV esté marcada, que el
  protocolo sea RTSP, RTSPS o SRT y que no sea cámara USB. Sin posición GPS no se envía.

#toolbox.side-by-side(columns: (3fr, 2fr))[
  #image("7.png", width: 100%)
][
  Este manual: Configuraciones → Preferencias de herramientas → Configuración específica de herramienta → ICU NG.
]
]
