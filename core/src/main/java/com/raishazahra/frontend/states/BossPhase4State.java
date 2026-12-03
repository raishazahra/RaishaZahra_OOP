
package com.raishazahra.frontend.states;

import com.raishazahra.frontend.objects.GameObject;
import com.raishazahra.frontend.objects.enemies.Boss;
import com.raishazahra.frontend.objects.items.ItemType;
import com.raishazahra.frontend.objects.patterns.shootingStrategy.RingShot;
import com.raishazahra.frontend.objects.patterns.shootingStrategy.AlternatingRingShot;
import com.raishazahra.frontend.systems.LevelWaveManager;

import java.util.List;
import java.util.function.Supplier;

public class BossPhase4State extends SpellCardState {

    @Override
    protected String getSpellName() {
        return "Rumia Final Spell";
    }

    @Override
    protected int getStartingLife() {
        return 5600;
    }

    @Override
    protected float getTimeoutSeconds() {
        return 25f;
    }

    @Override
    protected List<Supplier<Attack>> createAttackBlocks(GameObject player) {
        return List.of(
            () -> new Attack("Final Night Bird")
                .at(0f, new RingShot(150f, 20, 10))
                .at(0.8f, new AlternatingRingShot(130f, 20, 10, 2, 25f))
                .at(1.6f, new RingShot(180f, 24, 10))
                .thenRest(3f)
        );
    }

    @Override
    protected boolean isFinalPhase() {
        return true;
    }

    @Override
    protected void onSpellEnd(
        LevelWaveManager manager,
        Boss boss
    ) {
        if (boss != null) {
            manager.spawnItem(
                boss.getX(),
                boss.getY(),
                ItemType.POWER
            );

            manager.spawnItem(
                boss.getX() + 20f,
                boss.getY(),
                ItemType.BOMB
            );

            manager.spawnItem(
                boss.getX() - 20f,
                boss.getY(),
                ItemType.POINT
            );
        }
    }

    @Override
    protected WaveState createNextState() {
        return new StageClearState();
    }
}
