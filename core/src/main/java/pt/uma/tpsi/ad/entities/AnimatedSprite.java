package pt.uma.tpsi.ad.entities;

import com.badlogic.gdx.math.Rectangle;
import pt.uma.tpsi.ad.game.Animator;

public abstract class AnimatedSprite {

    protected final Animator animator;
    protected float x;
    protected float y;
    protected final float width;
    protected final float height;

    private final Rectangle boundingBox;
    private boolean collided;
    private float hitboxLeft;
    private float hitboxBottom;
    private float hitboxWidth = 1f;
    private float hitboxHeight = 1f;

    protected AnimatedSprite(Animator animator, float x, float y, float width, float height) {
        this.animator = animator;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.boundingBox = new Rectangle(x, y, width, height);
    }

    public void create() {
        this.animator.create();
    }

    public abstract void update(float delta);

    public void render() {
        this.animator.render(this.x, this.y, this.width, this.height);
    }

    // As frações do fotograma excluem as margens transparentes.
    protected void setHitbox(float left, float bottom, float width, float height) {
        this.hitboxLeft = left;
        this.hitboxBottom = bottom;
        this.hitboxWidth = width;
        this.hitboxHeight = height;
        this.updateBoundingBox();
    }

    protected void updateBoundingBox() {
        this.boundingBox.set(
            this.x + this.width * this.hitboxLeft,
            this.y + this.height * this.hitboxBottom,
            this.width * this.hitboxWidth,
            this.height * this.hitboxHeight
        );
    }

    public boolean collidedWith(AnimatedSprite other) {
        return this.boundingBox.overlaps(other.boundingBox);
    }

    public void dispose() {
        this.animator.dispose();
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }

    public Rectangle getBoundingBox() {
        return this.boundingBox;
    }

    public boolean isCollided() {
        return this.collided;
    }

    public void setCollided(boolean collided) {
        this.collided = collided;
    }
}
