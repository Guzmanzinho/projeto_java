package pt.uma.tpsi.ad.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import pt.uma.tpsi.ad.game.Animator;

public class Player extends AnimatedSprite {

    private static final float SPEED = 300f;
    private static final float SIZE = 96f;
    private static final float FEET_OFFSET = 7f;
    private static final float JUMP_SPEED = 600f;
    private static final float GRAVITY = 1500f;
    private static final int INITIAL_LIVES = 3;

    private final float worldWidth;
    private final float groundY;
    private float velocityY;
    private boolean onGround;
    private boolean facingLeft;
    private int lives;
    private int score;
    private int crystals;

    public Player(SpriteBatch batch, float worldWidth, float floorY) {
        super(new Animator(batch, "player.png", 4, 1), 0f, 0f, SIZE, SIZE);
        this.worldWidth = worldWidth;
        this.groundY = floorY - FEET_OFFSET;
        this.setHitbox(0.24f, 0.073f, 0.52f, 0.80f);
        this.reset();
    }

    @Override
    public void update(float delta) {
        boolean left = Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A);
        boolean right = Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D);
        boolean moving = left != right;

        if (moving) {
            this.facingLeft = left;
            this.animator.setFlip(this.facingLeft);
            this.x += (left ? -SPEED : SPEED) * delta;
            this.x = MathUtils.clamp(this.x, 0f, this.worldWidth - this.width);
        }

        if (this.onGround && (Gdx.input.isKeyJustPressed(Input.Keys.W)
            || Gdx.input.isKeyJustPressed(Input.Keys.UP))) {
            this.velocityY = JUMP_SPEED;
            this.onGround = false;
        }

        // A velocidade muda com a gravidade. A posição muda com a velocidade.
        if (!this.onGround) {
            this.velocityY -= GRAVITY * delta;
            this.y += this.velocityY * delta;

            if (this.y <= this.groundY) {
                this.y = this.groundY;
                this.velocityY = 0f;
                this.onGround = true;
            }
        }

        if (moving || !this.onGround) {
            this.animator.update(delta);
        }
        this.updateBoundingBox();
    }

    public Tool launchTool(Animator source) {
        float handX = this.x + this.width * (this.facingLeft ? 0.30f : 0.70f);
        float handY = this.y + this.height * 0.54f;
        return new Tool(source, handX, handY, this.facingLeft);
    }

    public void reset() {
        this.x = (this.worldWidth - this.width) / 2f;
        this.y = this.groundY;
        this.velocityY = 0f;
        this.onGround = true;
        this.facingLeft = false;
        this.lives = INITIAL_LIVES;
        this.score = 0;
        this.crystals = 0;
        this.setCollided(false);
        this.animator.reset();
        this.updateBoundingBox();
    }

    public void collectCrystal(int points) {
        this.crystals++;
        this.addScore(points);
    }

    public void addScore(int points) {
        this.score += points;
    }

    public void takeDamage(int damage) {
        this.lives = Math.max(0, this.lives - damage);
    }

    public int getLives() {
        return this.lives;
    }

    public int getScore() {
        return this.score;
    }

    public int getCrystals() {
        return this.crystals;
    }
}
