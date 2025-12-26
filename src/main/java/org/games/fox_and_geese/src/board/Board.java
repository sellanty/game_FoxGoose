package org.games.fox_and_geese.src.board;

import GDK.engine.Config;
import GDK.engine.GameObject;
import GDK.engine.Vector2;
import GDK.engine.components.CanvasRenderer;
import javafx.scene.paint.Color;
import org.games.fox_and_geese.src.config.GameConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс, представляющий игровую доску для игры "Лиса и гуси".
 * Отвечает за отрисовку игрового поля, управление активными клетками и визуальные эффекты.
 */
public class Board {
    /** Компонент для отрисовки на канвасе. */
    private CanvasRenderer canvas;

    /** Массив активных клеток игрового поля. Значение true означает, что клетка активна. */
    private final boolean[][] activeCells;

    /** Конфигурация игры, содержащая параметры отрисовки и размеры. */
    private final GameConfig config;

    /** Единственный экземпляр класса Board (реализация паттерна Singleton). */
    private static Board instance;

    /** Объект GameObject для канваса. */
    private GameObject canvasObject;

    /** Список объектов GameObject для подсветки клеток. */
    private List<GameObject> highlightObjects = new ArrayList<>();

    /**
     * Возвращает единственный экземпляр класса Board.
     *
     * @return экземпляр класса Board
     */
    public static Board getInstance() {
        return instance;
    }

    /**
     * Создает новый экземпляр игровой доски с указанной конфигурацией.
     *
     * @param config конфигурация игры, содержащая параметры доски
     */
    public Board(GameConfig config) {
        instance = this;
        this.config = config;
        this.activeCells = new boolean[config.BOARD_SIZE][config.BOARD_SIZE];

        // Создаем canvas для отрисовки
        canvas = CanvasRenderer.createCanvasObject("board_canvas",
                new Vector2(config.PADDING_X, config.PADDING_Y), 99);

        // Инициализируем активные клетки (классическая доска "Лиса и гуси")
        initializeActiveCells();
    }

    /**
     * Инициализирует массив активных клеток в соответствии с классической схемой доски.
     * Создает доску 7x7 с активными клетками в форме креста и неактивными по углам.
     */
    private void initializeActiveCells() {
        // Классическая доска 7x7 с "дырками" по углам
        int[][] classicLayout = {
                {0, 0, 1, 1, 1, 0, 0},
                {0, 0, 1, 1, 1, 0, 0},
                {1, 1, 1, 1, 1, 1, 1},
                {1, 1, 1, 1, 1, 1, 1},
                {1, 1, 1, 1, 1, 1, 1},
                {0, 0, 1, 1, 1, 0, 0},
                {0, 0, 1, 1, 1, 0, 0}
        };

        for (int i = 0; i < config.BOARD_SIZE; i++) {
            for (int j = 0; j < config.BOARD_SIZE; j++) {
                activeCells[i][j] = (classicLayout[i][j] == 1);
            }
        }
    }

    /**
     * Отрисовывает игровую доску на канвасе.
     * Очищает канвас, рисует все клетки и границы доски.
     */
    public void render() {
        if (canvas == null) return;

        canvas.clear();

        // Рисуем все клетки
        for (int x = 0; x < config.BOARD_SIZE; x++) {
            for (int y = 0; y < config.BOARD_SIZE; y++) {
                drawCell(x, y);
            }
        }

        // Рисуем границы доски
        drawBoardBorder();
    }

    /**
     * Отрисовывает отдельную клетку на указанных координатах.
     *
     * @param x координата X клетки
     * @param y координата Y клетки
     */
    private void drawCell(int x, int y) {
        Vector2 position = new Vector2(x * config.CELL_SIZE, y * config.CELL_SIZE);
        Vector2 size = new Vector2(config.CELL_SIZE, config.CELL_SIZE);

        if (isCellActive(x, y)) {
            // Активная клетка - шахматная раскраска
            boolean isLight = (x + y) % 2 == 0;
            Color cellColor = isLight ? config.CELL_COLOR_1 : config.CELL_COLOR_2;

            canvas.setColor(cellColor);
            canvas.drawFilledRect(position, size);

            // Обводка активной клетки
            canvas.setColor(config.BORDER_COLOR);
            canvas.setLineWidth(1);
            canvas.drawRect(position, size);
        } else {
            // Неактивная клетка (дырка)
            canvas.setColor(config.INACTIVE_CELL_COLOR);
            canvas.drawFilledRect(position, size);
        }
    }

    /**
     * Отрисовывает внешнюю границу игровой доски.
     */
    private void drawBoardBorder() {
        Vector2 boardSize = new Vector2(
                config.BOARD_SIZE * config.CELL_SIZE,
                config.BOARD_SIZE * config.CELL_SIZE
        );

        canvas.setColor(config.BORDER_COLOR);
        canvas.setLineWidth(3);
        canvas.drawRect(Vector2.zero(), boardSize);
    }

    /**
     * Подсвечивает указанную клетку заданным цветом.
     * Создает новый GameObject для визуального выделения клетки.
     *
     * @param x координата X клетки для подсветки
     * @param y координата Y клетки для подсветки
     * @param цвет для подсветки клетки
     */
    public void highlightCell(int x, int y, Color color) {
        Vector2 position = new Vector2(x * config.CELL_SIZE, y * config.CELL_SIZE);
        Vector2 size = new Vector2(config.CELL_SIZE, config.CELL_SIZE);

        // Создаем новый GameObject для подсветки
        GameObject highlightObj = GameObject.instantiate(Config.STATICASSETSPATH + "prefabs\\canvasrenderer.prefab");
        if (highlightObj != null) {
            highlightObj.name = "highlight_" + x + "_" + y;
            highlightObj.transform.position = new Vector2(
                    config.PADDING_X + position.x,
                    config.PADDING_Y + position.y
            );
            highlightObj.setViewOrder(98);

            CanvasRenderer highlightCanvas = new CanvasRenderer(highlightObj);
            highlightObj.addComponent(highlightCanvas);

            highlightCanvas.setColor(color);
            highlightCanvas.drawFilledRect(Vector2.zero(), size);

            highlightObjects.add(highlightObj); // Сохраняем GameObject
        }
    }

    /**
     * Удаляет все подсвеченные клетки с игрового поля.
     * Уничтожает все GameObject, созданные для подсветки.
     */
    public void clearHighlights() {
        for (GameObject highlightObj : highlightObjects) {
            if (highlightObj != null) {
                highlightObj.destroy();
            }
        }
        highlightObjects.clear();
    }

    /**
     * Проверяет, является ли клетка с указанными координатами активной.
     *
     * @param x координата X проверяемой клетки
     * @param y координата Y проверяемой клетки
     * @return true, если клетка активна и находится в пределах доски, иначе false
     */
    public boolean isCellActive(int x, int y) {
        if (x < 0 || x >= config.BOARD_SIZE || y < 0 || y >= config.BOARD_SIZE) {
            return false;
        }
        return activeCells[x][y];
    }

    /**
     * Возвращает координаты центра указанной клетки на экране.
     *
     * @param x координата X клетки
     * @param y координата Y клетки
     * @return вектор с координатами центра клетки
     */
    public Vector2 getCellCenter(int x, int y) {
        return new Vector2(
                config.PADDING_X + x * config.CELL_SIZE + config.CELL_SIZE / 2,
                config.PADDING_Y + y * config.CELL_SIZE + config.CELL_SIZE / 2
        );
    }

    /**
     * Возвращает координаты верхнего левого угла указанной клетки на экране.
     *
     * @param x координата X клетки
     * @param y координата Y клетки
     * @return вектор с координатами угла клетки
     */
    public Vector2 getCellPosition(int x, int y) {
        return new Vector2(
                config.PADDING_X + x * config.CELL_SIZE,
                config.PADDING_Y + y * config.CELL_SIZE
        );
    }

    /**
     * Устаревший метод для удаления подсветки клеток.
     * Сохраняется для обратной совместимости.
     *
     * @deprecated используйте {@link #clearHighlights()} вместо этого метода
     */
    public void disableMark() {
        // Метод для совместимости
        clearHighlights();
    }

    /**
     * Возвращает конфигурацию игры, используемую данной доской.
     *
     * @return конфигурация игры
     */
    public GameConfig getConfig() {
        return config;
    }
}