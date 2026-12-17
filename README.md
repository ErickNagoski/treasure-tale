# Treasure Tale (Game3T)

Jogo 2D de aventura pirata feito em **Java com libGDX**, desenvolvido durante o ensino técnico (2019) em grupo com Artur, Erica e Jenifer.
São duas fases, cada uma com mecânica própria, mais menu com baús, tela de configuração de volume e recorde salvo.

## A história

John Rackham, o Calico Jack, é um pirata atrás de riquezas, a caminho da ilha onde está o tesouro tão desejado. Ele acorda depois de uma noite de muito rum e não se lembra de nada. Primeiro precisa atravessar um mar cheio de rochas, depois enfrentar quem guarda o tesouro na ilha.

## Como jogar

| Fase | Objetivo | Controles |
|------|----------|-----------|
| **Menu** | Passe o mouse sobre um baú e clique: *Iniciar*, *Configurações* ou *Sair* | Mouse |
| **Fase 1: o barco** | Desvie das pedras que caem. Cada pedra que passa vale 1 ponto. Você tem 3 vidas. Ao passar de 50 pontos, vai para a Fase 2. Quanto mais pontos, mais rápido e mais seguido as pedras caem (e há três tipos de pedra) | Setas para mover o barco |
| **Fase 2: o pirata** | Inimigos chegam dos dois lados. Ataque com a espada para pontuar (10 pontos por inimigo). No começo vem pouca gente; conforme os pontos sobem, os piratas aparecem mais seguido e mais rápido. A partir de 100 pontos surge o pirata de barba cinza: aguenta 2 golpes e vale 30 pontos. Você tem 5 vidas. Com 300 pontos, vai para a Fase 3 | Setas esquerda/direita para andar, **Espaço** para atacar (um golpe por aperto; segurar a tecla não repete) |
| **Fase 3: os redemoinhos** | De volta ao mar. Menos pedras que na Fase 1, mas os redemoinhos giram e puxam o barco: encostar no centro tira duas vidas, passar por eles vale 5 pontos. As vidas não vêm de graça: aparecem no mar como corações raros e precisam ser coletados (máximo de 5). Com 500 pontos, enfrenta o chefe | Setas para mover o barco |
| **Fase 4: o polvo (chefe)** | O barco atira no polvo enquanto desvia dos tentáculos, que sempre avisam com uma marca vermelha na água onde vão bater. Cada golpe do polvo tira uma vida (depois de levar dano, o barco fica um instante invencível). Com pouca vida o polvo fica bravo: ataca mais rápido, com mais tentáculos, e solta tinta que atrapalha a visão. Corações aparecem de vez em quando. O polvo tem 25 de vida; derrotá-lo vale 100 pontos e leva à Ilha do Tesouro | Setas para mover, **Espaço** para atirar |
| **Fase 5: a Ilha do Tesouro** | O pirata anda em todas as direções pela areia e enfrenta esqueletos que nascem em qualquer ponto do chão e vão atrás dele. O comum aguenta um golpe, o guerreiro tem escudo e aguenta dois (ataque na hora em que ele abaixa o escudo), e quando um esqueleto cai, os ossos remontam depois de uns segundos, a não ser que você pise neles. O pirata de barba cinza aparece de vez em quando como mini chefe. Aos 900 pontos vem o cerco, uma onda grande de esqueletos, e aos 1000 pontos o baú se abre e o jogo termina. Corações aparecem no chão de vez em quando | Setas para andar, **Espaço** para atacar |

- **Enter** fecha a tela de instruções de cada fase e volta ao menu depois do fim de jogo.
- **Esc** na tela de configurações volta ao menu.
- **P** abre o menu de pause em qualquer fase: *Continuar*, *Configurações* (volume da música e dos efeitos) e *Voltar ao menu* (a partida é perdida). Navegue com as setas e Enter ou com o mouse; **P** de novo continua.
- O recorde (*High-Score*) é guardado automaticamente.
- Atalhos de teste: **1** (Fase 1) soma 40 pontos e **2** (Fase 2) soma 80 pontos e **3** (Fase 3) soma 40 e **4** (Fase 4) tira 10 de vida do polvo e **5** (Fase 5) soma 100 pontos, um aperto por vez.

## Making-of

O projeto foi apresentado em setembro de 2019. As ferramentas usadas:

- **Piskel** para os gráficos e animações (personagem, barco, inimigos, baús, pedras)
- **IntelliJ IDEA** e libGDX para a programação
- **BeepBox** para o áudio: 4 trilhas, 2 efeitos sonoros e o som de game over

**Plano inicial:** três fases. Na primeira, o barco do John seria atacado por inimigos e por um polvo. Na segunda, ele desviaria das rochas. Na terceira, na ilha, enfrentaria um inimigo inesperado antes de chegar ao ouro.

**O que saiu:** a fase das rochas e a fase da ilha. A grande dificuldade foi o pouco tempo para um jogo relativamente grande, além de problemas na programação dos baús do menu e de mudanças nas pedras durante a primeira fase.

Algumas ideias ficaram de fora na época e alguns desenhos sobraram nos assets. Depois, o projeto foi revisado: bugs corrigidos, vazamentos de memória resolvidos, volumes funcionando, build modernizado e mais variedade nas fases usando esses desenhos que sobraram.

## Próximos passos

- Mais variedade de inimigos e trilhas sonoras próprias para o chefe e a ilha
- Salvar os volumes escolhidos na tela de configuração

## Como executar

Requisitos: **JDK 8 ou superior** (recomendado 17).

```bash
# rodar o jogo
./gradlew desktop:run

# gerar um jar único com tudo dentro
./gradlew desktop:dist
java -jar desktop/build/libs/desktop-1.0.jar
```

No Windows use `gradlew.bat` no lugar de `./gradlew`.

## Estrutura

```
Game3T/
├── core/
│   ├── assets/            imagens, trilhas e efeitos sonoros
│   └── src/com/game/
│       ├── PlayGame.java        classe principal, troca de telas e libera recursos
│       ├── classes/             Config (volumes) e Functions (recorde)
│       └── screens/             MenuScreen, MenuConfigScreen, Fase1 e Fase2
└── desktop/
    └── src/com/game/desktop/DesktopLauncher.java
```

## Tecnologias

- Java e [libGDX](https://libgdx.com/) 1.12.1 (backend LWJGL 2)
- Gradle 8.5 (wrapper incluído)
- Recorde salvo com `Preferences` do libGDX (no Windows e Linux fica em `~/.prefs/game3t`)

## Autor

Erick Nagoski
