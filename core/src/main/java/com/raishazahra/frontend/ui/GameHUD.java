
package com.raishazahra.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.raishazahra.frontend.observers.GameObserver;

public class GameHUD implements GameObserver {

    private long score;
    private int hp;
    private int power;
    private int spellCards;
    private int graze;
    private int lives;

    private final BitmapFont font;
    private final BitmapFont titleFont;
    private final BitmapFont scoreFont;
    private final ShapeRenderer shapes;

    private float elapsedTime;

    private static final Color PANEL =
        new Color(0.025f, 0.035f, 0.085f, 0.96f);

    private static final Color PANEL_LIGHT =
        new Color(0.075f, 0.085f, 0.17f, 1f);

    private static final Color PURPLE =
        new Color(0.65f, 0.35f, 1f, 1f);

    private static final Color PINK =
        new Color(1f, 0.32f, 0.68f, 1f);

    private static final Color CYAN =
        new Color(0.25f, 0.85f, 1f, 1f);

    private static final Color MUTED =
        new Color(0.58f, 0.65f, 0.8f, 1f);

    private static final Color WHITE =
        new Color(0.95f, 0.97f, 1f, 1f);

    public GameHUD() {

        font = new BitmapFont();
        font.setColor(WHITE);
        font.getData().setScale(1f);

        titleFont = new BitmapFont();
        titleFont.setColor(PINK);
        titleFont.getData().setScale(1.3f);

        scoreFont = new BitmapFont();
        scoreFont.setColor(WHITE);
        scoreFont.getData().setScale(1.15f);

        shapes = new ShapeRenderer();
    }

    @Override
    public void onScoreChanged(long score) {
        this.score = score;
    }

    @Override
    public void onHpChanged(int hp) {
        this.hp = hp;
    }

    @Override
    public void onPowerChanged(int power) {
        this.power = power;
    }

    @Override
    public void onSpellCardsChanged(int spellCards) {
        this.spellCards = spellCards;
    }

    @Override
    public void onGrazeChanged(int graze) {
        this.graze = graze;
    }

    @Override
    public void onLivesChanged(int lives) {
        this.lives = lives;
    }

    public void render(SpriteBatch batch) {

        if (batch == null) return;

        elapsedTime += Gdx.graphics.getDeltaTime();

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        float panelWidth = 190f;
        float panelHeight = 330f;

        float panelX = screenWidth - panelWidth - 12f;
        float panelY = screenHeight - panelHeight - 12f;

        float controlsY = 18f;

        float pulse = 0.5f
            + 0.5f * MathUtils.sin(elapsedTime * 2.5f);

        batch.flush();
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);

        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        shapes.setProjectionMatrix(batch.getProjectionMatrix());

        renderMainPanel(
            panelX,
            panelY,
            panelWidth,
            panelHeight,
            pulse
        );

        renderControlsPanel(
            panelX,
            controlsY,
            panelWidth,
            pulse
        );

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();

        renderMainText(
            batch,
            panelX,
            panelY,
            panelHeight
        );

        renderControlsText(
            batch,
            panelX,
            controlsY
        );

        font.setColor(WHITE);
    }

    private void renderMainPanel(
        float x,
        float y,
        float width,
        float height,
        float pulse
    ) {

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Main panel
        shapes.setColor(PANEL);
        shapes.rect(x, y, width, height);

        // Header
        shapes.setColor(PANEL_LIGHT);
        shapes.rect(
            x + 3f,
            y + height - 52f,
            width - 6f,
            49f
        );

        // Header glow
        shapes.setColor(
            PURPLE.r,
            PURPLE.g,
            PURPLE.b,
            0.15f + pulse * 0.12f
        );

        shapes.rect(
            x + 3f,
            y + height - 55f,
            width - 6f,
            3f
        );

        // Left neon strip
        shapes.setColor(PINK);
        shapes.rect(x, y, 3f, height);

        // Right neon strip
        shapes.setColor(
            CYAN.r,
            CYAN.g,
            CYAN.b,
            0.65f
        );

        shapes.rect(x + width - 2f, y, 2f, height);

        // Score background
        shapes.setColor(
            0.12f,
            0.10f,
            0.23f,
            1f
        );

        shapes.rect(
            x + 12f,
            y + height - 112f,
            width - 24f,
            45f
        );

        // Health bar background
        shapes.setColor(
            0.15f,
            0.07f,
            0.14f,
            1f
        );

        shapes.rect(
            x + 14f,
            y + height - 155f,
            width - 28f,
            7f
        );

        // Health bar
        float hpRatio = MathUtils.clamp(hp / 100f, 0f, 1f);

        shapes.setColor(
            PINK.r,
            PINK.g,
            PINK.b,
            0.8f
        );

        shapes.rect(
            x + 14f,
            y + height - 155f,
            (width - 28f) * hpRatio,
            7f
        );

        // Stat separators
        shapes.setColor(
            0.22f,
            0.23f,
            0.38f,
            0.8f
        );

        for (int i = 0; i < 4; i++) {

            shapes.rect(
                x + 14f,
                y + height - 198f - i * 34f,
                width - 28f,
                1f
            );
        }

        shapes.end();

        // Panel borders
        shapes.begin(ShapeRenderer.ShapeType.Line);

        shapes.setColor(
            PURPLE.r,
            PURPLE.g,
            PURPLE.b,
            0.45f + pulse * 0.35f
        );

        shapes.rect(
            x,
            y,
            width,
            height
        );

        shapes.setColor(
            CYAN.r,
            CYAN.g,
            CYAN.b,
            0.25f
        );

        shapes.rect(
            x + 5f,
            y + 5f,
            width - 10f,
            height - 10f
        );

        shapes.end();

        renderCornerDecorations(x, y, width, height);
    }

    private void renderCornerDecorations(
        float x,
        float y,
        float width,
        float height
    ) {

        shapes.begin(ShapeRenderer.ShapeType.Line);

        shapes.setColor(PURPLE);

        float size = 12f;

        // Top left
        shapes.line(x, y + height - size, x, y + height);
        shapes.line(x, y + height, x + size, y + height);

        // Top right
        shapes.line(x + width - size, y + height, x + width, y + height);
        shapes.line(x + width, y + height - size, x + width, y + height);

        // Bottom left
        shapes.line(x, y, x + size, y);
        shapes.line(x, y, x, y + size);

        // Bottom right
        shapes.line(x + width - size, y, x + width, y);
        shapes.line(x + width, y, x + width, y + size);

        shapes.end();
    }

    private void renderControlsPanel(
        float x,
        float y,
        float width,
        float pulse
    ) {

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(PANEL);
        shapes.rect(x, y, width, 120f);

        shapes.setColor(PANEL_LIGHT);
        shapes.rect(
            x + 3f,
            y + 78f,
            width - 6f,
            39f
        );

        shapes.setColor(CYAN);
        shapes.rect(x, y, 3f, 120f);

        shapes.setColor(
            PURPLE.r,
            PURPLE.g,
            PURPLE.b,
            0.15f + pulse * 0.12f
        );

        shapes.rect(
            x + 3f,
            y + 76f,
            width - 6f,
            2f
        );

        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);

        shapes.setColor(
            CYAN.r,
            CYAN.g,
            CYAN.b,
            0.45f
        );

        shapes.rect(x, y, width, 120f);

        shapes.end();
    }

    private void renderMainText(
        SpriteBatch batch,
        float x,
        float y,
        float height
    ) {

        titleFont.setColor(PINK);

        titleFont.draw(
            batch,
            "PLAYER STATUS",
            x + 14f,
            y + height - 29f
        );

        font.setColor(MUTED);

        font.draw(
            batch,
            "SCORE",
            x + 14f,
            y + height - 78f
        );

        scoreFont.setColor(WHITE);

        scoreFont.draw(
            batch,
            String.format("%09d", score),
            x + 14f,
            y + height - 101f
        );

        font.setColor(MUTED);

        font.draw(
            batch,
            "HP",
            x + 14f,
            y + height - 137f
        );

        font.setColor(PINK);

        font.draw(
            batch,
            hp + "%",
            x + 145f,
            y + height - 137f
        );

        drawStat(
            batch,
            "POWER",
            String.valueOf(power),
            x,
            y + height - 184f,
            CYAN
        );

        drawStat(
            batch,
            "SPELL CARDS",
            String.valueOf(spellCards),
            x,
            y + height - 218f,
            PINK
        );

        drawStat(
            batch,
            "GRAZE",
            String.valueOf(graze),
            x,
            y + height - 252f,
            CYAN
        );

        drawStat(
            batch,
            "LIVES",
            String.valueOf(lives),
            x,
            y + height - 286f,
            PINK
        );
    }

    private void renderControlsText(
        SpriteBatch batch,
        float x,
        float y
    ) {

        titleFont.setColor(CYAN);

        titleFont.draw(
            batch,
            "CONTROLS",
            x + 14f,
            y + 103f
        );

        font.setColor(WHITE);

        font.draw(
            batch,
            "WASD / ARROWS",
            x + 14f,
            y + 78f
        );

        font.setColor(MUTED);

        font.draw(
            batch,
            "Movement",
            x + 14f,
            y + 61f
        );

        font.setColor(WHITE);

        font.draw(
            batch,
            "SHIFT  -  Focus",
            x + 14f,
            y + 40f
        );

        font.draw(
            batch,
            "Z Shoot    X Bomb",
            x + 14f,
            y + 20f
        );
    }

    private void drawStat(
        SpriteBatch batch,
        String label,
        String value,
        float x,
        float y,
        Color accent
    ) {

        font.setColor(MUTED);
        font.draw(batch, label, x + 14f, y);

        font.setColor(accent);
        font.draw(batch, value, x + 145f, y);

        font.setColor(WHITE);
    }

    public void dispose() {

        font.dispose();
        titleFont.dispose();
        scoreFont.dispose();
        shapes.dispose();
    }
}
