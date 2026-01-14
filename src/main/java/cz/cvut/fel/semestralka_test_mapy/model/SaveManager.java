package cz.cvut.fel.semestralka_test_mapy.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.cvut.fel.semestralka_test_mapy.ItemsId;
import cz.cvut.fel.semestralka_test_mapy.view.Main;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SaveManager {
    private final ObjectMapper mapper = new ObjectMapper();
    private final String saveDir = "saves";
    private final String saveFileName = "game_save.json";


    public SaveManager() {
        File dir = new File(saveDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * save the game information
     * @param player information about player
     * @param background information about background
     * @throws IOException
     */
    public void saveGame(Player player, Background background, Main main) throws IOException {
        GameState state = new GameState();
        //information about player
        state.setPlayerX(player.getX());
        state.setPlayerY(player.getY());
        state.setPlayerHealth(player.getHealth());
        state.setPlayerHunger(player.getHunger());
        state.setPlayerThirst(player.getThirst());
        state.setPlayerSpeed(player.getBaseSpeed());

        Inventory inventory = player.getInventory();
        List<String> items = new ArrayList<>();
        //Inventory slots with count
        for (int i = 0; i < inventory.getSlots().length; i++) {
            InventorySlot slot = inventory.getSlots()[i];
            if (slot != null && slot.tile != null) {
                items.add(slot.tile.name() + ":" + slot.count);
            } else {
                items.add("EMPTY");
            }
        }

        state.setInventoryItems(items);
        state.setSelectedSlot(inventory.getSelectedSlot());
        //Background information
        ItemsId[][] map = background.getTilemap();
        List<List<String>> serializedMap = new ArrayList<>();

        for (ItemsId[] row : map) {
            List<String> serializedRow = new ArrayList<>();
            for (ItemsId tile : row) {
                serializedRow.add(tile.name());
            }
            serializedMap.add(serializedRow);
        }
        state.setTilemap(serializedMap);
        //save current level
        state.setCurrentLevel(main.getCurrentLevel());
        state.setTimeOfLevel(main.getTimeOfLevel());
        File saveFile = new File(saveDir + File.separator + saveFileName);
        mapper.writeValue(saveFile, state);
    }

    public GameState loadGame() throws IOException {
        File saveFile = new File(saveDir + File.separator + saveFileName);
        if (!saveFile.exists()) {
            throw new IOException("No save file found");
        }
        return mapper.readValue(saveFile, GameState.class);
    }

    public boolean saveFileExists() {
        File saveFile = new File(saveDir + File.separator + saveFileName);
        return saveFile.exists();
    }

    public void applyState(GameState state, Player player, Background background, Main main){
        // Apply player state
        player.setX(state.getPlayerX());
        player.setY(state.getPlayerY());
        player.setHealth(state.getPlayerHealth());
        player.setHunger(state.getPlayerHunger());
        player.setThirst(state.getPlayerThirst());
        player.setSpeed(state.getPlayerSpeed());

        Inventory inventory = player.getInventory();
        inventory.clear();

        List<String> items = state.getInventoryItems();
        for (int i = 0; i < items.size() && i < inventory.getSlots().length; i++) {
            String item = items.get(i);
            if (item != null && !item.equals("EMPTY")) {
                // Split "PICKAXE:1" into 2 strings "PICKAXE" -> itemsID and "1" -> parsed into int and passed as count
                String[] parts = item.split(":");
                ItemsId itemsId = ItemsId.valueOf(parts[0]);
                int count = Integer.parseInt(parts[1]);
                inventory.getSlots()[i] = new InventorySlot(itemsId, count);
            }
        }
        inventory.setSelectedSlot(state.getSelectedSlot());
        if (state.getTilemap() != null && !state.getTilemap().isEmpty()) {
            ItemsId[][] map = background.getTilemap();
            List<List<String>> savedMap = state.getTilemap();
            for (int i = 0; i < map.length && i < savedMap.size(); i++) {
                for (int j = 0; j < map[i].length && j < savedMap.get(i).size(); j++) {
                    // Apply saved background
                    map[i][j] = ItemsId.valueOf(savedMap.get(i).get(j));
                }
            }
        }
        main.setTimeOfLevel(state.getTimeOfLevel());
        main.setCurrentLevel(state.getCurrentLevel());
//        main.setNumberOfChickens(state.getCurrentLevel() * 15);
    }
}