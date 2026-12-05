
package com.raishazahra.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

import com.raishazahra.frontend.objects.bullets.Bullet;
import com.raishazahra.frontend.objects.enemies.Boss;
import com.raishazahra.frontend.systems.BulletManager;

import java.util.Random;

public class MidnightFantasyEffects {

    private static final int STAR_COUNT = 120;
    private static final int PARTICLE_COUNT = 45;
    private static final int SHOOTING_STAR_COUNT = 5;

    private final ShapeRenderer shapes;
    private final Random random;

    private final float[] starX = new float[STAR_COUNT];
    private final float[] starY = new float[STAR_COUNT];
    private final float[] starSpeed = new float[STAR_COUNT];
    private final float[] starSize = new float[STAR_COUNT];
    private final float[] starPhase = new float[STAR_COUNT];

    private final float[] particleX = new float[PARTICLE_COUNT];
    private final float[] particleY = new float[PARTICLE_COUNT];
    private final float[] particleSpeed = new float[PARTICLE_COUNT];
    private final float[] particleSize = new float[PARTICLE_COUNT];
    private final float[] particlePhase = new float[PARTICLE_COUNT];

    private final float[] shootingX = new float[SHOOTING_STAR_COUNT];
    private final float[] shootingY = new float[SHOOTING_STAR_COUNT];
    private final float[] shootingSpeed = new float[SHOOTING_STAR_COUNT];
    private final float[] shootingLength = new float[SHOOTING_STAR_COUNT];

    private float elapsedTime;
    private float screenWidth;
    private float screenHeight;

    private boolean initialized;

    private float entranceTimer = -1f;
    private float entranceX;
    private float entranceY;

    public MidnightFantasyEffects() {
        shapes = new ShapeRenderer();
        random = new Random();
    }

    private void initialize(float width, float height) {

        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] = random.nextFloat() * width;
            starY[i] = random.nextFloat() * height;
            starSpeed[i] = 10f + random.nextFloat() * 45f;
            starSize[i] = 1f + random.nextFloat() * 2.5f;
            starPhase[i] = random.nextFloat() * MathUtils.PI2;
        }

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            particleX[i] = random.nextFloat() * width;
            particleY[i] = random.nextFloat() * height;
            particleSpeed[i] = 8f + random.nextFloat() * 22f;
            particleSize[i] = 1.5f + random.nextFloat() * 2.5f;
            particlePhase[i] = random.nextFloat() * MathUtils.PI2;
        }

        for (int i = 0; i < SHOOTING_STAR_COUNT; i++) {
            resetShootingStar(i, width, height);
        }

        initialized = true;
    }

    private void resetShootingStar(int i, float width, float height) {

        shootingX[i] = random.nextFloat() * width + width * 0.2f;
        shootingY[i] = height * (0.35f + random.nextFloat() * 0.7f);

        shootingSpeed[i] = 180f + random.nextFloat() * 220f;
        shootingLength[i] = 35f + random.nextFloat() * 65f;
    }

    public void update(float delta, float width, float height) {

        elapsedTime += delta;

        screenWidth = width;
        screenHeight = height;

        if (!initialized) {
            initialize(width, height);
        }

        updateStars(delta);
        updateParticles(delta);
        updateShootingStars(delta);

        if (entranceTimer >= 0f) {
            entranceTimer += delta;

            if (entranceTimer > 2.5f) {
                entranceTimer = -1f;
            }
        }
    }

    private void updateStars(float delta) {

        for (int i = 0; i < STAR_COUNT; i++) {

            starY[i] -= starSpeed[i] * delta;

            if (starY[i] < 0f) {
                starY[i] = screenHeight;
                starX[i] = random.nextFloat() * screenWidth;
            }
        }
    }

    private void updateParticles(float delta) {

        for (int i = 0; i < PARTICLE_COUNT; i++) {

            particleY[i] += particleSpeed[i] * delta;

            particleX[i] += MathUtils.sin(
                elapsedTime + particlePhase[i]
            ) * 8f * delta;

            if (particleY[i] > screenHeight) {
                particleY[i] = 0f;
                particleX[i] = random.nextFloat() * screenWidth;
            }

            if (particleX[i] < 0f) {
                particleX[i] = screenWidth;
            }

            if (particleX[i] > screenWidth) {
                particleX[i] = 0f;
            }
        }
    }

    private void updateShootingStars(float delta) {

        for (int i = 0; i < SHOOTING_STAR_COUNT; i++) {

            shootingX[i] -= shootingSpeed[i] * delta;
            shootingY[i] -= shootingSpeed[i] * 0.35f * delta;

            if (shootingX[i] < -100f || shootingY[i] < -100f) {
                resetShootingStar(i, screenWidth, screenHeight);
            }
        }
    }

    public void startBossEntrance(Boss boss) {

        if (boss == null) return;

        entranceX = boss.getX() + boss.getWidth() / 2f;
        entranceY = boss.getY() + boss.getHeight() / 2f;

        entranceTimer = 0f;
    }

    public void render(
        SpriteBatch batch,
        BulletManager bulletManager,
        Boss boss
    ) {

        if (batch == null) return;

        shapes.setProjectionMatrix(batch.getProjectionMatrix());

        Gdx.gl.glEnable(GL20.GL_BLEND);

        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        renderBackground();
        renderShootingStars();
        renderParticles();
        renderMagicalAura(boss);
        renderMagicRunes(boss);
        renderBulletGlow(bulletManager);
        renderBossEntrance();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void renderBackground() {

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Deep midnight background
        shapes.setColor(0.012f, 0.008f, 0.035f, 1f);
        shapes.rect(0f, 0f, screenWidth, screenHeight);

        float pulse = 0.5f
            + 0.5f * MathUtils.sin(elapsedTime * 0.6f);

        // Purple nebula
        shapes.setColor(
            0.35f,
            0.06f,
            0.55f,
            0.10f + pulse * 0.035f
        );

        shapes.circle(
            screenWidth * 0.2f,
            screenHeight * 0.75f,
            screenHeight * 0.42f,
            48
        );

        // Blue nebula
        shapes.setColor(
            0.08f,
            0.12f,
            0.55f,
            0.09f + pulse * 0.03f
        );

        shapes.circle(
            screenWidth * 0.82f,
            screenHeight * 0.35f,
            screenHeight * 0.45f,
            48
        );

        // Pink nebula
        shapes.setColor(
            0.55f,
            0.08f,
            0.35f,
            0.045f + pulse * 0.025f
        );

        shapes.circle(
            screenWidth * 0.52f,
            screenHeight * 0.92f,
            screenHeight * 0.25f,
            48
        );

        // Faded moon
        renderMoon();

        // Animated stars
        for (int i = 0; i < STAR_COUNT; i++) {

            float twinkle = 0.45f
                + 0.55f * MathUtils.sin(
                elapsedTime * 2.5f + starPhase[i]
            );

            float alpha = 0.35f + twinkle * 0.65f;

            shapes.setColor(
                0.7f,
                0.82f,
                1f,
                alpha
            );

            shapes.circle(
                starX[i],
                starY[i],
                starSize[i] * (0.7f + twinkle * 0.4f),
                8
            );

            if (i % 10 == 0) {

                shapes.setColor(
                    0.65f,
                    0.35f,
                    1f,
                    alpha * 0.18f
                );

                shapes.circle(
                    starX[i],
                    starY[i],
                    8f + twinkle * 4f,
                    16
                );
            }
        }

        shapes.end();

        // Subtle cosmic horizon lines
        shapes.begin(ShapeRenderer.ShapeType.Line);

        for (int i = 0; i < 5; i++) {

            float y = screenHeight * (0.12f + i * 0.035f);

            shapes.setColor(
                0.35f,
                0.25f,
                0.85f,
                0.035f
            );

            shapes.line(
                0f,
                y,
                screenWidth,
                y
            );
        }

        shapes.end();
    }

    private void renderMoon() {

        float moonX = screenWidth * 0.17f;
        float moonY = screenHeight * 0.78f;

        float radius = Math.min(
            screenWidth,
            screenHeight
        ) * 0.105f;

        float pulse = 0.5f
            + 0.5f * MathUtils.sin(elapsedTime * 0.7f);

        // Outer moon glow
        shapes.setColor(
            0.35f,
            0.55f,
            1f,
            0.025f + pulse * 0.015f
        );

        shapes.circle(
            moonX,
            moonY,
            radius * 1.8f,
            64
        );

        // Secondary glow
        shapes.setColor(
            0.55f,
            0.65f,
            1f,
            0.045f
        );

        shapes.circle(
            moonX,
            moonY,
            radius * 1.35f,
            64
        );

        // Main faded moon
        shapes.setColor(
            0.72f,
            0.82f,
            1f,
            0.22f
        );

        shapes.circle(
            moonX,
            moonY,
            radius,
            64
        );

        // Moon surface details
        shapes.setColor(
            0.35f,
            0.48f,
            0.75f,
            0.12f
        );

        shapes.circle(
            moonX - radius * 0.28f,
            moonY + radius * 0.25f,
            radius * 0.19f,
            24
        );

        shapes.circle(
            moonX + radius * 0.3f,
            moonY - radius * 0.2f,
            radius * 0.13f,
            24
        );

        shapes.circle(
            moonX - radius * 0.05f,
            moonY - radius * 0.48f,
            radius * 0.09f,
            20
        );

        // Moon outline
        shapes.setColor(
            0.65f,
            0.82f,
            1f,
            0.18f
        );

        shapes.circle(
            moonX,
            moonY,
            radius,
            64
        );
    }

    private void renderShootingStars() {

        shapes.begin(ShapeRenderer.ShapeType.Line);

        for (int i = 0; i < SHOOTING_STAR_COUNT; i++) {

            float alpha = 0.35f
                + 0.25f * MathUtils.sin(elapsedTime * 3f + i);

            shapes.setColor(
                0.65f,
                0.8f,
                1f,
                alpha
            );

            shapes.line(
                shootingX[i],
                shootingY[i],
                shootingX[i] + shootingLength[i],
                shootingY[i] + shootingLength[i] * 0.35f
            );
        }

        shapes.end();
    }

    private void renderParticles() {

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        for (int i = 0; i < PARTICLE_COUNT; i++) {

            float pulse = 0.5f
                + 0.5f * MathUtils.sin(
                elapsedTime * 2f + particlePhase[i]
            );

            shapes.setColor(
                0.65f,
                0.4f,
                1f,
                0.12f + pulse * 0.18f
            );

            shapes.circle(
                particleX[i],
                particleY[i],
                particleSize[i] + pulse * 1.5f,
                10
            );
        }

        shapes.end();
    }

    private void renderMagicalAura(Boss boss) {

        if (boss == null || boss.isDestroyed()) {
            return;
        }

        float centerX = boss.getX() + boss.getWidth() / 2f;
        float centerY = boss.getY() + boss.getHeight() / 2f;

        float pulse = 0.5f
            + 0.5f * MathUtils.sin(elapsedTime * 3f);

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(
            0.65f,
            0.15f,
            1f,
            0.055f + pulse * 0.035f
        );

        shapes.circle(
            centerX,
            centerY,
            70f + pulse * 12f,
            48
        );

        shapes.setColor(
            1f,
            0.2f,
            0.58f,
            0.08f + pulse * 0.035f
        );

        shapes.circle(
            centerX,
            centerY,
            45f + pulse * 6f,
            40
        );

        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);

        shapes.setColor(
            0.8f,
            0.4f,
            1f,
            0.45f + pulse * 0.25f
        );

        shapes.arc(
            centerX,
            centerY,
            55f + pulse * 5f,
            elapsedTime * 35f,
            230f,
            48
        );

        shapes.setColor(
            1f,
            0.45f,
            0.72f,
            0.4f
        );

        shapes.arc(
            centerX,
            centerY,
            65f,
            -elapsedTime * 25f,
            190f,
            48
        );

        shapes.end();
    }

    private void renderMagicRunes(Boss boss) {

        if (boss == null || boss.isDestroyed()) {
            return;
        }

        float centerX = boss.getX() + boss.getWidth() / 2f;
        float centerY = boss.getY() + boss.getHeight() / 2f;

        float rotation = elapsedTime * 35f;

        float radius = 85f
            + MathUtils.sin(elapsedTime * 2f) * 5f;

        shapes.begin(ShapeRenderer.ShapeType.Line);

        shapes.setColor(
            0.55f,
            0.35f,
            1f,
            0.45f
        );

        shapes.circle(
            centerX,
            centerY,
            radius,
            64
        );

        shapes.setColor(
            0.9f,
            0.45f,
            0.85f,
            0.35f
        );

        shapes.circle(
            centerX,
            centerY,
            radius * 0.82f,
            64
        );

        for (int i = 0; i < 8; i++) {

            float angle = rotation + i * 45f;

            float x1 = centerX + MathUtils.cosDeg(angle) * radius * 0.82f;
            float y1 = centerY + MathUtils.sinDeg(angle) * radius * 0.82f;

            float x2 = centerX + MathUtils.cosDeg(angle) * radius;
            float y2 = centerY + MathUtils.sinDeg(angle) * radius;

            shapes.line(x1, y1, x2, y2);
        }

        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        for (int i = 0; i < 8; i++) {

            float angle = rotation + i * 45f;

            float x = centerX + MathUtils.cosDeg(angle) * radius;
            float y = centerY + MathUtils.sinDeg(angle) * radius;

            shapes.setColor(
                0.75f,
                0.45f,
                1f,
                0.75f
            );

            shapes.circle(x, y, 3.5f, 12);
        }

        shapes.end();
    }

    private void renderBulletGlow(BulletManager bulletManager) {

        if (bulletManager == null) return;

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        for (Bullet bullet : bulletManager.getActivePlayerBullets()) {

            if (bullet == null || bullet.isDestroyed()) continue;

            float x = bullet.getX() + bullet.getWidth() / 2f;
            float y = bullet.getY() + bullet.getHeight() / 2f;

            shapes.setColor(0.1f, 0.8f, 1f, 0.13f);
            shapes.circle(x, y, 15f, 16);

            shapes.setColor(0.2f, 0.85f, 1f, 0.22f);
            shapes.circle(x, y, 8f, 16);
        }

        for (Bullet bullet : bulletManager.getActiveEnemyBullets()) {

            if (bullet == null || bullet.isDestroyed()) continue;

            float x = bullet.getX() + bullet.getWidth() / 2f;
            float y = bullet.getY() + bullet.getHeight() / 2f;

            float pulse = 0.5f
                + 0.5f * MathUtils.sin(
                elapsedTime * 5f + x * 0.02f
            );

            shapes.setColor(
                0.9f,
                0.15f,
                0.75f,
                0.12f + pulse * 0.07f
            );

            shapes.circle(x, y, 15f, 16);

            shapes.setColor(
                1f,
                0.35f,
                0.8f,
                0.2f
            );

            shapes.circle(x, y, 8f, 16);
        }

        shapes.end();
    }

    private void renderBossEntrance() {

        if (entranceTimer < 0f || entranceTimer > 2.5f) {
            return;
        }

        float progress = entranceTimer / 2.5f;

        float radius = 25f + progress * 145f;
        float alpha = 1f - progress;

        shapes.begin(ShapeRenderer.ShapeType.Line);

        shapes.setColor(
            0.85f,
            0.35f,
            1f,
            alpha
        );

        shapes.circle(
            entranceX,
            entranceY,
            radius,
            64
        );

        shapes.setColor(
            1f,
            0.35f,
            0.72f,
            alpha * 0.8f
        );

        shapes.circle(
            entranceX,
            entranceY,
            radius * 0.7f,
            48
        );

        shapes.setColor(
            0.45f,
            0.8f,
            1f,
            alpha
        );

        shapes.arc(
            entranceX,
            entranceY,
            radius * 1.15f,
            elapsedTime * 100f,
            220f,
            64
        );

        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(
            0.8f,
            0.4f,
            1f,
            alpha * 0.15f
        );

        shapes.circle(
            entranceX,
            entranceY,
            55f * (1f - progress * 0.5f),
            32
        );

        shapes.end();
    }

    public void dispose() {
        shapes.dispose();
    }
}
