# Verificação dos requisitos de Crystal Cavern

A tabela segue o enunciado oficial do docente, `Enunciado_P1_Crystal_Cavern_2026.pdf`. A implementação cobre os critérios identificados. A nota e a avaliação da defesa individual cabem ao docente.

## Resultados obtidos

| Verificação | Resultado | Evidência |
|---|---|---|
| `gradlew.bat build --offline` | Aprovada | Gradle 8.14.3 e JDK Temurin 17.0.15. Compilação dos módulos e empacotamento concluídos. |
| `:core:verifyGameplay`, incluída em `build` | Aprovada | Quatro grupos de asserções em `GameLogicChecks`. Usa entrada simulada, instâncias reais do jogo e um temporizador Java real, sem OpenGL. |
| `gradlew.bat lwjgl3:run --offline` | Aprovada, código de saída 0 | Janela Crystal Cavern com fundo, chão, mineiro, pedras, morcegos e o HUD atualizado durante a ronda. Uma observação mostrou 2 vidas, 800 pontos e 8/10 cristais. Gradle terminou com `BUILD SUCCESSFUL` após fechar a janela. |
| Ensaio gráfico controlado, LWJGL3/ANGLE em Windows | Aprovado | Comparação de regiões da imagem antes e depois de avançar o relógio de animação. Mudaram 3028 píxeis no mineiro, 597 no cristal, 1661 na pedra, 1811 na criatura e 575 no pico. Foram inspecionados os painéis dos dois resultados e o enquadramento após redimensionamento. O fecho normal terminou com zero texturas geridas. |
| Fonte e recursos | Aprovada | Conferência dos PNG originais, da referência `gamefont.png` no FNT e dos glifos de todos os textos do HUD. Os recursos usados carregaram no ensaio gráfico. |
| UML | Aprovada | PlantUML analisou o ficheiro e gerou o SVG. Foram conferidas as classes e relações com os campos e o ciclo de vida do Java. |
| Compilação a partir do ZIP de verificação | Aprovada | Arquivo de 82 entradas, com apenas o JAR do Wrapper. A extração numa pasta vazia compilou ambos os módulos e voltou a passar os quatro grupos de lógica. |

No ensaio da cadência, o primeiro pedido chegou aos **2017 ms**, o segundo **1997 ms** após a receção do anterior, e o primeiro da ronda reiniciada aos **2000 ms**. O teste executou pedidos pendentes antigos depois de substituir e cancelar o temporizador. Nenhum alterou a lista.

### Falhas de execução e repetição

- A primeira tentativa de verificação encontrou uma restrição de acesso à cache Gradle e à rede. A repetição com acesso à cache local concluiu a compilação.
- A primeira execução das asserções falhou no teste de saída lateral. O teste mandava atualizar o pico por apenas um fotograma, antes de atravessar o limite. A asserção foi corrigida para deixar o pico avançar durante 30 fotogramas. A repetição passou.
- A primeira tentativa de arranque usou uma opção de verbosidade inválida. Foi repetida com a propriedade Gradle de verbosidade e a janela abriu normalmente.

## Critérios de avaliação

| Requisito oficial | Valor | Classe | Método ou elemento responsável | Implementação | Evidência de funcionamento | Verificação |
|---|---:|---|---|---|---|---|
| Diagrama de classes UML com relações | 1 | 12 classes do jogo, enum e lançador | [PlantUML](class-diagram.puml) e [SVG](class-diagram.svg) | Implementado | Herança, composição, dependências, visibilidade e multiplicidades | Renderizado e revisto |
| Herança e polimorfismo | 2 | `AnimatedSprite`, `FallingItem`, subclasses, `ItemManager` | `update()`, `onPlayerCollision()`, `resolvePlayerCollisions()` | Implementado | A mesma chamada à classe-base recolheu ou causou dano de acordo com o tipo real | Aprovado em lógica |
| Movimento horizontal e limites | 1 | `Player` | `update()` | Implementado | X atingiu 0 e 1184 sem passar dos limites | Aprovado em lógica |
| Salto e interação com o terreno | 1 | `Player`, `BackgroundManagement` | `Player.update()`, `BackgroundManagement.render()` | Implementado | Descolagem, gravidade, retorno a Y = 40 e pés junto à superfície | Aprovado em lógica e observado graficamente |
| Lançamento com barra de espaço | 1,5 | `Game`, `Player` | `updateThrow()`, `launchTool()` | Implementado | Uma pulsação criou um pico. Manter a tecla premida criou zero picos adicionais | Aprovado em lógica |
| `Tool` e `Creature` | 1,5 | `Tool`, `Creature`, `ItemManager` | `Tool.update()`, `onToolCollision()`, `resolveToolCollisions()` | Implementado | Trajetória ascendente e impacto com remoção e 50 pontos | Aprovado em lógica, sprites verificados graficamente |
| Animação por `Animator` | 1 | `Animator`, entidades | `create()`, `update()`, `render()` | Implementado | Cinco desenhos mudaram de fotograma em OpenGL | Aprovado em ensaio gráfico |
| HUD por `BitmapFont` | 1 | `HUD` | Construtor, `render()`, `drawResult()` | Implementado | Vida, pontos, cristais e painéis legíveis | Observado em janela e ensaio gráfico |
| Bounding boxes por `Rectangle` | 1 | `AnimatedSprite` | `setHitbox()`, `updateBoundingBox()`, `collidedWith()` | Implementado | Coordenadas da caixa mudaram com o sprite e os contactos foram detetados | Aprovado em lógica |
| `ItemManager` e `Comparator` | 2 | `ItemManager`, subclasses de `FallingItem` | `BY_TYPE`, `addItem()`, `getOrder()` | Implementado | Inserção em ordem inversa resultou em cristal, pedra e criatura | Aprovado em lógica |
| Geração aleatória de dois em dois segundos por `TimerTask` | 2 | `ItemManager` | `startSpawning()`, `createRandomItem()`, `randomX()` | Implementado | Três intervalos medidos e amostra de 60 sorteios com os três tipos e variação de posição e velocidade | Aprovado com temporizador real |
| Atualização e remoção fora do ecrã | 1 | `FallingItem`, `ItemManager`, `Tool`, `Game` | `update()`, `isOutsideScreen()`, `removeInactiveItems()`, `updateTools()` | Implementado | Queda após 0,5 s e remoção no limite inferior. Pico saiu pelo topo e foi removido. Saída lateral verificada | Aprovado em lógica |
| Colisão jogador-cristal | 1,5 | `ItemManager`, `Crystal`, `Player` | `resolvePlayerCollisions()`, `onPlayerCollision()`, `collectCrystal()` | Implementado | Duas passagens pelo mesmo cristal deram 100 pontos e um cristal. O elemento foi removido | Aprovado em lógica e contador observado em janela |
| Colisão jogador-pedra ou criatura | 1 | `Rock`, `Creature`, `ItemManager` | `onPlayerCollision()`, `resolvePlayerCollisions()` | Implementado | Pedra e criatura retiraram uma vida cada e foram removidas | Aprovado em lógica |
| Colisão ferramenta-criatura | 1 | `ItemManager`, `Creature` | `resolveToolCollisions()`, `onToolCollision()` | Implementado | Pico e criatura removidos com 50 pontos e sem dano do mesmo morcego | Aprovado em lógica |
| Vitória, derrota e nova ronda | 0,5 | `Game`, `GameState`, `HUD` | `updateRound()`, `finishRound()`, `update()`, `startRound()`, `drawResult()` | Implementado | Dez cristais e zero vidas testados separadamente. Enter abriu duas novas rondas. Ambos os painéis foram inspecionados | Aprovado em lógica e ensaio gráfico |
| **Total dos critérios** | **20** | | | | | |

## Checklist de cenários pedidos

**L** significa execução de lógica com o jogo real e entrada simulada. **J** indica observação na janela normal. **G** indica o ensaio gráfico controlado. Os cenários de regulação dependentes de sorte podem ser repetidos com o roteiro abaixo.

| Nº | Cenário | Resultado |
|---:|---|---|
| 1 | Compila | Aprovado, `build` |
| 2 | Abre a janela | Aprovado, J |
| 3 | Recursos disponíveis | Aprovado, G e inventário |
| 4 | Fundo visível | Aprovado, J |
| 5 | Mineiro visível | Aprovado, J |
| 6 | Movimento à esquerda | Aprovado, L |
| 7 | Movimento à direita | Aprovado, L |
| 8 | Limites horizontais | Aprovado, L |
| 9 | Salto | Aprovado, L |
| 10 | Gravidade | Aprovado, L |
| 11 | Terreno impede atravessar o chão | Aprovado, L; alinhamento observado, J |
| 12 | Sem saltos no ar | Aprovado, L |
| 13 | Animação do mineiro | Aprovado, G |
| 14 | Animação dos cristais | Aprovado, G |
| 15 | Animação das pedras | Aprovado, G |
| 16 | Animação das criaturas | Aprovado, G |
| 17 | Geração de dois em dois segundos | Aprovado, L com `TimerTask` real |
| 18 | Tipo aleatório | Aprovado, L |
| 19 | Posição aleatória dentro dos limites | Aprovado, L |
| 20 | Velocidade aleatória | Aprovado, L |
| 21 | Queda vertical | Aprovado, L e J |
| 22 | Remoção de quedas fora do ecrã | Aprovado, L |
| 23 | Ordenação efetiva pelo `Comparator` | Aprovado, L |
| 24 | Recolha de cristal | Aprovado, L |
| 25 | Cristal aumenta a pontuação | Aprovado, L; pontuação observada, J |
| 26 | Cristal conta uma vez | Aprovado, L |
| 27 | Pedra retira vida | Aprovado, L |
| 28 | Criatura retira vida | Aprovado, L |
| 29 | Sem dano repetido pelo mesmo objeto | Aprovado, L |
| 30 | Espaço lança o pico | Aprovado, L |
| 31 | Animação do pico | Aprovado, G |
| 32 | Pico atinge criatura | Aprovado, L |
| 33 | Criatura atingida é retirada | Aprovado, L |
| 34 | Impacto atribui pontos | Aprovado, L |
| 35 | Pico sai e é retirado | Aprovado, L |
| 36 | HUD mostra as três estatísticas | Aprovado, J e G |
| 37 | Dez cristais dão vitória | Aprovado, L e G |
| 38 | Zero vidas dá derrota | Aprovado, L e G |
| 39 | Ronda fica parada | Aprovado, L |
| 40 | Enter inicia nova ronda | Aprovado, L |
| 41 | Nova ronda limpa entidades anteriores | Aprovado, L |
| 42 | Sem temporizador duplicado | Aprovado, L, com reinício e pedidos enfileirados |
| 43 | Várias rondas consecutivas | Aprovado, L, com três rondas |
| 44 | Fecho e libertação de recursos | Aprovado, G, com zero texturas geridas após `dispose()` |
| 45 | Concorrência nas transições, sem erro observado | Aprovado para os casos de cancelamento e pedidos antigos em L |

## Roteiro para apresentação e repetição manual

As asserções de lógica usaram entrada de teclado simulada. Uma demonstração inteiramente jogada com teclado físico, do arranque até aos dois resultados, fica como validação manual do percurso completo.

1. Execute `.\gradlew.bat lwjgl3:run`. Confirme a caverna, os pés do mineiro junto ao chão e os valores iniciais de 3 vidas, 0 pontos e 0/10 cristais.
2. Mantenha A e D até aos extremos, depois repita com as setas. Prima W, tente voltar a saltar antes de aterrar e confirme que a seta para cima volta a funcionar em contacto com o chão.
3. Prima Espaço para cada lado. Mantenha a tecla para confirmar que só parte um pico. Tome como alvo um morcego que desça na diagonal do pico. Verifique o desaparecimento dos dois e o incremento de 50 pontos.
4. Apanhe um cristal e confirme +100 pontos e +1 cristal. Toque numa pedra e num morcego, um de cada vez, e confirme a perda de uma vida por contacto.
5. Numa ronda, recolha dez cristais. Noutra, deixe os perigos reduzir a vida a zero. Em ambos os resultados, aguarde quatro segundos e confirme que o cenário permanece parado. Prima Enter e confira o regresso dos três valores iniciais em cada reinício.
6. Redimensione a janela para uma proporção diferente. Confirme que o chão e o HUD continuam enquadrados. Feche pela janela e verifique que o processo termina.
