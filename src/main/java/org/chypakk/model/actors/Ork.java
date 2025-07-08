package org.chypakk.model.actors;

import com.googlecode.lanterna.TextColor;

public class Ork extends Enemy{
    public Ork(){
        setHealth(3);
        setAttackStrength(2);
        setVisibleRadius(3);
        setColor(TextColor.ANSI.GREEN_BRIGHT);
        setSymbol('o');
    }
}
