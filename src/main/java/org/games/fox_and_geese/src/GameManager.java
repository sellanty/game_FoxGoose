package org.games.fox_and_geese.src;

import GDK.engine.*;
import javafx.scene.paint.Color;
import org.games.fox_and_geese.src.board.Board;
import org.games.fox_and_geese.src.config.GameConfig;
import org.games.fox_and_geese.src.figure.Figure;
import org.games.fox_and_geese.src.figure.FigureManager;
import org.games.fox_and_geese.src.ui.UIPanel;
import org.games.fox_and_geese.src.ui.WinPanel;

/**
 * Главный менеджер игры "Лиса и гуси".
 * Управляет игровым процессом, состоянием игры, обработкой ввода и логикой окончания игры.
 */
public class GameManager extends ScriptControl {
    /** Единственный экземпляр класса GameManager. */
    private static GameManager instance;

    /** Менеджер фигур, управляющий всеми фигурами на доске. */
    private FigureManager figureManager;

    /** Игровая доска. */
    private Board board;

    /** Конфигурация игры. */
    private GameConfig config;

    /** Флаг, указывающий, находится ли игра в режиме паузы. */
    public static boolean gameOnPause;

    /** Флаг, указывающий, чей сейчас ход (true - ход лисы, false - ход гусей). */
    private boolean isFoxTurn = false;

    /** GameObject текущего выбранного гуся. */
    private GameObject currentSelectedGoose;

    /** Счетчик для отладки. */
    private int debugCounter = 0;

    /**
     * Возвращает единственный экземпляр класса GameManager.
     *
     * @return экземпляр GameManager
     */
    public static GameManager getInstance() {
        return instance;
    }

    /**
     * Метод инициализации, вызывается при создании объекта.
     * Настраивает игровое поле, создает менеджеры и устанавливает начальные параметры.
     */
    @Override
    public void awake() {
        instance = this;
        config = new GameConfig();

        // Рассчитываем размер экрана на основе размеров доски
        int screenWidth = config.BOARD_SIZE * config.CELL_SIZE + config.PADDING_X * 2;
        int screenHeight = config.BOARD_SIZE * config.CELL_SIZE + config.PADDING_Y * 2;

        Screen.setWidth(screenWidth);
        Screen.setHeight(screenHeight);

        // Инициализируем игровые компоненты
        board = new Board(config);
        figureManager = new FigureManager(config, board);
        board.render();

        isFoxTurn = false;
    }

    /**
     * Метод обновления, вызывается каждый кадр.
     * Обрабатывает игровую логику, ввод пользователя и проверку условий окончания игры.
     */
    @Override
    public void update() {
        if (gameOnPause || figureManager == null) return;

        // Обработка кликов мыши во время хода гусей
        if (!isFoxTurn && Input.getMouseButtonDown(0)) {
            handleCellClick();
        }

        // Автоматический ход лисы во время её хода
        if (isFoxTurn && !figureManager.isFoxMoving()) {
            figureManager.makeFoxMove();
        }

        // Проверка условий окончания игры
        if (!gameOnPause) {
            checkGameEnd();
        }
    }

    /**
     * Обрабатывает клик мыши по игровой доске во время хода гусей.
     * Определяет клетку, по которой был произведен клик, и выполняет соответствующие действия.
     */
    private void handleCellClick() {
        Vector2 mousePos = Input.mousePosition;
        Vector2 boardRelativePos = mousePos.subtractVector(
                new Vector2(config.PADDING_X, config.PADDING_Y)
        );

        // Определяем координаты клетки, по которой кликнули
        int cellX = (int)(boardRelativePos.x / config.CELL_SIZE);
        int cellY = (int)(boardRelativePos.y / config.CELL_SIZE);

        // Проверяем, что клик был в пределах доски и по активной клетке
        if (cellX >= 0 && cellX < config.BOARD_SIZE &&
                cellY >= 0 && cellY < config.BOARD_SIZE &&
                board.isCellActive(cellX, cellY)) {

            Figure selectedFigure = figureManager.getSelectedFigure();

            // Если выбран гусь, пытаемся переместить его на указанную клетку
            if (selectedFigure != null && selectedFigure.getType() == org.games.fox_and_geese.src.game.PieceType.GOOSE) {
                boolean moveSuccess = selectedFigure.moveTo(cellX, cellY);

                if (moveSuccess) {
                    figureManager.setSelectedFigure(null);
                }
            }
        }
    }

    /**
     * Проверяет условия окончания игры.
     * Игра заканчивается, если:
     * 1. Осталось 5 или меньше гусей (победа лисы)
     * 2. Лиса заблокирована (победа гусей)
     * 3. Сделано более 100 ходов (ничья)
     */
    private void checkGameEnd() {
        if (figureManager == null) return;

        int remainingGeese = figureManager.getRemainingGeese();
        if (remainingGeese <= 5) {
            endGame("ЛИСА");
            return;
        }

        boolean foxBlocked = figureManager.isFoxBlocked();
        if (foxBlocked) {
            endGame("ГУСИ");
            return;
        }

        int moveCount = figureManager.getMoveCount();
        if (moveCount > 100) {
            endGame("НИЧЬЯ");
            return;
        }
    }

    /**
     * Завершает игру и отображает экран победы.
     *
     * @param winner строка, указывающая победителя ("ЛИСА", "ГУСИ" или "НИЧЬЯ")
     */
    public void endGame(String winner) {
        // Блокируем все фигуры
        figureManager.blockAllFigures();
        gameOnPause = true;

        // Очищаем подсветку на доске
        if (board != null) {
            board.disableMark();
        }

        // Останавливаем таймер
        UIPanel.activeTimer(false);

        // Создаем и настраиваем панель победы
        GameObject winPanelObj = instantiate(Config.PATH_PROJECT_LOCAL + "prefabs\\winPanel.prefab");
        WinPanel winPanel = winPanelObj.getScript(WinPanel.class);

        // Выбираем цвета в зависимости от победителя
        Color bgColor = winner.equals("ЛИСА") ?
                Color.rgb(139, 69, 19, 0.9) : // Коричневый для лисы
                Color.rgb(30, 144, 255, 0.9); // Синий для гусей

        Color textColor = winner.equals("ЛИСА") ?
                Color.GOLDENROD : // Золотой для лисы
                Color.WHITE;      // Белый для гусей

        Color accentColor = winner.equals("ЛИСА") ?
                Color.ORANGERED : // Оранжево-красный для лисы
                Color.CYAN;       // Голубой для гусей

        winPanel.initialize(winner, bgColor, textColor, accentColor);
        winPanel.show();
    }

    /**
     * Перезапускает игру, сбрасывая все состояния и создавая новую игровую сессию.
     */
    public void restartGame() {
        // Уничтожаем все текущие фигуры
        if (figureManager != null) {
            figureManager.destroyAllFigures();
        }

        // Сбрасываем состояние игры
        gameOnPause = false;
        isFoxTurn = false;
        currentSelectedGoose = null;
        debugCounter = 0;

        // Создаем новую игровую сессию
        figureManager = new FigureManager(config, board);

        // Сбрасываем и запускаем таймер
        UIPanel.clearTimer();
        UIPanel.activeTimer(true);
    }

    /**
     * Проверяет, чей сейчас ход.
     *
     * @return true, если ход лисы, false, если ход гусей
     */
    public boolean isFoxTurn() {
        return isFoxTurn;
    }

    /**
     * Устанавливает, чей сейчас ход.
     *
     * @param foxTurn true для передачи хода лисе, false для передачи хода гусям
     */
    public void setFoxTurn(boolean foxTurn) {
        isFoxTurn = foxTurn;
    }

    /**
     * Возвращает менеджер фигур.
     *
     * @return объект FigureManager
     */
    public FigureManager getFigureManager() {
        return figureManager;
    }

    /**
     * Возвращает GameObject текущего выбранного гуся.
     *
     * @return GameObject выбранного гуся или null, если гусь не выбран
     */
    public GameObject getCurrentSelectedGoose() {
        return currentSelectedGoose;
    }

    /**
     * Устанавливает GameObject текущего выбранного гуся.
     *
     * @param goose GameObject гуся для установки
     */
    public void setCurrentSelectedGoose(GameObject goose) {
        currentSelectedGoose = goose;
    }

    /**
     * Возвращает игровую доску.
     *
     * @return объект Board
     */
    public Board getBoard() {
        return board;
    }
}