package cz.cvut.fel.semestralka_test_mapy;

public enum ItemsId {
    G ("new_grass.png"),
    S ("new_rock.png"),
    W ("new_water.png"),
    T("new_tree.png"),
    EGG("egg.png"),
    WOOD("Wood.png"),
    SHARP_ROCK("sharpRock.png"),
    PICKAXE("pickaxe.png"),
    MEAT("meat.png"),
    FIRE("fire.png");


    public static final double SIDE_LENGTH = 50;
    private final String fileName;
    ItemsId(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {return fileName;}
}
