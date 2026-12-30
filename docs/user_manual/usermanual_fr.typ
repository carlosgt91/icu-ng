#import "@preview/polylux:0.4.0": *
#import "formatting.typ": *

#show: userguide.with(
   plugin-name: "ICU NG",
   plugin-version: "1.2.10",
   platform: "ATAK",
   platform-version: "5.9.0",
)

#tak-slide[
= Qu'est-ce qu'ICU NG
#toolbox.side-by-side(columns: (1fr, 8fr))[
#image("plugin_icon.png", width: 90%)
][
ICU NG diffuse la caméra de l'appareil (vidéo et audio) vers un serveur vidéo via
RTSP, RTSPS ou SRT, avec télémétrie KLV (MISB ST 0601), et l'annonce sur la carte
afin que les autres utilisateurs d'ATAK la voient depuis le Lecteur vidéo avec votre callsign.

Il se compose de deux éléments installés ensemble :
- *Plugin ICU NG* (dans ATAK) : le bouton REC sur la carte, le panneau de configuration et
  l'annonce vidéo.
- *Application ICU NG Capture* : effectue la diffusion. Elle continue de diffuser avec l'écran éteint
  ou lorsqu'une autre application est au premier plan, ce qu'un plugin ne peut pas faire seul.

Sans ICU NG Capture, le plugin diffuse lui-même, mais la vidéo s'arrête dès que l'écran
s'éteint.
]
]

#tak-slide[
= Installation
+ Installez *ICU NG Capture*, puis le plugin *ICU NG*.
+ Ouvrez ICU NG Capture une première fois depuis le tiroir d'applications et acceptez les autorisations
  pour la caméra, le microphone et les notifications. (Sinon, elles vous seront demandées lors de la première diffusion.)
+ Ouvrez ATAK et chargez le plugin dans Plugins si cela vous est demandé.
+ Ouvrez le panneau ICU NG : sous l'état, il doit être indiqué
  _"Diffusion via ICU NG Capture · continue avec l'écran éteint"_. S'il est indiqué
  _"Diffusion via le plugin"_, ATAK n'a pas détecté l'application : réinstallez-la et redémarrez ATAK.

#toolbox.side-by-side(columns: (1fr, 1fr))[
  #image("2.png", width: 95%)
][
  Le panneau s'ouvre depuis le menu des outils d'ATAK (_ICU NG_) ou en maintenant
  le bouton REC enfoncé sur la carte.
]
]

#tak-slide[
= Diffuser depuis la carte : le bouton REC
#toolbox.side-by-side(columns: (1fr, 1fr, 5fr))[
  #image("1.png", width: 95%)
][
  #image("4b.png", width: 80%)
][
- *Appui simple* : démarre ou arrête la diffusion avec les paramètres enregistrés, sans ouvrir le panneau.
- *Appui long et relâchement* : ouvre le panneau.
- *Appui long et glissement* : déplace le bouton n’importe où sur la carte. La
  position est mémorisée.

États :
- Anneau blanc : arrêté.
- Anneau ambre : connexion (ou reconnexion) en cours.
- Anneau rouge avec point clignotant : en cours de diffusion.
- En cas d'échec (URL mal orthographiée, serveur inaccessible, identifiants), un avis en indique
  la cause.
]
]

#tak-slide[
= Le panneau
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("3.png", width: 100%)
][
- *Aperçu* de la caméra (également pendant la diffusion). Sans diffusion, il se
  met en pause après une minute ; touchez l’image pour le reprendre.
- *État* et qui diffuse (ICU NG Capture ou le plugin).
- *Caméra* : arrière, avant, USB ou *Réseau (RTSP)*. Peut être changée en cours de diffusion, sans coupure.
- *Photo* (sur l'aperçu) : place l'image actuelle sur la carte, sous forme de marqueur à votre position avec la photo jointe. Ouvrez le marqueur pour la voir ou l'envoyer.
- *Qualité* : résolution, fps, débit, microphone, enregistrement.
- *Paramètres* : connexion au serveur et KLV.
- *Diffuser / Arrêter*.

Tout est enregistré instantanément : le bouton REC diffuse avec ce que contient le panneau.
]
]

#tak-slide[
= Connexion et KLV
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("3b.png", width: 100%)
][
Le bouton *Paramètres* ouvre :
- *Protocole et URL* du serveur : `rtsp://`, `rtsps://` ou `srt://`. Avec SRT sélectionné, `udp://host:port` envoie sans serveur, *non chiffré*.
- *QR* : lit l'URL du serveur à partir d'un code QR.
- *KLV* : envoie la télémétrie avec la vidéo. En dessous : classification, pays (trois lettres, p. ex. FRA) et ID de mission (laissé vide, c'est votre callsign suivi de la date UTC, p. ex. ALFA-1-20261031), inclus dans chaque paquet.

_Retour_ revient à l'aperçu.
]
]

#tak-slide[
= Qualité
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("5.png", width: 100%)
][
Le bouton *Qualité* ouvre :
- *Résolution* : 480p, 720p ou 1080p.
- *FPS* : 15, 24 ou 30.
- *Débit* : _Auto_ (selon la résolution) ou fixe, de 0,5 à 6 Mbps.
- *Débit adaptatif* : si le réseau est limité (VPN, données mobiles), il réduit la
  qualité au lieu de couper, et l'augmente dès qu'il s'améliore.
- *Microphone* : désactivé, il transmet du silence.

La résolution et les fps s'appliquent au début de la diffusion. Le débit, le débit adaptatif et le microphone
changent instantanément, même en pleine diffusion.

*Profil bas débit* règle en un appui 480p, 15 images/s, 250 kbit/s et sans son, pour les liaisons
radio ou satellite faibles (en cours de diffusion, seuls le débit et le son changent).
]
]

#tak-slide[
= Avec l'écran éteint
#toolbox.side-by-side(columns: (1fr, 1fr))[
  #image("6.png", width: 100%)
][
Pendant la diffusion, ICU NG Capture affiche cette notification persistante. La diffusion continue :
- avec l'écran éteint ou l'appareil dans la poche,
- lorsqu'une autre application est au premier plan,
- même si ATAK est fermé (à sa réouverture, le plugin reprend la diffusion).

*Arrêter* dans la notification interrompt la diffusion depuis n'importe où.

Si le serveur tombe ou si la connexion réseau est perdue, l'application réessaie toutes les quelques secondes et
reprend automatiquement la diffusion dès le rétablissement de la connexion.
]
]

#tak-slide[
= La vidéo sur la carte et la télémétrie KLV
- Pendant la diffusion (RTSP ou SRT), les autres utilisateurs d'ATAK voient votre vidéo dans le
  *Lecteur vidéo*, avec votre *callsign* comme nom. RTSPS n'est pas annoncé : ATAK ne
  sait pas ouvrir ce type de lien.
- Un *cône* apparaît sur votre marqueur indiquant la direction visée par la caméra : aussi large
  que son champ de vision et aussi long que la distance au point visé. Les autres
  utilisateurs d'ATAK le voient aussi. Sans KLV (caméra USB ou KLV désactivé), il
  suit votre direction de déplacement ; avec la caméra avant, il pointe vers l'arrière.
- *KLV (MISB ST 0601)*, plus de deux fois par seconde : votre position et altitude, direction
  de la caméra (cap et inclinaison, issus des capteurs de l'appareil), son champ
  de vision, le point au sol visé et, quand la caméra regarde vers le bas, les
  quatre coins du cadre au sol. Les visionneuses compatibles (notamment ATAK
  lui-même) l'affichent en surimpression sur la vidéo et sur la carte, et peuvent
  projeter la vidéo sur la carte.
- Par SRT, le KLV voyage dans le MPEG-TS, synchronisé avec la vidéo (MISB ST 1402). Par RTSP/RTSPS, il voyage comme une piste RTP distincte (RFC 6597).
- *UDP simple* (`udp://`, unicast ou multicast, `?ttl=` 16 par défaut) transporte le même MPEG-TS que SRT, sans retransmission. La vidéo n'est proposée aux autres utilisateurs d'ATAK que lorsque l'adresse est multicast.
- Avec une *caméra USB* ou la *source réseau*, le KLV n'est pas envoyé : on ne sait pas vers où elle pointe.
- *STANAG 4609* : le KLV contient l'ensemble minimal complet de métadonnées MISB ST 0902, dont le marquage de sécurité (MISB ST 0102 : classification et pays), l'ID de mission et un identifiant stable de la caméra et du téléphone (MISB ST 1204), et chaque image vidéo porte son heure UTC (MISB ST 0604), pour que les récepteurs puissent associer image et télémétrie.
]

#tak-slide[
= Caméra USB et configuration par QR
#toolbox.side-by-side(columns: (1fr, 1fr))[
*Caméra USB (UVC)*

Branchez la caméra, choisissez _USB_ dans le panneau et diffusez. La première fois, Android demande
l'autorisation pour qu'ICU NG Capture utilise cette caméra. Si elle est connectée après avoir commencé,
l'image apparaît d'elle-même dès le branchement.

Avec *Diffuser au branchement d'une caméra USB* (Préférences des outils → ICU NG, désactivé par défaut), brancher la caméra lance la diffusion.
][
*QR du serveur*

Le bouton *QR* (dans _Paramètres_) lit l'URL du serveur à partir d'un code QR (par exemple, généré
par le serveur vidéo) et renseigne le protocole, l'URL et, pour SRT, la passphrase :

`rtsp://[utilisateur:motdepasse@]host:port/chemin`

`rtsps://[utilisateur:motdepasse@]host:port/chemin`

`srt://host:port?streamid=publish:chemin`

Un QR de visionnage (`read:`) convient aussi : ICU NG publie toujours.
]
]

#tak-slide[
= Source réseau (RTSP)
#toolbox.side-by-side(columns: (1fr, 1fr))[
*Vidéo d'un autre appareil*

Choisissez _Réseau (RTSP)_ dans le panneau et saisissez l'adresse d'un flux RTSP
sur le réseau local, par exemple le retour vidéo Wi-Fi d'un masque FPV :

`rtsp://goggles.local:8554/hdzero`

ICU NG lit ce flux et le diffuse vers votre serveur comme s'il s'agissait d'une
caméra : la vidéo apparaît sur votre propre marqueur et dans la liste des vidéos
du serveur.
][
*Bon à savoir*

- Configuration la plus simple : l'appareil rejoint le point d'accès du téléphone.
  Le téléphone l'atteint directement et continue d'utiliser les données mobiles
  pour le serveur.
- Si la source n'est pas encore disponible ou est coupée, ICU NG réessaie toutes
  les quelques secondes.
- Le plugin diffuse lui-même, même avec ICU NG Capture installée.
- Pas de KLV : la position affichée est celle de l'opérateur.
]
]

#tak-slide[
= Enregistrement, gestionnaire de flux vidéo et configuration par fichier
- *Enregistrer aussi sur le téléphone* (dans _Qualité_, uniquement avec ICU NG Capture installée) :
  chaque diffusion est également enregistrée dans _Movies/ICU NG_, accessible via USB et depuis un gestionnaire de fichiers.
  L'enregistrement ne s'interrompt pas en cas de perte de réseau : seule l'émission se
  reconnecte. Avec les _métadonnées KLV_ activées, le fichier est un MPEG-TS (`.ts`) qui transporte le KLV,
  pour les outils STANAG 4609 et le lecteur vidéo d'ATAK ; lorsqu'elles sont désactivées, c'est un MP4.
- *Publier dans le gestionnaire de flux vidéo du TAK Server* (dans _Qualité_, activé par
  défaut) : pendant la diffusion, votre vidéo apparaît dans le gestionnaire de flux
  vidéo du serveur, permettant au poste de commandement de centraliser tous les flux
  en direct. À l'arrêt, elle passe en statut inactif. Connexions serveur TLS uniquement.
- *Si la connexion est perdue*, le plugin réessaie automatiquement (après 2, 4, 8, 16 s,
  puis toutes les 30 s) jusqu'à ce que vous appuyiez sur _Arrêter_.
- *Configuration par fichier `.pref`* : tous les paramètres du panneau peuvent être
  déployés via un fichier `.pref` (Gestionnaire d'importation, paquet de données ou MDM).
  Ils s'appliquent immédiatement, sans redémarrer ATAK. Modèle et clés dans le dépôt :
  `docs/PREF_FILE.md`.
]

#tak-slide[
= Problèmes fréquents
- *Le panneau indique "Diffusion via le plugin"*: ATAK ne détecte pas ICU NG Capture. Installez-la (ou
  réinstallez-la) et redémarrez ATAK.
- *"Impossible d'ouvrir ICU NG Capture"*: l'application a été désinstallée ou ne répond pas.
  Ouvrez-la une fois depuis le tiroir d'applications.
- *Reste ambre*: le serveur ne répond pas et le plugin continue de réessayer. Vérifiez l'URL, le réseau ou le VPN.
- *"Erreur d'authentification"*: nom d'utilisateur ou mot de passe incorrect dans l'URL.
- *"ICU NG Capture ne dispose pas de l'autorisation caméra"*: Paramètres Android → Applications → ICU NG Capture →
  Autorisations.
- *Pas de KLV sur le récepteur*: vérifiez que la case KLV est cochée, que le
  protocole est RTSP, RTSPS ou SRT et qu'il ne s'agit pas d'une caméra USB. Sans position GPS, rien n'est envoyé.

#toolbox.side-by-side(columns: (3fr, 2fr))[
  #image("7.png", width: 100%)
][
  Ce manuel : Réglages → Préférences d'outils → Specific Tool Preferences → ICU NG.
]
]
