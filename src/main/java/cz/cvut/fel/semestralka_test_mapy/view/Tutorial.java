package cz.cvut.fel.semestralka_test_mapy.view;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;
import cz.cvut.fel.semestralka_test_mapy.model.Background;
import cz.cvut.fel.semestralka_test_mapy.model.Chicken;
import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.geometry.BoundingBox;
import javafx.geometry.Pos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.*;


public class Tutorial {

    private final Map<ItemsId, Image> tileImages;
    private final Background background;
    private final double backgroundWidth;
    private final double backgroundHeight;
    private AnimationTimer timer;

    private final List<Chicken> chickens = new ArrayList<>();
    private final Map<Chicken, Image> chickenImages = new HashMap<>();
    private final Random random = new Random();

    private int currentStep = 0;
    private final List<String> tutorialSteps = new ArrayList<>();
    private PauseTransition autoAdvanceTimer;
    private Label tutorialText;
    private Label stepIndicator;

    public Tutorial(Map<ItemsId, Image> tileImages, Background background) {
        this.tileImages = tileImages;
        this.background = background;
        this.backgroundWidth = background.getWidth() * ItemsId.SIDE_LENGTH;
        this.backgroundHeight = background.getHeight() * ItemsId.SIDE_LENGTH;
        initTutorialSteps();
    }

    private void initTutorialSteps() {
        tutorialSteps.add("Vítejte v Neanderthal Simulator! Naučíme se, jak přežít v pravěkém světě.");
        tutorialSteps.add("Pohybujte se pomocí kláves W, A, S, D. Prozkoumejte svět a hledejte suroviny.");
        tutorialSteps.add("Stiskněte klávesu E pro interakci s objekty ve světě. Můžete těžit kameny nebo kácet stromy.");

        tutorialSteps.add("Sledujte své zdraví, hlad a žízeň ve spodní části obrazovky. Pokud některý z těchto ukazatelů klesne na nulu, zemřete!");
        tutorialSteps.add("Stiskněte F pro jídlo a pití. Pokud stojíte na vodě, doplníte si žízeň. Pokud máte v inventáři jídlo, doplníte si hlad.");
        tutorialSteps.add("Stiskněte H pro skrytí ve stromech. Když se skryjete, kuřata vás nemohou napadnout a pomalu se léčíte.");

        tutorialSteps.add("Sbírejte předměty do svého inventáře. Tyto předměty můžete použít k výrobě nových nástrojů a zbraní.");
        tutorialSteps.add("Stiskněte C pro otevření craftovacího menu. Zde můžete vyrábět nové předměty z nasbíraných surovin.");

        tutorialSteps.add("Pozor na kuřata! Budou vás napadat, pokud se k nim přiblížíte. Můžete je zabít pro získání masa.");
        tutorialSteps.add("Stiskněte MEZERNÍK pro útok na kuře. Síla vašeho útoku závisí na předmětu v prvním slotu inventáře.");
        tutorialSteps.add("Pokud máte v inventáři maso, můžete si kuře ochočit pomocí MEZERNÍKU. Ochočené kuře vás bude následovat a snášet vejce, které můžete sníst.");

        tutorialSteps.add("Hra má tři úrovně obtížnosti. S každou úrovní přibývá více kuřat a nové výzvy.");
        tutorialSteps.add("V druhé úrovni získáte krumpáč, který vám pomůže efektivněji těžit suroviny.");
        tutorialSteps.add("Abyste vyhráli, musíte přežít dostatečně dlouho v poslední úrovni.");

        tutorialSteps.add("Stiskněte ESC pro otevření menu pauzy. Zde můžete uložit nebo načíst hru, začít novou hru nebo ukončit aplikaci.");
        tutorialSteps.add("To je vše! Nyní jste připraveni na přežití v pravěkém světě. Hodně štěstí!");
    }

    /**
     * Create the buttons and display them with the text.
     * @param gc the graphics context for rendering
     * @param root the root StackPane of the scene
     * @param onBackToMenu method passed to button
     */
    public void startTutorial(GraphicsContext gc, StackPane root, Runnable onBackToMenu) {
        tutorialText = new Label(tutorialSteps.get(0));
        tutorialText.setStyle("-fx-text-fill: white; -fx-background-color: rgba(0,0,0,0.7); -fx-padding: 15px; -fx-background-radius: 5px; -fx-font-size: 18px;");
        tutorialText.setMaxWidth(backgroundWidth * 0.8);
        tutorialText.setWrapText(true);

        stepIndicator = new Label((currentStep + 1) + "/" + tutorialSteps.size());
        stepIndicator.setStyle("-fx-text-fill: white;");

        Button prevButton = createNavigationButton("◀", () -> {
            stopAutoAdvance();
            navigateToPrevious();
        });

        Button nextButton = createNavigationButton("▶", () -> {
            stopAutoAdvance();
            navigateToNext();
        });
        HBox navigation = new HBox(15, prevButton, stepIndicator, nextButton);
        navigation.setAlignment(Pos.CENTER);

        Button menuBtn = createMenuButton("Back to menu", onBackToMenu);

        VBox buttonVbox = new VBox(15, tutorialText, navigation, menuBtn);
        buttonVbox.setAlignment(Pos.CENTER);
        buttonVbox.setStyle("-fx-background-color: rgba(40, 40, 40, 0.95); -fx-padding: 30px; " +
                "-fx-background-radius: 10px; -fx-border-color: white; " +
                "-fx-border-width: 2px; -fx-border-radius: 10px;");

        VBox tutorialBox = new VBox(buttonVbox);
        tutorialBox.setAlignment(Pos.CENTER);
        tutorialBox.setStyle("-fx-background-color: rgba(0,0,0,0.4); -fx-padding: 20px; -fx-background-radius: 10px;");

        StackPane.setAlignment(tutorialBox, Pos.BOTTOM_CENTER);
        root.getChildren().add(tutorialBox);

        startAutoAdvance();

        startTutorialGameLoop(gc);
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

    private Button createNavigationButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setPrefWidth(50);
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

    private void startTutorialGameLoop(GraphicsContext gc) {
        getChicken();
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                gc.clearRect(0, 0, backgroundWidth, backgroundHeight);
                drawBackground(gc);
                updateChickens(gc);
            }
        };
        timer.start();
    }

    private void drawBackground(GraphicsContext gc) {
        int row = 0, column = 0;
        for (ItemsId[] itemsIdRow : background.getTilemap()) {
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
            double x =  random.nextInt((int)(backgroundWidth - 50));
            double y =  random.nextInt((int)(backgroundHeight - 50));
            double dx = 4 + random.nextDouble() * 4;
            double dy = 4 + random.nextDouble() * 4;
            Chicken chicken = new Chicken(x, y, dx, dy, 50, background);
            chickens.add(chicken);
            chickenImages.put(chicken, new Image("Chicken.png", chicken.getWidth(), chicken.getHeight(), true, true));

        }
    }
    private void updateChickens(GraphicsContext gc) {
        for (Chicken chicken : chickens) chicken.update();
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
        for (Chicken chicken : chickens) gc.drawImage(chickenImages.get(chicken), chicken.getX(), chicken.getY());
    }

    private void navigateToPrevious() {
        currentStep--;
        if (currentStep < 0) {
            currentStep = tutorialSteps.size() - 1;
        }
        updateTutorialText();
        startAutoAdvance();
    }

    private void navigateToNext() {
        currentStep++;
        if (currentStep >= tutorialSteps.size()) {
            currentStep = 0;
        }
        updateTutorialText();
        startAutoAdvance();
    }

    private void updateTutorialText() {
        tutorialText.setText(tutorialSteps.get(currentStep));
        stepIndicator.setText((currentStep + 1) + "/" + tutorialSteps.size());
    }

    private void startAutoAdvance() {
        //get next step every 3 seconds
        autoAdvanceTimer = new PauseTransition(Duration.seconds(3));
        autoAdvanceTimer.setOnFinished(e -> navigateToNext());
        autoAdvanceTimer.play();
    }

    private void stopAutoAdvance() {
        if (autoAdvanceTimer != null) autoAdvanceTimer.stop();
    }

    /**
     * Stop auto advice and tutorial game loop
     */
    public void stop() {
        stopAutoAdvance();
        if (timer != null) timer.stop();
    }
}