
package com.raishazahra.frontend.states;

import com.raishazahra.frontend.systems.LevelWaveManager;

public interface WaveState {

    void onEnter(LevelWaveManager manager);

    void update(LevelWaveManager manager, float delta);

    String getName();
}
