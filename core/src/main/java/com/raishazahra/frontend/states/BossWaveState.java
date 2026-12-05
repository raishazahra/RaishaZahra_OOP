
package com.raishazahra.frontend.states;

import com.raishazahra.frontend.objects.enemies.Boss;
import com.raishazahra.frontend.objects.patterns.ShootingPattern;
import com.raishazahra.frontend.objects.patterns.shootingStrategy.AlternatingRingShot;
import com.raishazahra.frontend.objects.patterns.shootingStrategy.CompositeShootingPattern;
import com.raishazahra.frontend.objects.patterns.shootingStrategy.RingShot;
import com.raishazahra.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.raishazahra.frontend.systems.LevelWaveManager;

public class BossWaveState implements WaveState {

    private int currentPhase;

    @Override
    public void onEnter(LevelWaveManager manager) {
        currentPhase = 0;
        manager.spawnBoss();
        updatePhase(manager);
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        Boss boss = manager.getBoss();

        if (boss == null || !boss.isAlive()) {
            if (manager.enemiesCleared()) {
                manager.setState(new StageClearState());
            }
            return;
        }

        updatePhase(manager);
    }

    private void updatePhase(LevelWaveManager manager) {
        Boss boss = manager.getBoss();

        if (boss == null || !boss.isAlive()) {
            return;
        }

        float hpRatio = (float) boss.getHp() / boss.getMaxHp();

        int nextPhase;

        if (hpRatio > 0.75f) {
            nextPhase = 1;
        } else if (hpRatio > 0.50f) {
            nextPhase = 2;
        } else if (hpRatio > 0.25f) {
            nextPhase = 3;
        } else {
            nextPhase = 4;
        }

        if (nextPhase == currentPhase) {
            return;
        }

        currentPhase = nextPhase;
        boss.setShootingPattern(createPattern(currentPhase));

        System.out.println("Rumia Phase " + currentPhase);
    }

    private ShootingPattern createPattern(int phase) {
        switch (phase) {
            case 1:
                return new SpreadShot(130f, 3, 45f, 5);

            case 2:
                return new RingShot(110f, 12, 5);

            case 3:
                AlternatingRingShot alternating =
                    new AlternatingRingShot(105f, 14, 6, 2, 30f);

                alternating.setRotationSpeed(8f);
                return alternating;

            case 4:
                return new CompositeShootingPattern(
                    new RingShot(125f, 16, 7),
                    new SpreadShot(150f, 5, 70f, 7)
                );

            default:
                return new SpreadShot(130f, 3, 45f, 5);
        }
    }

    public int getCurrentPhase() {
        return currentPhase;
    }

    @Override
    public String getName() {
        return "RUMIA - PHASE " + currentPhase;
    }
}
