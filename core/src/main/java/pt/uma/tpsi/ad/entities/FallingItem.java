package pt.uma.tpsi.ad.entities;

import pt.uma.tpsi.ad.game.Animator;

public abstract class FallingItem extends AnimatedSprite {

    private final float speed;

    protected FallingItem(Animator source, float x, float y, float size, float speed) {
        super(new Animator(source), x, y, size, size);
        this.speed = speed;
    }

    @Override
    public void update(float delta) {
        this.y -= this.speed * delta;
        this.animator.update(delta);
        this.updateBoundingBox();
    }

    public boolean isOutsideScreen() {
        return this.y + this.height <= 0f;
    }

    public abstract int getOrder();

    public abstract void onPlayerCollision(Player player);
}
