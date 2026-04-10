package snake;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MathModeManager {

    public enum Operator {
        ADD("+", "ADD"),
        SUBTRACT("-", "SUBTRACT"),
        MULTIPLY("*", "MULTIPLY"),
        DIVIDE("/", "DIVIDE");

        private final String symbol;
        private final String name;

        Operator(String symbol, String name) {
            this.symbol = symbol;
            this.name = name;
        }

        public String getSymbol() { return symbol; }
        public String getName() { return name; }

        public static Operator fromSymbol(String symbol) {
            for (Operator op : values()) {
                if (op.symbol.equals(symbol)) {
                    return op;
                }
            }
            return null;
        }
    }

    public static class OperatorTile {
        private int x;
        private int y;
        private Operator operator;

        public OperatorTile(int x, int y, Operator operator) {
            this.x = x;
            this.y = y;
            this.operator = operator;
        }

        public int getX() { return x; }
        public int getY() { return y; }
        public Operator getOperator() { return operator; }
        public void setX(int x) { this.x = x; }
        public void setY(int y) { this.y = y; }
        public void setOperator(Operator operator) { this.operator = operator; }
    }

    private static final Random random = new Random();
    private static final int TILE_COUNT_MIN = 6;
    private static final int TILE_COUNT_MAX = 8;

    private List<OperatorTile> operatorTiles;
    private int operandA;
    private int operandB;
    private int result;
    private Operator correctOperator;
    private String currentExpression;

    public MathModeManager() {
        operatorTiles = new ArrayList<>();
        generateNewExpression();
    }

    public void generateNewExpression() {
        Operator[] operators = Operator.values();
        correctOperator = operators[random.nextInt(operators.length)];

        switch (correctOperator) {
            case ADD:
                operandA = random.nextInt(20) + 1;
                operandB = random.nextInt(20) + 1;
                result = operandA + operandB;
                break;
            case SUBTRACT:
                operandA = random.nextInt(20) + 5;
                operandB = random.nextInt(operandA - 1) + 1;
                result = operandA - operandB;
                break;
            case MULTIPLY:
                operandA = random.nextInt(9) + 2;
                operandB = random.nextInt(9) + 2;
                result = operandA * operandB;
                break;
            case DIVIDE:
                operandB = random.nextInt(8) + 2;
                result = random.nextInt(9) + 2;
                operandA = operandB * result;
                break;
        }

        currentExpression = operandA + " ? " + operandB + " = " + result;
    }

    public void spawnOperatorTiles(List<Snake.Segment> snakeSegments) {
        operatorTiles.clear();
        int tileCount = random.nextInt(TILE_COUNT_MAX - TILE_COUNT_MIN + 1) + TILE_COUNT_MIN;

        List<Operator> operatorsToSpawn = new ArrayList<>();
        operatorsToSpawn.add(correctOperator);

        Operator[] allOperators = Operator.values();
        for (Operator op : allOperators) {
            if (op != correctOperator) {
                operatorsToSpawn.add(op);
            }
        }

        for (int i = 0; i < tileCount; i++) {
            int operatorIndex = i % operatorsToSpawn.size();
            Operator op = operatorsToSpawn.get(operatorIndex);
            OperatorTile tile = createTileAvoidingSnake(snakeSegments, op);
            if (tile != null) {
                operatorTiles.add(tile);
            }
        }

        ensureAtLeastOneCorrect(snakeSegments);
    }

    private OperatorTile createTileAvoidingSnake(List<Snake.Segment> snakeSegments, Operator operator) {
        int attempts = 0;
        while (attempts < 100) {
            int x = random.nextInt(Config.GRID_SIZE);
            int y = random.nextInt(Config.GRID_SIZE);

            boolean collidesWithSnake = false;
            for (Snake.Segment segment : snakeSegments) {
                if (segment.getX() == x && segment.getY() == y) {
                    collidesWithSnake = true;
                    break;
                }
            }

            if (!collidesWithSnake) {
                boolean collidesWithTile = false;
                for (OperatorTile tile : operatorTiles) {
                    if (tile.getX() == x && tile.getY() == y) {
                        collidesWithTile = true;
                        break;
                    }
                }
                if (!collidesWithTile) {
                    return new OperatorTile(x, y, operator);
                }
            }
            attempts++;
        }
        return null;
    }

    private void ensureAtLeastOneCorrect(List<Snake.Segment> snakeSegments) {
        boolean hasCorrect = false;
        for (OperatorTile tile : operatorTiles) {
            if (tile.getOperator() == correctOperator) {
                hasCorrect = true;
                break;
            }
        }

        if (!hasCorrect) {
            if (operatorTiles.isEmpty()) {
                operatorTiles.add(createTileAvoidingSnake(snakeSegments, correctOperator));
            } else {
                operatorTiles.get(0).setOperator(correctOperator);
            }
        }
    }

    public Operator checkCollision(int x, int y) {
        for (OperatorTile tile : operatorTiles) {
            if (tile.getX() == x && tile.getY() == y) {
                return tile.getOperator();
            }
        }
        return null;
    }

    public boolean isCorrectAnswer(Operator operator) {
        return operator == correctOperator;
    }

    public String getCurrentExpression() {
        return currentExpression;
    }

    public int getOperandA() { return operandA; }
    public int getOperandB() { return operandB; }
    public int getResult() { return result; }
    public Operator getCorrectOperator() { return correctOperator; }
    public List<OperatorTile> getOperatorTiles() { return operatorTiles; }

    public void stop() {
    }
}