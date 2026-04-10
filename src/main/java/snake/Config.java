package snake;

public final class Config {

    public static final int WINDOW_WIDTH = 600;
    public static final int WINDOW_HEIGHT = 660;
    public static final String WINDOW_TITLE = "Snake Game";

    public static final int GRID_SIZE = 20;
    public static final int CELL_SIZE = WINDOW_WIDTH / GRID_SIZE;

    public static final long GAME_SPEED_NANOS = 100_000_000L;
    public static final long INITIAL_SPEED_NANOS = 120_000_000L;

    public static final int INITIAL_SNAKE_LENGTH = 3;
    public static final String SNAKE_COLOR = "#4169E1";
    public static final String SNAKE_HEAD_COLOR = "#1E90FF";

    public static final String FOOD_COLOR = "#FF0000";
    public static final int FOOD_POINTS = 10;

    public static final String BACKGROUND_COLOR_1 = "#90EE90";
    public static final String BACKGROUND_COLOR_2 = "#98FB98";
    public static final String BORDER_COLOR = "#228B22";
    public static final String BUTTON_COLOR = "#4CAF50";
    public static final String BUTTON_HOVER_COLOR = "#45a049";
    public static final String BUTTON_TEXT_COLOR = "#FFFFFF";
    public static final String SCORE_TEXT_COLOR = "#333333";

    public static final float DEFAULT_SFX_VOLUME = 0.7f;
    public static final float DEFAULT_MUSIC_VOLUME = 0.5f;
    public static final float MIN_VOLUME = 0.0f;
    public static final float MAX_VOLUME = 1.0f;
    public static final float VOLUME_STEP = 0.1f;

    public static final String HIGHSCORE_FILE = "highscore.txt";
    public static final String SETTINGS_FILE = "settings.properties";

    public enum GameState { MENU, COUNTDOWN, PLAYING, PAUSED, GAME_OVER }

    public enum Direction {
        UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

        private final int dx;
        private final int dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }

        public int getDx() { return dx; }
        public int getDy() { return dy; }
    }

    private Config() {
        throw new UnsupportedOperationException("Config class cannot be instantiated");
    }
}
