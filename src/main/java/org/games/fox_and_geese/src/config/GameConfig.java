package org.games.fox_and_geese.src.config;

import GDK.engine.Config;
import GDK.engine.Vector2;
import javafx.scene.paint.Color;

/**
 * Класс конфигурации игры "Лиса и гуси".
 * Содержит все настройки, используемые в игре: размеры, цвета, пути к ресурсам.
 */
public class GameConfig {
    /** Размер игровой доски в клетках (квадратная доска). */
    public static final int BOARD_SIZE = 7; // 7x7

    /** Размер одной клетки доски в пикселях. */
    public static final int CELL_SIZE = 80;

    /** Внешние отступы для позиционирования доски на экране. */
    public static final Vector2 PADDING = new Vector2(50, 100);

    /** Координата X отступа доски от края экрана. */
    public static final int PADDING_X = PADDING.xInt();

    /** Координата Y отступа доски от края экрана. */
    public static final int PADDING_Y = PADDING.yInt();

    /** Количество гусей на доске в начале игры. */
    public static final int GEESE_COUNT = 13;

    /** Количество лис на доске в начале игры. */
    public static final int FOX_COUNT = 1;

    /** Первый цвет клеток доски (светлый). */
    public static final Color CELL_COLOR_1 = new Color(0.8, 0.8, 0.9, 1.0); // Светлый

    /** Второй цвет клеток доски (темный). */
    public static final Color CELL_COLOR_2 = new Color(0.3, 0.4, 0.5, 1.0); // Темный

    /** Цвет неактивных клеток (дырок на доске). */
    public static final Color INACTIVE_CELL_COLOR = new Color(0.5, 0.5, 0.5, 0.3); // Неактивные клетки

    /** Цвет границ доски и клеток. */
    public static final Color BORDER_COLOR = new Color(0.4, 0.3, 0.2, 1.0);

    /** Цвет для выделения выбранной фигуры. */
    public static final Color SELECTED_COLOR = new Color(0.2, 0.6, 0.2, 0.5); // Зеленый для выбора

    /** Цвет для подсветки возможных ходов. */
    public static final Color POSSIBLE_MOVE_COLOR = new Color(0.2, 0.8, 0.2, 0.3); // Возможные ходы

    /** Темный оттенок белого цвета для визуальных элементов. */
    public static final Color DARK_WHITE = new Color(0.7,0.7,0.7,1);

    /** Второй темный оттенок белого цвета для визуальных элементов. */
    public static final Color DARK_WHITE_2 = new Color(0.5,0.5,0.5,1);

    /** Путь к изображению лисы в ресурсах проекта. */
    public static final String FOX_IMAGE_PATH = "img/fox.png";

    /** Путь к изображению гуся в ресурсах проекта. */
    public static final String GOOSE_IMAGE_PATH = "img/goose.png";

    /** Координаты центра экрана для позиционирования элементов. */
    public static final Vector2 CENTER_POS= new Vector2(Config.WIDTH/2,Config.HEIGHT/2);

    /**
     * Возвращает размер игровой доски.
     *
     * @return размер доски в клетках
     */
    public int getBoardSize() {
        return BOARD_SIZE;
    }

    /**
     * Возвращает размер одной клетки доски.
     *
     * @return размер клетки в пикселях
     */
    public int getCellSize() {
        return CELL_SIZE;
    }

    /**
     * Возвращает горизонтальный отступ доски от края экрана.
     *
     * @return отступ по оси X в пикселях
     */
    public int getPaddingX() {
        return PADDING_X;
    }

    /**
     * Возвращает вертикальный отступ доски от края экрана.
     *
     * @return отступ по оси Y в пикселях
     */
    public int getPaddingY() {
        return PADDING_Y;
    }

    /**
     * Возвращает количество гусей в игре.
     *
     * @return количество гусей
     */
    public int getGeeseCount() {
        return GEESE_COUNT;
    }

    /**
     * Возвращает количество лис в игре.
     *
     * @return количество лис
     */
    public int getFoxCount() {
        return FOX_COUNT;
    }
}