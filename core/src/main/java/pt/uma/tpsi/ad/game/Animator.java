package pt.uma.tpsi.ad.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Animator {

    private static final float FRAME_DURATION = 0.095f;

    private final SpriteBatch batch;
    private final String path;
    private final int columns;
    private final int rows;
    private final Animator source;

    private Texture texture;
    private Animation<TextureRegion> animation;
    private float stateTime;
    private boolean flip;

    public Animator(SpriteBatch batch, String path, int columns, int rows) {
        this.batch = batch;
        this.path = path;
        this.columns = columns;
        this.rows = rows;
        this.source = null;
    }

    // Cada entidade tem o seu próprio relógio e partilha os fotogramas do proprietário.
    public Animator(Animator source) {
        this.batch = source.batch;
        this.path = null;
        this.columns = 0;
        this.rows = 0;
        this.source = source.source == null ? source : source.source;
    }

    public void create() {
        if (this.source != null || this.texture != null) {
            return;
        }
        this.texture = new Texture(Gdx.files.internal(this.path));
        int frameWidth = this.texture.getWidth() / this.columns;
        int frameHeight = this.texture.getHeight() / this.rows;
        TextureRegion[][] regions = TextureRegion.split(this.texture, frameWidth, frameHeight);
        TextureRegion[] frames = new TextureRegion[this.columns * this.rows];

        int index = 0;
        for (int row = 0; row < this.rows; row++) {
            for (int column = 0; column < this.columns; column++) {
                frames[index++] = regions[row][column];
            }
        }
        this.animation = new Animation<>(FRAME_DURATION, frames);
        this.stateTime = 0f;
    }

    public void update(float delta) {
        this.stateTime += delta;
    }

    public void render(float x, float y, float width, float height) {
        Animation<TextureRegion> frames = this.source == null ? this.animation : this.source.animation;
        TextureRegion frame = frames.getKeyFrame(this.stateTime, true);
        if (this.flip) {
            this.batch.draw(frame, x + width, y, -width, height);
        } else {
            this.batch.draw(frame, x, y, width, height);
        }
    }

    public void setFlip(boolean flip) {
        this.flip = flip;
    }

    public void reset() {
        this.stateTime = 0f;
        this.flip = false;
    }

    public void dispose() {
        if (this.texture != null) {
            this.texture.dispose();
            this.texture = null;
            this.animation = null;
        }
    }
}
