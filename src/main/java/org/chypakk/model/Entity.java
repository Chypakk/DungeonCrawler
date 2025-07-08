package org.chypakk.model;

import com.googlecode.lanterna.TextColor;

public abstract class Entity {
    private int x, y;
    private int health;
    private int attackStrength;
    private int visibleRadius;
    private char symbol;

    private TextColor color;

    public TextColor getColor() {
        return color;
    }

    public void setColor(TextColor color) {
        this.color = color;
    }

    public int getVisibleRadius() {
        return visibleRadius;
    }

    protected void setVisibleRadius(int visibleRadius) {
        this.visibleRadius = visibleRadius;
    }

    public char getSymbol() {
        return symbol;
    }

    protected void setSymbol(char symbol) {
        this.symbol = symbol;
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

    public void move(int x, int y){
        this.x = x;
        this.y = y;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public void takeDamage(int damage) {
        health -= damage;
    }

    public boolean isDead() {
        return health <= 0;
    }

    public int getAttackStrength() {
        return attackStrength;
    }

    public void setAttackStrength(int attackStrength) {
        this.attackStrength = attackStrength;
    }
}
