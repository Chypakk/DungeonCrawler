package org.chypakk.model.items;

public abstract class Potion extends Item{
    private int power;

    protected void setPower(int power) {
        this.power = power;
    }

    public int getPower() {
        return power;
    }


}
