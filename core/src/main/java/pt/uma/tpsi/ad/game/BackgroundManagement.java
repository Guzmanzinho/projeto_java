package pt.uma.tpsi.ad.game;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class BackgroundManagement {

    private final Texture background;
    private final Texture platform;
    private final TextureRegion floorTile;
    private final float worldWidth;
    private final float worldHeight;
    private final float floorY;

    public BackgroundManagement(float worldWidth, float worldHeight, float floorY) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.floorY = floorY;
        this.background = new Texture("bg.png");
        this.platform = new Texture("platform.png");
        // O recorte aproveita a superfície da pedra e permite repeti-la de lado a lado.
        this.floorTile = new TextureRegion(this.platform, 8, 77, 144, 72);
    }

    public void render(SpriteBatch batch) {
        batch.draw(this.background, 0f, 0f, this.worldWidth, this.worldHeight);

        int tileWidth = this.floorTile.getRegionWidth();
        int tileHeight = this.floorTile.getRegionHeight();
        for (int x = 0; x < this.worldWidth; x += tileWidth) {
            batch.draw(this.floorTile, x, this.floorY - tileHeight, tileWidth, tileHeight);
        }
    }

    public void dispose() {
        this.platform.dispose();
        this.background.dispose();
    }
}
