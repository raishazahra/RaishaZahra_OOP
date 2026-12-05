
package com.raishazahra.frontend.states;

import com.raishazahra.frontend.systems.LevelWaveManager;

public class MidbossWaveState implements WaveState {

    private float timer;

    @Override
    public void onEnter(LevelWaveManager manager) {
        timer = 0f;
        manager.spawnMidboss();
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        timer += delta;

        if (manager.enemiesCleared() || timer > 28f) {
            manager.setState(new FairyWaveState2());
        }
    }

    @Override
    public String getName() {
        return "STAGE 1 - MIDBOSS";
    }
}
