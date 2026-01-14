package cz.cvut.fel.semestralka_test_mapy.view;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;
import cz.cvut.fel.semestralka_test_mapy.model.Background;
import cz.cvut.fel.semestralka_test_mapy.model.Chicken;
import cz.cvut.fel.semestralka_test_mapy.model.StartBackground;
import javafx.animation.AnimationTimer;
import javafx.geometry.BoundingBox;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.*;

public class StartGame{

    private final Map<ItemsId, Image> tileImages = new EnumMap<>(ItemsId.class);
    private static Background startBackground = new StartBackground();
    private final static double startBackgroundWidth = startBackground.getWidth() * ItemsId.SIDE_LENGTH;
    private final static double startBackgroundHeight = startBackground.getHeight() * ItemsId.SIDE_LENGTH;


    private final List<Chicken> chickens = new ArrayList<>();
    private final Map<Chicken, Image> chickenImages = new HashMap<>();
    private final Random random = new Random();

    private AnimationTimer timer;
    private Tutorial tutorial;

    /**
     * Build start game menu with buttons.
     * @param onStartGame start game when clicked
     * @param onLoadGame load game
     * @param onTutorial start tutorial
     * @return Vbox of the buttons
     */
    public static VBox buildOverlay(Runnable onStartGame, Runnable onLoadGame, Runnable onTutorial) {
        Label title = new Label("Neanderthal simulator!");
        title.setStyle("-fx-font-size: 40px; -fx-text-fill: white;");

        Button startBtn = createMenuButton("Start game", onStartGame);
        Button loadBtn = createMenuButton("Load game", onLoadGame);
        Button tutorialBtn = createMenuButton("Tutorial", onTutorial);

        VBox buttonVbox = new VBox(20, title, startBtn, loadBtn, tutorialBtn);
        buttonVbox.setAlignment(Pos.CENTER);
        buttonVbox.setStyle("-fx-background-color: rgba(40, 40, 40, 0.95); -fx-padding: 30px; " +
                "-fx-background-radius: 10px; -fx-border-color: white; " +
                "-fx-border-width: 2px; -fx-border-radius: 10px;");
        buttonVbox.setMaxHeight(startBackgroundHeight / 4);
        buttonVbox.setMaxWidth(startBackgroundWidth / 1.5);


        VBox vBox = new VBox(buttonVbox);
        vBox.setAlignment(Pos.CENTER);
        vBox.setStyle("-fx-background-color: rgba(0,0,0,0.4); -fx-padding: 40px;");
        return vBox;
    }
    private static Button createMenuButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setPrefWidth(200);
        button.setPrefHeight(40);
        button.setStyle("-fx-font-size: 16px; -fx-background-color: #3c3f41; " +
                "-fx-text-fill: white; -fx-background-radius: 5px;");

        button.setOnMouseEntered(e ->
                button.setStyle("-fx-font-size: 16px; -fx-background-color: #4e5254; " +
                        "-fx-text-fill: white; -fx-background-radius: 5px;"));

        button.setOnMouseExited(e ->
                button.setStyle("-fx-font-size: 16px; -fx-background-color: #3c3f41; " +
                        "-fx-text-fill: white; -fx-background-radius: 5px;"));

        button.setOnAction(e -> {
            if (action != null) {
                action.run();
            }
        });

        return button;
    }

    public void loadTilemapStartMenu() {
        double s = ItemsId.SIDE_LENGTH;
        for (ItemsId itemsId : ItemsId.values()) {
            tileImages.put(itemsId,new Image(itemsId.getFileName(), s, s, true, true));
        }
    }

    /**
     * draw tiles for the start game menu background
     * @param gc to draw the background
     */
    public void drawBackgroundStartMenu(GraphicsContext gc) {
        int row = 0, column = 0;
        for (ItemsId[] itemsIdRow : startBackground.getTilemap()) {
            for (ItemsId itemsId : itemsIdRow) {
                gc.drawImage(tileImages.get(itemsId), column * ItemsId.SIDE_LENGTH, row * ItemsId.SIDE_LENGTH);
                column++;
            }
            row++;
            column = 0;
        }
    }

    private void getChicken() {
        chickens.clear();
        chickenImages.clear();
        for (int i = 0; i < 20; i++) {
            double x =  random.nextInt((int)(startBackgroundWidth - 50));
            double y =  random.nextInt((int)(startBackgroundHeight - 50));
            double dx = 4 + random.nextDouble() * 4;
            double dy = 4 + random.nextDouble() * 4;
            Chicken chicken = new Chicken(x, y, dx, dy, 50, startBackground);
            chickens.add(chicken);
            chickenImages.put(chicken, new Image("Chicken.png", chicken.getWidth(), chicken.getHeight(), true, true));

        }
    }
    private void updateChickens(GraphicsContext gc) {
        for (Chicken chicken : chickens) {
            chicken.update();
        }

        for (int i = 0; i < chickens.size(); i++) {
            Chicken c1 = chickens.get(i);
            BoundingBox box1 = new BoundingBox(c1.getX(), c1.getY(), c1.getWidth(), c1.getHeight());
            for (int j = i + 1; j < chickens.size(); j++) {
                Chicken c2 = chickens.get(j);
                BoundingBox box2 = new BoundingBox(c2.getX(), c2.getY(), c2.getWidth(), c2.getHeight());
                if (box1.intersects(box2)) {
                    c1.update();
                    c2.update();
                }
            }
        }

        for (Chicken chicken : chickens) {
            gc.drawImage(chickenImages.get(chicken), chicken.getX(), chicken.getY());
        }
    }

    /**
     * Update the chickens in the background of the start game menu
     * @param gc to draw the chickens and background
     */
    public void gameLoop(GraphicsContext gc) {
        getChicken();
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                gc.clearRect(0, 0, startBackgroundWidth, startBackgroundHeight);
                drawBackgroundStartMenu(gc);
                updateChickens(gc);
            }
        };
        timer.start();
    }

    /**
     * Display tutorial
     * @param canvas where the game is rendered
     * @param gc the graphics context for rendering
     * @param root the root StackPane of the scene
     * @param onBackToMenu method for the button
     */
    public void startTutorial(Canvas canvas, GraphicsContext gc, StackPane root, Runnable onBackToMenu) {
        if (timer != null) timer.stop();

        if (tutorial == null) {
            tutorial = new Tutorial(tileImages, startBackground);
        }

        root.getChildren().clear();
        root.getChildren().add(canvas);
        tutorial.startTutorial( gc, root,
                () ->{
            tutorial.stop();
            onBackToMenu.run();
        });
    }
    public void stop() {if (timer != null) timer.stop();}
}