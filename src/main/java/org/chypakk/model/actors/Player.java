package org.chypakk.model.actors;

import com.googlecode.lanterna.TextColor;
import org.chypakk.model.items.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Player extends Actor {

    private List<Item> inventory = new ArrayList<>();
    private int maxHealth;

    public Player() {
        setAttackStrength(2);
        setVisibleRadius(4);
        setSymbol('@');
        setColor(TextColor.ANSI.WHITE_BRIGHT);
        setHealth(20);
        maxHealth = 20;
    }

    public void heal(int power) {
        setHealth(Math.min(getHealth() + power, maxHealth));
    }

    public void addToInventory(Item item) {
        inventory.add(item);
    }

    public boolean removeFromInventory(Item item) {
        return inventory.remove(item);
    }

    public List<Item> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    public void useItem(int index) {
        if (index >= 0 && index < inventory.size()) {
            Item item = inventory.get(index);
            item.use(this);
            inventory.remove(index);
        }
    }
}
