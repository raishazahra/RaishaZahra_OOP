
package com.raishazahra.frontend.systems;

import com.raishazahra.frontend.objects.GameObject;
import com.raishazahra.frontend.objects.Player;
import com.raishazahra.frontend.objects.bullets.Bullet;
import com.raishazahra.frontend.objects.enemies.Boss;
import com.raishazahra.frontend.objects.enemies.Enemy;
import com.raishazahra.frontend.objects.items.Item;
import com.raishazahra.frontend.objects.items.ItemType;

import java.util.ArrayList;
import java.util.List;

public class CollisionReferee {

    public CollisionReferee() {
    }

    public void resolveCollisions(
        Player player,
        List<GameObject> entities,
        BulletManager bulletManager
    ) {
        if (player == null || entities == null || bulletManager == null) {
            return;
        }

        List<GameObject> newDrops = new ArrayList<>();

        // Player bullets hit enemies and bosses
        for (Bullet bullet : bulletManager.getActivePlayerBullets()) {

            if (bullet.isDestroyed()) {
                continue;
            }

            for (GameObject entity : entities) {

                if (!(entity instanceof Enemy enemy)
                    || enemy.isDestroyed()
                    || !enemy.isAlive()) {
                    continue;
                }

                // Boss can temporarily become invulnerable
                if (enemy instanceof Boss boss && !boss.canTakeDamage()) {
                    continue;
                }

                if (bullet.getCoreHitbox().overlaps(enemy.getCoreHitbox())) {

                    boolean wasAlive = enemy.isAlive();

                    enemy.takeDamage(bullet.getDamage());

                    if (wasAlive && !enemy.isAlive()) {

                        player.addScore(enemy.getScoreValue());

                        // Drop POWER item when enemy is defeated
                        Item powerDrop = EntityFactory.createItem(
                            enemy.getX(),
                            enemy.getY(),
                            ItemType.POWER
                        );

                        if (powerDrop != null) {
                            newDrops.add(powerDrop);
                        }
                    }

                    bullet.destroy();
                    break;
                }
            }
        }

        // Enemy bullets hit player or give graze points
        if (!player.isDestroyed()) {

            for (Bullet bullet : bulletManager.getActiveEnemyBullets()) {

                if (bullet.isDestroyed()) {
                    continue;
                }

                if (bullet.getCoreHitbox().overlaps(player.getCoreHitbox())) {

                    player.takeDamage(bullet.getDamage());
                    bullet.destroy();
                    continue;
                }

                if (!bullet.hasBeenGrazed()
                    && bullet.getCoreHitbox().overlaps(player.getGrazeHitbox())) {

                    bullet.setGrazed(true);
                    player.addGraze();

                    System.out.println(
                        "[CollisionReferee] GRAZE! "
                            + player.getName()
                            + " grazed an enemy bullet (+50 pts)!"
                    );
                }
            }
        }

        // Item collection and physical enemy contact
        if (!player.isDestroyed()) {

            for (GameObject entity : entities) {

                if (entity.isDestroyed()) {
                    continue;
                }

                // Item collection
                if (entity instanceof Item item) {

                    if (item.getCoreHitbox().overlaps(player.getCoreHitbox())
                        || item.getCoreHitbox().overlaps(player.getGrazeHitbox())) {

                        player.collectItem(item);
                    }
                }

                // Physical contact with enemies and bosses
                else if (entity instanceof Enemy enemy) {

                    if (!enemy.isAlive() || enemy.isDestroyed()) {
                        continue;
                    }

                    // Boss may be non-collidable during its intro
                    if (enemy instanceof Boss boss && !boss.isCollidable()) {
                        continue;
                    }

                    if (player.getCoreHitbox().overlaps(enemy.getCoreHitbox())) {
                        player.takeDamage(10);
                    }
                }
            }
        }

        // Add newly created drops after iteration
        entities.addAll(newDrops);
    }
}
