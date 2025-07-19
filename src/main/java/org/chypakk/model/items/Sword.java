package org.chypakk.model.items;

import com.googlecode.lanterna.TextColor;
import org.chypakk.model.actors.Player;

public class Sword extends Equipment{
    private final int attackBonus;

    public Sword(int attackBonus) {
        this.attackBonus = attackBonus;

        setSlot(EquipmentSlot.WEAPON);
        setColor(TextColor.ANSI.YELLOW);
        setName("Меч ");
        setSymbol('|');
        setDescription("Атака - " + attackBonus);
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    @Override
    public void use(Player player) {
        player.equip(this);
    }
}
