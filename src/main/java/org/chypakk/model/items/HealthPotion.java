package org.chypakk.model.items;

import com.googlecode.lanterna.TextColor;
import org.chypakk.model.actors.Player;

public class HealthPotion extends Potion {

    public HealthPotion() {
        setName("Зелье здоровья");
        setSymbol('!');
        setColor(TextColor.ANSI.RED);
        setPower(3);
        setDescription("Восстанавливает " + getPower() + " HP");
    }


    @Override
    public void use(Player player) {
        player.heal(getPower());
    }
}
