package pt.uma.tpsi.ad.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pt.uma.tpsi.ad.entities.Player;

public class HUD {

    private static final Color TEXT = new Color(0.90f, 0.95f, 1f, 1f);
    private static final Color CRYSTAL = new Color(0.43f, 0.91f, 1f, 1f);
    private static final Color DANGER = new Color(1f, 0.65f, 0.59f, 1f);

    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    private final Texture pixel;

    public HUD() {
        this.font = new BitmapFont(
            Gdx.files.internal("gamefont.fnt"), Gdx.files.internal("gamefont.png"), false
        );

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        this.pixel = new Texture(pixmap);
        pixmap.dispose();
    }

    public void render(SpriteBatch batch, Player player, int target, GameState state,
                       float worldWidth, float worldHeight) {
        if (state != GameState.RUNNING) {
            this.drawPanel(batch, 0f, 0f, worldWidth, worldHeight, 0.62f);
        }

        float top = worldHeight - 24f;
        this.drawPanel(batch, 24f, top - 55f, worldWidth - 48f, 55f, 0.89f);
        this.font.setColor(TEXT);
        this.font.draw(batch, "Crystal Cavern", 46f, top - 13f);
        this.font.setColor(player.getLives() <= 1 ? DANGER : TEXT);
        this.font.draw(batch, "Vida: " + player.getLives(), 430f, top - 13f);
        this.font.setColor(TEXT);
        this.font.draw(batch, "Pontos: " + player.getScore(), 645f, top - 13f);
        this.font.setColor(CRYSTAL);
        this.font.draw(batch, "Cristais: " + player.getCrystals() + "/" + target, 947f, top - 13f);

        if (state != GameState.RUNNING) {
            this.drawResult(batch, state, worldWidth / 2f, worldHeight / 2f);
        }
    }

    private void drawResult(SpriteBatch batch, GameState state, float centerX, float centerY) {
        boolean victory = state == GameState.VICTORY;
        this.drawPanel(batch, centerX - 290f, centerY - 92f, 580f, 184f, 0.97f);
        this.font.getData().setScale(1.65f);
        this.font.setColor(victory ? CRYSTAL : DANGER);
        this.drawCentered(batch, victory ? "Venceu!" : "Derrota!", centerX, centerY + 52f);

        this.font.getData().setScale(1f);
        this.font.setColor(TEXT);
        this.drawCentered(batch, "Prima ENTER para jogar novamente.", centerX, centerY - 17f);
    }

    private void drawCentered(SpriteBatch batch, String text, float centerX, float y) {
        this.layout.setText(this.font, text);
        this.font.draw(batch, this.layout, centerX - this.layout.width / 2f, y);
    }

    private void drawPanel(SpriteBatch batch, float x, float y, float width, float height, float alpha) {
        batch.setColor(0.045f, 0.075f, 0.14f, alpha);
        batch.draw(this.pixel, x, y, width, height);
        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        this.pixel.dispose();
        this.font.dispose();
    }
}
