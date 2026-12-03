package pt.uma.tpsi.ad.entities;

import pt.uma.tpsi.ad.game.Animator;

public class Rock extends FallingItem {

    static final float SIZE = 64f;
    private static final int DAMAGE = 1;

    public Rock(Animator source, float x, float y, float speed) {
        super(source, x, y, SIZE, speed);
        this.setHitbox(0.16f, 0.16f, 0.69f, 0.70f);
    }

    @Override
    public int getOrder() {
        return 1;
    }

    @Override
    public void onPlayerCollision(Player player) {
        player.takeDamage(DAMAGE);
    }
}
