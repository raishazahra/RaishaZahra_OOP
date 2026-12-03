package com.raishazahra.frontend.systems;

import com.raishazahra.frontend.objects.GameObject;
import com.raishazahra.frontend.objects.Player;
import com.raishazahra.frontend.objects.enemies.Boss;
import com.raishazahra.frontend.objects.items.Item;
import com.raishazahra.frontend.objects.items.ItemType;
import com.raishazahra.frontend.states.WaveState;

import java.util.List;

public class LevelWaveManager {

    private final Player player;
    private final List<GameObject> entities;
    private final BulletManager bulletManager;

    private Boss boss;
    private WaveState currentState;

    public LevelWaveManager(
        Player player,
        List<GameObject> entities,
        BulletManager bulletManager
    ) {
        this.player = player;
        this.entities = entities;
        this.bulletManager = bulletManager;
    }

    public Boss getBoss() {
        return boss;
    }

    public Player getPlayer() {
        return player;
    }

    public BulletManager getBulletManager() {
        return bulletManager;
    }

    public Boss spawnBoss(
        float x,
        float y,
        String name,
        int hp
    ) {
        boss = EntityFactory.createBoss(x, y, name, hp);
        entities.add(boss);
        return boss;
    }

    public Item spawnItem(
        float x,
        float y,
        ItemType type
    ) {
        Item item = EntityFactory.createItem(x, y, type);
        entities.add(item);
        return item;
    }

    public void setState(WaveState state) {
        if (state == null) return;

        currentState = state;
        currentState.onEnter(this);
    }

    public WaveState getCurrentState() {
        return currentState;
    }

    public void update(float delta) {
        if (currentState != null) {
            currentState.update(this, delta);
        }
    }
}
