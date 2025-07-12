package org.chypakk.model.actors;

import com.googlecode.lanterna.TextColor;
import org.chypakk.model.items.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Player extends Actor {

    private final List<Item> inventory = new ArrayList<>();


    private int inventoryPage;
    private int selectedItemIndex;
    private static final int ITEMS_PER_PAGE = 5;

    public Player() {
        setAttackStrength(2);
        setVisibleRadius(4);
        setSymbol('@');
        setColor(TextColor.ANSI.WHITE_BRIGHT);
        setHealth(20);
        setMaxHealth(20);

        inventoryPage = 0;
        selectedItemIndex = 0;
    }

    public void heal(int power) {
        setHealth(Math.min(getHealth() + power, getMaxHealth()));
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

    public void useItem(Item item) {
            item.use(this);
            inventory.remove(selectedItemIndex);
    }

    public int getInventoryPage() {
        return inventoryPage;
    }

    public void setInventoryPage(int page) {
        this.inventoryPage = page;
    }

    public int getSelectedItemIndex() {
        return selectedItemIndex;
    }

    public void setSelectedItemIndex(int index) {
        if (index <= 0) index = 0;
        this.selectedItemIndex = index;
    }

    public int getItemsPerPage() {
        return ITEMS_PER_PAGE;
    }

    public int getTotalPages() {
        return (int) Math.ceil((double) inventory.size() / ITEMS_PER_PAGE);
    }

    public List<Item> getPageItems() {
        int start = inventoryPage * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, inventory.size());
        return inventory.subList(start, end);
    }

    public Item getSelectedItem() {
        List<Item> pageItems = getPageItems();
        if (pageItems.isEmpty()) return null;
        if (selectedItemIndex >= pageItems.size()) {
            selectedItemIndex = pageItems.size() - 1;
        }
        return pageItems.get(selectedItemIndex);
    }
}
