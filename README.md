# Crystal Cavern

Projeto 1 de Arquitetura de Dispositivos, CTeSP em Tecnologias e Programação de Sistemas de Informação, Universidade da Madeira, 2026/2027. Controle um mineiro, recolha cristais e desvie-se das pedras e dos morcegos que caem do teto.

## Executar

É necessário um JDK 17. O Gradle Wrapper usa Gradle 8.14.3. O jogo usa LibGDX 1.14.0 com o backend LWJGL3. Na primeira execução, o Gradle pode precisar de acesso à Internet para obter a distribuição e as dependências.

Abra a raiz como projeto Gradle no IntelliJ IDEA, selecione o JDK 17 para o Gradle e execute na raiz do projeto:

```powershell
.\gradlew.bat build
.\gradlew.bat lwjgl3:run
```

Se o PowerShell não encontrar Java, defina `JAVA_HOME` na sessão para a pasta do JDK 17. Em macOS/Linux, use `./gradlew` em vez de `.\gradlew.bat`. A janela abre a 1280 × 720. Ao redimensionar, o jogo mantém as proporções e pode apresentar barras nas margens.

## Controlos e regras

| Tecla | Ação |
|---|---|
| A ou ← | Mover para a esquerda |
| D ou → | Mover para a direita |
| W ou ↑ | Saltar quando está no chão |
| Espaço | Atirar o pico na diagonal ascendente |
| Enter | Iniciar nova ronda após o resultado |

- Cada ronda começa com três vidas e zero pontos. Cada cristal dá 100 pontos. Um pico que acerta num morcego dá 50 pontos.
- Pedras e morcegos retiram uma vida ao tocar no mineiro. Cada objeto em contacto é removido. O pico atinge no máximo um morcego e desaparece nesse impacto.
- Cai um objeto de dois em dois segundos. O tipo, a posição inicial e a velocidade são sorteados. O pico sobe no sentido para o qual o mineiro está virado, com uma recarga de 0,25 s entre lançamentos.
- Há vitória ao recolher dez cristais e derrota ao ficar sem vidas. No mesmo fotograma, o impacto do pico é tratado antes dos contactos com o mineiro. Se os dois resultados decorrerem desse fotograma, a derrota tem prioridade.
- Em pausa, as quedas deixam de ser geradas. Ao retomar uma ronda ativa, a próxima geração ocorre após dois segundos.

## Organização do código

| Local | Função |
|---|---|
| `assets/` | Fundo, pedra do chão, spritesheets e fonte originais |
| `core/src/main/java/pt/uma/tpsi/ad/entities/` | Entidades e gestão das quedas |
| `core/src/main/java/pt/uma/tpsi/ad/game/` | Coordenação, estados, animação, fundo e HUD |
| `core/src/test/` | Verificações de jogabilidade sem OpenGL |
| `lwjgl3/` | Lançador, ícones e configuração da versão de computador |
| `docs/` | UML, guia para a defesa e verificação dos requisitos |

| Classe | Responsabilidade |
|---|---|
| `Game` e `GameState` | Ciclo do LibGDX, projeção, projéteis e estado da ronda |
| `AnimatedSprite` | Posição, desenho e caixa de colisão comuns |
| `Player` | Controlos, física do salto e estatísticas |
| `FallingItem` | Queda, animação e contrato de contacto |
| `Crystal`, `Rock`, `Creature` | Efeitos de cada queda |
| `Tool` | Trajetória e animação do pico |
| `ItemManager` | Lista de quedas, ordenação, temporizador, colisões e remoção |
| `Animator` | Corte dos fotogramas e reprodução das animações |
| `BackgroundManagement` | Fundo e chão horizontal |
| `HUD` | Vidas, pontos, cristais e resultado em `BitmapFont` |

O `Comparator` organiza a lista por tipo sempre que se acrescenta um objeto, pela ordem cristal, pedra e morcego. A `TimerTask` encaminha o pedido de geração para a thread de renderização com `Gdx.app.postRunnable()`. A identidade do temporizador permite rejeitar pedidos de rondas já terminadas. As entidades temporárias partilham os fotogramas, com um relógio de animação por instância. As caixas de colisão foram ajustadas à área visível dos sprites. O HUD usa «Pontos» e «Venceu!» para respeitar o conjunto de caracteres da fonte original.

## Verificação e defesa

- Execute `.\gradlew.bat :core:verifyGameplay` para testar a lógica sem abrir uma janela. A tarefa também corre em `build`.
- Diagrama UML em [SVG](docs/class-diagram.svg) e [PlantUML](docs/class-diagram.puml)
- [Guia para a defesa em espanhol](docs/GUIA_DEFESA.md)
- [Verificação dos requisitos e roteiro de testes](docs/VERIFICACAO_REQUISITOS.md)

## Preparar a entrega

A nomenclatura indicada para dois alunos é `P1_numero_aluno1_numero_aluno2.zip`. Use os números reais e confirme com o professor a nomenclatura para uma entrega individual.

O enunciado indica 7 de dezembro de 2026 para a turma A e 10 de dezembro de 2026 para a turma B. A submissão é feita no formulário indicado pelo professor.

Inclua `assets/`, `core/src/`, `lwjgl3/src/`, `lwjgl3/icons/`, `docs/`, `gradle/`, os ficheiros Gradle da raiz e dos módulos, os dois scripts do Wrapper e este README. Inclua `lwjgl3/nativeimage.gradle` para conservar a configuração da plantilla. Pode conservar `.editorconfig`, `.gitattributes` e `.gitignore`.

Exclua as pastas `build/` da raiz e dos módulos, `.gradle/`, `.idea/`, `.git/`, `out/`, `.DS_Store`, `*.iml`, `*.class`, executáveis, JARs gerados e ficheiros temporários. O PDF do enunciado é uma referência local e pode ficar fora da entrega. O `gradle/wrapper/gradle-wrapper.jar` é o bootstrap do Wrapper fornecido no projeto inicial. Confirme com o professor se a expressão «sem binários» também abrange esse ficheiro. As imagens e a fonte do jogo são recursos necessários.

No Windows, pode criar o ZIP diretamente a partir da raiz. Substitua o exemplo de nome pelos números reais e pelo formato aplicável ao seu grupo.

```powershell
$zip = 'P1_numero_aluno1_numero_aluno2.zip'
tar.exe -a -c -f $zip --exclude=.DS_Store assets core/src core/build.gradle lwjgl3/src lwjgl3/icons lwjgl3/build.gradle lwjgl3/nativeimage.gradle gradle build.gradle settings.gradle gradle.properties gradlew gradlew.bat README.md docs/class-diagram.puml docs/class-diagram.svg docs/GUIA_DEFESA.md docs/VERIFICACAO_REQUISITOS.md .editorconfig .gitattributes .gitignore
tar.exe -tf $zip
```

Extraia o ZIP para uma pasta vazia, confirme a estrutura e repita os comandos de compilação e execução antes de submeter.
