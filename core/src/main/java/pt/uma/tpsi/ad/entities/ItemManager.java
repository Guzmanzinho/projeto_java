package pt.uma.tpsi.ad.entities;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pt.uma.tpsi.ad.game.Animator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class ItemManager {

    private static final long SPAWN_INTERVAL_MS = 2000L;
    private static final float MIN_FALL_SPEED = 135f;
    private static final float MAX_FALL_SPEED = 220f;
    private static final Comparator<FallingItem> BY_TYPE = Comparator.comparingInt(FallingItem::getOrder);

    private final List<FallingItem> items = new ArrayList<>();
    private final Random random = new Random();
    private final Animator crystalAnimation;
    private final Animator rockAnimation;
    private final Animator creatureAnimation;
    private final float worldWidth;
    private final float worldHeight;
    private Timer spawnTimer;

    public ItemManager(SpriteBatch batch, float worldWidth, float worldHeight) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.crystalAnimation = new Animator(batch, "crystal.png", 4, 1);
        this.rockAnimation = new Animator(batch, "rock.png", 4, 1);
        this.creatureAnimation = new Animator(batch, "creature.png", 4, 1);
    }

    public void create() {
        this.crystalAnimation.create();
        this.rockAnimation.create();
        this.creatureAnimation.create();
    }

    public void startSpawning() {
        this.stopSpawning();
        Application application = Gdx.app;
        Timer roundTimer = new Timer("Crystal Cavern - quedas", true);
        this.spawnTimer = roundTimer;

        roundTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                application.postRunnable(() -> {
                    // Um pedido enfileirado pode chegar depois do fim ou do reinício.
                    if (ItemManager.this.spawnTimer == roundTimer) {
                        ItemManager.this.addItem(ItemManager.this.createRandomItem());
                    }
                });
            }
        }, SPAWN_INTERVAL_MS, SPAWN_INTERVAL_MS);
    }

    public void stopSpawning() {
        if (this.spawnTimer != null) {
            this.spawnTimer.cancel();
            this.spawnTimer = null;
        }
    }

    private FallingItem createRandomItem() {
        float speed = MIN_FALL_SPEED + this.random.nextFloat() * (MAX_FALL_SPEED - MIN_FALL_SPEED);

        switch (this.random.nextInt(3)) {
            case 0:
                return new Crystal(this.crystalAnimation, this.randomX(Crystal.SIZE), this.worldHeight, speed);
            case 1:
                return new Rock(this.rockAnimation, this.randomX(Rock.SIZE), this.worldHeight, speed);
            default:
                return new Creature(this.creatureAnimation, this.randomX(Creature.SIZE), this.worldHeight, speed);
        }
    }

    private float randomX(float size) {
        return this.random.nextFloat() * (this.worldWidth - size);
    }

    private void addItem(FallingItem item) {
        this.items.add(item);
        this.items.sort(BY_TYPE);
    }

    public void update(float delta) {
        for (FallingItem item : this.items) {
            item.update(delta);
        }
    }

    public void resolveToolCollisions(Tool tool, Player player) {
        if (tool.isCollided()) {
            return;
        }
        for (FallingItem item : this.items) {
            if (item instanceof Creature && !item.isCollided() && tool.collidedWith(item)) {
                item.setCollided(true);
                tool.setCollided(true);
                ((Creature) item).onToolCollision(player);
                return;
            }
        }
    }

    public void resolvePlayerCollisions(Player player) {
        for (FallingItem item : this.items) {
            if (!item.isCollided() && player.collidedWith(item)) {
                item.setCollided(true);
                item.onPlayerCollision(player);
            }
        }
    }

    public void removeInactiveItems() {
        Iterator<FallingItem> iterator = this.items.iterator();
        while (iterator.hasNext()) {
            FallingItem item = iterator.next();
            if (item.isCollided() || item.isOutsideScreen()) {
                iterator.remove();
                item.dispose();
            }
        }
    }

    public void render() {
        for (FallingItem item : this.items) {
            item.render();
        }
    }

    public void clear() {
        for (FallingItem item : this.items) {
            item.dispose();
        }
        this.items.clear();
    }

    public void dispose() {
        this.stopSpawning();
        this.clear();
        this.crystalAnimation.dispose();
        this.rockAnimation.dispose();
        this.creatureAnimation.dispose();
    }
}
