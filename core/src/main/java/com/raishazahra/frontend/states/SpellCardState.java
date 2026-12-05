
package com.raishazahra.frontend.states;

import com.raishazahra.frontend.objects.GameObject;
import com.raishazahra.frontend.objects.enemies.Boss;
import com.raishazahra.frontend.systems.BulletManager;
import com.raishazahra.frontend.systems.LevelWaveManager;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public abstract class SpellCardState implements WaveState {

    private static final float INTRO_SECONDS = 2f;
    private static final float TEST_TIMEOUT_SECONDS = 4f;

    private final Random random = new Random();

    private List<Supplier<Attack>> blocks;
    private Attack currentBlock;
    private int blockIndex = -1;
    private float phaseTimer;

    protected abstract String getSpellName();

    protected abstract int getStartingLife();

    protected abstract float getTimeoutSeconds();

    protected abstract List<Supplier<Attack>> createAttackBlocks(
        GameObject player
    );

    protected abstract WaveState createNextState();

    protected float getGlideDistance() {
        return 90f;
    }

    protected float getGlideSeconds() {
        return 1.5f;
    }

    protected boolean isFinalPhase() {
        return false;
    }

    protected void onSpellStart(Boss boss) {
    }

    protected void onSpellEnd(
        LevelWaveManager manager,
        Boss boss
    ) {
    }

    @Override
    public String getName() {
        return getSpellName();
    }

    @Override
    public void onEnter(LevelWaveManager manager) {
        Boss boss = manager.getBoss();

        if (boss == null || boss.isDestroyed()) {
            boss = manager.spawnBoss(
                200f,
                420f,
                "Rumia",
                getStartingLife()
            );
        }

        if (boss == null) {
            return;
        }

        boss.setHp(getStartingLife());
        boss.setSurviveAtZero(!isFinalPhase());

        boss.setCanTakeDamage(false);
        boss.setCollidable(true);

        boss.setMovementPattern(
            BossGlide.home(boss, INTRO_SECONDS)
        );

        onSpellStart(boss);

        blocks = createAttackBlocks(manager.getPlayer());

        if (blocks == null) {
            blocks = List.of();
        }

        currentBlock = null;
        blockIndex = -1;
        phaseTimer = 0f;

        System.out.println(
            "[" + getClass().getSimpleName() + "] "
                + getSpellName()
        );
    }

    @Override
    public void update(
        LevelWaveManager manager,
        float delta
    ) {
        Boss boss = manager.getBoss();

        if (boss == null || boss.isDestroyed()) {
            return;
        }

        phaseTimer += delta;

        float timeout = manager.getPlayer() == null
            ? TEST_TIMEOUT_SECONDS
            : getTimeoutSeconds();

        if (phaseTimer >= INTRO_SECONDS) {
            boss.setCanTakeDamage(true);

            if (currentBlock == null || currentBlock.isFinished()) {
                startNextBlock(boss);
            }

            if (currentBlock != null) {
                BulletManager bulletManager =
                    manager.getBulletManager();

                currentBlock.update(
                    boss,
                    bulletManager,
                    delta
                );
            }
        }

        boolean bossDefeated = boss.getHp() <= 0;

        if (bossDefeated || phaseTimer >= timeout) {
            boss.setCanTakeDamage(false);
            boss.setCollidable(false);

            if (manager.getBulletManager() != null) {
                manager.getBulletManager().clearEnemyBullets();
            }

            onSpellEnd(manager, boss);

            manager.setState(createNextState());
        }
    }

    private void startNextBlock(Boss boss) {
        if (blocks == null || blocks.isEmpty()) {
            currentBlock = null;
            return;
        }

        boolean firstBlock = blockIndex < 0;

        blockIndex = (blockIndex + 1) % blocks.size();

        currentBlock = blocks.get(blockIndex).get();

        if (currentBlock == null) {
            return;
        }

        if (!firstBlock) {
            boss.setMovementPattern(
                BossGlide.random(
                    boss,
                    getGlideDistance(),
                    getGlideSeconds(),
                    random
                )
            );
        }

        System.out.println(
            "[" + getClass().getSimpleName()
                + "] Rumia block: "
                + currentBlock.getName()
        );
    }
}
