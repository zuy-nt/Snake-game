package snake;

import java.util.List;
import java.util.Random;

public class Food {

    private int x;
    private int y;
    private static final Random random = new Random();

    public Food() {
        spawnRandom();
    }

    public Food(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void spawnRandom() {
        this.x = random.nextInt(Config.GRID_SIZE);
        this.y = random.nextInt(Config.GRID_SIZE);
    }

    public void spawnAvoidingSnake(List<Snake.Segment> snakeSegments) {
        spawnAvoidingSnakeAndWalls(snakeSegments, false);
    }

    public void spawnAvoidingSnakeAndWalls(List<Snake.Segment> snakeSegments, boolean isWallMode) {
        spawnAvoidingSnakeAndWalls(snakeSegments, isWallMode, null);
    }

    public void spawnAvoidingSnakeAndWalls(List<Snake.Segment> snakeSegments, boolean isWallMode, ModernModeManager modernModeManager) {
        boolean valid = false;
        int attempts = 0;
        while (!valid && attempts < 100) {
            spawnRandom();
            valid = true;
            
            for (Snake.Segment segment : snakeSegments) {
                if (x == segment.getX() && y == segment.getY()) {
                    valid = false;
                    break;
                }
            }
            
            if (valid && isWallMode) {
                if (x == 0 || x == Config.GRID_SIZE - 1 || y == 0 || y == Config.GRID_SIZE - 1) {
                    valid = false;
                }
            }
            
            if (valid && modernModeManager != null) {
                if (modernModeManager.checkCollision(x, y)) {
                    valid = false;
                }
            }
            
            attempts++;
        }
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public boolean isAt(int x, int y) { return this.x == x && this.y == y; }

    @Override
    public String toString() {
        return "Food{x=" + x + ", y=" + y + "}";
    }
}
