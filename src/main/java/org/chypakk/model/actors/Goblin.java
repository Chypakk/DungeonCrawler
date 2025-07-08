package org.chypakk.model.actors;

import com.googlecode.lanterna.TextColor;

public class Goblin extends Enemy {
    public Goblin() {
        setVisibleRadius(2);
        setHealth(2);
        setAttackStrength(1);
        setSymbol('g');
        setColor(TextColor.ANSI.GREEN);
    }
}
