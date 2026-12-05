
package com.raishazahra.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.raishazahra.frontend.objects.enemies.Boss;

public class BossHealthBar {

    private final ShapeRenderer shapes;
    private final BitmapFont font;

    private float displayedHealth = 1f;
    private float previousHealth = 1f;
    private float damageTimer;

    private static final Color DARK =
        new Color(0.035f, 0.025f, 0.09f, 0.92f);

    private static final Color PINK =
        new Color(1f, 0.25f, 0.62f, 1f);

    private static final Color PURPLE =
        new Color(0.65f, 0.25f, 1f, 1f);

    private static final Color WHITE =
        new Color(0.96f, 0.92f, 1f, 1f);

    public BossHealthBar() {
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(1.15f);
        font.setColor(WHITE);
    }

    public void render(SpriteBatch batch, Boss boss) {
        if (batch == null || boss == null || boss.isDestroyed()) {
            displayedHealth = 1f;
            previousHealth = 1f;
            damageTimer = 0f;
            return;
        }

        float maxHealth = Math.max(1f, boss.getMaxHp());

        float targetHealth = MathUtils.clamp(
            boss.getHp() / maxHealth,
            0f,
            1f
        );

        if (targetHealth < previousHealth) {
            damageTimer = 0.35f;
        }

        previousHealth = targetHealth;

        float delta = Gdx.graphics.getDeltaTime();

        displayedHealth = MathUtils.lerp(
            displayedHealth,
            targetHealth,
            Math.min(1f, delta * 5f)
        );

        damageTimer = Math.max(0f, damageTimer - delta);

        float screenWidth = Gdx.graphics.getWidth();

        float barWidth = Math.min(430f, screenWidth * 0.65f);
        float barHeight = 13f;

        float x = (screenWidth - barWidth) / 2f;
        float y = Gdx.graphics.getHeight() - 43f;

        batch.flush();
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        shapes.setProjectionMatrix(batch.getProjectionMatrix());

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Panel background.
        shapes.setColor(DARK);
        shapes.rect(x - 15f, y - 21f, barWidth + 30f, 49f);

        // Background bar.
        shapes.setColor(0.16f, 0.10f, 0.24f, 1f);
        shapes.rect(x, y, barWidth, barHeight);

        // Damage trail.
        if (damageTimer > 0f) {
            shapes.setColor(1f, 0.75f, 0.85f, 0.85f);
            shapes.rect(
                x,
                y,
                barWidth * Math.max(displayedHealth, targetHealth),
                barHeight
            );
        }

        // Main health bar.
        float healthWidth = barWidth * displayedHealth;

        shapes.setColor(PURPLE);
        shapes.rect(
            x,
            y,
            healthWidth,
            barHeight
        );

        shapes.setColor(PINK);
        shapes.rect(
            x,
            y + 3f,
            healthWidth,
            7f
        );

        // Small highlight.
        shapes.setColor(1f, 0.75f, 0.9f, 0.75f);
        shapes.rect(
            x,
            y + barHeight - 2f,
            healthWidth,
            2f
        );

        shapes.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();

        font.setColor(PINK);
        font.draw(
            batch,
            "RUMIA",
            x,
            y + 30f
        );

        font.setColor(WHITE);
        font.draw(
            batch,
            "BOSS",
            x + barWidth - 45f,
            y + 30f
        );

        font.setColor(WHITE);
        font.draw(
            batch,
            Math.max(0, boss.getHp()) + " / " + (int) maxHealth,
            x + barWidth - 105f,
            y - 8f
        );
    }

    public void dispose() {
        shapes.dispose();
        font.dispose();
    }
}
