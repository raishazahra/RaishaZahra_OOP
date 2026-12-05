
package com.raishazahra.frontend.states;

import com.raishazahra.frontend.systems.LevelWaveManager;

public class FairyWaveState implements WaveState {

    private float timer;

    @Override
    public void onEnter(LevelWaveManager manager) {
        timer = 0f;
        manager.spawnFairy(90f, 430f, "Red Fairy", false);
        manager.spawnFairy(260f, 450f, "Blue Fairy", true);
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        timer += delta;

        if (manager.enemiesCleared() || timer > 22f) {
            manager.setState(new MidbossWaveState());
        }
    }

    @Override
    public String getName() {
        return "STAGE 1 - FAIRY WAVE";
    }
}
