package org.chypakk.model.actors;

import org.chypakk.model.Entity;

public abstract class Actor extends Entity {
    private int health;
    private int attackStrength;
    private int visibleRadius;

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public int getAttackStrength() {
        return attackStrength;
    }

    public void setAttackStrength(int attackStrength) {
        this.attackStrength = attackStrength;
    }

    public int getVisibleRadius() {
        return visibleRadius;
    }

    public void setVisibleRadius(int visibleRadius) {
        this.visibleRadius = visibleRadius;
    }

    public void takeDamage(int damage) {
        health -= damage;
    }

    public boolean isDead() {
        return health <= 0;
    }
}
