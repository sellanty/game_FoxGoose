package org.games.fox_and_geese.src.figure;

import GDK.engine.*;
import GDK.engine.components.CanvasRenderer;
import GDK.engine.components.ParticleSystem;
import javafx.scene.paint.Color;
import org.games.fox_and_geese.src.GameManager;
import org.games.fox_and_geese.src.board.Board;
import org.games.fox_and_geese.src.config.GameConfig;
import org.games.fox_and_geese.src.game.PieceType;

import java.util.ArrayList;
import java.util.List;

/**
 * Базовый класс для фигур в игре "Лиса и гуси".
 * Управляет поведением, перемещением и визуальным представлением фигур на доске.
 */
public class Figure extends ScriptControl {
    /** Тип фигуры (лиса или гусь). */
    protected PieceType type;

    /** Координата X на игровой доске. */
    protected int boardX;

    /** Координата Y на игровой доске. */
    protected int boardY;

    /** Флаг, указывающий, движется ли фигура в данный момент. */
    protected boolean isMoving = false;

    /** Флаг, указывающий, выбрана ли фигура в данный момент. */
    protected boolean isSelected = false;

    /** Список возможных ходов фигуры в формате [x, y]. */
    protected List<int[]> possibleMoves = new ArrayList<>();

    /** Компонент для отладки и визуализации выбранной фигуры. */
    protected CanvasRenderer debugCanvas;

    /** Система частиц для эффекта уничтожения фигуры. */
    protected ParticleSystem destructionParticles;

    /** GameObject для отладочного канваса. */
    protected GameObject debugCanvasObject;

    /** Статический флаг блокировки взаимодействия с фигурами. */
    public static boolean block = false;

    /**
     * Инициализирует фигуру с указанными параметрами.
     *
     * @param type тип фигуры
     * @param boardX координата X на доске
     * @param boardY координата Y на доске
     */
    public void initFigure(PieceType type, int boardX, int boardY) {
        this.type = type;
        this.boardX = boardX;
        this.boardY = boardY;

        updateWorldPosition();
        initializeImage();
        initializeDebugCanvas();
        initializeParticles();

        // Инициализируем возможные ходы
        refreshPossibleMoves();
    }

    /**
     * Инициализирует изображение фигуры в зависимости от её типа.
     */
    private void initializeImage() {
        String imagePath = "";
        if (type == PieceType.FOX) {
            imagePath = GameConfig.FOX_IMAGE_PATH;
        } else if (type == PieceType.GOOSE) {
            imagePath = GameConfig.GOOSE_IMAGE_PATH;
        }

        if (!imagePath.isEmpty()) {
            gameObject.image.setImageView(imagePath);
            gameObject.image.setPadding(5, 5);
            gameObject.image.setPreserveAspectRatio(true);
        }
    }

    /**
     * Инициализирует отладочный канвас для визуализации выбранной фигуры.
     */
    private void initializeDebugCanvas() {
        // Создаем GameObject для debug canvas через префаб
        debugCanvasObject = GameObject.instantiate(
                Config.STATICASSETSPATH + "prefabs\\canvasrenderer.prefab"
        );

        if (debugCanvasObject != null) {
            debugCanvasObject.name = "figure_debug_" + type + "_" + boardX + "_" + boardY;
            debugCanvasObject.transform.position = transform.position.copy(); // Копируем позицию
            debugCanvasObject.setViewOrder(gameObject.getViewOrder() + 1);

            debugCanvas = new CanvasRenderer(debugCanvasObject);
            debugCanvasObject.addComponent(debugCanvas);
        }
    }

    /**
     * Инициализирует систему частиц для эффекта уничтожения фигуры.
     */
    private void initializeParticles() {
        destructionParticles = new ParticleSystem(gameObject);

        destructionParticles.isPlaying = false;
        destructionParticles.destroyOnEnd = true;
        destructionParticles.loop = false;
        destructionParticles.duration = 0.3;
        destructionParticles.emitterPosition = new Vector2(40, 40);
        destructionParticles.emissionRate = 10000.0;
        destructionParticles.maxParticles = 20;
        destructionParticles.particleType = ParticleSystem.ParticleType.CIRCLE;
        destructionParticles.movementType = ParticleSystem.MovementType.EXPLOSION;
        destructionParticles.startSpeed = 100.0;
        destructionParticles.startSpeedVariation = 20.0;
        destructionParticles.startSize = 8.0;
        destructionParticles.startSizeVariation = 2.0;
        destructionParticles.lifeTime = 0.3;
        destructionParticles.lifeTimeVariation = 0;

        if (type == PieceType.FOX) {
            destructionParticles.startColor = Color.ORANGERED;
        } else {
            destructionParticles.startColor = Color.WHITE;
        }

        destructionParticles.fadeOut = true;
        destructionParticles.useGravity = false;

        gameObject.addComponent(destructionParticles);
    }

    /**
     * Обновляет мировые координаты фигуры на основе её позиции на доске.
     */
    private void updateWorldPosition() {
        Vector2 worldPos = org.games.fox_and_geese.src.board.Board.getInstance()
                .getCellPosition(boardX, boardY);
        transform.setPos(worldPos);
        transform.setSize(GameConfig.CELL_SIZE);
    }

    /**
     * Вызывается каждый кадр для обновления состояния фигуры.
     * Обновляет отладочный канвас и проверяет завершение перемещения.
     */
    @Override
    public void update() {
        if (debugCanvas == null || debugCanvasObject == null) return;

        // Обновляем позицию debug canvas
        debugCanvasObject.transform.position = transform.position.copy();

        debugCanvas.clear();

        if (isSelected) {
            debugCanvas.setColor(GameConfig.SELECTED_COLOR);
            debugCanvas.setOpacity(0.5);
            debugCanvas.drawFilledRect(Vector2.zero(), transform.size);
        }

        // Проверяем завершение перемещения
        if (isMoving && !transform.isTranslate) {
            onMoveComplete();
        }
    }

    /**
     * Обрабатывает событие наведения курсора на фигуру.
     * Позволяет выбрать гуся при ходе гусей.
     */
    @Override
    public void onHover() {
        if (block || isMoving || GameManager.gameOnPause) return;

        // Только гуси могут выделяться игроком, и только когда ход гусей
        if (type == PieceType.GOOSE && Input.getMouseButton(0) && !GameManager.getInstance().isFoxTurn()) {
            select();
        }
    }

    /**
     * Выделяет фигуру и показывает её возможные ходы.
     */
    public void select() {
        isSelected = true;
        FigureManager.getInstance().setSelectedFigure(this);

        // Показываем возможные ходы
        refreshPossibleMoves();
        showPossibleMoves();

        System.out.println("Гусь выбран на позиции [" + boardX + ", " + boardY + "]");
        System.out.println("Возможных ходов: " + possibleMoves.size());
    }

    /**
     * Снимает выделение с фигуры и скрывает возможные ходы.
     */
    public void deselect() {
        isSelected = false;
        clearPossibleMoves();
    }

    /**
     * Обновляет список возможных ходов фигуры.
     * Очищает старые ходы и вычисляет новые.
     */
    public void refreshPossibleMoves() {
        possibleMoves.clear();
        calculatePossibleMoves();
    }

    /**
     * Вычисляет возможные ходы для фигуры.
     * Базовый метод, который должен быть переопределён в наследниках.
     * По умолчанию проверяет соседние клетки в четырёх направлениях.
     */
    protected void calculatePossibleMoves() {
        // Базовый метод - должен быть переопределен в наследниках
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int[] dir : directions) {
            int newX = boardX + dir[0];
            int newY = boardY + dir[1];

            if (isValidMove(newX, newY)) {
                possibleMoves.add(new int[]{newX, newY});
            }
        }
    }

    /**
     * Проверяет, является ли ход на указанные координаты допустимым.
     *
     * @param x координата X целевой клетки
     * @param y координата Y целевой клетки
     * @return true, если ход допустим, иначе false
     */
    protected boolean isValidMove(int x, int y) {
        // Проверяем, что клетка активна
        Board board = org.games.fox_and_geese.src.board.Board.getInstance();
        if (!board.isCellActive(x, y)) {
            return false;
        }

        // Проверяем, что клетка свободна
        return FigureManager.getInstance().isCellEmpty(x, y);
    }

    /**
     * Визуально выделяет возможные ходы фигуры на доске.
     */
    protected void showPossibleMoves() {
        Board board = org.games.fox_and_geese.src.board.Board.getInstance();

        for (int[] move : possibleMoves) {
            board.highlightCell(move[0], move[1], GameConfig.POSSIBLE_MOVE_COLOR);
        }
    }

    /**
     * Убирает визуальное выделение возможных ходов с доски.
     */
    protected void clearPossibleMoves() {
        org.games.fox_and_geese.src.board.Board.getInstance().clearHighlights();
    }

    /**
     * Перемещает фигуру на указанные координаты доски.
     *
     * @param targetX координата X целевой клетки
     * @param targetY координата Y целевой клетки
     * @return true, если перемещение успешно выполнено, иначе false
     */
    public boolean moveTo(int targetX, int targetY) {
        // Проверяем, что это допустимый ход
        boolean isValid = false;
        for (int[] move : possibleMoves) {
            if (move[0] == targetX && move[1] == targetY) {
                isValid = true;
                break;
            }
        }

        if (!isValid) {
            System.out.println("Недопустимый ход на [" + targetX + ", " + targetY + "]");
            return false;
        }

        isMoving = true;
        isSelected = false;

        // Обновляем позицию на доске
        boardX = targetX;
        boardY = targetY;

        // Анимируем перемещение
        Vector2 targetPos = org.games.fox_and_geese.src.board.Board.getInstance()
                .getCellPosition(targetX, targetY);
        transform.translateToTarget(targetPos, 10, 400);

        clearPossibleMoves();

        System.out.println("Фигура движется на [" + targetX + ", " + targetY + "]");
        return true;
    }

    /**
     * Вызывается при завершении анимации перемещения.
     * Уведомляет менеджер фигур о завершении хода.
     */
    private void onMoveComplete() {
        isMoving = false;
        FigureManager.getInstance().onMoveComplete(this);
    }

    /**
     * Уничтожает фигуру с визуальными эффектами.
     * Используется при захвате фигуры противником.
     */
    public void captured() {
        // Уничтожаем debug canvas
        if (debugCanvasObject != null) {
            debugCanvasObject.destroy();
        }

        // Запускаем частицы уничтожения
        if (destructionParticles != null) {
            gameObject.image.setVisible(false);
            destructionParticles.play();

            invoke(() -> {
                if (gameObject != null) {
                    gameObject.destroy();
                }
            }, (int)(destructionParticles.duration * 1000) + 10);
        } else {
            gameObject.destroy();
        }

        FigureManager.getInstance().removeFigure(this);
    }

    /**
     * Возвращает тип фигуры.
     *
     * @return тип фигуры (лиса или гусь)
     */
    public PieceType getType() {
        return type;
    }

    /**
     * Возвращает координату X фигуры на доске.
     *
     * @return координата X
     */
    public int getBoardX() {
        return boardX;
    }

    /**
     * Возвращает координату Y фигуры на доске.
     *
     * @return координата Y
     */
    public int getBoardY() {
        return boardY;
    }

    /**
     * Проверяет, движется ли фигура в данный момент.
     *
     * @return true, если фигура движется, иначе false
     */
    public boolean isMoving() {
        return isMoving;
    }

    /**
     * Возвращает копию списка возможных ходов фигуры.
     *
     * @return список возможных ходов в формате [x, y]
     */
    public List<int[]> getPossibleMoves() {
        return new ArrayList<>(possibleMoves);
    }

    /**
     * Проверяет, выбрана ли фигура в данный момент.
     *
     * @return true, если фигура выбрана, иначе false
     */
    public boolean isSelected() {
        return isSelected;
    }
}