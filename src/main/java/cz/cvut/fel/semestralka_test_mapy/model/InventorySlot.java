package cz.cvut.fel.semestralka_test_mapy.model;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;

public class InventorySlot {
    public ItemsId tile;
    public int count;

    public InventorySlot(ItemsId tile, int count) {
        this.tile = tile;
        this.count = count;
    }
}
