
package com.raishazahra.frontend.objects.patterns.entityStrategy;

import com.raishazahra.frontend.objects.GameObject;

public class SweepMovement implements EntityMovementPattern {

    private final float horizontalSpeed;
    private final float verticalSpeed;
    private final float leftLimit;
    private final float rightLimit;

    private boolean movingRight;

    public SweepMovement(
        float horizontalSpeed,
        float verticalSpeed,
        float leftLimit,
        float rightLimit,
        boolean movingRight
    ) {
        this.horizontalSpeed = Math.abs(horizontalSpeed);
        this.verticalSpeed = verticalSpeed;
        this.leftLimit = leftLimit;
        this.rightLimit = rightLimit;
        this.movingRight = movingRight;
    }

    @Override
    public void move(GameObject entity, float delta) {
        if (entity == null || entity.isDestroyed()) {
            return;
        }

        float nextX = entity.getX()
            + (movingRight ? horizontalSpeed : -horizontalSpeed) * delta;

        if (nextX <= leftLimit) {
            nextX = leftLimit;
            movingRight = true;
        } else if (nextX + entity.getWidth() >= rightLimit) {
            nextX = rightLimit - entity.getWidth();
            movingRight = false;
        }

        entity.setX(nextX);
        entity.setY(entity.getY() + verticalSpeed * delta);
    }
}
