package pt.uma.tpsi.ad.game;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import pt.uma.tpsi.ad.entities.Creature;
import pt.uma.tpsi.ad.entities.Crystal;
import pt.uma.tpsi.ad.entities.FallingItem;
import pt.uma.tpsi.ad.entities.ItemManager;
import pt.uma.tpsi.ad.entities.Player;
import pt.uma.tpsi.ad.entities.Rock;
import pt.uma.tpsi.ad.entities.Tool;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Verificações de lógica com entrada simulada, sem janela nem contexto OpenGL. */
public final class GameLogicChecks {

    private static final float WIDTH = 1280f;
    private static final float HEIGHT = 720f;
    private static final float FRAME = 1f / 60f;

    private final BlockingQueue<Runnable> posted = new LinkedBlockingQueue<>();
    private final Animator animation = new Animator(null, "tool.png", 4, 1);
    private int down = -1;
    private int justPressed = -1;

    public static void main(String[] args) throws Exception {
        GameLogicChecks checks = new GameLogicChecks();
        checks.installLibGdxStubs();
        checks.movementAndJump();
        checks.fallingItemsAndCollision();
        checks.roundsAndTools();
        checks.timer();
        System.out.println("Verificacoes de logica concluidas: 4/4 grupos passaram.");
    }

    private void installLibGdxStubs() {
        Gdx.input = (Input) Proxy.newProxyInstance(Input.class.getClassLoader(), new Class<?>[]{Input.class},
            (proxy, method, args) -> {
                if ("isKeyPressed".equals(method.getName())) {
                    return (Integer) args[0] == this.down;
                }
                if ("isKeyJustPressed".equals(method.getName())) {
                    return (Integer) args[0] == this.justPressed;
                }
                throw new UnsupportedOperationException(method.getName());
            });

        Gdx.app = (Application) Proxy.newProxyInstance(Application.class.getClassLoader(),
            new Class<?>[]{Application.class}, (proxy, method, args) -> {
                if ("postRunnable".equals(method.getName())) {
                    this.posted.add((Runnable) args[0]);
                    return null;
                }
                throw new UnsupportedOperationException(method.getName());
            });
    }

    private void movementAndJump() {
        Player player = new Player(null, WIDTH, 47f);
        this.down = Input.Keys.A;
        for (int i = 0; i < 180; i++) {
            player.update(FRAME);
        }
        closeTo(0f, player.getX(), "limite esquerdo");
        Tool left = player.launchTool(this.animation);
        float leftX = left.getX();
        left.update(FRAME);
        require(left.getX() < leftX, "lançamento orientado à esquerda");

        this.down = Input.Keys.RIGHT;
        for (int i = 0; i < 300; i++) {
            player.update(FRAME);
        }
        closeTo(1184f, player.getX(), "limite direito");
        Tool right = player.launchTool(this.animation);
        float rightX = right.getX();
        for (int i = 0; i < 30; i++) {
            right.update(FRAME);
        }
        require(right.getX() > rightX && right.isOutsideScreen(WIDTH, HEIGHT), "saída lateral do pico");

        this.down = -1;
        this.justPressed = Input.Keys.W;
        player.update(FRAME);
        require(player.getY() > 40f, "salto");
        this.justPressed = Input.Keys.UP;
        for (int i = 0; i < 20; i++) {
            player.update(FRAME);
        }
        require(player.getY() < 165f, "tentativas de salto no ar");
        this.justPressed = -1;
        for (int i = 0; i < 60; i++) {
            player.update(FRAME);
            require(player.getY() >= 40f, "sem atravessar o chão");
        }
        closeTo(40f, player.getY(), "aterragem");
        closeTo(47f, player.getBoundingBox().y, "base da caixa junto ao chão");
        this.justPressed = Input.Keys.UP;
        player.update(FRAME);
        require(player.getY() > 40f, "novo salto após aterrar");
        this.justPressed = -1;
        System.out.println("OK movimento, limites, salto, gravidade e orientacao");
    }

    private void fallingItemsAndCollision() throws Exception {
        ItemManager manager = new ItemManager(null, WIDTH, HEIGHT);
        Player player = new Player(null, WIDTH, 47f);
        try {
            FallingItem crystal = new Crystal(this.animation, 619f, 55f, 150f);
            FallingItem rock = new Rock(this.animation, 608f, 55f, 150f);
            FallingItem bat = new Creature(this.animation, 600f, 55f, 150f);
            FallingItem missed = new Crystal(this.animation, 0f, -47f, 160f);
            add(manager, bat);
            add(manager, rock);
            add(manager, crystal);
            require(items(manager).get(0) == crystal && items(manager).get(1) == rock
                && items(manager).get(2) == bat, "ordem efetiva do Comparator");

            manager.resolvePlayerCollisions(player);
            manager.resolvePlayerCollisions(player);
            require(player.getLives() == 1, "um dano por cada pedra e criatura");
            require(player.getCrystals() == 1 && player.getScore() == 100, "um prémio por cristal");
            manager.removeInactiveItems();
            require(items(manager).isEmpty(), "remoção dos objetos em colisão");

            add(manager, missed);
            manager.update(0.5f);
            closeTo(-127f, missed.getY(), "velocidade de queda por segundo");
            closeTo(missed.getY() + 48f * 0.115f, missed.getBoundingBox().y, "caixa após queda");
            manager.removeInactiveItems();
            require(items(manager).isEmpty(), "remoção abaixo do ecrã");

            ((Random) field(manager, "random").get(manager)).setSeed(2026L);
            Method generate = method(ItemManager.class, "createRandomItem");
            Set<Class<?>> types = new HashSet<>();
            Set<Float> positions = new HashSet<>();
            Set<Float> speeds = new HashSet<>();
            for (int i = 0; i < 60; i++) {
                FallingItem item = (FallingItem) generate.invoke(manager);
                types.add(item.getClass());
                positions.add(item.getX());
                require(item.getX() >= 0f && item.getX() + spriteWidth(item) <= WIDTH, "geração dentro dos limites");
                closeTo(HEIGHT, item.getY(), "geração no topo");
                item.update(1f);
                float speed = HEIGHT - item.getY();
                require(speed >= 135f && speed <= 220f, "intervalo de velocidades");
                speeds.add(speed);
            }
            require(types.size() == 3 && positions.size() > 50 && speeds.size() > 50, "variedade de geração");
        } finally {
            manager.dispose();
        }
        System.out.println("OK queda, caixas, ordenacao, variacao, recolha, dano e remocao");
    }

    private void roundsAndTools() throws Exception {
        ItemManager manager = new ItemManager(null, WIDTH, HEIGHT);
        Player player = new Player(null, WIDTH, 47f);
        Game game = new Game();
        try {
            field(game, "itemManager").set(game, manager);
            field(game, "player").set(game, player);
            field(game, "toolAnimation").set(game, this.animation);
            Method update = method(Game.class, "update", float.class);
            method(Game.class, "startRound").invoke(game);
            List<?> tools = (List<?>) field(game, "tools").get(game);

            this.justPressed = Input.Keys.SPACE;
            update.invoke(game, FRAME);
            require(tools.size() == 1, "ESPAÇO lança um pico");
            Tool tool = (Tool) tools.get(0);
            float firstY = tool.getY();
            this.justPressed = -1;
            this.down = Input.Keys.SPACE;
            for (int i = 0; i < 18; i++) {
                update.invoke(game, FRAME);
            }
            require(tools.size() == 1 && tool.getY() > firstY, "trajetória e tecla mantida");
            closeTo(tool.getY() + 52f * 0.24f, tool.getBoundingBox().y, "caixa depois de lançar");
            this.down = -1;
            for (int i = 0; i < 100; i++) {
                update.invoke(game, FRAME);
            }
            require(tools.isEmpty(), "pico removido no topo");

            add(manager, new Creature(this.animation, 620f, 60f, 135f));
            this.justPressed = Input.Keys.SPACE;
            update.invoke(game, FRAME);
            this.justPressed = -1;
            require(player.getScore() == 50 && player.getLives() == 3, "impacto do pico tem prioridade");
            require(tools.isEmpty() && items(manager).isEmpty(), "pico e criatura removidos");

            for (int i = 0; i < 10; i++) {
                add(manager, new Crystal(this.animation, 619f, 55f, 135f));
                update.invoke(game, FRAME);
            }
            require(state(game) == GameState.VICTORY && player.getScore() == 1050, "vitória após 10 cristais");
            require(field(manager, "spawnTimer").get(manager) == null, "temporizador parado na vitória");
            add(manager, new Rock(this.animation, 0f, 600f, 135f));
            this.down = Input.Keys.D;
            update.invoke(game, FRAME);
            closeTo(592f, player.getX(), "ronda congelada");
            closeTo(600f, items(manager).get(0).getY(), "queda congelada");
            this.down = -1;

            this.justPressed = Input.Keys.ENTER;
            update.invoke(game, FRAME);
            this.justPressed = -1;
            require(state(game) == GameState.RUNNING && player.getLives() == 3
                && player.getScore() == 0 && player.getCrystals() == 0 && tools.isEmpty()
                && items(manager).isEmpty(), "ENTER limpa a ronda anterior");

            for (int i = 0; i < 3; i++) {
                add(manager, new Rock(this.animation, 608f, 55f, 135f));
                update.invoke(game, FRAME);
            }
            require(state(game) == GameState.DEFEAT && player.getLives() == 0, "derrota na terceira colisão");
            require(field(manager, "spawnTimer").get(manager) == null, "temporizador parado na derrota");
            this.justPressed = Input.Keys.ENTER;
            update.invoke(game, FRAME);
            this.justPressed = -1;
            require(state(game) == GameState.RUNNING && player.getLives() == 3, "terceira ronda");
            closeTo(40f, player.getY(), "reposição no chão");
        } finally {
            manager.dispose();
        }
        System.out.println("OK ESPACO, projeteis, impacto, vitoria, derrota, ENTER e tres rondas");
    }

    private void timer() throws Exception {
        ItemManager manager = new ItemManager(null, WIDTH, HEIGHT);
        try {
            long started = System.nanoTime();
            manager.startSpawning();
            Runnable first = this.awaitSpawn(started, "primeira geração");
            require(items(manager).isEmpty(), "TimerTask só publica o pedido");
            started = System.nanoTime();
            first.run();
            require(items(manager).size() == 1, "adição quando o pedido é executado");

            Runnable stale = this.awaitSpawn(started, "segunda geração");
            manager.startSpawning();
            manager.clear();
            stale.run();
            require(items(manager).isEmpty(), "pedido antigo ignorado na nova ronda");

            Runnable current = this.awaitSpawn(System.nanoTime(), "geração da nova ronda");
            require(this.posted.poll(250, TimeUnit.MILLISECONDS) == null, "sem segundo temporizador");
            manager.stopSpawning();
            current.run();
            require(items(manager).isEmpty(), "pedido pendente ignorado após cancelar");
        } finally {
            manager.dispose();
        }
        System.out.println("OK TimerTask de dois segundos, fila, cancelamento e pedidos antigos");
    }

    private Runnable awaitSpawn(long started, String label) throws InterruptedException {
        Runnable runnable = this.posted.poll(5, TimeUnit.SECONDS);
        long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
        require(runnable != null && elapsed >= 1750L, label + " (" + elapsed + " ms)");
        System.out.println("  " + label + ": " + elapsed + " ms");
        return runnable;
    }

    private static GameState state(Game game) throws Exception {
        return (GameState) field(game, "state").get(game);
    }

    private static float spriteWidth(FallingItem item) {
        if (item instanceof Crystal) {
            return 48f;
        }
        return item instanceof Rock ? 64f : 80f;
    }

    @SuppressWarnings("unchecked")
    private static List<FallingItem> items(ItemManager manager) throws Exception {
        return (List<FallingItem>) field(manager, "items").get(manager);
    }

    private static void add(ItemManager manager, FallingItem item) throws Exception {
        method(ItemManager.class, "addItem", FallingItem.class).invoke(manager, item);
    }

    private static Field field(Object object, String name) throws Exception {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Method method(Class<?> owner, String name, Class<?>... arguments) throws Exception {
        Method method = owner.getDeclaredMethod(name, arguments);
        method.setAccessible(true);
        return method;
    }

    private static void closeTo(float expected, float value, String label) {
        require(Math.abs(expected - value) < 0.05f, label + " esperado=" + expected + ", obtido=" + value);
    }

    private static void require(boolean passed, String label) {
        if (!passed) {
            throw new AssertionError(label);
        }
    }
}
