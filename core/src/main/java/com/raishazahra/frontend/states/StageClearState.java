
package com.raishazahra.frontend.states;

import com.raishazahra.frontend.objects.enemies.Boss;
import com.raishazahra.frontend.systems.LevelWaveManager;

public class StageClearState implements WaveState {

    private boolean completed = false;

    @Override
    public void onEnter(LevelWaveManager manager) {

        Boss boss = manager.getBoss();

        if (boss != null) {
            boss.setCanTakeDamage(false);
            boss.setCollidable(false);
            boss.setSurviveAtZero(false);
        }

        if (manager.getBulletManager() != null) {
            manager.getBulletManager().clearEnemyBullets();
        }

        System.out.println("================================");
        System.out.println("          STAGE CLEAR!");
        System.out.println("         RUMIA DEFEATED!");
        System.out.println("================================");

        completed = true;
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        // Stage clear state.
    }

    public boolean isCompleted() {
        return completed;
    }
}
