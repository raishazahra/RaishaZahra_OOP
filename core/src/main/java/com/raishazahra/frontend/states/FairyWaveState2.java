
package com.raishazahra.frontend.states;

import com.raishazahra.frontend.systems.LevelWaveManager;

public class FairyWaveState2 implements WaveState {

    private float timer;

    @Override
    public void onEnter(LevelWaveManager manager) {
        timer = 0f;
        manager.spawnFairy(70f, 450f, "Red Fairy", false);
        manager.spawnFairy(175f, 475f, "Blue Fairy", true);
        manager.spawnFairy(285f, 450f, "Red Fairy", false);
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        timer += delta;

        if (manager.enemiesCleared() || timer > 24f) {
            manager.setState(new BossWaveState());
        }
    }

    @Override
    public String getName() {
        return "STAGE 1 - FINAL FAIRY WAVE";
    }
}
