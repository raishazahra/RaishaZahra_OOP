
package com.raishazahra.frontend.states;

import com.raishazahra.frontend.objects.GameObject;
import com.raishazahra.frontend.objects.Player;
import com.raishazahra.frontend.systems.BulletManager;

import java.util.ArrayList;
import java.util.List;

public class LevelWaveManager
    extends com.raishazahra.frontend.systems.LevelWaveManager {

    public LevelWaveManager(Player player, BulletManager bulletManager) {
        super(player, new ArrayList<GameObject>(), bulletManager);
        setState(new FairyWaveState());
    }

    public LevelWaveManager(
        Player player,
        List<GameObject> entities,
        BulletManager bulletManager
    ) {
        super(player, entities, bulletManager);
    }
}
