package org.games.fox_and_geese.src.ui;

import GDK.engine.ScriptControl;
import GDK.engine.Vector2;
import GDK.engine.components.CanvasRenderer;
import org.games.fox_and_geese.src.config.GameConfig;
import org.games.fox_and_geese.src.GameManager;

/**
 * Компонент панели пользовательского интерфейса.
 * Отвечает за отображение игрового таймера и другой информации о состоянии игры.
 */
public class UIPanel extends ScriptControl {
    /** Компонент для отрисовки графических элементов панели. */
    private CanvasRenderer canvasRenderer;

    /** Компонент текстового поля для отображения таймера. */
    private TextField timerField;

    /** Время начала отсчета таймера в миллисекундах. */
    private static long startTime;

    /** Флаг активности таймера. */
    private static boolean timerActive = true;

    /** Ссылка на менеджер игры для получения информации о состоянии. */
    private GameManager gameManager;

    /**
     * Метод инициализации компонента, вызывается при создании объекта.
     * Устанавливает начальные параметры, создает графические элементы и находит компоненты.
     */
    @Override
    public void awake() {
        // Устанавливаем начальное время для таймера
        startTime = System.currentTimeMillis();

        // Позиционируем панель в верхней части экрана
        transform.setPos(150, 0);

        // Создаем канвас для графического представления панели
        canvasRenderer = CanvasRenderer.createCanvasObject("canvasUIPanel",
                transform.position, 0);

        // Устанавливаем размер панели на основе размеров доски и конфигурации
        transform.setSize(GameConfig.BOARD_SIZE * GameConfig.CELL_SIZE,
                GameConfig.PADDING_Y - 20);

        // Находим и настраиваем поле для отображения таймера
        timerField = find("timer").getScript(TextField.class);
        timerField.transform.setPos(timerField.padding);
    }

    /**
     * Устанавливает ссылку на менеджер игры.
     *
     * @param manager объект GameManager для получения информации о состоянии игры
     */
    public void setGameManager(GameManager manager) {
        this.gameManager = manager;
    }

    /**
     * Включает или выключает таймер.
     *
     * @param value true - таймер активен, false - таймер приостановлен
     */
    public static void activeTimer(boolean value) {
        timerActive = value;
    }

    /**
     * Сбрасывает таймер, устанавливая время начала отсчета на текущее.
     */
    public static void clearTimer() {
        startTime = System.currentTimeMillis();
    }

    /**
     * Метод обновления, вызывается каждый кадр.
     * Обновляет отображение таймера и другой информации о состоянии игры.
     */
    @Override
    public void update() {
        // Обновляем отображение таймера, если он активен
        if (timerActive) {
            timerField.setText(getCurrentTime());
        }

        // Можно добавить отображение текущего игрока
        if (gameManager != null) {
            String turnText = gameManager.isFoxTurn() ? "Ход: ЛИСА" : "Ход: ГУСИ";
            // Отображать turnText если нужно
        }
    }

    /**
     * Вычисляет текущее значение таймера в формате MM:SS.
     *
     * @return строка с отформатированным временем
     */
    private String getCurrentTime() {
        long currentTime = System.currentTimeMillis();
        long elapsedSeconds = (currentTime - startTime) / 1000;
        long minutes = elapsedSeconds / 60;
        long seconds = elapsedSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}