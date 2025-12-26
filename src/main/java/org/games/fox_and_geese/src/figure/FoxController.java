package org.games.fox_and_geese.src.figure;

import org.games.fox_and_geese.src.board.Board;
import org.games.fox_and_geese.src.game.PieceType;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс контроллера лисы в игре "Лиса и гуси".
 * Наследует базовый класс Figure и добавляет специальную логику для лисы,
 * включая возможность захвата гусей.
 */
public class FoxController extends Figure {
    /** Список ходов с захватом гусей. Каждый элемент содержит [targetX, targetY, gooseX, gooseY]. */
    private List<int[]> captureMoves = new ArrayList<>();

    /**
     * Обновляет списки возможных ходов лисы.
     * Очищает существующие списки и вычисляет как обычные ходы, так и ходы с захватом.
     */
    @Override
    public void refreshPossibleMoves() {
        possibleMoves.clear();
        captureMoves.clear();

        super.calculatePossibleMoves();
        calculateCaptureMoves();
    }

    /**
     * Вычисляет все возможные ходы с захватом гусей.
     * Проверяет четыре основных направления на наличие гусей, которых можно захватить.
     */
    private void calculateCaptureMoves() {
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int[] dir : directions) {
            checkCaptureMove(dir[0], dir[1]);
        }
    }

    /**
     * Проверяет возможность захвата гуся в указанном направлении.
     *
     * @param dx смещение по оси X
     * @param dy смещение по оси Y
     */
    private void checkCaptureMove(int dx, int dy) {
        int jumpX = boardX + dx;
        int jumpY = boardY + dy;
        int targetX = boardX + 2 * dx;
        int targetY = boardY + 2 * dy;

        Board board = org.games.fox_and_geese.src.board.Board.getInstance();

        // Проверяем, что клетка для прыжка и целевая клетка активны
        if (!board.isCellActive(jumpX, jumpY) || !board.isCellActive(targetX, targetY)) {
            return;
        }

        // Проверяем, что на клетке для прыжка находится гусь
        Figure figureOnJump = FigureManager.getInstance().getFigureAt(jumpX, jumpY);
        if (figureOnJump == null || figureOnJump.getType() != PieceType.GOOSE) {
            return;
        }

        // Проверяем, что целевая клетка пуста
        if (!FigureManager.getInstance().isCellEmpty(targetX, targetY)) {
            return;
        }

        // Добавляем ход с захватом
        captureMoves.add(new int[]{targetX, targetY, jumpX, jumpY});
        possibleMoves.add(new int[]{targetX, targetY});
    }

    /**
     * Перемещает лису на указанные координаты.
     * Если ход является захватывающим, уничтожает гуся между стартовой и целевой позициями.
     *
     * @param targetX координата X целевой клетки
     * @param targetY координата Y целевой клетки
     * @return true, если перемещение успешно выполнено, иначе false
     */
    @Override
    public boolean moveTo(int targetX, int targetY) {
        // Проверяем, является ли ход захватывающим
        for (int[] move : captureMoves) {
            if (move[0] == targetX && move[1] == targetY) {
                int gooseX = move[2];
                int gooseY = move[3];

                // Уничтожаем гуся
                Figure goose = FigureManager.getInstance().getFigureAt(gooseX, gooseY);
                if (goose != null) {
                    goose.captured();
                }
                break;
            }
        }

        return super.moveTo(targetX, targetY);
    }

    /**
     * Возвращает список ходов с захватом гусей.
     * Каждый элемент массива содержит [targetX, targetY, gooseX, gooseY].
     *
     * @return копия списка захватывающих ходов
     */
    public List<int[]> getCaptureMoves() {
        return new ArrayList<>(captureMoves);
    }

    /**
     * Проверяет, является ли ход на указанные координаты допустимым для лисы.
     *
     * @param x координата X целевой клетки
     * @param y координата Y целевой клетки
     * @return true, если ход допустим, иначе false
     */
    @Override
    protected boolean isValidMove(int x, int y) {
        Board board = org.games.fox_and_geese.src.board.Board.getInstance();

        // Проверяем, что клетка активна
        if (!board.isCellActive(x, y)) {
            return false;
        }

        // Проверяем, что клетка пуста
        return FigureManager.getInstance().isCellEmpty(x, y);
    }
}