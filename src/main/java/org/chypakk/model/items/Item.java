package org.chypakk.model.items;

import org.chypakk.model.Entity;
import org.chypakk.model.actors.Player;

public abstract class Item extends Entity {
    private String name;
    private String description;

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getName() {
        return name;
    }

    protected void setName(String name) {
        this.name = name;
    }

    public abstract void use(Player player);
}
