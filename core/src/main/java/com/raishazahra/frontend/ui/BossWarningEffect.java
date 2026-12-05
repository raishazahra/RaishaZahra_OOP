
package com.raishazahra.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

import java.util.Random;

public class BossWarningEffect {

    private static final int PARTICLE_COUNT = 65;

    private final ShapeRenderer shapes;
    private final BitmapFont warningFont;
    private final BitmapFont subtitleFont;
    private final Random random;

    private final float[] particleX = new float[PARTICLE_COUNT];
    private final float[] particleY = new float[PARTICLE_COUNT];
    private final float[] particleSpeed = new float[PARTICLE_COUNT];
    private final float[] particleSize = new float[PARTICLE_COUNT];

    private float timer;
    private float elapsedTime;

    private float screenWidth;
    private float screenHeight;

    private boolean active;

    private static final Color ICE_BLUE =
        new Color(0.35f, 0.85f, 1f, 1f);

    private static final Color CYAN =
        new Color(0.1f, 0.95f, 1f, 1f);

    private static final Color PURPLE =
        new Color(0.55f, 0.25f, 1f, 1f);

    private static final Color WHITE =
        new Color(0.9f, 0.97f, 1f, 1f);

    public BossWarningEffect() {

        shapes = new ShapeRenderer();

        warningFont = new BitmapFont();
        warningFont.getData().setScale(3.5f);
        warningFont.setColor(WHITE);

        subtitleFont = new BitmapFont();
        subtitleFont.getData().setScale(1.15f);
        subtitleFont.setColor(ICE_BLUE);

        random = new Random();

    }

    public void startWarning(float width, float height) {

        screenWidth = width;
        screenHeight = height;

        timer = 0f;
        elapsedTime = 0f;
        active = true;

        for (int i = 0; i < PARTICLE_COUNT; i++) {

            particleX[i] = random.nextFloat() * width;
            particleY[i] = random.nextFloat() * height;

            particleSpeed[i] = 35f + random.nextFloat() * 100f;
            particleSize[i] = 2f + random.nextFloat() * 4f;
        }
    }

    public void update(float delta, float width, float height) {

        if (!active) return;

        screenWidth = width;
        screenHeight = height;

        timer += delta;
        elapsedTime += delta;

        if (timer >= 3.5f) {
            active = false;
            return;
        }

        for (int i = 0; i < PARTICLE_COUNT; i++) {

            particleY[i] -= particleSpeed[i] * delta;

            particleX[i] += MathUtils.sin(
                elapsedTime * 2f + i
            ) * 18f * delta;

            if (particleY[i] < 0f) {

                particleY[i] = height;
                particleX[i] = random.nextFloat() * width;
            }
        }
    }

    public void render(SpriteBatch batch) {

        if (!active || batch == null) return;

        float progress = MathUtils.clamp(timer / 3.5f, 0f, 1f);

        float pulse = 0.5f
            + 0.5f * MathUtils.sin(elapsedTime * 12f);

        float alpha = MathUtils.clamp(
            Math.min(timer / 0.25f, (3.5f - timer) / 0.35f),
            0f,
            1f
        );

        shapes.setProjectionMatrix(batch.getProjectionMatrix());

        Gdx.gl.glEnable(GL20.GL_BLEND);

        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        renderScreenFlash(alpha, pulse);
        renderEnergyLines(alpha, pulse);
        renderParticles(alpha);
        renderMagicCircle(alpha, progress);
        renderWarningBanner(alpha, pulse);

        Gdx.gl.glDisable(GL20.GL_BLEND);

        renderWarningText(batch, alpha, pulse);
    }

    private void renderScreenFlash(float alpha, float pulse) {

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        float flashAlpha = 0.035f + pulse * 0.035f;

        shapes.setColor(
            0.1f,
            0.45f,
            0.85f,
            flashAlpha * alpha
        );

        shapes.rect(
            0f,
            0f,
            screenWidth,
            screenHeight
        );

        shapes.end();
    }

    private void renderEnergyLines(float alpha, float pulse) {

        float offset = MathUtils.sin(elapsedTime * 5f) * 12f;

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Top energy line
        shapes.setColor(
            CYAN.r,
            CYAN.g,
            CYAN.b,
            alpha * (0.3f + pulse * 0.35f)
        );

        shapes.rect(
            0f,
            screenHeight - 5f + offset,
            screenWidth,
            3f
        );

        // Bottom energy line
        shapes.setColor(
            PURPLE.r,
            PURPLE.g,
            PURPLE.b,
            alpha * (0.3f + pulse * 0.35f)
        );

        shapes.rect(
            0f,
            5f - offset,
            screenWidth,
            3f
        );

        // Side energy bars
        float sideWidth = 3f + pulse * 3f;

        shapes.setColor(
            CYAN.r,
            CYAN.g,
            CYAN.b,
            alpha * 0.65f
        );

        shapes.rect(
            0f,
            0f,
            sideWidth,
            screenHeight
        );

        shapes.setColor(
            PURPLE.r,
            PURPLE.g,
            PURPLE.b,
            alpha * 0.65f
        );

        shapes.rect(
            screenWidth - sideWidth,
            0f,
            sideWidth,
            screenHeight
        );

        shapes.end();
    }

    private void renderParticles(float alpha) {

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        for (int i = 0; i < PARTICLE_COUNT; i++) {

            float pulse = 0.5f
                + 0.5f * MathUtils.sin(
                elapsedTime * 4f + i
            );

            if (i % 3 == 0) {

                shapes.setColor(
                    CYAN.r,
                    CYAN.g,
                    CYAN.b,
                    alpha * 0.65f
                );

            } else {

                shapes.setColor(
                    PURPLE.r,
                    PURPLE.g,
                    PURPLE.b,
                    alpha * 0.5f
                );
            }

            shapes.circle(
                particleX[i],
                particleY[i],
                particleSize[i] + pulse * 2f,
                8
            );
        }

        shapes.end();
    }

    private void renderMagicCircle(float alpha, float progress) {

        float centerX = screenWidth / 2f;
        float centerY = screenHeight / 2f;

        float radius = 35f + progress * 145f;

        float rotation = elapsedTime * 90f;

        shapes.begin(ShapeRenderer.ShapeType.Line);

        shapes.setColor(
            CYAN.r,
            CYAN.g,
            CYAN.b,
            alpha * 0.65f
        );

        shapes.circle(
            centerX,
            centerY,
            radius,
            72
        );

        shapes.setColor(
            PURPLE.r,
            PURPLE.g,
            PURPLE.b,
            alpha * 0.7f
        );

        shapes.circle(
            centerX,
            centerY,
            radius * 0.72f,
            64
        );

        // Rotating arc
        shapes.setColor(
            ICE_BLUE.r,
            ICE_BLUE.g,
            ICE_BLUE.b,
            alpha
        );

        shapes.arc(
            centerX,
            centerY,
            radius * 1.12f,
            rotation,
            230f,
            64
        );

        // Magical star geometry
        for (int i = 0; i < 6; i++) {

            float angle1 = rotation + i * 60f;
            float angle2 = rotation + (i + 2) * 60f;

            float x1 = centerX + MathUtils.cosDeg(angle1) * radius * 0.72f;
            float y1 = centerY + MathUtils.sinDeg(angle1) * radius * 0.72f;

            float x2 = centerX + MathUtils.cosDeg(angle2) * radius * 0.72f;
            float y2 = centerY + MathUtils.sinDeg(angle2) * radius * 0.72f;

            shapes.line(x1, y1, x2, y2);
        }

        shapes.end();
    }

    private void renderWarningBanner(float alpha, float pulse) {

        float bannerWidth = screenWidth * 0.72f;
        float bannerHeight = 100f;

        float bannerX = (screenWidth - bannerWidth) / 2f;
        float bannerY = screenHeight * 0.56f;

        float shift = MathUtils.sin(elapsedTime * 18f) * 3f;

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(
            0.015f,
            0.035f,
            0.12f,
            alpha * 0.88f
        );

        shapes.rect(
            bannerX + shift,
            bannerY,
            bannerWidth,
            bannerHeight
        );

        shapes.setColor(
            CYAN.r,
            CYAN.g,
            CYAN.b,
            alpha * (0.5f + pulse * 0.4f)
        );

        shapes.rect(
            bannerX + shift,
            bannerY + bannerHeight - 3f,
            bannerWidth,
            3f
        );

        shapes.setColor(
            PURPLE.r,
            PURPLE.g,
            PURPLE.b,
            alpha * 0.85f
        );

        shapes.rect(
            bannerX + shift,
            bannerY,
            bannerWidth,
            3f
        );

        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);

        shapes.setColor(
            ICE_BLUE.r,
            ICE_BLUE.g,
            ICE_BLUE.b,
            alpha * 0.8f
        );

        shapes.rect(
            bannerX + shift,
            bannerY,
            bannerWidth,
            bannerHeight
        );

        shapes.end();
    }

    private void renderWarningText(
        SpriteBatch batch,
        float alpha,
        float pulse
    ) {

        batch.begin();

        String warning = "WARNING";

        float textWidth = warningFont.getRegion().getRegionWidth();

        float x = screenWidth / 2f - 100f;
        float y = screenHeight * 0.56f + 65f;

        warningFont.setColor(
            0.15f,
            0.65f,
            1f,
            alpha * 0.65f
        );

        warningFont.draw(
            batch,
            warning,
            x + 3f,
            y - 2f
        );

        warningFont.setColor(
            0.55f + pulse * 0.2f,
            0.85f + pulse * 0.1f,
            1f,
            alpha
        );

        warningFont.draw(
            batch,
            warning,
            x,
            y
        );

        subtitleFont.setColor(
            0.65f,
            0.55f + pulse * 0.2f,
            1f,
            alpha
        );

        String subtitle = "A POWERFUL PRESENCE APPROACHES";

        subtitleFont.draw(
            batch,
            subtitle,
            screenWidth / 2f - 125f,
            screenHeight * 0.56f - 25f
        );

        String countdown = String.valueOf(
            Math.max(1, 4 - (int) timer)
        );

        warningFont.setColor(
            ICE_BLUE.r,
            ICE_BLUE.g,
            ICE_BLUE.b,
            alpha
        );

        warningFont.draw(
            batch,
            countdown,
            screenWidth / 2f - 12f,
            screenHeight * 0.56f - 65f
        );

        batch.end();
    }

    public boolean isActive() {
        return active;
    }

    public void dispose() {

        shapes.dispose();
        warningFont.dispose();
        subtitleFont.dispose();
    }
}
