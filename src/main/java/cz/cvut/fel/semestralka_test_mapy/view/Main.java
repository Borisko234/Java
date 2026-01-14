package cz.cvut.fel.semestralka_test_mapy.view;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;
import cz.cvut.fel.semestralka_test_mapy.model.*;
import javafx.animation.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.util.*;
import java.util.logging.Logger;

public class Main extends Application {

    private final Map<ItemsId, Image> tileImages = new EnumMap<>(ItemsId.class);
    private Background background;
    private StartGame startGame;
    private InventoryRender inventoryRender;
    private CraftingMenu craftingMenu;

    private double backgroundWidth;
    private double backgroundHeight;

    private Player player;
    private Image playerImg;
    private Image playerImg1;
    private Image playerImg2;
    private Image playerStandingImg;
    private boolean useFirstImage = true;
    private long lastAnimationUpdate = 0;

    private Chicken chicken;
    private Image chickenImg;

    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private long lastDamageTime = 0;
    public static final int maxHealth = 200;
    public static final int maxHunger = 100;
    public static final int maxThirst = 100;
    private boolean gameOver = false;
    private boolean gameStarted = false;
    private boolean gamePaused = false;
    private PauseMenu pauseMenu;
    private boolean escapePressed = false;
    private boolean cKeyPressed = false;
    private boolean hKeyPressed = false;
    private boolean fKeyPressed = false;
    private SaveManager saveManager;
    public List<Chicken> chickens = new ArrayList<>();
    public List<Image> chickenImages = new ArrayList<>();
    private boolean spacePressed = false;
    boolean isFriendlyChicken = false;
    private HealthDisplay healthDisplay;
    private HungerDisplay hungerDisplay;
    private ThirstDisplay thirstDisplay;
    private int levelTimeCounter = 0;
    private final static Logger logger = Logger.getLogger(Main.class.getName());
    private AnimationTimer timer;
    private LevelManager levelManager;
    private int currentLevel = 0;
    private int timeOfLevel = 1;
    private final long[] lastCounterUpdate = {System.nanoTime()};

    /**
     * Initializes and starts the main game UI.
     * Sets up the canvas (where the game is rendered), graphics context (for rendering), scene, key/mouse event handlers, and
     * draws the initial game start screen. It also initializes the pause menu and
     * sets up inventory and crafting menu interactions.
     *
     * @param stage the primary stage used to display the game.
     */
    public void start(Stage stage) {
        initializeGame();

        Canvas canvas = new Canvas(backgroundWidth, backgroundHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, backgroundWidth, backgroundHeight);
        stage.setScene(scene);
        createPauseMenu(root, canvas, gc);

        scene.setOnKeyPressed(event -> {
            KeyCode code = event.getCode();
            pressedKeys.add(code);

            if (code == KeyCode.ESCAPE && !escapePressed && gameStarted) {
                escapePressed = true;
                gamePaused = !gamePaused;
                logger.info("Escape pressed");
                pauseMenu.togglePauseMenu(timer);
            }
            if (code == KeyCode.C && !cKeyPressed && gameStarted && !gamePaused && !gameOver) {
                cKeyPressed = true;
                logger.info("C key pressed");
                craftingMenu.toggleVisibility();
            }
            if (code == KeyCode.SPACE && !spacePressed && gameStarted && !gamePaused && !gameOver) {
                spacePressed = true;
                logger.info("Space pressed");
                player.tryAttack(chickens);
            }
            if (code == KeyCode.H && !hKeyPressed && gameStarted && !gamePaused && !gameOver) {
                hKeyPressed = true;
                logger.info("H key pressed");
                player.hiding();
            }
            if(code == KeyCode.F && !fKeyPressed && gameStarted && !gamePaused && !gameOver) {
            fKeyPressed = true;
            logger.info("F key pressed");
            player.feed();
            }
            });
        scene.setOnKeyReleased(event -> {
            KeyCode code = event.getCode();
            pressedKeys.remove(code);

            if (code == KeyCode.ESCAPE) {
                escapePressed = false;
            }
            if (code == KeyCode.C) {
                cKeyPressed = false;
            }
            if (code == KeyCode.SPACE) {
                spacePressed = false;
            }
            if (code == KeyCode.H) {
                hKeyPressed = false;
            }
            if (code == KeyCode.F) {
                fKeyPressed = false;
            }
        });

        scene.setOnMousePressed(e -> {
            if (!gamePaused && !gameOver && e.isSecondaryButtonDown() && craftingMenu.isVisible()) {
                craftingMenu.handleRightClick(e, player.getInventory());
            }
            if (!gamePaused && !gameOver && gameStarted) {
                if (craftingMenu.isVisible()) {
                    craftingMenu.handleMousePressed(e, player.getInventory());
                } else {
                    inventoryRender.handleMousePressed(e, player.getInventory());
                }
            }
        });

        drawStartGame(canvas, gc, root);

        stage.setResizable(false);
        stage.setTitle("Neanderthal simulator");
        stage.getIcons().add(new Image("Chicken.png"));
        stage.show();
    }

    /**
     * Initialize the game items
     */
    private void initializeGame() {
        background = new Background();
        startGame = new StartGame();
        backgroundWidth = 700;
        backgroundHeight = 500;
        double s = ItemsId.SIDE_LENGTH;
        for (ItemsId itemsId : ItemsId.values()) {
            tileImages.put(itemsId,new Image(itemsId.getFileName(), s, s, true, true));
        }

        inventoryRender = new InventoryRender(tileImages);
        craftingMenu = new CraftingMenu(tileImages, inventoryRender);
        saveManager = new SaveManager();
        healthDisplay = new HealthDisplay();
        hungerDisplay = new HungerDisplay();
        thirstDisplay = new ThirstDisplay();
        levelManager = new LevelManager();
    }

    /**
     * Initialize game entities
     */
    private void initEntities() {
        player = new Player(0, 0, 5, maxHealth, background, maxHunger, maxThirst);
        playerImg1 = new Image("heroRight2.png", player.getPlayerWidth(), player.getPlayerHeight(), true, true);
        playerImg2 = new Image("heroLeft2.png", player.getPlayerWidth(), player.getPlayerHeight(), true, true);
        playerStandingImg = new Image("playerStanding.png", player.getPlayerWidth(), player.getPlayerHeight(), true, true);
        playerImg = playerImg1;
        chickens = new ArrayList<>();
        chickenImages = new ArrayList<>();
        chicken = new Chicken(100, 100, 4, 4, 2, background);
    }
    public void initChickens(int numberOfChickens){
        chickens.clear();
        chickenImages.clear();
        for (int i = 0; i < numberOfChickens; i++) {
            chicken.safeSpawn(chickens, chickenImages);
        }

    }

    /**
     * Starts the main game loop with animation, input handling, level switching,
     * and periodic updates for player and game state.
     *
     * @param canvas canvas where the game is rendered
     * @param gc the graphics context for rendering
     * @param root the root StackPane of the scene
     */
    private void gameLoop(Canvas canvas, GraphicsContext gc, StackPane root) {
        if (timer != null) timer.stop();

        gc.clearRect(0, 0, backgroundWidth, backgroundHeight);
        drawGame(gc);
        levelTimeCounter = 0;
        lastDamageTime = System.nanoTime();
//        final long[] lastCounterUpdate = {System.nanoTime()};
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (gameOver || gamePaused) return;
                if (now - lastCounterUpdate[0] >= 1_000_000_000L) {
                    levelTimeCounter++;
                    lastCounterUpdate[0] = now;
                    if(levelTimeCounter == timeOfLevel){
                        if(!levelManager.levelExists(currentLevel + 1)){
                            gameOver = true;
                            timer.stop();
                            drawWinGame(canvas, gc, root);
                            logger.info("draw win game");
                            return;
                        }
                        switchToLevel(currentLevel + 1, canvas, gc, root);
                        logger.info("switched to level " + (currentLevel+1));
                        return;
                    }
                }
                gc.clearRect(0, 0, backgroundWidth, backgroundHeight);
                drawGame(gc);
                updatePlayer(gc);
                updateChicken(gc);
                drawInventory(gc);
                healthDisplay.render(gc, player.getHealth(), maxHealth);
                hungerDisplay.render(gc, player.getHunger(), maxHunger);
                thirstDisplay.render(gc, player.getThirst(), maxThirst);
                if (craftingMenu != null && craftingMenu.isVisible()) {craftingMenu.render(gc, player.getInventory(), backgroundWidth, backgroundHeight);}
                if (now - lastDamageTime >= 10_000_000_000L) {
                    lastDamageTime = now;
                    if(player.getFollowingChicken() != null) {
                        if (Math.random() < 1) {
                            int eggTileX = (int) ((player.getFollowingChicken().getX() + player.getFollowingChicken().getWidth() / 2) / ItemsId.SIDE_LENGTH);
                            int eggTileY = (int) ((player.getFollowingChicken().getY() + player.getFollowingChicken().getHeight() / 2) / ItemsId.SIDE_LENGTH);

                            if (eggTileX >= 0 && eggTileX < background.getWidth() && eggTileY >= 0 && eggTileY < background.getHeight()) {
                                if (background.getTilemap()[eggTileY][eggTileX] == ItemsId.G) {
                                    background.getTilemap()[eggTileY][eggTileX] = ItemsId.EGG;
                                    logger.info("Egg layed");
                                }
                            }
                        }
                    }
                    if (player.heal() && player.getHealth() > maxHealth) {player.setHealth(Math.min(player.getHealth() + 20, maxHealth));}
                    if(player.isHiding()) player.setHealth(Math.min(player.getHealth() + 20, maxHealth));
                    player.setHealth(player.getHealth() - 10);
                    if(player.getThirst() < maxThirst) {
                        player.setHunger(player.getHunger() - 10);
                    }
                    player.setThirst(player.getThirst() - 10);
                }
//              Check the players health
                if (player.getHealth() <= 0 || player.getHunger() <= 0 || player.getThirst() <= 0) {
                    gameOver = true;
                    timer.stop();
                    drawGameOver(canvas, gc, root);
                    logger.info("Game over");
                }
            }
        };
        timer.start();
    }

    private void drawGame(GraphicsContext gc) {
        double tileSize =  ItemsId.SIDE_LENGTH;
        double fullBackgroundWidth = background.getWidth() * tileSize;
        double fullBackgroundHeight = background.getHeight() * tileSize;

        // Calculate camera position so player is centered.
        double playerPositionX = (player.getX() + player.getPlayerWidth() / 2 - backgroundWidth / 2);
        double playerPositionY = (player.getY() + player.getPlayerHeight() / 2 - backgroundHeight / 2);
        playerPositionX = Math.max(0, Math.min(playerPositionX, fullBackgroundWidth -  backgroundWidth));
        playerPositionY = Math.max(0, Math.min(playerPositionY, fullBackgroundHeight - backgroundHeight));

        // Draw background tiles in visible area.
        for (int row = 0; row < background.getHeight(); row++) {
            for (int col = 0; col < background.getWidth(); col++) {
                double worldX = col * tileSize;
                double worldY = row * tileSize;

                double screenX = worldX - playerPositionX;
                double screenY = worldY - playerPositionY;

                if (screenX + tileSize < 0 || screenY + tileSize < 0 ||
                        screenX > backgroundWidth || screenY > backgroundHeight)
                    continue;

                gc.drawImage(tileImages.get(background.getTilemap()[row][col]), screenX, screenY);
            }
        }
        if(!player.isHiding()){
            gc.drawImage(playerImg, player.getX() - playerPositionX, player.getY() - playerPositionY);
        }
        for (int i = 0; i < chickens.size(); i++) {
            Chicken chicken = chickens.get(i);
            Image image = chickenImages.get(i);
            gc.drawImage(image, chicken.getX() - playerPositionX, chicken.getY() - playerPositionY);
        }
    }
    private void updateChicken(GraphicsContext gc) {
        Chicken friendly = player.getFollowingChicken();
        if (chickens.isEmpty()) {
            double randX = Math.random() * (background.getWidth() * ItemsId.SIDE_LENGTH - 50);
            double randY = Math.random() * (background.getHeight() * ItemsId.SIDE_LENGTH - 50);
            Chicken newChicken = new Chicken(randX, randY, 4, 4, 2, background);
            chickens.add(newChicken);
            chickenImages.add(new Image("Chicken.png", newChicken.getWidth(), newChicken.getHeight(), true, true));
        }
        for (int i = 0; i < chickens.size(); i++) {
            Chicken chicken = chickens.get(i);

            if (chicken.getHealth() <= 0) {
                chickens.remove(i);
                chickenImages.remove(i);
                i--;
                continue;
            }
            if(chicken.boundingBox(10).intersects(player.boundingBox()) && player.isFriendly() && spacePressed == true) {
                isFriendlyChicken = true;
            }
            if (friendly != null && friendly == chicken) {
                chicken.followPlayer(player);
            } else {
                chicken.update();
            }
            if (friendly != chicken && !player.isHiding()) {
                chicken.tryAttack(player);
            }
        }
    }

    private void updatePlayer(GraphicsContext gc) {
        if (gameOver) return;
        double dx = 0, dy = 0;
        double speed = player.getSpeed();
        boolean isMoving = false;

        if (pressedKeys.contains(KeyCode.W)) {dy -= speed; isMoving = true;}
        if (pressedKeys.contains(KeyCode.S)) {dy += speed; isMoving = true;}
        if (pressedKeys.contains(KeyCode.A)) {dx -= speed; isMoving = true;}
        if (pressedKeys.contains(KeyCode.D)) {dx += speed; isMoving = true;}
        if (isMoving) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastAnimationUpdate > 200) {
                useFirstImage = !useFirstImage;
                playerImg = useFirstImage ? playerImg1 : playerImg2;
                lastAnimationUpdate = currentTime;
            }
        } else {
            playerImg = playerStandingImg;
        }

        if (player.checkCollision(player.futureX(dx)) && !player.isHiding()) player.move(dx, 0);
        if (player.checkCollision(player.futureY(dy)) && !player.isHiding()) player.move(0, dy);

        if (pressedKeys.contains(KeyCode.E)) player.interactWithTile();
    }

    /**
     * Logic to switch between levels
     * @param levelNumber
     * @param canvas
     * @param gc
     * @param root
     */
    private void switchToLevel(int levelNumber, Canvas canvas, GraphicsContext gc, StackPane root) {
        if (timer != null) timer.stop();
        // Show black screen and level text
        gc.clearRect(0, 0, backgroundWidth, backgroundHeight);
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, backgroundWidth, backgroundHeight);
        gc.setFill(Color.WHITE);
        gc.setFont(javafx.scene.text.Font.font("Arial", FontWeight.BOLD, 30));
        gc.fillText("Level " + levelNumber, backgroundWidth / 2 - 50, backgroundHeight / 2);

        //Wait for 3 seconds before continuing
        PauseTransition delay = new PauseTransition(Duration.seconds(1));
        delay.setOnFinished(e -> {
            try {
                if (!levelManager.levelExists(levelNumber)) {
                    logger.info("No level file found from main!");
                    return;
                }
                GameState state = levelManager.loadLevel(levelNumber);
                root.getChildren().clear();
                gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

                root.getChildren().add(canvas);
                background = new Background();
                Inventory inventory = player.getInventory();
                initEntities();
                levelManager.applyState(state, player, background, levelNumber, this, inventory);
                createPauseMenu(root, canvas, gc);

                gameStarted = true;
                gamePaused = false;
                gameOver = false;

                currentLevel += 1;
                timeOfLevel = currentLevel * 10;
                gameLoop(canvas, gc, root);
                logger.info("level: " + levelNumber);
            } catch (IOException exception) {
                logger.severe("level failed to load" + exception.getMessage());
            }
        });
        delay.play();
    }

    private void saveGame() {
        try {
            saveManager.saveGame(player, background, this);
            logger.info("game saved");
        } catch (IOException e) {
            logger.severe("save game failed" + e.getMessage());
        }
    }

    private void loadGame(Canvas canvas, GraphicsContext gc, StackPane root) {
        try {
            if (!saveManager.saveFileExists()) {
                logger.info("No save file found!");
                return;
            }
            if (timer != null) {timer.stop();}
            if (startGame != null) {startGame.stop();}

            GameState state = saveManager.loadGame();
            root.getChildren().clear();
            gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
            root.getChildren().add(canvas);
            background = new Background();
            initEntities();
            initChickens(state.getCurrentLevel() * 15);
            saveManager.applyState(state, player, background,this);
            createPauseMenu(root, canvas, gc);

            gameStarted = true;
            gamePaused = false;
            gameOver = false;

            gameLoop(canvas, gc, root);
            logger.info("game loaded");
        } catch (IOException e) {
            logger.severe("load game failed" + e.getMessage());
        }
    }

    private void startNewGame(Canvas canvas, GraphicsContext gc, StackPane root) {
        if (timer != null) timer.stop();
        gameOver = false;
        gamePaused = false;
        gameStarted = true;
        background = new Background();
        initEntities();
        pauseMenu.hide();
        levelTimeCounter = 0;
        currentLevel = 1;
        root.getChildren().clear();
        root.getChildren().add(canvas);
        createPauseMenu(root, canvas, gc);
        gameStarted = true;
        gameLoop(canvas, gc, root);
        logger.info("starting new game");
    }

    private void drawStartGame(Canvas canvas, GraphicsContext gc, StackPane root) {
        root.getChildren().clear();
        root.getChildren().add(canvas);

        startGame.loadTilemapStartMenu();

        VBox overlay = StartGame.buildOverlay(
                () -> {
                    startGame.stop();
                    root.getChildren().clear();
                    gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

                    root.getChildren().add(canvas);

                    background = new Background();
                    initEntities();

                    createPauseMenu(root, canvas, gc);
                    levelTimeCounter = 0;
                    timeOfLevel = 1;
                    currentLevel = 0;
                    gameStarted = true;
                    gamePaused = false;
                    gameOver = false;
                    gameLoop(canvas, gc, root);
                },
                () -> {
                    startGame.stop();
                    loadGame(canvas, gc, root);
                },
                () -> {
                    startGame.stop();
                    startGame.startTutorial(canvas, gc, root, () -> {
                        drawStartGame(canvas, gc, root);
                    });
                });

        root.getChildren().add(overlay);
        startGame.gameLoop(gc);
    }

    private void drawGameOver(Canvas canvas, GraphicsContext gc, StackPane root) {
        VBox overlay = GameOver.buildGameOver(
                () -> {
                    root.getChildren().clear();
                    root.getChildren().add(canvas);
                    gameOver = false;

                    background = new Background();
                    initEntities();

                    createPauseMenu(root, canvas, gc);
                    levelTimeCounter = 0;
                    timeOfLevel = 1;
                    currentLevel = 0;
                    gameLoop(canvas, gc, root);
                },
                () -> {
                    Stage stage = (Stage) root.getScene().getWindow();
                    stage.close();
                }, background
        );
        root.getChildren().add(overlay);
    }

    private void drawWinGame(Canvas canvas, GraphicsContext gc, StackPane root) {
        VBox overlay = WinScreen.buildWinScreen(
                () -> {
                    root.getChildren().clear();
                    root.getChildren().add(canvas);
                    gameOver = false;

                    background = new Background();
                    initEntities();

                    drawStartGame(canvas, gc, root);
                },
                () -> {
                    Stage stage = (Stage) root.getScene().getWindow();
                    stage.close();
                }, background
        );
        root.getChildren().add(overlay);
    }
    
    private void drawInventory(GraphicsContext gc) {inventoryRender.render(gc, player.getInventory(), backgroundHeight);}

    private void createPauseMenu(StackPane root, Canvas canvas, GraphicsContext gc) {
        pauseMenu = new PauseMenu(
                root,
                () -> {
                    gamePaused = false;
                    pauseMenu.resumeGame(timer);
                    },
                () -> startNewGame(canvas, gc, root),
                () -> saveGame(),
                () -> loadGame(canvas, gc, root),
                () -> ((Stage) root.getScene().getWindow()).close()
        );
    }
    public static void main(String[] args) {
        launch();
    }

    public int getCurrentLevel() {return currentLevel;}
    public int getTimeOfLevel() {return timeOfLevel;}

    public void setCurrentLevel(int currentLevel) {this.currentLevel = currentLevel;}
    public void setTimeOfLevel(int timeOfLevel) {this.timeOfLevel = timeOfLevel;}
}