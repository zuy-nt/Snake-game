package snake;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.*;

public class ModernModeManager {
    
    private static final int MAX_ACTIVE_WALLS = 20;
    private static final int MIN_WALLS_PER_SPAWN = 3;
    private static final int MAX_WALLS_PER_SPAWN = 6;
    private static final long WALL_LIFETIME_NANOS = 15_000_000_000L;
    private static final long SPAWN_INTERVAL_NANOS = 5_000_000_000L;
    private static final int BLINK_COUNT = 2;
    private static final long BLINK_DURATION_NANOS = 100_000_000L;
    private static final long BLINK_TOTAL_DURATION_NANOS = BLINK_COUNT * 2 * BLINK_DURATION_NANOS;
    private static final int SAFE_RADIUS_FROM_SNAKE_HEAD = 4;
    private static final int MIN_DISTANCE_BETWEEN_WALLS = 3;
    private static final int MAX_SPAWN_RETRIES = 50;
    private static final long WALL_DISAPPEAR_BLINK_DURATION_NANOS = 400_000_000L;
    private static final long WALL_DISAPPEAR_BLINK_INTERVAL_NANOS = 100_000_000L;
    private static final long MIN_SPAWN_REMOVAL_COOLDOWN_NANOS = 15_000_000_000L;
    private static final long MAX_SPAWN_REMOVAL_COOLDOWN_NANOS = 20_000_000_000L;
    private static final long MAX_EMPTY_MAP_DURATION_NANOS = 10_000_000_000L;
    
    private final List<WallTile> activeWalls;
    private final List<PendingWall> pendingWalls;
    private final Random random;
    private long lastSpawnTime;
    private long lastRemoveTime;
    private long lastWallRemovedTime;
    private long currentSpawnCooldown;
    private long currentRemoveCooldown;
    private boolean isSpawning;
    private boolean isRemoving;
    private AnimationTimer wallTimer;
    private Snake snake;
    private Food food;
    private boolean isActive;
    
    public ModernModeManager() {
        activeWalls = new ArrayList<>();
        pendingWalls = new ArrayList<>();
        random = new Random();
        lastSpawnTime = 0;
        lastRemoveTime = 0;
        lastWallRemovedTime = 0;
        currentSpawnCooldown = MIN_SPAWN_REMOVAL_COOLDOWN_NANOS;
        currentRemoveCooldown = MIN_SPAWN_REMOVAL_COOLDOWN_NANOS;
        isSpawning = false;
        isRemoving = false;
        isActive = false;
    }
    
    public void start(Snake snake, Food food) {
        this.snake = snake;
        this.food = food;
        this.isActive = true;
        activeWalls.clear();
        pendingWalls.clear();
        long now = System.nanoTime();
        lastSpawnTime = now;
        lastRemoveTime = 0;
        lastWallRemovedTime = now;
        currentSpawnCooldown = getRandomCooldown();
        currentRemoveCooldown = getRandomCooldown();
        isSpawning = false;
        isRemoving = false;
        
        wallTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (isActive) {
                    updateWalls(now);
                }
            }
        };
        wallTimer.start();
    }
    
    public void stop() {
        isActive = false;
        if (wallTimer != null) {
            wallTimer.stop();
        }
        activeWalls.clear();
        pendingWalls.clear();
    }
    
    private long getRandomCooldown() {
        long range = MAX_SPAWN_REMOVAL_COOLDOWN_NANOS - MIN_SPAWN_REMOVAL_COOLDOWN_NANOS;
        return MIN_SPAWN_REMOVAL_COOLDOWN_NANOS + (long) (random.nextDouble() * range);
    }
    
    private void updateWalls(long now) {
        Iterator<PendingWall> pendingIterator = pendingWalls.iterator();
        while (pendingIterator.hasNext()) {
            PendingWall pending = pendingIterator.next();
            long elapsed = now - pending.spawnTime;
            
            if (elapsed >= BLINK_TOTAL_DURATION_NANOS) {
                activeWalls.add(new WallTile(pending.x, pending.y, now));
                pendingIterator.remove();
            }
        }
        
        Iterator<WallTile> wallIterator = activeWalls.iterator();
        boolean removedAny = false;
        
        while (wallIterator.hasNext()) {
            WallTile wall = wallIterator.next();
            long elapsed = now - wall.spawnTime;
            
            if (elapsed >= WALL_LIFETIME_NANOS) {
                wallIterator.remove();
                removedAny = true;
            }
        }
        
        if (removedAny) {
            lastRemoveTime = now;
            lastWallRemovedTime = now;
            isRemoving = true;
            isSpawning = false;
            currentSpawnCooldown = getRandomCooldown();
        }
        
        boolean isMapEmpty = activeWalls.isEmpty() && pendingWalls.isEmpty();
        boolean emptyTooLong = isMapEmpty && (now - lastWallRemovedTime >= MAX_EMPTY_MAP_DURATION_NANOS);
        
        if (emptyTooLong) {
            spawnWalls(now);
            lastSpawnTime = now;
            isSpawning = true;
            isRemoving = false;
            currentRemoveCooldown = getRandomCooldown();
        } else {
            boolean canSpawn = !isRemoving && (now - lastRemoveTime >= currentSpawnCooldown) && (now - lastSpawnTime >= SPAWN_INTERVAL_NANOS);
            
            if (canSpawn) {
                spawnWalls(now);
                lastSpawnTime = now;
                isSpawning = true;
                isRemoving = false;
                currentRemoveCooldown = getRandomCooldown();
            }
        }
        
        if (isSpawning && (now - lastSpawnTime >= SPAWN_INTERVAL_NANOS)) {
            isSpawning = false;
        }
        if (isRemoving && (now - lastRemoveTime >= SPAWN_INTERVAL_NANOS)) {
            isRemoving = false;
        }
    }
    
    private void spawnWalls(long now) {
        if (activeWalls.size() + pendingWalls.size() >= MAX_ACTIVE_WALLS) {
            return;
        }
        
        int wallsToSpawn = MIN_WALLS_PER_SPAWN + random.nextInt(MAX_WALLS_PER_SPAWN - MIN_WALLS_PER_SPAWN + 1);
        
        int availableSlots = MAX_ACTIVE_WALLS - activeWalls.size() - pendingWalls.size();
        wallsToSpawn = Math.min(wallsToSpawn, availableSlots);
        
        List<int[]> validPositions = new ArrayList<>();
        int retries = 0;
        
        while (validPositions.size() < wallsToSpawn && retries < MAX_SPAWN_RETRIES) {
            List<int[]> newPositions = findValidPositions(wallsToSpawn - validPositions.size());
            
            if (newPositions.isEmpty()) {
                retries++;
                continue;
            }
            
            for (int[] pos : newPositions) {
                boolean isDuplicate = false;
                for (int[] existing : validPositions) {
                    if (existing[0] == pos[0] && existing[1] == pos[1]) {
                        isDuplicate = true;
                        break;
                    }
                }
                if (!isDuplicate) {
                    validPositions.add(pos);
                }
            }
            
            retries++;
        }
        
        if (validPositions.size() < wallsToSpawn) {
            wallsToSpawn = validPositions.size();
        }
        
        for (int i = 0; i < wallsToSpawn; i++) {
            int[] pos = validPositions.get(i);
            pendingWalls.add(new PendingWall(pos[0], pos[1], now));
        }
    }
    
    private List<int[]> findValidPositions(int count) {
        List<int[]> validPositions = new ArrayList<>();
        int gridSize = Config.GRID_SIZE;
        
        Set<String> occupiedPositions = new HashSet<>();
        
        for (Snake.Segment segment : snake.getSegments()) {
            occupiedPositions.add(segment.getX() + "," + segment.getY());
        }
        
        int foodX = food.getX();
        int foodY = food.getY();
        occupiedPositions.add(foodX + "," + foodY);
        
        for (WallTile wall : activeWalls) {
            occupiedPositions.add(wall.x + "," + wall.y);
        }
        
        for (PendingWall pending : pendingWalls) {
            occupiedPositions.add(pending.x + "," + pending.y);
        }
        
        for (int row = 1; row < gridSize - 1; row++) {
            for (int col = 1; col < gridSize - 1; col++) {
                String posKey = col + "," + row;
                if (!occupiedPositions.contains(posKey)) {
                    if (!isTooCloseToSnakeHead(col, row)) {
                        boolean isOnFood = (col == foodX && row == foodY);
                        boolean isOnSnake = false;
                        for (Snake.Segment segment : snake.getSegments()) {
                            if (col == segment.getX() && row == segment.getY()) {
                                isOnSnake = true;
                                break;
                            }
                        }
                        boolean isOnWall = false;
                        for (WallTile wall : activeWalls) {
                            if (col == wall.x && row == wall.y) {
                                isOnWall = true;
                                break;
                            }
                        }
                        
                        if (!isOnFood && !isOnSnake && !isOnWall) {
                            if (isMinDistanceFromWalls(col, row)) {
                                if (!createsTrap(col, row)) {
                                    validPositions.add(new int[]{col, row});
                                }
                            }
                        }
                    }
                }
            }
        }
        
        Collections.shuffle(validPositions, random);
        return validPositions.subList(0, Math.min(count, validPositions.size()));
    }
    
    private boolean isMinDistanceFromWalls(int x, int y) {
        for (WallTile wall : activeWalls) {
            int distance = Math.abs(x - wall.x) + Math.abs(y - wall.y);
            if (distance < MIN_DISTANCE_BETWEEN_WALLS) {
                return false;
            }
        }
        for (PendingWall pending : pendingWalls) {
            int distance = Math.abs(x - pending.x) + Math.abs(y - pending.y);
            if (distance < MIN_DISTANCE_BETWEEN_WALLS) {
                return false;
            }
        }
        return true;
    }
    
    private boolean createsTrap(int x, int y) {
        if (snake == null || snake.getLength() == 0) {
            return false;
        }
        
        Snake.Segment head = snake.getHead();
        int headX = head.getX();
        int headY = head.getY();
        int gridSize = Config.GRID_SIZE;
        
        boolean[][] blocked = new boolean[gridSize][gridSize];
        
        for (int i = 0; i < gridSize; i++) {
            blocked[0][i] = true;
            blocked[gridSize - 1][i] = true;
            blocked[i][0] = true;
            blocked[i][gridSize - 1] = true;
        }
        
        for (Snake.Segment segment : snake.getSegments()) {
            blocked[segment.getX()][segment.getY()] = true;
        }
        
        for (WallTile wall : activeWalls) {
            blocked[wall.x][wall.y] = true;
        }
        
        for (PendingWall pending : pendingWalls) {
            blocked[pending.x][pending.y] = true;
        }
        
        blocked[x][y] = true;
        
        boolean[][] visited = new boolean[gridSize][gridSize];
        Queue<int[]> queue = new LinkedList<>();
        queue.add(new int[]{headX, headY});
        visited[headX][headY] = true;
        
        int[] dx = {0, 0, 1, -1};
        int[] dy = {1, -1, 0, 0};
        
        int reachableCells = 0;
        
        while (!queue.isEmpty()) {
            int[] pos = queue.poll();
            int currentX = pos[0];
            int currentY = pos[1];
            reachableCells++;
            
            for (int i = 0; i < 4; i++) {
                int newX = currentX + dx[i];
                int newY = currentY + dy[i];
                
                if (newX < 0) newX = gridSize - 1;
                if (newX >= gridSize) newX = 0;
                if (newY < 0) newY = gridSize - 1;
                if (newY >= gridSize) newY = 0;
                
                if (!visited[newX][newY] && !blocked[newX][newY]) {
                    visited[newX][newY] = true;
                    queue.add(new int[]{newX, newY});
                }
            }
        }
        
        int minReachableCells = (gridSize * gridSize) / 10;
        return reachableCells < minReachableCells;
    }
    
    private boolean isTooCloseToSnakeHead(int x, int y) {
        if (snake == null || snake.getLength() == 0) {
            return false;
        }
        
        Snake.Segment head = snake.getHead();
        int headX = head.getX();
        int headY = head.getY();
        
        int distance = Math.abs(x - headX) + Math.abs(y - headY);
        if (distance < SAFE_RADIUS_FROM_SNAKE_HEAD) {
            return true;
        }
        
        Config.Direction direction = snake.getDirection();
        int dx = direction.getDx();
        int dy = direction.getDy();
        
        for (int i = 1; i <= 3; i++) {
            int checkX = headX + (dx * i);
            int checkY = headY + (dy * i);
            
            if (x == checkX && y == checkY) {
                return true;
            }
        }
        
        return false;
    }
    
    public boolean checkCollision(int x, int y) {
        for (WallTile wall : activeWalls) {
            if (wall.x == x && wall.y == y) {
                return true;
            }
        }
        return false;
    }
    
    public void render(GraphicsContext gc) {
        int cellSize = Config.CELL_SIZE;
        long now = System.nanoTime();
        
        String wallColor1 = "#D32F2F";
        String wallColor2 = "#B71C1C";
        String highlightColor = "#EF5350";
        String disappearColor1 = "#FF6B6B";
        String disappearColor2 = "#FF4444";
        
        for (WallTile wall : activeWalls) {
            int x = wall.x * cellSize;
            int y = wall.y * cellSize;
            
            boolean isDisappearing = now >= wall.disappearStartTime;
            boolean isVisible = true;
            
            if (isDisappearing) {
                long elapsedInDisappear = now - wall.disappearStartTime;
                int blinkPhase = (int) (elapsedInDisappear / WALL_DISAPPEAR_BLINK_INTERVAL_NANOS);
                isVisible = (blinkPhase % 2 == 0);
            }
            
            if (isVisible) {
                boolean isEven = ((wall.x + wall.y) % 2 == 0);
                
                if (isDisappearing) {
                    gc.setFill(Color.web(isEven ? disappearColor1 : disappearColor2));
                } else {
                    gc.setFill(Color.web(isEven ? wallColor1 : wallColor2));
                }
                gc.fillRect(x, y, cellSize, cellSize);
                
                gc.setFill(Color.web(highlightColor));
                gc.fillRect(x + 2, y + 2, cellSize - 4, 4);
            }
        }
        
        for (PendingWall pending : pendingWalls) {
            long elapsed = now - pending.spawnTime;
            int blinkPhase = (int) (elapsed / BLINK_DURATION_NANOS);
            boolean isVisible = (blinkPhase % 2 == 0);
            
            if (isVisible) {
                int x = pending.x * cellSize;
                int y = pending.y * cellSize;
                
                gc.setFill(Color.web("#FF9800"));
                gc.fillRect(x, y, cellSize, cellSize);
                
                gc.setFill(Color.web("#FFC107"));
                gc.fillRect(x + 2, y + 2, cellSize - 4, 4);
            }
        }
    }
    
    public int getActiveWallCount() {
        return activeWalls.size();
    }
    
    public int getPendingWallCount() {
        return pendingWalls.size();
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    private static class WallTile {
        final int x;
        final int y;
        final long spawnTime;
        final long disappearStartTime;
        
        WallTile(int x, int y, long spawnTime) {
            this.x = x;
            this.y = y;
            this.spawnTime = spawnTime;
            this.disappearStartTime = spawnTime + WALL_LIFETIME_NANOS - WALL_DISAPPEAR_BLINK_DURATION_NANOS;
        }
    }
    
    private static class PendingWall {
        final int x;
        final int y;
        final long spawnTime;
        
        PendingWall(int x, int y, long spawnTime) {
            this.x = x;
            this.y = y;
            this.spawnTime = spawnTime;
        }
    }
}
