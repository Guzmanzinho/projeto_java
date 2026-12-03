package pt.uma.tpsi.ad.entities;

import pt.uma.tpsi.ad.game.Animator;

public class Crystal extends FallingItem {

    static final float SIZE = 48f;
    private static final int SCORE = 100;

    public Crystal(Animator source, float x, float y, float speed) {
        super(source, x, y, SIZE, speed);
        this.setHitbox(0.27f, 0.115f, 0.46f, 0.72f);
    }

    @Override
    public int getOrder() {
        return 0;
    }

    @Override
    public void onPlayerCollision(Player player) {
        player.collectCrystal(SCORE);
    }
}
