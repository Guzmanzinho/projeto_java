package pt.uma.tpsi.ad.entities;

import pt.uma.tpsi.ad.game.Animator;

public class Tool extends AnimatedSprite {

    private static final float SIZE = 52f;
    private static final float HORIZONTAL_SPEED = 180f;
    private static final float VERTICAL_SPEED = 520f;

    private final float velocityX;

    public Tool(Animator source, float handX, float handY, boolean facingLeft) {
        super(new Animator(source), handX - SIZE / 2f, handY - SIZE / 2f, SIZE, SIZE);
        this.velocityX = facingLeft ? -HORIZONTAL_SPEED : HORIZONTAL_SPEED;
        this.animator.setFlip(facingLeft);
        this.setHitbox(0.21f, 0.24f, 0.58f, 0.53f);
    }

    @Override
    public void update(float delta) {
        this.x += this.velocityX * delta;
        this.y += VERTICAL_SPEED * delta;
        this.animator.update(delta);
        this.updateBoundingBox();
    }

    public boolean isOutsideScreen(float worldWidth, float worldHeight) {
        return this.x + this.width <= 0f || this.x >= worldWidth || this.y >= worldHeight;
    }
}
