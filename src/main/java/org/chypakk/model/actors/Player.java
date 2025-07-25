package org.chypakk.model.actors;

import com.googlecode.lanterna.TextColor;
import org.chypakk.model.items.Equipment;
import org.chypakk.model.items.EquipmentSlot;
import org.chypakk.model.items.Item;
import org.chypakk.model.items.Sword;

import java.util.*;

public class Player extends Actor {

    private final List<Item> inventory = new ArrayList<>();
    private Map<EquipmentSlot, Equipment> equipment = new EnumMap<>(EquipmentSlot.class);;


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
        if (item instanceof Equipment) useEquipment(item);
        else useUsable(item);
//        if (item instanceof Equipment) return;
//        inventory.remove(selectedItemIndex);
    }

    private void useEquipment(Item item) {
        Equipment equip = (Equipment) item;
        if (equip.isEquipped()) unEquip(equip);
        else equip(equip);
    }


    private void useUsable(Item item) {
        item.use(this);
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

    public void equip(Equipment item) {
        switch (item.getSlot()) {
            case WEAPON:

                if (equipment.containsKey(item.getSlot())){
                    unEquip(equipment.get(item.getSlot()));
                }

                equipment.put(item.getSlot(), item);
                item.setEquipped(true);
                Sword sword = (Sword) item;
                setAttackStrength(getAttackStrength() + sword.getAttackBonus());
        }
    }


    private void unEquip(Equipment equip) {
        switch (equip.getSlot()) {
            case WEAPON:
                equip.setEquipped(false);
                Sword sword = (Sword) equip;
                setAttackStrength(getAttackStrength() - sword.getAttackBonus());
        }
    }
}
