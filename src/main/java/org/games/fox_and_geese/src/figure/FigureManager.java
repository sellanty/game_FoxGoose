package org.games.fox_and_geese.src.figure;

import GDK.engine.Config;
import GDK.engine.GameObject;
import GDK.engine.Vector2;
import org.games.fox_and_geese.src.board.Board;
import org.games.fox_and_geese.src.config.GameConfig;
import org.games.fox_and_geese.src.game.PieceType;
import org.games.fox_and_geese.src.GameManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Менеджер фигур игры "Лиса и гуси".
 * Управляет созданием, хранением и взаимодействием всех фигур на доске.
 */
public class FigureManager {
    /** Единственный экземпляр класса FigureManager. */
    private static FigureManager instance;

    /** Конфигурация игры. */
    private final GameConfig config;

    /** Игровая доска. */
    private final Board board;

    /** Список всех фигур на доске. */
    private final List<Figure> allFigures = new ArrayList<>();

    /** Список гусей на доске. */
    private final List<Figure> geese = new ArrayList<>();

    /** Лиса на доске. */
    private Figure fox;

    /** Выбранная в данный момент фигура. */
    private Figure selectedFigure;

    /** Флаг, указывающий, движется ли лиса в данный момент. */
    private boolean foxMoving = false;

    /** Счетчик сделанных ходов. */
    private int moveCount = 0;

    /**
     * Возвращает единственный экземпляр класса FigureManager.
     *
     * @return экземпляр FigureManager
     */
    public static FigureManager getInstance() {
        return instance;
    }

    /**
     * Создает новый экземпляр менеджера фигур.
     *
     * @param config конфигурация игры
     * @param board игровая доска
     */
    public FigureManager(GameConfig config, Board board) {
        instance = this;
        this.config = config;
        this.board = board;
        initializeFigures();
    }

    /**
     * Инициализирует все фигуры на доске.
     * Создает гусей и лису в стартовых позициях.
     */
    private void initializeFigures() {
        createGeese();
        createFox();
    }

    /**
     * Создает гусей на стартовых позициях.
     * Гуси размещаются в верхних трех рядах активных клеток.
     */
    private void createGeese() {
        int geeseCreated = 0;

        for (int y = 0; y < 3 && geeseCreated < config.GEESE_COUNT; y++) {
            for (int x = 0; x < config.BOARD_SIZE && geeseCreated < config.GEESE_COUNT; x++) {
                if (board.isCellActive(x, y)) {
                    GameObject gooseObj = GameObject.instantiate(
                            Config.PATH_PROJECT_LOCAL + "prefabs\\goose.prefab"
                    );

                    if (gooseObj != null) {
                        GooseController goose = gooseObj.getScript(GooseController.class);
                        goose.initFigure(PieceType.GOOSE, x, y);

                        geese.add(goose);
                        allFigures.add(goose);
                        geeseCreated++;
                    }
                }
            }
        }
    }

    /**
     * Создает лису на случайной валидной позиции в нижних трех рядах доски.
     */
    private void createFox() {
        List<int[]> possiblePositions = new ArrayList<>();

        for (int y = config.BOARD_SIZE - 3; y < config.BOARD_SIZE; y++) {
            for (int x = 0; x < config.BOARD_SIZE; x++) {
                if (board.isCellActive(x, y) && isCellEmpty(x, y)) {
                    possiblePositions.add(new int[]{x, y});
                }
            }
        }

        if (!possiblePositions.isEmpty()) {
            Random rand = new Random();
            int[] pos = possiblePositions.get(rand.nextInt(possiblePositions.size()));

            GameObject foxObj = GameObject.instantiate(
                    Config.PATH_PROJECT_LOCAL + "prefabs\\fox.prefab"
            );

            if (foxObj != null) {
                fox = foxObj.getScript(FoxController.class);
                fox.initFigure(PieceType.FOX, pos[0], pos[1]);
                allFigures.add(fox);
            }
        }
    }

    /**
     * Устанавливает выбранную фигуру.
     * Если уже есть выбранная фигура, снимает с неё выделение.
     *
     * @param figure фигура для выделения
     */
    public void setSelectedFigure(Figure figure) {
        if (selectedFigure != null && selectedFigure != figure) {
            selectedFigure.deselect();
        }

        selectedFigure = figure;

        if (figure != null && figure.getType() == PieceType.GOOSE) {
            GameManager.getInstance().setCurrentSelectedGoose(figure.gameObject);
        }
    }

    /**
     * Возвращает выбранную в данный момент фигуру.
     *
     * @return выбранная фигура или null, если ничего не выбрано
     */
    public Figure getSelectedFigure() {
        return selectedFigure;
    }

    /**
     * Проверяет, является ли указанная фигура выбранной.
     *
     * @param figure фигура для проверки
     * @return true, если фигура выбрана, иначе false
     */
    public boolean isSelected(Figure figure) {
        return figure == selectedFigure;
    }

    /**
     * Проверяет, заблокирована ли лиса (не имеет доступных ходов).
     *
     * @return true, если лиса заблокирована, иначе false
     */
    public boolean isFoxBlocked() {
        if (fox == null) {
            return true;
        }

        fox.refreshPossibleMoves();
        List<int[]> moves = fox.getPossibleMoves();

        return moves.isEmpty();
    }

    /**
     * Выполняет ход лисы.
     * Лиса выбирает случайный ход из доступных, предпочитая ходы с захватом.
     */
    public void makeFoxMove() {
        if (fox == null) {
            foxMoving = false;
            return;
        }

        if (foxMoving || fox.isMoving()) {
            return;
        }

        foxMoving = true;

        fox.refreshPossibleMoves();
        List<int[]> possibleMoves = fox.getPossibleMoves();

        if (!possibleMoves.isEmpty()) {
            List<int[]> captureMoves = new ArrayList<>();
            if (fox instanceof FoxController) {
                FoxController foxController = (FoxController) fox;
                captureMoves = foxController.getCaptureMoves();
            }

            int[] chosenMove;
            Random rand = new Random();

            if (!captureMoves.isEmpty()) {
                chosenMove = captureMoves.get(rand.nextInt(captureMoves.size()));
            } else {
                chosenMove = possibleMoves.get(rand.nextInt(possibleMoves.size()));
            }

            boolean moveSuccess = fox.moveTo(chosenMove[0], chosenMove[1]);

            if (!moveSuccess) {
                foxMoving = false;
            }
        } else {
            foxMoving = false;
        }
    }

    /**
     * Проверяет, пуста ли указанная клетка доски.
     *
     * @param x координата X клетки
     * @param y координата Y клетки
     * @return true, если клетка пуста, иначе false
     */
    public boolean isCellEmpty(int x, int y) {
        for (Figure figure : allFigures) {
            if (figure.getBoardX() == x && figure.getBoardY() == y) {
                return false;
            }
        }
        return true;
    }

    /**
     * Возвращает фигуру, находящуюся на указанной клетке доски.
     *
     * @param x координата X клетки
     * @param y координата Y клетки
     * @return фигура на клетке или null, если клетка пуста
     */
    public Figure getFigureAt(int x, int y) {
        for (Figure figure : allFigures) {
            if (figure.getBoardX() == x && figure.getBoardY() == y) {
                return figure;
            }
        }
        return null;
    }

    /**
     * Удаляет фигуру из игры.
     *
     * @param figure фигура для удаления
     */
    public void removeFigure(Figure figure) {
        allFigures.remove(figure);

        if (figure.getType() == PieceType.GOOSE) {
            geese.remove(figure);
        } else if (figure == fox) {
            fox = null;
        }
    }

    /**
     * Возвращает количество оставшихся гусей.
     *
     * @return количество гусей на доске
     */
    public int getRemainingGeese() {
        return geese.size();
    }

    /**
     * Возвращает количество гусей на доске.
     *
     * @return количество гусей
     */
    public int getGeeseCount() {
        return geese.size();
    }

    /**
     * Возвращает лису на доске.
     *
     * @return объект лисы или null, если лиса отсутствует
     */
    public Figure getFox() {
        return fox;
    }

    /**
     * Проверяет, движется ли лиса в данный момент.
     *
     * @return true, если лиса движется, иначе false
     */
    public boolean isFoxMoving() {
        return foxMoving;
    }

    /**
     * Возвращает количество сделанных ходов в игре.
     *
     * @return счетчик ходов
     */
    public int getMoveCount() {
        return moveCount;
    }

    /**
     * Вызывается при завершении хода фигуры.
     * Обновляет счетчик ходов и передает ход другому игроку.
     *
     * @param figure фигура, завершившая ход
     */
    public void onMoveComplete(Figure figure) {
        moveCount++;

        if (figure.getType() == PieceType.GOOSE) {
            GameManager.getInstance().setFoxTurn(true);
        } else if (figure.getType() == PieceType.FOX) {
            GameManager.getInstance().setFoxTurn(false);
            foxMoving = false;
        }
    }

    /**
     * Блокирует взаимодействие со всеми фигурами.
     */
    public void blockAllFigures() {
        Figure.block = true;
    }

    /**
     * Уничтожает все фигуры на доске и сбрасывает состояние менеджера.
     */
    public void destroyAllFigures() {
        for (Figure figure : new ArrayList<>(allFigures)) {
            if (figure.gameObject != null) {
                figure.gameObject.destroy();
            }
        }

        allFigures.clear();
        geese.clear();
        fox = null;
        selectedFigure = null;
        foxMoving = false;
        moveCount = 0;
        Figure.block = false;
    }
}