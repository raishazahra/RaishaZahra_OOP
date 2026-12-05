
package com.raishazahra.frontend.systems;

import com.raishazahra.frontend.objects.GameObject;
import com.raishazahra.frontend.objects.Player;
import com.raishazahra.frontend.objects.enemies.Boss;
import com.raishazahra.frontend.objects.enemies.Enemy;
import com.raishazahra.frontend.objects.enemies.Fairy;
import com.raishazahra.frontend.objects.items.Item;
import com.raishazahra.frontend.objects.items.ItemType;
import com.raishazahra.frontend.objects.patterns.entityStrategy.SCurveMovement;
import com.raishazahra.frontend.objects.patterns.shootingStrategy.RingShot;
import com.raishazahra.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.raishazahra.frontend.states.BossWaveState;
import com.raishazahra.frontend.states.StageClearState;
import com.raishazahra.frontend.states.WaveState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class LevelWaveManager {

    private final Player player;
    private final List<GameObject> entities;
    private final BulletManager bulletManager;

    private Boss boss;
    private WaveState currentState;
    private float bossShootTimer;
    private boolean complete;

    public LevelWaveManager(
        Player player,
        List<GameObject> entities,
        BulletManager bulletManager
    ) {
        this.player = player;
        this.entities = entities;
        this.bulletManager = bulletManager;

        if (!entities.contains(player)) {
            entities.add(player);
        }
    }

    public Boss getBoss() {
        if (boss != null && !boss.isDestroyed()) {
            return boss;
        }
        return null;
    }

    public Player getPlayer() {
        return player;
    }

    public BulletManager getBulletManager() {
        return bulletManager;
    }

    public List<GameObject> getEntities() {
        return entities;
    }

    public Boss spawnBoss(float x, float y, String name, int hp) {
        boss = EntityFactory.createBoss(x, y, name, hp);
        entities.add(boss);
        return boss;
    }

    public void spawnBoss() {
        boss = new Boss(
            176f,
            405f,
            "Rumia",
            240,
            new SpreadShot(145f, 5, 70f),
            null
        );

        boss.setAnimation(
            AssetManager.getInstance().getAnimation("boss_idle")
        );

        entities.add(boss);
    }

    public Item spawnItem(float x, float y, ItemType type) {
        Item item = EntityFactory.createItem(x, y, type);
        entities.add(item);
        return item;
    }

    public void spawnFairy(float x, float y, String name, boolean blue) {
        Fairy fairy = blue
            ? EntityFactory.createFairy(
            x, y, name, 24, "fairy_idle_blue"
        )
            : EntityFactory.createFairy(x, y, name, 24);

        fairy.setShootCadence(1.7f);
        fairy.setMovementPattern(
            new SCurveMovement(38f, -1.57f, x > 200)
        );

        entities.add(fairy);
    }

    public void spawnMidboss() {
        Boss midboss = new Boss(
            176f,
            390f,
            "Stage 1 Midboss",
            110,
            new RingShot(115f, 12, 8),
            new SCurveMovement(22f, -1.57f, false)
        );

        midboss.setAnimation(
            AssetManager.getInstance().getAnimation("boss_idle")
        );

        entities.add(midboss);
        boss = midboss;
    }

    public void setState(WaveState state) {
        if (state == null || complete) {
            return;
        }

        removeEnemies();
        bulletManager.clearEnemyBullets();

        currentState = state;
        bossShootTimer = 0f;
        boss = null;

        currentState.onEnter(this);
    }

    public void changeState(WaveState state) {
        setState(state);
    }

    public WaveState getCurrentState() {
        return currentState;
    }

    public String getCurrentStateName() {
        return currentState == null ? "" : currentState.getName();
    }

    public boolean isComplete() {
        return complete;
    }

    public void update(float delta) {
        if (complete) {
            return;
        }

        if (currentState != null) {
            currentState.update(this, delta);
        }

        bossShootTimer += delta;

        for (GameObject object : new ArrayList<>(entities)) {
            if (object instanceof Fairy) {
                Fairy fairy = (Fairy) object;

                if (!fairy.isDestroyed()
                    && fairy.isAlive()
                    && fairy.canShoot()) {
                    fairy.shootBullet(bulletManager);
                }
            } else if (object instanceof Boss) {
                Boss activeBoss = (Boss) object;

                if (activeBoss.isAlive()
                    && !activeBoss.isDestroyed()
                    && bossShootTimer >= 1f) {
                    activeBoss.shootBullet(bulletManager);
                    bossShootTimer = 0f;
                }
            }
        }

        Iterator<GameObject> iterator = entities.iterator();

        while (iterator.hasNext()) {
            GameObject object = iterator.next();

            if (object.isDestroyed()
                || (object instanceof Enemy
                && !((Enemy) object).isAlive())) {
                iterator.remove();
            } else {
                object.update(delta);
            }
        }

        if (boss != null && boss.isDestroyed()) {
            boss = null;
        }
    }

    public boolean enemiesCleared() {
        for (GameObject object : entities) {
            if (object instanceof Enemy
                && ((Enemy) object).isAlive()
                && !object.isDestroyed()) {
                return false;
            }
        }

        return true;
    }

    public void add(GameObject object) {
        if (object != null && !entities.contains(object)) {
            entities.add(object);
        }
    }

    public void finish() {
        complete = true;
        bulletManager.clearEnemyBullets();
    }

    private void removeEnemies() {
        Iterator<GameObject> iterator = entities.iterator();

        while (iterator.hasNext()) {
            GameObject object = iterator.next();

            if (object instanceof Enemy) {
                iterator.remove();
            }
        }

        boss = null;
    }
}
