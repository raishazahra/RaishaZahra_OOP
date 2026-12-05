
package com.raishazahra.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.math.Vector2;

import com.raishazahra.frontend.commands.Command;
import com.raishazahra.frontend.commands.InputHandler;

import com.raishazahra.frontend.objects.GameObject;
import com.raishazahra.frontend.objects.Player;
import com.raishazahra.frontend.objects.enemies.Boss;

import com.raishazahra.frontend.states.LevelWaveManager;

import com.raishazahra.frontend.systems.AssetManager;
import com.raishazahra.frontend.systems.AudioSystem;
import com.raishazahra.frontend.systems.BulletManager;
import com.raishazahra.frontend.systems.CollisionReferee;
import com.raishazahra.frontend.systems.EntityFactory;

import com.raishazahra.frontend.ui.GameHUD;
import com.raishazahra.frontend.ui.BossHealthBar;
import com.raishazahra.frontend.ui.MidnightFantasyEffects;
import com.raishazahra.frontend.ui.BossWarningEffect;

import java.util.List;

public class Main extends ApplicationAdapter {

    private static final float VIRTUAL_WIDTH = 640f;
    private static final float VIRTUAL_HEIGHT = 480f;

    private SpriteBatch batch;
    private BitmapFont phaseFont;

    private FitViewport viewport;

    private Player player;
    private List<GameObject> entities;

    private BulletManager bulletManager;
    private CollisionReferee collisionReferee;
    private InputHandler inputHandler;

    private GameHUD gameHUD;
    private BossHealthBar bossHealthBar;

    private MidnightFantasyEffects visualEffects;
    private BossWarningEffect bossWarningEffect;

    private LevelWaveManager waveManager;

    private Boss trackedBoss;

    @Override
    public void create() {

        batch = new SpriteBatch();

        viewport = new FitViewport(
            VIRTUAL_WIDTH,
            VIRTUAL_HEIGHT
        );

        viewport.update(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            true
        );

        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        phaseFont = new BitmapFont();
        phaseFont.getData().setScale(1.25f);
        phaseFont.setColor(0.9f, 0.8f, 1f, 1f);

        AssetManager.getInstance().init();

        AudioSystem audio = AudioSystem.getInstance();

        audio.loadSound("shoot", "shoot.wav");
        audio.loadSound("enemy_die", "enemy_die.wav");
        audio.loadSound("item_collect", "item_collect.wav");

        audio.loadBgm("game_bgm.wav");
        audio.playBgm();

        bulletManager = new BulletManager();
        collisionReferee = new CollisionReferee();

        player = EntityFactory.createPlayer(
            280f,
            40f,
            "Reimu Hakurei",
            100,
            15,
            3
        );

        waveManager = new LevelWaveManager(
            player,
            bulletManager
        );

        entities = waveManager.getEntities();

        inputHandler = new InputHandler(entities);

        gameHUD = new GameHUD();
        player.addObserver(gameHUD);

        bossHealthBar = new BossHealthBar();

        visualEffects = new MidnightFantasyEffects();

        bossWarningEffect = new BossWarningEffect();

        trackedBoss = null;
    }

    private Boss findActiveBoss() {

        for (GameObject entity : entities) {

            if (entity instanceof Boss && !entity.isDestroyed()) {
                return (Boss) entity;
            }
        }

        return null;
    }

    private void updateBossEntrance() {

        Boss activeBoss = findActiveBoss();

        if (activeBoss != trackedBoss) {

            trackedBoss = activeBoss;

            if (trackedBoss != null) {

                bossWarningEffect.startWarning(
                    VIRTUAL_WIDTH,
                    VIRTUAL_HEIGHT
                );

                visualEffects.startBossEntrance(
                    trackedBoss
                );
            }
        }
    }

    @Override
    public void render() {

        float delta = Math.min(
            Gdx.graphics.getDeltaTime(),
            0.033f
        );

        // Keep the game inside its fixed virtual resolution.
        float width = VIRTUAL_WIDTH;
        float height = VIRTUAL_HEIGHT;

        // Input
        if (inputHandler != null) {

            for (Command command : inputHandler.handleInput(delta)) {
                command.execute(player, bulletManager);
            }
        }

        // Game logic
        waveManager.update(delta);

        bulletManager.update(
            delta,
            width,
            height
        );

        collisionReferee.resolveCollisions(
            player,
            entities,
            bulletManager
        );

        // Boss detection
        updateBossEntrance();

        Boss activeBoss = findActiveBoss();

        // Visual effects update
        visualEffects.update(
            delta,
            width,
            height
        );

        bossWarningEffect.update(
            delta,
            width,
            height
        );

        // Clear the entire physical screen first.
        ScreenUtils.clear(
            0.005f,
            0.005f,
            0.015f,
            1f
        );

        // Apply letterboxed viewport.
        viewport.apply();

        // Use virtual camera projection.
        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        // Background and effects
        visualEffects.render(
            batch,
            bulletManager,
            activeBoss
        );

        // Game objects
        batch.begin();

        for (GameObject entity : entities) {

            if (!entity.isDestroyed()) {
                entity.render(batch);
            }
        }

        bulletManager.render(batch);

        // HUD
        gameHUD.render(batch);

        // Boss health bar
        bossHealthBar.render(
            batch,
            activeBoss
        );

        // Stage information
        phaseFont.setColor(
            0.75f,
            0.85f,
            1f,
            1f
        );

        phaseFont.draw(
            batch,
            waveManager.getCurrentStateName(),
            12f,
            height - 12f
        );

        // Stage clear
        if (waveManager.isComplete()) {

            phaseFont.setColor(
                1f,
                0.65f,
                0.85f,
                1f
            );

            phaseFont.draw(
                batch,
                "STAGE CLEAR!",
                width / 2f - 65f,
                height / 2f
            );
        }

        batch.end();

        // Boss warning overlay
        bossWarningEffect.render(batch);
    }

    @Override
    public void resize(int width, int height) {

        if (viewport != null) {

            viewport.update(
                width,
                height,
                true
            );
        }
    }

    @Override
    public void dispose() {

        if (batch != null) {
            batch.dispose();
        }

        if (phaseFont != null) {
            phaseFont.dispose();
        }

        if (gameHUD != null) {
            gameHUD.dispose();
        }

        if (bossHealthBar != null) {
            bossHealthBar.dispose();
        }

        if (visualEffects != null) {
            visualEffects.dispose();
        }

        if (bossWarningEffect != null) {
            bossWarningEffect.dispose();
        }

        AudioSystem.getInstance().dispose();
        AssetManager.getInstance().dispose();
    }
}
