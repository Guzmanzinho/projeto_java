package pt.uma.tpsi.ad.entities;

import pt.uma.tpsi.ad.game.Animator;

public class Creature extends FallingItem {

    static final float SIZE = 80f;
    private static final int DAMAGE = 1;
    private static final int HIT_SCORE = 50;

    public Creature(Animator source, float x, float y, float speed) {
        super(source, x, y, SIZE, speed);
        this.setHitbox(0.11f, 0.27f, 0.78f, 0.46f);
    }

    @Override
    public int getOrder() {
        return 2;
    }

    @Override
    public void onPlayerCollision(Player player) {
        player.takeDamage(DAMAGE);
    }

    public void onToolCollision(Player player) {
        player.addScore(HIT_SCORE);
    }
}
