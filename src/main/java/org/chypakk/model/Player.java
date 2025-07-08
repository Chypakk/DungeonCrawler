package org.chypakk.model;

import com.googlecode.lanterna.TextColor;

public class Player extends Entity {

    public Player() {
        setAttackStrength(2);
        setVisibleRadius(4);
        setSymbol('@');
        setColor(TextColor.ANSI.WHITE_BRIGHT);
    }


}
