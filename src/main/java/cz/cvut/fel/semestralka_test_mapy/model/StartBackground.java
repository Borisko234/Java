package cz.cvut.fel.semestralka_test_mapy.model;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;

import static cz.cvut.fel.semestralka_test_mapy.ItemsId.G;


public class StartBackground extends Background {
    private final ItemsId[][] tilemap = {
            {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
            {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
            {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
            {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
            {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
            {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
            {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
            {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
            {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
            {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
            {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
    };

    public int getWidth() { // in tiles, not pixels
        return tilemap[0].length;
    }
    public int getHeight() {
        return tilemap.length;
    }
    public ItemsId[][] getTilemap() {
        return tilemap;
    }
}
