package cz.cvut.fel.semestralka_test_mapy.model;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;

import static cz.cvut.fel.semestralka_test_mapy.ItemsId.G;
import static cz.cvut.fel.semestralka_test_mapy.ItemsId.T;
import static cz.cvut.fel.semestralka_test_mapy.ItemsId.S;
import static cz.cvut.fel.semestralka_test_mapy.ItemsId.W;

public class Background {
    private int currentLevel = 1;

    private ItemsId[][] tilemap = {
        {G, G, G, G, G, G, G, G, T, T, G, G, G, G, G, G, G, G, S, S},
        {G, G, G, T, T, G, G, G, T, T, G, G, W, W, W, W, G, G, G, G},
        {G, G, G, T, T, G, G, G, T, T, G, G, G, W, W, W, G, G, G, G},
        {G, G, G, G, G, G, G, G, G, G, G, G, G, W, W, G, G, G, G, G},
        {G, G, G, G, G, G, G, G, G, G, G, G, G, G, W, G, G, G, G, G},
        {G, G, T, T, G, G, G, G, G, G, G, G, G, G, W, G, G, G, G, G},
        {G, G, T, T, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
        {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
        {G, G, G, G, G, S, S, S, G, G, G, G, G, G, G, G, G, G, G, G},
        {G, G, G, G, S, S, S, S, S, G, G, G, G, G, G, G, G, G, G, G},
        {G, G, G, S, S, S, S, S, S, G, G, T, T, T, G, G, G, G, G, G},
        {G, G, G, S, S, S, S, S, S, G, T, T, G, G, G, G, G, G, G, G},
        {G, G, G, S, S, S, S, S, S, G, G, G, G, G, G, G, G, G, G, G},
        {G, G, G, S, S, S, S, S, S, G, G, G, G, G, G, G, G, G, G, G},
        {G, G, G, G, G, S, S, S, G, G, G, G, G, G, G, G, G, G, G, G},
        {G, G, G, G, G, G, G, G, G, G, G, S, G, G, G, G, G, G, G, G},
        {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
        {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
        {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
        {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
        {G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G, G},
        {W, W, W, W, W, W, W, W, G, G, G, G, G, G, G, G, G, G, G, G},
        {W, W, W, W, W, W, W, W, G, G, G, G, G, G, G, G, G, G, G, G},
        {W, W, W, W, W, W, W, W, G, G, G, G, G, G, G, G, G, G, G, G},
        {W, W, W, W, W, W, W, W, G, G, G, G, G, G, G, G, G, G, G, G},
        {W, W, W, W, W, W, W, W, G, G, G, G, G, G, G, G, G, G, G, G},
        {W, W, W, W, W, W, W, W, G, G, G, G, G, G, G, G, G, G, G, G},
        {W, W, W, W, W, W, W, W, G, G, G, G, G, G, G, G, G, G, G, G},
        {W, W, W, W, W, W, W, W, G, G, G, G, G, G, G, G, G, G, G, G},
        {W, W, W, W, W, W, W, W, G, G, G, G, G, G, G, G, G, G, G, G}
    };

    public int getCurrentLevel() {return currentLevel;}
    public int getWidth() {return tilemap[0].length;}
    public int getHeight() {return tilemap.length;}
    public ItemsId[][] getTilemap() {return tilemap;}
    public void setTilemap(ItemsId[][] tilemap) {this.tilemap = tilemap;}
    public void setCurrentLevel(int currentLevel) {this.currentLevel = currentLevel;}
}
