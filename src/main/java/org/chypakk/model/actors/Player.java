package org.chypakk.model.actors;

import com.googlecode.lanterna.TextColor;

public class Player extends Actor {

    public Player() {
        setAttackStrength(2);
        setVisibleRadius(4);
        setSymbol('@');
        setColor(TextColor.ANSI.WHITE_BRIGHT);
    }


}
