#import "@preview/polylux:0.4.0": *
#import "formatting.typ": *

#show: userguide.with(
   plugin-name: "ICU NG",
   plugin-version: "1.2.10",
   platform: "ATAK",
   platform-version: "5.9.0",
)

#tak-slide[
= O que é o ICU NG
#toolbox.side-by-side(columns: (1fr, 8fr))[
#image("plugin_icon.png", width: 90%)
][
O ICU NG transmite a câmara do dispositivo (vídeo e áudio) para um servidor de vídeo por
RTSP, RTSPS ou SRT, com telemetria KLV (MISB ST 0601), e anuncia-a no mapa para
que os restantes utilizadores do ATAK a vejam a partir da sua lista de Video com o seu callsign.

São dois componentes que se instalam em conjunto:
- *Plugin ICU NG* (dentro do ATAK): o botão REC no mapa, o painel de definições e o
  anúncio do vídeo.
- *Aplicação ICU NG Capture*: realiza a transmissão. Continua a transmitir com o ecrã desligado
  ou com outra aplicação aberta, algo que um plugin não consegue fazer por si só.

Sem o ICU NG Capture o plugin transmite ele mesmo, mas o vídeo para ao desligar o
ecrã.
]
]

#tak-slide[
= Instalação
+ Instale o *ICU NG Capture* e depois o plugin *ICU NG*.
+ Abra o ICU NG Capture uma vez a partir da lista de aplicações e aceite as permissões de
  câmara, microfone e notificações. (Caso contrário, serão pedidas na primeira transmissão.)
+ Abra o ATAK e carregue o plugin em Plugins se solicitado.
+ Abra o painel do ICU NG: sob o estado deve constar
  _"Transmissão via ICU NG Capture · continua com o ecrã desligado"_. Se constar
  _"Transmissão via plugin"_, o ATAK não encontrou a aplicação: reinstale-a e reinicie o ATAK.

#toolbox.side-by-side(columns: (1fr, 1fr))[
  #image("2.png", width: 95%)
][
  O painel abre-se a partir do menu de ferramentas do ATAK (_ICU NG_) ou mantendo
  premido o botão REC no mapa.
]
]

#tak-slide[
= Transmitir a partir do mapa: o botão REC
#toolbox.side-by-side(columns: (1fr, 1fr, 5fr))[
  #image("1.png", width: 95%)
][
  #image("4b.png", width: 80%)
][
- *Toque*: inicia ou para a transmissão com as definições guardadas, sem abrir o painel.
- *Manter premido e soltar*: abre o painel.
- *Manter premido e arrastar*: desloca o botão para qualquer ponto do mapa. A
  posição é memorizada.

Estados:
- Anel branco: parado.
- Anel âmbar: a ligar (ou a religar).
- Anel vermelho com ponto intermitente: a transmitir.
- Em caso de falha (URL mal introduzido, servidor em baixo, credenciais), surge um aviso com
  o motivo.
]
]

#tak-slide[
= O painel
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("3.png", width: 100%)
][
- *Pré-visualização* da câmara (também durante a transmissão). Sem transmitir,
  pausa ao fim de um minuto; toque na imagem para retomar.
- *Estado* e componente emissor (ICU NG Capture ou o plugin).
- *Câmara*: traseira, frontal, USB ou *Rede (RTSP)*. Pode ser alterada durante a transmissão, sem cortes.
- *Foto* (na pré-visualização): coloca o fotograma atual no mapa, como um marcador na sua posição com a imagem anexada. Abra o marcador para a ver ou enviar.
- *Qualidade*: resolução, fps, taxa de bits, microfone, gravação.
- *Definições*: ligação ao servidor e KLV.
- *Transmitir / Parar*.

Tudo é guardado no momento: o botão REC transmite com o que o painel tiver.
]
]

#tak-slide[
= Ligação e KLV
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("3b.png", width: 100%)
][
O botão *Definições* abre:
- *Protocolo e URL* do servidor: `rtsp://`, `rtsps://` ou `srt://`. Com SRT selecionado, `udp://host:port` envia sem servidor, *sem encriptação*.
- *QR*: lê o URL do servidor a partir de um código QR.
- *KLV*: envia a telemetria com o vídeo. Por baixo: classificação, país (três letras, p. ex. PRT) e ID da missão (se ficar vazio, é o seu callsign com a data UTC, p. ex. ALFA-1-20261031), incluídos em cada pacote.

_Voltar_ regressa à pré-visualização.
]
]

#tak-slide[
= Qualidade
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("5.png", width: 100%)
][
O botão *Qualidade* abre:
- *Resolução*: 480p, 720p ou 1080p.
- *FPS*: 15, 24 ou 30.
- *Taxa de bits*: _Auto_ (consoante a resolução) ou fixo, de 0,5 a 6 Mbps.
- *Taxa de bits adaptativa*: se a rede não for suficiente (VPN, dados móveis), reduz a
  qualidade em vez de interromper, e aumenta-a quando melhorar.
- *Microfone*: desativado envia silêncio.

A resolução e os fps aplicam-se ao iniciar a transmissão. A taxa de bits, o modo adaptativo e o microfone
mudam no momento, mesmo em plena transmissão.

*Perfil de baixa largura de banda* define com um toque 480p, 15 fps, 250 kbps e sem áudio, para
ligações de rádio ou satélite fracas (em emissão, só mudam o bitrate e o áudio).
]
]

#tak-slide[
= Com o ecrã desligado
#toolbox.side-by-side(columns: (1fr, 1fr))[
  #image("6.png", width: 100%)
][
Durante a transmissão, o ICU NG Capture apresenta esta notificação fixa. A transmissão continua:
- com o ecrã desligado ou o telemóvel no bolso,
- com outra aplicação em primeiro plano,
- mesmo se o ATAK for fechado (ao reabri-lo, o plugin retoma-a).

*Parar* na notificação interrompe a transmissão a partir de qualquer local.

Se o servidor for abaixo ou se perder a ligação à rede, a aplicação tenta novamente a cada poucos segundos e
volta a transmitir automaticamente assim que houver ligação.
]
]

#tak-slide[
= O vídeo no mapa e a telemetria KLV
- Durante a transmissão (RTSP ou SRT), os outros utilizadores do ATAK veem o seu vídeo na respetiva
  lista de *Video*, com o seu *callsign* como nome. O RTSPS não é anunciado: o ATAK não
  suporta a abertura deste tipo de ligação.
- No seu marcador surge um *cone* indicando para onde a câmara está a apontar: tão largo
  como o seu campo de visão e tão longo como a distância ao ponto observado. Os
  outros utilizadores do ATAK também o veem. Sem KLV (câmara USB ou KLV desligado)
  segue a sua direção de deslocação; com a câmara frontal aponta para trás.
- *KLV (MISB ST 0601)*, mais de duas vezes por segundo: a sua posição e altitude, orientação
  da câmara (rumo e inclinação, a partir dos sensores do dispositivo), o seu campo
  de visão, o ponto no terreno para onde está apontada e, quando aponta para
  baixo, os quatro cantos do enquadramento no terreno. Os visualizadores
  compatíveis (o próprio ATAK, entre outros) apresentam estes dados sobre o vídeo
  e no mapa, e podem projetar o vídeo no mapa.
- Por SRT o KLV segue dentro do MPEG-TS, sincronizado com o vídeo (MISB ST 1402). Por RTSP/RTSPS segue como uma faixa RTP separada (RFC 6597).
- *UDP simples* (`udp://`, unicast ou multicast, `?ttl=` 16 por predefinição) transporta o mesmo MPEG-TS que o SRT, sem retransmissão. O vídeo só é oferecido aos outros utilizadores do ATAK quando o endereço é multicast.
- Com *câmara USB* ou com a *fonte de rede* não é enviado KLV: não se sabe para onde está apontada.
- *STANAG 4609*: o KLV inclui o conjunto mínimo completo de metadados MISB ST 0902, com a marcação de segurança (MISB ST 0102: classificação e país), o ID da missão e um identificador estável da câmara e do telemóvel (MISB ST 1204), e cada fotograma contém a sua hora UTC (MISB ST 0604), para que os recetores possam associar imagem e telemetria.
]

#tak-slide[
= Câmara USB e configuração por QR
#toolbox.side-by-side(columns: (1fr, 1fr))[
*Câmara USB (UVC)*

Ligue a câmara, selecione _USB_ no painel e transmita. Da primeira vez o Android pede
autorização para que o ICU NG Capture utilize essa câmara. Se for ligada após iniciar,
a imagem surge automaticamente ao encaixar o cabo.

Com *Transmitir ao ligar uma câmara USB* (Preferências de ferramentas → ICU NG, desativado por predefinição), ligar a câmara inicia a transmissão.
][
*QR do servidor*

O botão *QR* (em _Definições_) lê o URL do servidor a partir de um código QR (por exemplo, gerado
pelo servidor de vídeo) e preenche o protocolo, o URL e, em SRT, a palavra-passe:

`rtsp://[utilizador:palavrapasse@]host:porta/caminho`

`rtsps://[utilizador:palavrapasse@]host:porta/caminho`

`srt://host:porta?streamid=publish:caminho`

Um QR de visualização (`read:`) também serve: o ICU NG publica sempre.
]
]

#tak-slide[
= Fonte de rede (RTSP)
#toolbox.side-by-side(columns: (1fr, 1fr))[
*Vídeo de outro dispositivo*

Selecione _Rede (RTSP)_ no painel e introduza o endereço de um fluxo RTSP na rede
local, por exemplo a transmissão Wi-Fi de uns óculos FPV:

`rtsp://goggles.local:8554/hdzero`

O ICU NG reproduz esse fluxo e transmite-o para o seu servidor como se fosse uma
câmara: o vídeo surge no seu próprio marcador e na lista de vídeos do servidor.
][
*A ter em conta*

- Configuração mais simples: o dispositivo liga-se ao hotspot do telemóvel. O
  telemóvel acede-lhe diretamente e continua a utilizar os dados móveis para o servidor.
- Se a fonte ainda não estiver disponível ou falhar, o ICU NG tenta novamente a cada
  poucos segundos.
- O plugin transmite diretamente, mesmo com o ICU NG Capture instalado.
- Sem KLV: a posição apresentada é a do operador.
]
]

#tak-slide[
= Gravação, gestor de vídeo e configuração por ficheiro
- *Gravar também no telemóvel* (em _Qualidade_, apenas com o ICU NG Capture instalado):
  cada transmissão é também guardada em _Movies/ICU NG_, acessível por USB e a partir de um gestor de ficheiros. A gravação não é interrompida
  se a rede falhar: apenas o envio se volta a ligar. Com os _metadados KLV_ ativados, o ficheiro é um MPEG-TS
  (`.ts`) que transporta o KLV, para ferramentas STANAG 4609 e o leitor de vídeo do ATAK; se estiverem desativados, um MP4.
- *Publicar no gestor de vídeo do TAK Server* (em _Qualidade_, ativado por
  omissão): enquanto transmite, o seu vídeo surge no gestor de vídeo do servidor,
  para que o posto de comando veja todas as transmissões em direto num único local.
  Ao parar, fica marcado como inativo. Apenas com ligações TLS ao servidor.
- *Se a ligação cair*, o plugin tenta novamente de forma autónoma (após 2, 4, 8, 16 s
  e depois a cada 30 s) até premir _Parar_.
- *Configuração por ficheiro `.pref`*: todas as definições do painel podem ser
  distribuídas através de um ficheiro `.pref` (Gestor de importação, pacote de dados
  ou MDM). Aplicam-se de imediato, sem reiniciar o ATAK. Modelo e chaves no repositório:
  `docs/PREF_FILE.md`.
]

#tak-slide[
= Problemas frequentes
- *O painel indica "Transmissão via plugin"*: o ATAK não encontra o ICU NG Capture. Instale-o (ou
  reinstale-o) e reinicie o ATAK.
- *"Não foi possível abrir o ICU NG Capture"*: a aplicação foi desinstalada ou não responde.
  Abra-a uma vez a partir da lista de aplicações.
- *Fica em âmbar*: o servidor não responde e o plugin continua a tentar. Verifique o URL, a rede ou a VPN.
- *"Erro de autenticação"*: utilizador ou palavra-passe do URL incorretos.
- *"O ICU NG Capture não tem permissão para a câmara"*: Definições do Android → Aplicações → ICU NG Capture →
  Permissões.
- *Sem KLV no recetor*: confirme se a caixa KLV está selecionada, se o
  protocolo é RTSP, RTSPS ou SRT e se não se trata de uma câmara USB. Sem posição GPS não é enviado.

#toolbox.side-by-side(columns: (3fr, 2fr))[
  #image("7.png", width: 100%)
][
  Este manual: Settings → Tool Preferences → Specific Tool Preferences → ICU NG.
]
]
