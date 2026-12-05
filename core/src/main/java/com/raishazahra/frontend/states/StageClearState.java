
package com.raishazahra.frontend.states;

import com.raishazahra.frontend.systems.LevelWaveManager;

public class StageClearState implements WaveState {

    @Override
    public void onEnter(LevelWaveManager manager) {
        manager.finish();
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
    }

    @Override
    public String getName() {
        return "STAGE 1 CLEAR!";
    }
}
