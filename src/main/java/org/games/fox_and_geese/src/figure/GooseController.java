package org.games.fox_and_geese.src.figure;

import org.games.fox_and_geese.src.game.PieceType;

/**
 * Класс контроллера гуся в игре "Лиса и гуси".
 * Наследует базовый класс Figure и определяет специфичную для гусей логику перемещения.
 * Гуси могут двигаться только вперёд (вниз по доске) и в стороны, но не назад.
 */
public class GooseController extends Figure {

    /**
     * Вычисляет возможные ходы для гуся.
     * Гусь может двигаться только в трёх направлениях:
     * - Вперёд (вниз по доске, увеличение координаты Y)
     * - Влево (уменьшение координаты X)
     * - Вправо (увеличение координаты X)
     * Гусь не может двигаться назад (вверх по доске).
     */
    @Override
    protected void calculatePossibleMoves() {
        // Массив доступных направлений движения для гусей
        int[][] directions = {
                {0, 1},   // Вперёд (вниз)
                {-1, 0},  // Влево
                {1, 0}    // Вправо
        };

        // Проверяем каждое направление на допустимость хода
        for (int[] dir : directions) {
            int newX = boardX + dir[0];
            int newY = boardY + dir[1];

            if (isValidMove(newX, newY)) {
                possibleMoves.add(new int[]{newX, newY});
            }
        }
    }

    /**
     * Проверяет, является ли ход на указанные координаты допустимым для гуся.
     * Переопределяет базовый метод, добавляя ограничение на движение назад.
     *
     * @param x координата X целевой клетки
     * @param y координата Y целевой клетки
     * @return true, если ход допустим, иначе false
     */
    @Override
    protected boolean isValidMove(int x, int y) {
        // Сначала проверяем базовые условия (активность клетки и её пустоту)
        if (!super.isValidMove(x, y)) {
            return false;
        }

        // Гусь не может двигаться назад (уменьшать координату Y)
        if (y < boardY) {
            return false;
        }

        return true;
    }
}