package org.chypakk;

public class Enemy {
    private int x, y;
    private int health;
    private boolean alert;
    private int attackStrength;

    public boolean isDead() {
        return health <= 0;
    }

    public int getAttackStrength() {
        return attackStrength;
    }

    public void setAttackStrength(int attackStrength) {
        this.attackStrength = attackStrength;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public boolean isAlert() {
        return alert;
    }

    public void setAlert(boolean alert) {
        this.alert = alert;
    }

    public void takeDamage(int damage){
        health -= damage;
    }

    public void move(int x, int y){
        this.x = x;
        this.y = y;
    }
}
