package snake;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class GameController {

    @FXML private Canvas gameCanvas;
    @FXML private Label scoreLabel;
    @FXML private Label highScoreLabel;
    @FXML private Label mathExpressionLabel;
    @FXML private HBox topBar;
    @FXML private Button exitButton;
    @FXML private Button soundButton;
    @FXML private VBox pausePane;
    @FXML private Button resumeButton;
    @FXML private Button pauseMenuButton;
    @FXML private VBox gameOverPane;
    @FXML private Label finalScoreLabel;
    @FXML private Label newHighScoreLabel;
    @FXML private Button restartButton;
    @FXML private Button menuButton;
    @FXML private VBox countdownPane;
    @FXML private Label countdownLabel;

    private Stage primaryStage;
    private SoundManager soundManager;
    private ScoreManager scoreManager;

    private Snake snake;
    private Snake snake2;
    private Food food;
    private AnimationTimer gameTimer;
    private long lastUpdateTime;
    private Config.GameState gameState;
    private boolean isPaused;
    private boolean isVersusMode;
    private boolean isModernMode;
    private boolean isMathMode;
    private String winner;
    private ModernModeManager modernModeManager;
    private MathModeManager mathModeManager;
    
    private long countdownStartTime;
    private int countdownIndex;
    private static final String[] COUNTDOWN_TEXTS = {"3", "2", "1", "GO!"};
    private static final long COUNTDOWN_STEP_NANOS = 900_000_000L;
    private static final long COUNTDOWN_GO_DELAY_NANOS = 400_000_000L;

    public void initGame() {
        if (gameTimer != null) gameTimer.stop();
        if (modernModeManager != null) modernModeManager.stop();
        if (mathModeManager != null) mathModeManager.stop();

        isVersusMode = DifficultyManager.getInstance().isVersusMode();
        isModernMode = DifficultyManager.getInstance().getSelectedGameMode() == DifficultyManager.GameMode.MODERN;
        isMathMode = DifficultyManager.getInstance().isMathMode();
        
        if (isVersusMode) {
            snake = new Snake(Snake.PlayerType.PLAYER1);
            snake2 = new Snake(Snake.PlayerType.PLAYER2);
            winner = null;
        } else {
            snake = new Snake(Snake.PlayerType.PLAYER1);
            snake2 = null;
        }
        
        food = new Food();
        gameState = Config.GameState.COUNTDOWN;
        isPaused = false;

        scoreManager.resetCurrentScore();
        
        if (isVersusMode) {
            if (scoreLabel != null) scoreLabel.setVisible(false);
            if (highScoreLabel != null) highScoreLabel.setVisible(false);
            positionFoodVersus();
        } else {
            updateScoreDisplay();
            if (scoreLabel != null) scoreLabel.setVisible(true);
            if (highScoreLabel != null) highScoreLabel.setVisible(true);
            positionFood();
        }
        
        if (isModernMode) {
            modernModeManager = new ModernModeManager();
            modernModeManager.start(snake, food);
        } else {
            modernModeManager = null;
        }
        
        if (isMathMode) {
            mathModeManager = new MathModeManager();
            mathModeManager.spawnOperatorTiles(snake.getSegments());
            updateMathExpressionDisplay();
            if (mathExpressionLabel != null) mathExpressionLabel.setVisible(true);
        } else {
            mathModeManager = null;
            if (mathExpressionLabel != null) mathExpressionLabel.setVisible(false);
        }
        
        setupKeyboardInput();
        startGameLoop();
        soundManager.startBackgroundMusic();

        if (gameOverPane != null) gameOverPane.setVisible(false);
        if (pausePane != null) pausePane.setVisible(false);
        
        startCountdown();
        
        render();
    }

    public void setPrimaryStage(Stage stage) { this.primaryStage = stage; }
    public void setSoundManager(SoundManager soundManager) { this.soundManager = soundManager; }
    public void setScoreManager(ScoreManager scoreManager) { this.scoreManager = scoreManager; }

    public void startGame() {
        gameState = Config.GameState.PLAYING;
        if (countdownPane != null) countdownPane.setVisible(false);
    }
    
    private void startCountdown() {
        countdownIndex = 0;
        countdownStartTime = System.nanoTime();
        
        if (countdownLabel != null) {
            countdownLabel.setText(COUNTDOWN_TEXTS[0]);
            animateCountdownLabel();
        }
        
        if (countdownPane != null) {
            countdownPane.setVisible(true);
        }
        
        if (soundManager != null) {
            soundManager.playCountdownSound();
        }
    }
    
    private void updateCountdown(long now) {
        if (gameState != Config.GameState.COUNTDOWN) return;
        
        long elapsed = now - countdownStartTime;
        
        if (countdownIndex < COUNTDOWN_TEXTS.length) {
            long targetDelay = (countdownIndex == COUNTDOWN_TEXTS.length - 1) 
                ? COUNTDOWN_GO_DELAY_NANOS 
                : COUNTDOWN_STEP_NANOS;
            
            if (elapsed >= targetDelay) {
                countdownIndex++;
                countdownStartTime = now;
                
                if (countdownIndex < COUNTDOWN_TEXTS.length) {
                    if (countdownLabel != null) {
                        countdownLabel.setText(COUNTDOWN_TEXTS[countdownIndex]);
                        animateCountdownLabel();
                    }
                    
                    if (soundManager != null) {
                        soundManager.playCountdownSound();
                    }
                } else {
                    startGame();
                }
            }
        }
    }
    
    private void animateCountdownLabel() {
        if (countdownLabel == null) return;
        
        countdownLabel.setScaleX(0.5);
        countdownLabel.setScaleY(0.5);
        countdownLabel.setOpacity(0.5);

        javafx.animation.ScaleTransition scaleUp = new javafx.animation.ScaleTransition(javafx.util.Duration.seconds(0.2), countdownLabel);
        scaleUp.setFromX(0.5);
        scaleUp.setFromY(0.5);
        scaleUp.setToX(1.2);
        scaleUp.setToY(1.2);

        javafx.animation.ScaleTransition scaleDown = new javafx.animation.ScaleTransition(javafx.util.Duration.seconds(0.15), countdownLabel);
        scaleDown.setFromX(1.2);
        scaleDown.setFromY(1.2);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(javafx.util.Duration.seconds(0.15), countdownLabel);
        fadeIn.setFromValue(0.5);
        fadeIn.setToValue(1.0);

        scaleUp.setOnFinished(e -> {
            scaleDown.play();
            fadeIn.play();
        });
        
        scaleUp.play();
    }

    private void setupKeyboardInput() {
        if (primaryStage != null && primaryStage.getScene() != null) {
            primaryStage.getScene().addEventHandler(KeyEvent.KEY_PRESSED, event -> {
                if (gameState == Config.GameState.PLAYING) {
                    if (isPaused) {
                        if (event.getCode() == KeyCode.P) {
                            togglePause();
                        }
                    } else {
                        handleGameInput(event.getCode());
                    }
                }
                event.consume();
            });
            gameCanvas.requestFocus();
        }
    }

    private void handleGameInput(KeyCode code) {
        if (isVersusMode) {
            switch (code) {
                case W: snake.setDirection(Config.Direction.UP);    break;
                case S: snake.setDirection(Config.Direction.DOWN);  break;
                case A: snake.setDirection(Config.Direction.LEFT);  break;
                case D: snake.setDirection(Config.Direction.RIGHT); break;
                case UP:    snake2.setDirection(Config.Direction.UP);    break;
                case DOWN:  snake2.setDirection(Config.Direction.DOWN);  break;
                case LEFT:  snake2.setDirection(Config.Direction.LEFT);  break;
                case RIGHT: snake2.setDirection(Config.Direction.RIGHT); break;
                case P: togglePause(); break;
                default: break;
            }
        } else {
            switch (code) {
                case UP:    case W: snake.setDirection(Config.Direction.UP);    break;
                case DOWN:  case S: snake.setDirection(Config.Direction.DOWN);  break;
                case LEFT:  case A: snake.setDirection(Config.Direction.LEFT);  break;
                case RIGHT: case D: snake.setDirection(Config.Direction.RIGHT); break;
                case P: togglePause(); break;
                default: break;
            }
        }
    }

    private void togglePause() {
        isPaused = !isPaused;
        if (isPaused) {
            if (pausePane != null) {
                pausePane.setVisible(true);
            }
            soundManager.pauseBackgroundMusic();
        } else {
            if (pausePane != null) {
                pausePane.setVisible(false);
            }
            soundManager.resumeBackgroundMusic();
            lastUpdateTime = System.nanoTime();
        }
    }

    private void startGameLoop() {
        lastUpdateTime = System.nanoTime();
        gameTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!isPaused) {
                    if (gameState == Config.GameState.COUNTDOWN) {
                        updateCountdown(now);
                    }
                    else if (gameState == Config.GameState.PLAYING) {
                        DifficultyManager difficultyManager = DifficultyManager.getInstance();
                        long currentGameSpeed = difficultyManager.getGameSpeedNanos();
                        if (now - lastUpdateTime >= currentGameSpeed) {
                            updateGame();
                            lastUpdateTime = now;
                        }
                    }
                    render();
                }
            }
        };
        gameTimer.start();
    }

    private void updateGame() {
        if (isVersusMode) {
            updateGameVersus();
        } else {
            updateGameClassic();
        }
    }

    private void updateGameClassic() {
        if (!snake.move()) {
            gameOver();
            return;
        }

        Snake.Segment head = snake.getHead();
        
        if (isModernMode && modernModeManager != null) {
            if (modernModeManager.checkCollision(head.getX(), head.getY())) {
                gameOver();
                return;
            }
        }
        
        if (isMathMode && mathModeManager != null) {
            handleMathModeCollision(head);
        } else if (head.getX() == food.getX() && head.getY() == food.getY()) {
            snake.addScore(DifficultyManager.getInstance().getScorePerFood());
            scoreManager.setCurrentScore(snake.getScore());
            scoreManager.updateHighScore();
            updateScoreDisplay();
            soundManager.playEatSound();
            positionFood();
        } else {
            snake.removeTail();
        }
    }

    private void handleMathModeCollision(Snake.Segment head) {
        MathModeManager.Operator operator = mathModeManager.checkCollision(head.getX(), head.getY());
        
        if (operator != null) {
            if (mathModeManager.isCorrectAnswer(operator)) {
                snake.addScore(DifficultyManager.getInstance().getScorePerFood());
                scoreManager.setCurrentScore(snake.getScore());
                scoreManager.updateHighScore();
                updateScoreDisplay();
                soundManager.playEatSound();
                
                mathModeManager.generateNewExpression();
                mathModeManager.spawnOperatorTiles(snake.getSegments());
                updateMathExpressionDisplay();
            } else {
                gameOver();
            }
        } else {
            snake.removeTail();
        }
    }

    private void updateGameVersus() {
        boolean snake1Moved = snake.move();
        boolean snake2Moved = snake2.move();

        Snake.Segment head1 = snake.getHead();
        Snake.Segment head2 = snake2.getHead();

        if (head1.getX() == head2.getX() && head1.getY() == head2.getY()) {
            winner = "Draw";
            gameOverVersus();
            return;
        }

        if (snake2.isAt(head1.getX(), head1.getY())) {
            winner = "Red";
            gameOverVersus();
            return;
        }

        if (snake.isAt(head2.getX(), head2.getY())) {
            winner = "Blue";
            gameOverVersus();
            return;
        }

        if (!snake1Moved) {
            winner = "Red";
            gameOverVersus();
            return;
        }

        if (!snake2Moved) {
            winner = "Blue";
            gameOverVersus();
            return;
        }

        boolean snake1AteFood = (head1.getX() == food.getX() && head1.getY() == food.getY());
        boolean snake2AteFood = (head2.getX() == food.getX() && head2.getY() == food.getY());

        if (snake1AteFood) {
            snake.addScore(DifficultyManager.getInstance().getScorePerFood());
            soundManager.playEatSound();
            positionFoodVersus();
        } else {
            snake.removeTail();
        }

        if (snake2AteFood) {
            snake2.addScore(DifficultyManager.getInstance().getScorePerFood());
            soundManager.playEatSound();
            positionFoodVersus();
        } else {
            snake2.removeTail();
        }

        int totalScore = snake.getScore() + snake2.getScore();
        scoreManager.setCurrentScore(totalScore);
        updateScoreDisplay();
    }

    private void positionFood() {
        boolean isWallMode = DifficultyManager.getInstance().getSelectedGameMode() == DifficultyManager.GameMode.WALL;
        boolean isModern = DifficultyManager.getInstance().getSelectedGameMode() == DifficultyManager.GameMode.MODERN;
        food.spawnAvoidingSnakeAndWalls(snake.getSegments(), isWallMode || isModern, modernModeManager);
    }

    private void positionFoodVersus() {
        java.util.List<Snake.Segment> allSegments = new java.util.ArrayList<>();
        allSegments.addAll(snake.getSegments());
        allSegments.addAll(snake2.getSegments());
        food.spawnAvoidingSnakeAndWalls(allSegments, false);
    }

    private void gameOver() {
        System.out.println("[DEBUG] Game Over triggered!");
        System.out.println("[DEBUG] Current Score: " + scoreManager.getCurrentScore());
        System.out.println("[DEBUG] Game Mode: " + DifficultyManager.getInstance().getSelectedGameMode());
        
        gameState = Config.GameState.GAME_OVER;
        gameTimer.stop();
        if (modernModeManager != null) modernModeManager.stop();
        if (mathModeManager != null) mathModeManager.stop();
        soundManager.stopBackgroundMusic();
        soundManager.playGameOverSound();
        boolean isNewHighScore = scoreManager.updateHighScore();
        int finalScore = scoreManager.getCurrentScore();
        
        System.out.println("[DEBUG] Final Score: " + finalScore);
        System.out.println("[DEBUG] Is New High Score (regular): " + isNewHighScore);
        
        Main.showGameOver(finalScore, isNewHighScore);
    }

    private void gameOverVersus() {
        System.out.println("[DEBUG] Versus Mode Game Over!");
        System.out.println("[DEBUG] Winner: " + winner);
        
        gameState = Config.GameState.GAME_OVER;
        gameTimer.stop();
        soundManager.stopBackgroundMusic();
        soundManager.playGameOverSound();
        
        Main.showGameOverVersus(winner);
    }

    private void render() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        drawBackground(gc);
        
        if (DifficultyManager.getInstance().getSelectedGameMode() == DifficultyManager.GameMode.WALL) {
            drawWalls(gc);
        }
        
        if (isModernMode && modernModeManager != null) {
            modernModeManager.render(gc);
        }
        
        if (isVersusMode) {
            drawFood(gc);
            drawSnake(gc);
            drawSnake2(gc);
            if (scoreLabel != null) scoreLabel.setVisible(false);
            if (highScoreLabel != null) highScoreLabel.setVisible(false);
        } else if (isMathMode) {
            drawOperatorTiles(gc);
            drawSnake(gc);
        } else {
            drawFood(gc);
            drawSnake(gc);
        }
    }

    private void drawWalls(GraphicsContext gc) {
        String wallColor1 = "#D32F2F";
        String wallColor2 = "#B71C1C";
        String highlightColor = "#EF5350";
        
        int cellSize = Config.CELL_SIZE;
        int gridSize = Config.GRID_SIZE;
        
        for (int col = 0; col < gridSize; col++) {
            boolean isEven = (col % 2 == 0);
            gc.setFill(Color.web(isEven ? wallColor1 : wallColor2));
            gc.fillRect(col * cellSize, 0, cellSize, cellSize);
            
            gc.setFill(Color.web(highlightColor));
            gc.fillRect(col * cellSize + 2, 2, cellSize - 4, 4);
            
            gc.setFill(Color.web(isEven ? wallColor1 : wallColor2));
            gc.fillRect(col * cellSize, (gridSize - 1) * cellSize, cellSize, cellSize);
            
            gc.setFill(Color.web(highlightColor));
            gc.fillRect(col * cellSize + 2, (gridSize - 1) * cellSize + 2, cellSize - 4, 4);
        }
        
        for (int row = 0; row < gridSize; row++) {
            boolean isEven = (row % 2 == 0);
            gc.setFill(Color.web(isEven ? wallColor1 : wallColor2));
            gc.fillRect(0, row * cellSize, cellSize, cellSize);
            
            gc.setFill(Color.web(highlightColor));
            gc.fillRect(2, row * cellSize + 2, 4, cellSize - 4);
            
            gc.setFill(Color.web(isEven ? wallColor1 : wallColor2));
            gc.fillRect((gridSize - 1) * cellSize, row * cellSize, cellSize, cellSize);
            
            gc.setFill(Color.web(highlightColor));
            gc.fillRect((gridSize - 1) * cellSize + 2, row * cellSize + 2, 4, cellSize - 4);
        }
    }

    private void drawBackground(GraphicsContext gc) {
        for (int row = 0; row < Config.GRID_SIZE; row++) {
            for (int col = 0; col < Config.GRID_SIZE; col++) {
                gc.setFill(((row + col) % 2 == 0)
                        ? Color.web(Config.BACKGROUND_COLOR_1)
                        : Color.web(Config.BACKGROUND_COLOR_2));
                gc.fillRect(col * Config.CELL_SIZE, row * Config.CELL_SIZE,
                            Config.CELL_SIZE, Config.CELL_SIZE);
            }
        }
    }

    private void drawFood(GraphicsContext gc) {
        int x = food.getX() * Config.CELL_SIZE;
        int y = food.getY() * Config.CELL_SIZE;
        int size = Config.CELL_SIZE;

        gc.setFill(Color.web(Config.FOOD_COLOR));
        gc.fillOval(x + size / 4, y + size / 4, size / 2, size / 2);

        gc.setFill(Color.web("#8B4513"));
        gc.fillRect(x + size / 2 - 2, y + size / 8, 4, size / 4);

        gc.setFill(Color.web("#228B22"));
        gc.fillOval(x + size / 2, y + size / 8, size / 4, size / 6);
    }

    private void drawOperatorTiles(GraphicsContext gc) {
        if (mathModeManager == null) return;
        
        for (MathModeManager.OperatorTile tile : mathModeManager.getOperatorTiles()) {
            int x = tile.getX() * Config.CELL_SIZE;
            int y = tile.getY() * Config.CELL_SIZE;
            int size = Config.CELL_SIZE;
            int padding = 3;
            
            String tileColor = getOperatorTileColor(tile.getOperator());
            String textColor = getOperatorTextColor(tile.getOperator());
            
            gc.setFill(Color.web(tileColor));
            gc.fillRect(x + padding, y + padding, size - padding * 2, size - padding * 2);
            
            gc.setStroke(Color.web("#2E7D32"));
            gc.setLineWidth(1.5);
            gc.strokeRect(x + padding, y + padding, size - padding * 2, size - padding * 2);
            
            gc.setFill(Color.web(textColor));
            gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, size / 2.2));
            String symbol = tile.getOperator().getSymbol();
            
            javafx.scene.text.Text text = new javafx.scene.text.Text(symbol);
            text.setFont(gc.getFont());
            double textWidth = text.getLayoutBounds().getWidth();
            double textHeight = text.getLayoutBounds().getHeight();
            
            double textX = x + size / 2 - textWidth / 2;
            double textY = y + size / 2 + textHeight / 4;
            
            gc.fillText(symbol, textX, textY);
        }
    }

    private String getOperatorTileColor(MathModeManager.Operator operator) {
        switch (operator) {
            case ADD:
                return "#C8E6C9";
            case SUBTRACT:
                return "#FFCDD2";
            case MULTIPLY:
                return "#FFE0B2";
            case DIVIDE:
                return "#E1BEE7";
            default:
                return "#CFD8DC";
        }
    }

    private String getOperatorTextColor(MathModeManager.Operator operator) {
        switch (operator) {
            case ADD:
                return "#2E7D32";
            case SUBTRACT:
                return "#C62828";
            case MULTIPLY:
                return "#EF6C00";
            case DIVIDE:
                return "#6A1B9A";
            default:
                return "#37474F";
        }
    }

    private void drawSnake(GraphicsContext gc) {
        String bodyColor;
        String headColor;
        
        if (isVersusMode) {
            bodyColor = snake.getBodyColor();
            headColor = snake.getHeadColor();
        } else {
            SkinManager skinManager = SkinManager.getInstance();
            bodyColor = skinManager.getSnakeBodyColor();
            headColor = skinManager.getSnakeHeadColor();
        }
        
        for (int i = 0; i < snake.getLength(); i++) {
            Snake.Segment segment = snake.getSegments().get(i);
            int x = segment.getX() * Config.CELL_SIZE;
            int y = segment.getY() * Config.CELL_SIZE;
            int size = Config.CELL_SIZE;

            gc.setFill(i == 0 ? Color.web(headColor) : Color.web(bodyColor));
            gc.fillRect(x + 1, y + 1, size - 2, size - 2);

            if (i == 0) drawEyes(gc, x, y, size, snake);
        }
    }

    private void drawSnake2(GraphicsContext gc) {
        String bodyColor = snake2.getBodyColor();
        String headColor = snake2.getHeadColor();
        
        for (int i = 0; i < snake2.getLength(); i++) {
            Snake.Segment segment = snake2.getSegments().get(i);
            int x = segment.getX() * Config.CELL_SIZE;
            int y = segment.getY() * Config.CELL_SIZE;
            int size = Config.CELL_SIZE;

            gc.setFill(i == 0 ? Color.web(headColor) : Color.web(bodyColor));
            gc.fillRect(x + 1, y + 1, size - 2, size - 2);

            if (i == 0) drawEyes(gc, x, y, size, snake2);
        }
    }

    private void drawEyes(GraphicsContext gc, int x, int y, int size, Snake snakeToDraw) {
        gc.setFill(Color.WHITE);
        Config.Direction direction = snakeToDraw.getDirection();
        int eyeSize = size / 5;
        int eyeOffset = size / 4;

        switch (direction) {
            case UP:
                gc.fillOval(x + eyeOffset, y + eyeOffset, eyeSize, eyeSize);
                gc.fillOval(x + size - eyeOffset - eyeSize, y + eyeOffset, eyeSize, eyeSize);
                break;
            case DOWN:
                gc.fillOval(x + eyeOffset, y + size - eyeOffset - eyeSize, eyeSize, eyeSize);
                gc.fillOval(x + size - eyeOffset - eyeSize, y + size - eyeOffset - eyeSize, eyeSize, eyeSize);
                break;
            case LEFT:
                gc.fillOval(x + eyeOffset, y + eyeOffset, eyeSize, eyeSize);
                gc.fillOval(x + eyeOffset, y + size - eyeOffset - eyeSize, eyeSize, eyeSize);
                break;
            case RIGHT:
                gc.fillOval(x + size - eyeOffset - eyeSize, y + eyeOffset, eyeSize, eyeSize);
                gc.fillOval(x + size - eyeOffset - eyeSize, y + size - eyeOffset - eyeSize, eyeSize, eyeSize);
                break;
        }

        gc.setFill(Color.BLACK);
        int pupilSize = eyeSize / 2;
        switch (direction) {
            case UP:
                gc.fillOval(x + eyeOffset + eyeSize / 4, y + eyeOffset + eyeSize / 4, pupilSize, pupilSize);
                gc.fillOval(x + size - eyeOffset - eyeSize + eyeSize / 4, y + eyeOffset + eyeSize / 4, pupilSize, pupilSize);
                break;
            case DOWN:
                gc.fillOval(x + eyeOffset + eyeSize / 4, y + size - eyeOffset - eyeSize + eyeSize / 4, pupilSize, pupilSize);
                gc.fillOval(x + size - eyeOffset - eyeSize + eyeSize / 4, y + size - eyeOffset - eyeSize + eyeSize / 4, pupilSize, pupilSize);
                break;
            case LEFT:
                gc.fillOval(x + eyeOffset + eyeSize / 4, y + eyeOffset + eyeSize / 4, pupilSize, pupilSize);
                gc.fillOval(x + eyeOffset + eyeSize / 4, y + size - eyeOffset - eyeSize + eyeSize / 4, pupilSize, pupilSize);
                break;
            case RIGHT:
                gc.fillOval(x + size - eyeOffset - eyeSize + eyeSize / 4, y + eyeOffset + eyeSize / 4, pupilSize, pupilSize);
                gc.fillOval(x + size - eyeOffset - eyeSize + eyeSize / 4, y + size - eyeOffset - eyeSize + eyeSize / 4, pupilSize, pupilSize);
                break;
        }
    }

    private void updateScoreDisplay() {
        if (scoreLabel != null) scoreLabel.setText("Score: " + scoreManager.getCurrentScore());
        if (highScoreLabel != null) {
            int currentScore = scoreManager.getCurrentScore();
            
            if (isModernMode || isMathMode) {
                // For Challenge Mode and Math Mode, display Top 1 score from leaderboard
                LeaderboardManager leaderboardManager = LeaderboardManager.getInstance();
                DifficultyManager.GameMode mode = isModernMode ? DifficultyManager.GameMode.MODERN : DifficultyManager.GameMode.MATH;
                java.util.List<LeaderboardManager.LeaderboardEntry> modeScores = leaderboardManager.getTopScores(mode);
                int topScore = modeScores.isEmpty() ? 0 : modeScores.get(0).getScore();
                
                if (currentScore > topScore) {
                    highScoreLabel.setText("Top Score: " + currentScore);
                    highScoreLabel.setTextFill(javafx.scene.paint.Color.web("#00FF00"));
                } else {
                    highScoreLabel.setText("Top Score: " + topScore);
                    highScoreLabel.setTextFill(javafx.scene.paint.Color.web("#FFD700"));
                }
            } else {
                // For Classic and Wall modes, display personal high score
                int currentHighScore = scoreManager.getHighScore();
                if (currentScore > currentHighScore) {
                    highScoreLabel.setText("Top Score: " + currentScore);
                    highScoreLabel.setTextFill(javafx.scene.paint.Color.web("#00FF00"));
                } else {
                    highScoreLabel.setText("Top Score: " + currentHighScore);
                    highScoreLabel.setTextFill(javafx.scene.paint.Color.web("#FFD700"));
                }
            }
        }
    }

    private void updateMathExpressionDisplay() {
        if (mathExpressionLabel != null && mathModeManager != null) {
            mathExpressionLabel.setText(mathModeManager.getCurrentExpression());
        }
    }

    @FXML
    private void onExitButtonClick() {
        gameTimer.stop();
        soundManager.stopBackgroundMusic();
        Main.showMainMenu();
    }

    @FXML
    private void onSoundButtonClick() {
        if (soundManager.isMusicEnabled()) {
            soundManager.setMusicEnabled(false);
            soundManager.stopBackgroundMusic();
            soundButton.setText("🔇");
        } else {
            soundManager.setMusicEnabled(true);
            soundManager.startBackgroundMusic();
            soundButton.setText("🔊");
        }
        soundManager.saveSettings();
    }

    @FXML
    private void onRestartButtonClick() {
        initGame();
    }

    @FXML
    private void onMenuButtonClick() {
        gameTimer.stop();
        soundManager.stopBackgroundMusic();
        Main.showMainMenu();
    }

    @FXML
    private void onResumeButtonClick() {
        if (pausePane != null) {
            pausePane.setVisible(false);
        }
        isPaused = false;
        soundManager.resumeBackgroundMusic();
        lastUpdateTime = System.nanoTime();
    }

    @FXML
    private void onPauseMenuButtonClick() {
        isPaused = false;
        if (pausePane != null) {
            pausePane.setVisible(false);
        }
        gameTimer.stop();
        soundManager.stopBackgroundMusic();
        Main.showMainMenu();
    }

    public void cleanup() {
        if (gameTimer != null) gameTimer.stop();
        if (modernModeManager != null) modernModeManager.stop();
        if (mathModeManager != null) mathModeManager.stop();
        soundManager.stopBackgroundMusic();
    }
}
