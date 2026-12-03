
package com.raishazahra.frontend.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.raishazahra.frontend.observers.GameObserver;

public class GameHUD implements GameObserver {

    private long score;
    private int hp;
    private int power;
    private int spellCards;
    private int graze;
    private int lives;

    private final BitmapFont titleFont;
    private final BitmapFont font;
    private final BitmapFont smallFont;

    private final Texture pixel;

    private static final Color PANEL =
        new Color(0.035f, 0.045f, 0.09f, 0.88f);

    private static final Color PANEL_BORDER =
        new Color(0.35f, 0.25f, 0.55f, 1f);

    private static final Color PURPLE =
        new Color(0.65f, 0.45f, 0.95f, 1f);

    private static final Color PINK =
        new Color(0.95f, 0.38f, 0.62f, 1f);

    private static final Color WHITE =
        new Color(0.95f, 0.95f, 1f, 1f);

    private static final Color MUTED =
        new Color(0.65f, 0.68f, 0.78f, 1f);

    private static final Color BAR_BG =
        new Color(0.19f, 0.19f, 0.29f, 1f);

    public GameHUD() {

        titleFont = new BitmapFont();
        titleFont.getData().setScale(1.15f);

        font = new BitmapFont();
        font.getData().setScale(0.85f);

        smallFont = new BitmapFont();
        smallFont.getData().setScale(0.7f);

        titleFont.setColor(WHITE);
        font.setColor(WHITE);
        smallFont.setColor(MUTED);

        Pixmap pixmap = new Pixmap(
            1,
            1,
            Pixmap.Format.RGBA8888
        );

        pixmap.setColor(Color.WHITE);
        pixmap.fill();

        pixel = new Texture(pixmap);

        pixmap.dispose();
    }

    // Observer Pattern

    @Override
    public void onScoreChanged(long score) {
        this.score = score;
    }

    @Override
    public void onHpChanged(int hp) {
        this.hp = Math.max(0, hp);
    }

    @Override
    public void onPowerChanged(int power) {
        this.power = Math.max(0, power);
    }

    @Override
    public void onSpellCardsChanged(int spellCards) {
        this.spellCards = Math.max(0, spellCards);
    }

    @Override
    public void onGrazeChanged(int graze) {
        this.graze = Math.max(0, graze);
    }

    @Override
    public void onLivesChanged(int lives) {
        this.lives = Math.max(0, lives);
    }

    public void render(SpriteBatch batch) {

        if (batch == null) return;

        // Top HUD panel
        drawRect(
            batch,
            8,
            416,
            624,
            56,
            PANEL
        );

        drawRect(
            batch,
            8,
            416,
            624,
            2,
            PANEL_BORDER
        );

        // Game title
        titleFont.setColor(PURPLE);

        titleFont.draw(
            batch,
            "TOUHOU PROJECT",
            20,
            454
        );

        smallFont.setColor(MUTED);

        smallFont.draw(
            batch,
            "REIMU HAKUREI",
            20,
            437
        );

        // Score
        drawLabel(
            batch,
            "SCORE",
            230,
            454
        );

        font.setColor(WHITE);

        font.draw(
            batch,
            String.format("%09d", score),
            230,
            434
        );

        // HP
        drawLabel(
            batch,
            "PLAYER HP",
            430,
            454
        );

        drawRect(
            batch,
            430,
            434,
            175,
            9,
            BAR_BG
        );

        drawRect(
            batch,
            430,
            434,
            175 * clamp(hp / 100f),
            9,
            PINK
        );

        // Bottom information panel
        drawRect(
            batch,
            8,
            8,
            624,
            58,
            PANEL
        );

        drawRect(
            batch,
            8,
            64,
            624,
            2,
            PANEL_BORDER
        );

        // Power
        drawLabel(
            batch,
            "POWER",
            22,
            49
        );

        drawValue(
            batch,
            String.valueOf(power),
            22,
            29
        );

        // Spell cards
        drawLabel(
            batch,
            "SPELL CARDS",
            140,
            49
        );

        drawValue(
            batch,
            String.valueOf(spellCards),
            140,
            29
        );

        // Lives
        drawLabel(
            batch,
            "LIVES",
            285,
            49
        );

        drawValue(
            batch,
            String.valueOf(lives),
            285,
            29
        );

        // Graze
        drawLabel(
            batch,
            "GRAZE",
            390,
            49
        );

        drawValue(
            batch,
            String.valueOf(graze),
            390,
            29
        );

        // Controls
        drawLabel(
            batch,
            "WASD MOVE",
            500,
            49
        );

        drawLabel(
            batch,
            "Z SHOOT  X BOMB",
            500,
            29
        );

        // Small decorative line
        drawRect(
            batch,
            22,
            18,
            585,
            1,
            PANEL_BORDER
        );
    }

    private void drawLabel(
        SpriteBatch batch,
        String text,
        float x,
        float y
    ) {

        smallFont.setColor(MUTED);
        smallFont.draw(batch, text, x, y);
    }

    private void drawValue(
        SpriteBatch batch,
        String text,
        float x,
        float y
    ) {

        font.setColor(WHITE);
        font.draw(batch, text, x, y);
    }

    private void drawRect(
        SpriteBatch batch,
        float x,
        float y,
        float width,
        float height,
        Color color
    ) {

        batch.setColor(color);

        batch.draw(
            pixel,
            x,
            y,
            width,
            height
        );

        batch.setColor(Color.WHITE);
    }

    private float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    public void dispose() {

        titleFont.dispose();
        font.dispose();
        smallFont.dispose();

        pixel.dispose();
    }
}
