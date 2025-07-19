package org.chypakk.model.items;

public abstract class Equipment extends Item{
    private EquipmentSlot slot;
    private boolean equipped;

    public EquipmentSlot getSlot() {
        return slot;
    }

    public void setSlot(EquipmentSlot slot) {
        this.slot = slot;
    }

    public boolean isEquipped() {
        return equipped;
    }

    public void setEquipped(boolean equipped) {
        this.equipped = equipped;
    }
}
