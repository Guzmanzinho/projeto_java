# Guía para la defensa de Crystal Cavern

Empieza por ejecutar una ronda y localizar `Game.create()`, `Game.render()` y `Game.dispose()`. Después sigue un cristal desde `ItemManager.createRandomItem()` hasta `Player.collectCrystal()`. Con esos dos recorridos tendrás ejemplos concretos para explicar el ciclo de LibGDX, la herencia, el polimorfismo y la concurrencia.

## 1. Conceptos que aparecen en el juego

- **LibGDX** proporciona las interfaces de entrada, gráficos, archivos y ciclo de vida. LWJGL3 crea la ventana y el contexto OpenGL de la versión de escritorio. `Lwjgl3Launcher` configura ese backend y le entrega una instancia de `Game`.
- **ApplicationAdapter** ofrece implementaciones vacías de los métodos del ciclo de vida. `Game` sobrescribe los que usa. LibGDX llama a `create()` para cargar recursos, a `render()` por fotograma y a `dispose()` al cerrar. También comunica cambios de tamaño, pausa y reanudación.
- **SpriteBatch** acumula dibujos y los envía a la GPU. El fondo, el minero, los objetos, el pico y el HUD comparten el batch de `Game`. Cada fotograma abre un bloque con `begin()` y lo cierra con `end()`. Las coordenadas del mundo tienen el origen abajo a la izquierda.
- **Delta** es el tiempo transcurrido entre fotogramas, en segundos. Un objeto que cae a 150 unidades por segundo avanza 2,5 unidades en un fotograma de 1/60 s y 5 en uno de 1/30 s. `Game.render()` limita los pasos muy largos a 1/30 s para que un bloqueo puntual reduzca el riesgo de saltarse una colisión. Durante una ralentización sostenida a menos de 30 FPS, el movimiento de la simulación pierde tiempo respecto al reloj real.
- Una **spritesheet** es una imagen que reúne los fotogramas. `Animator` usa `TextureRegion` como una referencia a cada zona de la textura. `Animation<TextureRegion>` elige la región usando `stateTime` y una duración de 0,095 s por fotograma. La animación repite los cuatro fotogramas.
- **Rectangle** representa una caja alineada con los ejes. `setHitbox()` expresa su tamaño y desplazamiento como fracciones del dibujo para reducir los márgenes transparentes. `updateBoundingBox()` la mueve después de actualizar la posición. `collidedWith()` usa `overlaps()` para comprobar que ambas cajas comparten área.
- **Herencia** expresa que un objeto *es* un tipo más general. Un `Crystal` es un `FallingItem` y también un `AnimatedSprite`. **Composición** expresa propiedad y ciclo de vida. Cada `AnimatedSprite` tiene su propio `Animator` y su propio `Rectangle`. Una **asociación** representa una referencia entre objetos con vida independiente. Un animador de cristal referencia al animador propietario de los fotogramas y todos los animadores usan un `SpriteBatch` que pertenece a `Game`.
- **Polimorfismo** permite llamar a `item.onPlayerCollision(player)` con una variable de tipo `FallingItem`. Java elige el método de `Crystal`, `Rock` o `Creature` según el objeto real. El gestor usa el mismo tipo base para actualización y dibujo.
- Un **hilo** es una secuencia de ejecución que puede avanzar en paralelo con otra. `Timer` tiene su propio hilo y llama a `TimerTask.run()` cada dos segundos. Ese método publica un trabajo mediante `postRunnable()`, y LibGDX lo ejecuta en el hilo de renderizado. Ahí se modifica la misma lista que usa el dibujo.
- Un **Comparator** describe cómo ordenar dos objetos. `BY_TYPE` extrae `getOrder()` de cada elemento y compara sus enteros. `addItem()` aplica `items.sort(BY_TYPE)` tras incorporar un elemento.

## 2. Las clases del proyecto

### `Lwjgl3Launcher`

Punto de entrada de escritorio. Su método estático `main()` usa `StartupHelper` para los ajustes de arranque de la plantilla y pasa una instancia de `Game` a `Lwjgl3Application`. `getDefaultConfiguration()` establece 1280 × 720, el título, los iconos y la configuración gráfica. Es una clase concreta sin herencia propia ni atributos de instancia. Da acceso al juego y permite comprobar los controles y el dibujo. Un error común es ejecutar una clase del módulo `core` como si tuviera `main()` o ejecutar sin el directorio de recursos configurado.

### `Game`

Coordina la aplicación y hereda de `ApplicationAdapter`. Contiene el `SpriteBatch`, el `FitViewport`, el fondo, `Player`, `ItemManager`, `HUD`, la lista `tools`, el animador propietario del pico y `state`. `throwCooldown` mide la recarga del lanzamiento. `create()` prepara los recursos. `render()` llama a `update()` antes de dibujar. `updateRound()` aplica el orden de juego, y `updateThrow()` y `updateTools()` se ocupan de los picos. `startRound()` restablece la ronda, `finishRound()` congela la lógica y cancela las caídas. `resize()`, `pause()`, `resume()` y `dispose()` se conectan al ciclo de LibGDX. Satisface lanzamiento, victoria, derrota y reinicio. Errores típicos serían crear otro batch al reiniciar o mantener activo el temporizador tras la derrota.

### `GameState`

Enum con los valores `RUNNING`, `VICTORY` y `DEFEAT`. El código lo usa como un conjunto cerrado de valores, sin atributos de instancia ni métodos de juego declarados propios. `Game` decide cómo actualizar y el `HUD` qué resultado dibujar. Ayuda al criterio de victoria, derrota y nueva ronda. Un error sería permitir que la actualización del jugador o de las caídas siguiera ejecutándose en un estado final.

### `AnimatedSprite`

Clase abstracta que reúne los datos y operaciones de todas las entidades animadas. Posee `animator`, `x`, `y`, dimensiones, `boundingBox`, `collided` y las fracciones de la caja. `create()`, `render()` y `dispose()` delegan en el animador. `update()` es abstracto. `setHitbox()`, `updateBoundingBox()` y `collidedWith()` implementan la caja común. Los getters exponen posición, caja y estado de contacto. Es la clase base de `Player`, `FallingItem` y `Tool`. Cubre abstracción, herencia, animación y Rectangle. Un error común es actualizar la coordenada y olvidar mover la caja.

### `Player`

Es el minero y hereda de `AnimatedSprite`. Mantiene `worldWidth`, `groundY`, `velocityY`, `onGround`, `facingLeft`, `lives`, `score` y `crystals`. `update()` lee movimiento y salto, ajusta la orientación, integra la gravedad y actualiza la caja. `launchTool()` crea un `Tool` desde la mano con la dirección actual. `collectCrystal()`, `addScore()`, `takeDamage()` y los getters gestionan estadísticas. `reset()` devuelve posición, animación y estadísticas a los valores iniciales. Se relaciona con `Game`, `HUD`, las caídas y `Tool`. Cubre movimiento, límites, salto, lanzamiento y encuentros. Un error sería habilitar el salto mientras la tecla sigue pulsada y el jugador está en el aire.

### `FallingItem`

Clase abstracta entre `AnimatedSprite` y las tres caídas concretas. Añade `speed`. Su `update()` resta `speed * delta` a `y`, avanza la animación y sincroniza la caja. `isOutsideScreen()` es cierto cuando todo el dibujo ha cruzado el borde inferior. Define dos métodos abstractos, `getOrder()` y `onPlayerCollision()`. `ItemManager` trabaja con elementos de este tipo y cada subclase define su efecto. Cubre herencia, polimorfismo, actualización y eliminación. Un error sería copiar la caída en cada subclase o borrar el objeto mientras todavía está entrando por arriba.

### `Crystal`

Hereda de `FallingItem`. Su constructor fija tamaño de 48, usa el animador de cristales y ajusta la caja a la silueta. `SCORE` vale 100 y `getOrder()` devuelve 0. `onPlayerCollision()` llama a `player.collectCrystal(SCORE)`. `ItemManager` lo marca antes de aplicar el efecto y lo retira al final del fotograma. Cubre recolección, puntuación y herencia. Un error sería incrementar la puntuación sin incrementar el contador que determina la victoria.

### `Rock`

Hereda de `FallingItem`. Usa una dimensión de 64, un margen acorde a la roca y `DAMAGE = 1`. `getOrder()` devuelve 1 y `onPlayerCollision()` llama a `Player.takeDamage()`. El gestor controla su incorporación y retirada. Cubre daño, animación y polimorfismo. Si olvidaras marcarla, el mismo contacto podría costar una vida en cada fotograma.

### `Creature`

Es el murciélago y hereda de `FallingItem`. Su tamaño de dibujo es 80, con una caja más baja que el fotograma para excluir el margen superior e inferior. `DAMAGE` vale 1 y `HIT_SCORE` vale 50. `getOrder()` devuelve 2. `onPlayerCollision()` quita una vida y `onToolCollision()` da puntos. `ItemManager` distingue una criatura con `instanceof` únicamente para el efecto especial del pico. Cubre comportamiento de criatura y sus dos colisiones. Un error sería conservar una criatura activa tras premiar su impacto.

### `Tool`

Es el pico lanzado y hereda de `AnimatedSprite`. `velocityX` conserva el sentido fijado al lanzarlo. Usa un tamaño de 52, velocidad horizontal de ±180 y vertical de +520. `update()` actualiza ambas coordenadas, la animación de giro y la caja. `isOutsideScreen()` reconoce las salidas por los laterales y por arriba. `Player` lo crea, `Game` lo guarda y `ItemManager` detecta el impacto con `Creature`. Cubre lanzamiento, proyectil, animación, impacto y eliminación. Un error sería conservar el pico una vez marcado o dirigirlo de nuevo cada vez que el jugador cambia de sentido.

### `ItemManager`

Clase concreta que posee la lista `items`, `random`, tres animadores propietarios, las dimensiones, `spawnTimer` y el comparador estático `BY_TYPE`. `create()` carga los tres sprites. `startSpawning()` y `stopSpawning()` delimitan el temporizador. `createRandomItem()` elige tipo y velocidad y `randomX()` reserva espacio para el ancho del sprite. `addItem()` incorpora y ordena. `update()` y `render()` recorren la colección. `resolveToolCollisions()` y `resolvePlayerCollisions()` marcan y aplican efectos. `removeInactiveItems()` retira con `Iterator`; `clear()` y `dispose()` gestionan limpieza y recursos. Cubre Comparator, TimerTask, polimorfismo, colisiones y eliminación. Un error típico sería modificar `ArrayList` desde el hilo del temporizador o llamar a su `remove()` dentro de un for-each activo.

### `Animator`

Clase concreta que conserva el batch, la ruta y dimensiones de la cuadrícula, la referencia opcional `source`, la textura del propietario, los fotogramas, `stateTime` y `flip`. `create()` abre la textura y corta las regiones. `update()` avanza el tiempo. `render()` consulta `getKeyFrame()` y dibuja con ancho negativo y origen desplazado para invertir horizontalmente. `reset()` restaura reloj y orientación. `dispose()` libera la textura si la instancia la posee. Los animadores de picos y caídas reutilizan fotogramas; cada animador tiene su propio reloj. Cubre el criterio Animator. Un error sería liberar la textura compartida al eliminar un solo cristal.

### `BackgroundManagement`

Clase concreta que posee `background`, `platform` y `floorTile`, además del tamaño de mundo y la altura `floorY`. `render()` dibuja la cueva y repite un recorte de la plataforma para marcar el suelo horizontal. `dispose()` libera sus dos texturas. `Game` le da la misma altura de superficie que usa al construir `Player`. Ilustra composición y ayuda a mostrar la interacción con el terreno. Un error sería confundir la base transparente del sprite con los pies visibles del minero.

### `HUD`

Clase concreta que posee un `BitmapFont`, un `GlyphLayout` y `pixel`, una textura blanca de un píxel utilizada para sombrear paneles. `render()` lee de `Player` las vidas, la puntuación y el contador. En estados finales, `drawResult()` presenta el resultado y la instrucción de Enter. `drawCentered()` mide el texto con `GlyphLayout` y `drawPanel()` cambia temporalmente el color del batch. `dispose()` libera la fuente y su textura auxiliar. Cubre el criterio BitmapFont. Errores habituales son elegir un carácter ausente del atlas o dejar el batch con el tinte del panel.

## 3. Recorrido de un cristal

1. El Wrapper ejecuta `Lwjgl3Launcher.main()`. LWJGL3 crea la ventana y llama a `Game.create()`.
2. Se cargan el fondo, el jugador, los tres sprites de caída, el pico y la fuente. `startRound()` coloca al minero en X = 592, Y = 40, con tres vidas y cero puntos y cristales.
3. Dos segundos después, `TimerTask.run()` publica un Runnable. El hilo de renderizado comprueba que su temporizador sigue vigente y llama a `createRandomItem()`. Si sale cristal, lo crea en Y = 720, con X válida y velocidad de 135 a 220 unidades/s.
4. `addItem()` guarda el cristal como `FallingItem` y ordena la lista. `ItemManager.update()` llama a su actualización común y mueve su caja a medida que cae.
5. Si se superpone con el minero, `resolvePlayerCollisions()` marca el objeto y llama al método del cristal. `collectCrystal()` suma 100 puntos y un cristal.
6. `removeInactiveItems()` retira ese cristal. El HUD lee los contadores nuevos en el mismo fotograma. Al llegar a diez, `Game` termina la ronda y aparece el mensaje «Venceu!».

## 4. Recorrido de un pico

1. `Game.updateThrow()` ve una pulsación nueva de Espacio y comprueba que ha transcurrido la recarga de 0,25 s. `Player.launchTool()` calcula la mano y crea un `Tool`, que `Game` añade a `tools`.
2. `updateTools()` hace avanzar el pico diagonalmente y actualiza su caja. Los huecos entre fotogramas de la spritesheet se expresan en tiempo, igual que para las caídas.
3. `resolveToolCollisions()` recorre criaturas activas y comprueba `tool.collidedWith(item)`. El primer impacto marca el pico y la criatura y llama a `Creature.onToolCollision()`. El jugador recibe 50 puntos.
4. Se retira el pico. La fase de contactos del jugador omite la criatura marcada y `removeInactiveItems()` la elimina. Al dibujar, el HUD ya muestra los 50 puntos.

## 5. Preguntas orales y respuestas

1. **Onde começa a execução do programa?** En `Lwjgl3Launcher.main()`. El launcher configura el backend y le entrega `Game`. LibGDX controla el resto del ciclo.
2. **Por que é que `Game` estende `ApplicationAdapter`?** El adaptador implementa el contrato de ciclo de vida de LibGDX y permite sobrescribir solo los métodos necesarios.
3. **Qual é a diferença entre `create()` e `startRound()`?** `create()` carga recursos de la aplicación una vez. `startRound()` limpia y restablece la partida usando esos recursos ya cargados.
4. **Porque é que existe um só `SpriteBatch`?** Todos los elementos pueden dibujarse en el mismo bloque `begin()`–`end()`, evitando crear buffers por entidad. El batch pertenece a `Game`.
5. **O que acontece ao redimensionar a janela?** `resize()` actualiza `FitViewport`. La cámara conserva 1280 × 720 unidades virtuales y muestra márgenes si la ventana cambia de proporción.
6. **Como evita que o mineiro saia pelos lados?** Limita X con `MathUtils.clamp()` entre cero y el ancho del mundo menos el ancho del fotograma, 1184.
7. **Como é calculado o salto?** Un salto pone `velocityY` en 600. Cada fotograma resta `1500 * delta` a la velocidad y añade `velocityY * delta` a Y. El jugador termina bajando.
8. **Como impede saltos repetidos no ar?** `onGround` pasa a falso al despegar y vuelve a verdadero al aterrizar. La entrada de salto se exige mediante `isKeyJustPressed()`.
9. **O que representa o valor 47 no chão?** Es la superficie visual. El fotograma tiene aproximadamente siete unidades transparentes bajo los pies, por lo que `groundY` se queda en 40.
10. **Porque é que `AnimatedSprite` é abstrata?** Define el dibujo, la posición y la caja comunes, pero deja `update()` a las clases con un movimiento concreto.
11. **O que faz `super()` em `Crystal`?** Ejecuta el constructor de `FallingItem` con la animación, la posición, el tamaño y la velocidad. Este invoca el constructor de `AnimatedSprite`.
12. **Onde se vê o polimorfismo?** `resolvePlayerCollisions()` llama a `item.onPlayerCollision(player)`. El comportamiento depende del objeto real aunque `item` esté declarado como `FallingItem`.
13. **Que responsabilidade pertence a `FallingItem`?** El movimiento vertical, el avance de la animación, la caja y la salida inferior. Las clases concretas definen sus efectos.
14. **Qual é a diferença entre herança e composição neste projeto?** `Rock` hereda de `FallingItem`. Cada entidad posee un `Animator` con su reloj y un Rectangle; eso es composición.
15. **Dê um exemplo de associação.** El animador de un pico referencia el animador propietario de la textura, cuyo ciclo de vida administra `Game`. Varios picos pueden usar esa misma referencia.
16. **Como é escolhida a imagem de cada fotograma?** Se corta la textura con `TextureRegion.split()` y `getKeyFrame(stateTime, true)` usa el reloj de la entidad para elegir uno de los cuatro.
17. **Como vira o mineiro para o lado esquerdo?** `Player.update()` establece `facingLeft` y llama a `setFlip()`. El animador dibuja desde X más el ancho con un ancho negativo.
18. **Porque é que as caixas são mais pequenas do que os sprites?** Los PNG incluyen márgenes transparentes. Ajustar las cajas a las siluetas reduce contactos poco intuitivos.
19. **Em que momento a caixa de colisão muda?** Al final de cada actualización de posición. `updateBoundingBox()` recalcula posición y dimensiones usando fracciones del fotograma.
20. **O que faz `Comparator.comparingInt(FallingItem::getOrder)`?** Compara las claves enteras 0, 1 y 2. `items.sort(BY_TYPE)` coloca cristales, piedras y criaturas en ese orden tras cada alta.
21. **Porque foi escolhida a ordem por tipo?** Da un criterio simple y visible para demostrar el Comparator. Las tres clases proporcionan su clave por el mismo contrato.
22. **Como são sorteados os objetos?** `nextInt(3)` selecciona uno de tres tipos. Dos valores `nextFloat()` permiten calcular velocidad y X dentro de sus intervalos.
23. **Que diferença existe entre `Timer` e `TimerTask`?** `Timer` es el planificador y mantiene un hilo. `TimerTask` describe la acción programada cada 2000 ms.
24. **Porque se usa `postRunnable()`?** Se traslada la inserción al hilo de renderizado. Así ese hilo controla tanto el recorrido como las modificaciones de la lista.
25. **O que acontece a um pedido pendente depois de premir Enter?** Conserva una referencia al temporizador anterior. El Runnable compara esa referencia con `spawnTimer` y descarta el pedido si el temporizador cambió.
26. **Como se evita `ConcurrentModificationException`?** Los recorridos, altas y bajas ocurren en el mismo hilo. Las bajas dentro de un recorrido usan el `Iterator` que controla ese recorrido.
27. **Porque é que um cristal só conta uma vez?** El gestor lo marca antes de aplicar su efecto. Los recorridos de contacto omiten los marcados y después se retira el objeto.
28. **Que acontece quando o pico e o mineiro chegam ao morcego no mesmo fotograma?** El pico se resuelve primero. La criatura marcada otorga 50 puntos y el contacto del jugador la omite.
29. **Porque se usa `isKeyJustPressed()` no lançamento?** Detecta el flanco de pulsación. Con `isKeyPressed()`, mantener la tecla podría lanzar otro pico cada vez que terminara la recarga.
30. **Porque é que o lançamento é diagonal ascendente?** Las criaturas vienen de arriba. Subir permite interceptarlas y la velocidad horizontal hace que la orientación elegida por el jugador importe.
31. **Que acontece a um pico fora do ecrã?** `isOutsideScreen()` comprueba el borde superior y ambos lados. `updateTools()` lo quita con el iterador.
32. **Qual é a diferença entre os pontos e os cristais recolhidos?** Un cristal incrementa ambos. Un murciélago alcanzado solo incrementa puntos. La condición de victoria mira `getCrystals()`.
33. **Onde se altera a condição de fim de ronda?** `Game.updateRound()` comprueba primero cero vidas y después el objetivo de diez cristales. Si coinciden en un fotograma, se aplica derrota.
34. **O que é restaurado ao iniciar nova ronda?** Vidas, puntos, cristales, centro inicial, velocidad, estado del salto, orientación y recarga. Se limpian las listas de caídas y picos y se programa otro temporizador.
35. **Como se evita libertar texturas duas vezes?** Solo los animadores propietarios cargan y liberan una textura. Una copia que comparte los fotogramas carece de textura propia. Cada gestor elimina sus entidades antes de liberar su fuente.
36. **Porque é que o HUD diz «Pontos» e «Venceu!»?** La fuente original carece de las letras necesarias para «Pontuação» y «Vitória». Las palabras elegidas comunican lo mismo en portugués y sus glifos existen en el atlas.
37. **O que confirma o teste `verifyGameplay`?** Simula teclas, contactos y peticiones del temporizador para verificar las reglas sin OpenGL. La comprobación de dibujo y legibilidad requiere el backend gráfico.
38. **O que acontece ao fechar a janela?** El backend llama a `dispose()`. El gestor cancela el temporizador antes de destruir sus recursos, y `Game` libera también fondo, jugador, picos, HUD y batch.
