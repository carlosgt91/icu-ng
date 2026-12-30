#import "@preview/polylux:0.4.0": *
#import "formatting.typ": *

#show: userguide.with(
   plugin-name: "ICU NG",
   plugin-version: "1.2.10",
   platform: "ATAK",
   platform-version: "5.9.0",
)

#tak-slide[
= Was ist ICU NG
#toolbox.side-by-side(columns: (1fr, 8fr))[
#image("plugin_icon.png", width: 90%)
][
ICU NG streamt die Gerätekamera (Video und Audio) über RTSP, RTSPS oder SRT an einen
Videoserver, mit KLV-Telemetrie (MISB ST 0601), und kündigt sie auf der Karte an,
damit andere ATAK-Benutzer sie in ihrer Video-Liste unter Ihrem Callsign sehen können.

Es besteht aus zwei Komponenten, die zusammen installiert werden:
- *Plugin ICU NG* (in ATAK): die REC-Schaltfläche auf der Karte, das Einstellungsfenster und
  die Videoankündigung.
- *App ICU NG Capture*: übernimmt das Streaming. Sie streamt auch bei ausgeschaltetem Bildschirm
  oder mit einer anderen App im Vordergrund weiter – was ein Plugin allein nicht kann.

Ohne ICU NG Capture streamt das Plugin selbst, aber das Video stoppt beim Ausschalten
des Bildschirms.
]
]

#tak-slide[
= Installation
+ Installieren Sie *ICU NG Capture* und danach das Plugin *ICU NG*.
+ Öffnen Sie ICU NG Capture einmalig aus der App-Übersicht und akzeptieren Sie die Berechtigungen für
  Kamera, Mikrofon und Benachrichtigungen. (Andernfalls werden sie beim ersten Streamen abgefragt.)
+ Öffnen Sie ATAK und laden Sie das Plugin unter Plugins, falls dazu aufgefordert.
+ Öffnen Sie das ICU NG-Bedienfeld: Unter dem Status sollte stehen
  _"Stream über ICU NG Capture · läuft bei ausgeschaltetem Bildschirm weiter"_. Steht dort
  _"Stream über Plugin"_, hat ATAK die App nicht gefunden: Installieren Sie sie erneut und starten Sie ATAK neu.

#toolbox.side-by-side(columns: (1fr, 1fr))[
  #image("2.png", width: 95%)
][
  Das Bedienfeld wird über das Werkzeugmenü von ATAK (_ICU NG_) oder durch langes
  Drücken der REC-Schaltfläche auf der Karte geöffnet.
]
]

#tak-slide[
= Streamen von der Karte: die REC-Schaltfläche
#toolbox.side-by-side(columns: (1fr, 1fr, 5fr))[
  #image("1.png", width: 95%)
][
  #image("4b.png", width: 80%)
][
- *Tippen*: Startet oder stoppt den Stream mit den gespeicherten Einstellungen, ohne das Bedienfeld zu öffnen.
- *Gedrückt halten und loslassen*: Öffnet das Bedienfeld.
- *Gedrückt halten und ziehen*: Verschiebt die Schaltfläche an eine beliebige
  Stelle der Karte. Die Position wird gespeichert.

Status:
- Weißer Ring: Gestoppt.
- Bernsteinfarbener Ring: Verbindung wird hergestellt (oder wiederhergestellt).
- Roter Ring mit blinkendem Punkt: Streaming.
- Bei einem Fehler (falsche URL, Server nicht erreichbar, Zugangsdaten) erscheint ein Hinweis mit
  dem Grund.
]
]

#tak-slide[
= Das Bedienfeld
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("3.png", width: 100%)
][
- *Kameravorschau* (auch während des Streamings). Ohne Stream pausiert sie nach
  einer Minute; Bild antippen, um fortzufahren.
- *Status* und wer streamt (ICU NG Capture oder das Plugin).
- *Kamera*: Rückkamera, Frontkamera, USB oder *Netzwerk (RTSP)*. Kann während des Streamings ohne Unterbrechung gewechselt werden.
- *Foto* (in der Vorschau): legt das aktuelle Bild auf der Karte ab, als Markierung an Ihrer Position mit angehängtem Bild. Öffnen Sie die Markierung, um es anzusehen oder zu senden.
- *Qualität*: Auflösung, fps, Bitrate, Mikrofon, Aufnahme.
- *Einstellungen*: Serververbindung und KLV.
- *Streamen / Stoppen*.

Alles wird sofort gespeichert: Die REC-Schaltfläche streamt mit dem, was das Bedienfeld enthält.
]
]

#tak-slide[
= Verbindung und KLV
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("3b.png", width: 100%)
][
Die Schaltfläche *Einstellungen* öffnet:
- *Protokoll und URL* des Servers: `rtsp://`, `rtsps://` oder `srt://`. Bei ausgewähltem SRT sendet `udp://host:port` ohne Server, *unverschlüsselt*.
- *QR*: Liest die Server-URL aus einem QR-Code.
- *KLV*: Sendet die Telemetrie mit dem Video. Darunter: Klassifizierung, Land (drei Buchstaben, z. B. DEU) und Missions-ID (falls leer: Ihr Callsign mit dem UTC-Datum, z. B. ALFA-1-20261031), die in jedem Paket stehen.

_Zurück_ kehrt zur Vorschau zurück.
]
]

#tak-slide[
= Qualität
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("5.png", width: 100%)
][
Die Schaltfläche *Qualität* öffnet:
- *Auflösung*: 480p, 720p oder 1080p.
- *FPS*: 15, 24 oder 30.
- *Bitrate*: _Auto_ (je nach Auflösung) oder fest, von 0,5 bis 6 Mbps.
- *Adaptive Bitrate*: Reicht die Netzwerkbandbreite nicht aus (VPN, Mobilfunk), wird die
  Qualität verringert statt abzubrechen, und bei besserer Verbindung wieder angehoben.
- *Mikrofon*: Deaktiviert sendet Stille.

Auflösung und fps werden beim Starten des Streams angewendet. Bitrate, adaptive Bitrate und Mikrofon
ändern sich sofort, auch mitten im Stream.

*Profil für geringe Bandbreite* stellt mit einem Tippen 480p, 15 fps, 250 kbps und ohne Ton ein,
für schwache Funk- oder Satellitenverbindungen (im laufenden Stream ändern sich nur Bitrate und Ton).
]
]

#tak-slide[
= Bei ausgeschaltetem Bildschirm
#toolbox.side-by-side(columns: (1fr, 1fr))[
  #image("6.png", width: 100%)
][
Während des Streamings zeigt ICU NG Capture diese dauerhafte Benachrichtigung an. Der Stream läuft weiter:
- bei ausgeschaltetem Bildschirm oder mit dem Gerät in der Tasche,
- mit einer anderen App im Vordergrund,
- selbst wenn ATAK geschlossen wird (beim erneuten Öffnen übernimmt das Plugin wieder die Steuerung).

*Stoppen* in der Benachrichtigung beendet das Streaming von überall aus.

Fällt der Server aus oder geht die Netzwerkverbindung verloren, versucht es die App alle paar Sekunden
erneut und streamt automatisch weiter, sobald eine Verbindung besteht.
]
]

#tak-slide[
= Video auf der Karte und KLV-Telemetrie
- Während des Streamings (RTSP oder SRT) sehen andere ATAK-Benutzer Ihr Video in ihrer
  *Video*-Liste mit Ihrem *callsign* als Namen. RTSPS wird nicht angekündigt: ATAK
  kann diese Art von Verknüpfung nicht öffnen.
- Auf Ihrer Markierung erscheint ein *Kegel*, der die Blickrichtung der Kamera anzeigt: so breit
  wie ihr Sichtfeld und so lang wie die Entfernung zum anvisierten Punkt. Andere
  ATAK-Benutzer sehen ihn ebenfalls. Ohne KLV (USB-Kamera oder KLV aus) folgt er
  Ihrer Bewegungsrichtung; bei der Frontkamera zeigt er nach hinten.
- *KLV (MISB ST 0601)*, mehr als zweimal pro Sekunde: Ihre Position und Höhe, Ausrichtung
  der Kamera (Kurs und Neigung über die Gerätesensoren), Sichtfeld, der
  anvisierte Geländepunkt und, wenn die Kamera nach unten zeigt, die vier
  Bildecken auf dem Gelände. Kompatible Betrachter (unter anderem ATAK selbst)
  blenden dies über dem Video und auf der Karte ein und können das Video auf die
  Karte projizieren.
- Über SRT wird das KLV synchronisiert mit dem Video im MPEG-TS übertragen (MISB ST 1402). Über RTSP/RTSPS wird es als eigene RTP-Spur übertragen (RFC 6597).
- *Einfaches UDP* (`udp://`, Unicast oder Multicast, `?ttl=` standardmäßig 16) überträgt dasselbe MPEG-TS wie SRT, ohne erneute Übertragung. Anderen ATAK-Benutzern wird das Video nur angeboten, wenn die Adresse Multicast ist.
- Bei einer *USB-Kamera* oder der *Netzwerkquelle* wird kein KLV gesendet: Die Ausrichtung der Kamera ist unbekannt.
- *STANAG 4609*: Das KLV enthält den vollständigen Mindestmetadatensatz nach MISB ST 0902, darunter die Sicherheitskennzeichnung (MISB ST 0102: Klassifizierung und Land), die Missions-ID und eine stabile Kennung für Kamera und Telefon (MISB ST 1204), und jedes Videobild trägt seine UTC-Zeit (MISB ST 0604), damit Empfänger Bild und Telemetrie zuordnen können.
]

#tak-slide[
= USB-Kamera und QR-Konfiguration
#toolbox.side-by-side(columns: (1fr, 1fr))[
*USB-Kamera (UVC)*

Schließen Sie die Kamera an, wählen Sie _USB_ im Bedienfeld und starten Sie das Streaming. Beim ersten Mal bittet Android um
die Erlaubnis, dass ICU NG Capture diese Kamera verwenden darf. Wird sie erst nach dem Start angeschlossen,
erscheint das Bild automatisch beim Einstecken.

Mit *Beim Anschließen einer USB-Kamera senden* (Werkzeugeinstellungen → ICU NG, standardmäßig aus) startet die Übertragung beim Einstecken der Kamera.
][
*Server-QR-Code*

Die Schaltfläche *QR* (in _Einstellungen_) liest die Server-URL aus einem QR-Code (z. B. vom
Videoserver generiert) und füllt Protokoll, URL sowie bei SRT die Passphrase aus:

`rtsp://[benutzer:passwort@]host:port/pfad`

`rtsps://[benutzer:passwort@]host:port/pfad`

`srt://host:port?streamid=publish:pfad`

Ein QR-Code zum Anzeigen (`read:`) funktioniert ebenfalls: ICU NG veröffentlicht immer.
]
]

#tak-slide[
= Netzwerkquelle (RTSP)
#toolbox.side-by-side(columns: (1fr, 1fr))[
*Video eines anderen Geräts*

Wählen Sie _Netzwerk (RTSP)_ im Bedienfeld und geben Sie die Adresse eines
RTSP-Streams im lokalen Netzwerk ein, zum Beispiel die WLAN-Live-Ansicht einer
FPV-Brille:

`rtsp://goggles.local:8554/hdzero`

ICU NG gibt diesen Stream wieder und überträgt ihn wie eine Kamera an Ihren
Server: Das Video erscheint auf Ihrer eigenen Markierung und in der Videoliste des
Servers.
][
*Gut zu wissen*

- Einfachste Einrichtung: Das Gerät verbindet sich mit dem Hotspot des Telefons.
  Das Telefon erreicht es direkt und nutzt weiterhin mobile Daten für den Server.
- Ist die Quelle noch nicht verfügbar oder bricht ab, versucht ICU NG es alle
  paar Sekunden erneut.
- Das Plugin streamt selbst, auch wenn ICU NG Capture installiert ist.
- Kein KLV: Die angezeigte Position ist die des Bedieners.
]
]

#tak-slide[
= Aufnahme, Video-Feed-Manager und Konfiguration per Datei
- *Auch auf dem Telefon aufnehmen* (in _Qualität_, nur mit installiertem ICU NG Capture):
  Jeder Stream wird zusätzlich in _Movies/ICU NG_ gespeichert, erreichbar über USB und über einen Dateimanager. Die Aufnahme läuft
  weiter, wenn das Netzwerk ausfällt: Nur die Übertragung verbindet sich neu. Mit aktivierten _KLV-Metadaten_ ist die Datei ein MPEG-TS
  (`.ts`) mit KLV, für STANAG 4609-Tools und den Video-Player von ATAK; ohne sie ein MP4.
- *Im Video-Feed-Manager des TAK Servers auflisten* (in _Qualität_, standardmäßig
  aktiviert): Während des Streamens erscheint Ihr Video im Video-Feed-Manager des
  Servers, sodass der Gefechtsstand alle Live-Feeds an einem Ort sieht. Beim Beenden
  wird es als inaktiv markiert. Nur bei TLS-Serververbindungen.
- *Bricht die Verbindung ab*, versucht es das Plugin selbstständig erneut (nach 2, 4, 8, 16 s,
  dann alle 30 s), bis Sie auf _Stoppen_ tippen.
- *Konfiguration per `.pref`-Datei*: Alle Einstellungen des Bedienfelds können über eine
  `.pref`-Datei verteilt werden (Import-Manager, Datenpaket oder MDM). Sie werden sofort
  ohne Neustart von ATAK angewendet. Vorlage und Schlüssel im Repository: `docs/PREF_FILE.md`.
]

#tak-slide[
= Häufige Probleme
- *Das Bedienfeld zeigt "Stream über Plugin"*: ATAK erkennt ICU NG Capture nicht. Installieren (oder
  reinstallieren) Sie die App und starten Sie ATAK neu.
- *"ICU NG Capture konnte nicht geöffnet werden"*: Die App wurde deinstalliert oder antwortet nicht.
  Öffnen Sie sie einmalig aus der App-Übersicht.
- *Bleibt bernsteinfarben*: Der Server antwortet nicht und das Plugin versucht es weiter. Prüfen Sie URL, Netzwerk oder VPN.
- *"Authentifizierungsfehler"*: Benutzername oder Passwort in der URL falsch.
- *"ICU NG Capture hat keine Kameraberechtigung"*: Android-Einstellungen → Apps → ICU NG Capture →
  Berechtigungen.
- *Kein KLV beim Empfänger*: Prüfen Sie, ob das KLV-Kontrollkästchen aktiviert ist, das
  Protokoll RTSP, RTSPS oder SRT verwendet wird und keine USB-Kamera angeschlossen ist. Ohne GPS-Position wird kein KLV gesendet.

#toolbox.side-by-side(columns: (3fr, 2fr))[
  #image("7.png", width: 100%)
][
  Dieses Handbuch: Einstellungen → Werkzeugeinstellungen → Spezifische Werkzeugeinstellungen → ICU NG.
]
]
