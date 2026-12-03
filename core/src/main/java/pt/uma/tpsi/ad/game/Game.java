package pt.uma.tpsi.ad.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import pt.uma.tpsi.ad.entities.ItemManager;
import pt.uma.tpsi.ad.entities.Player;
import pt.uma.tpsi.ad.entities.Tool;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Game extends ApplicationAdapter {

    private static final float WORLD_WIDTH = 1280f;
    private static final float WORLD_HEIGHT = 720f;
    private static final float FLOOR_Y = 47f;
    private static final float MAX_DELTA = 1f / 30f;
    private static final float THROW_COOLDOWN = 0.25f;
    private static final int CRYSTAL_TARGET = 10;

    private final List<Tool> tools = new ArrayList<>();
    private SpriteBatch batch;
    private FitViewport viewport;
    private BackgroundManagement backgroundManagement;
    private Player player;
    private ItemManager itemManager;
    private Animator toolAnimation;
    private HUD hud;
    private GameState state;
    private float throwCooldown;

    @Override
    public void create() {
        this.batch = new SpriteBatch();
        this.viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT);
        this.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        this.backgroundManagement = new BackgroundManagement(WORLD_WIDTH, WORLD_HEIGHT, FLOOR_Y);
        this.player = new Player(this.batch, WORLD_WIDTH, FLOOR_Y);
        this.player.create();
        this.itemManager = new ItemManager(this.batch, WORLD_WIDTH, WORLD_HEIGHT);
        this.itemManager.create();
        this.toolAnimation = new Animator(this.batch, "tool.png", 4, 1);
        this.toolAnimation.create();
        this.hud = new HUD();
        this.startRound();
    }

    @Override
    public void render() {
        this.update(Math.min(Gdx.graphics.getDeltaTime(), MAX_DELTA));

        ScreenUtils.clear(0.021f, 0.032f, 0.057f, 1f);
        this.viewport.apply();
        this.batch.setProjectionMatrix(this.viewport.getCamera().combined);

        this.batch.begin();
        this.backgroundManagement.render(this.batch);
        this.itemManager.render();
        this.player.render();
        for (Tool tool : this.tools) {
            tool.render();
        }
        this.hud.render(this.batch, this.player, CRYSTAL_TARGET, this.state, WORLD_WIDTH, WORLD_HEIGHT);
        this.batch.end();
    }

    private void update(float delta) {
        if (this.state == GameState.RUNNING) {
            this.updateRound(delta);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            this.startRound();
        }
    }

    private void updateRound(float delta) {
        this.player.update(delta);
        this.updateThrow(delta);
        this.itemManager.update(delta);

        // O pico resolve o impacto antes de a criatura poder ferir o jogador.
        this.updateTools(delta);
        this.itemManager.resolvePlayerCollisions(this.player);
        this.itemManager.removeInactiveItems();

        if (this.player.getLives() == 0) {
            this.finishRound(GameState.DEFEAT);
        } else if (this.player.getCrystals() >= CRYSTAL_TARGET) {
            this.finishRound(GameState.VICTORY);
        }
    }

    private void updateThrow(float delta) {
        this.throwCooldown = Math.max(0f, this.throwCooldown - delta);
        if (this.throwCooldown == 0f && Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            this.tools.add(this.player.launchTool(this.toolAnimation));
            this.throwCooldown = THROW_COOLDOWN;
        }
    }

    private void updateTools(float delta) {
        Iterator<Tool> iterator = this.tools.iterator();
        while (iterator.hasNext()) {
            Tool tool = iterator.next();
            tool.update(delta);
            this.itemManager.resolveToolCollisions(tool, this.player);

            if (tool.isCollided() || tool.isOutsideScreen(WORLD_WIDTH, WORLD_HEIGHT)) {
                iterator.remove();
                tool.dispose();
            }
        }
    }

    private void startRound() {
        this.itemManager.clear();
        this.clearTools();
        this.player.reset();
        this.throwCooldown = 0f;
        this.state = GameState.RUNNING;
        this.itemManager.startSpawning();
    }

    private void finishRound(GameState result) {
        this.state = result;
        this.itemManager.stopSpawning();
    }

    private void clearTools() {
        for (Tool tool : this.tools) {
            tool.dispose();
        }
        this.tools.clear();
    }

    @Override
    public void resize(int width, int height) {
        this.viewport.update(width, height, true);
    }

    @Override
    public void pause() {
        this.itemManager.stopSpawning();
    }

    @Override
    public void resume() {
        if (this.state == GameState.RUNNING) {
            this.itemManager.startSpawning();
        }
    }

    @Override
    public void dispose() {
        this.itemManager.dispose();
        this.clearTools();
        this.toolAnimation.dispose();
        this.player.dispose();
        this.backgroundManagement.dispose();
        this.hud.dispose();
        this.batch.dispose();
    }
}
