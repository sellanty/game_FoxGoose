package org.games.fox_and_geese.src.ui;

import GDK.engine.ScriptControl;
import GDK.engine.Vector2;
import GDK.engine.components.CanvasRenderer;
import GDK.engine.components.Text;
import javafx.scene.paint.Color;
import org.games.fox_and_geese.src.config.GameConfig;

/**
 * Компонент пользовательского интерфейса для отображения текста с фоновой панелью.
 * Представляет собой текстовое поле с декоративной рамкой и фоном.
 */
public class TextField extends ScriptControl {
    /** Внутренние отступы от краев компонента до текста. */
    public final Vector2 padding = new Vector2(10,10);

    /** Компонент для отображения текста. */
    public Text textComponent;

    /** Компонент для отрисовки фона и рамки. */
    private CanvasRenderer renderer;

    /**
     * Метод инициализации компонента, вызывается при создании объекта.
     * Настраивает текстовый компонент и создает графический фон.
     */
    @Override
    public void awake() {
        // Получаем и настраиваем текстовый компонент
        textComponent = getComponent(Text.class);
        textComponent.setFontSize(30);
        textComponent.setAlignment(Text.TextAlignment.CENTER);
        textComponent.setColor(Color.BLACK);

        // Устанавливаем размер компонента на основе конфигурации игры и отступов
        transform.setSize(new Vector2(100, GameConfig.PADDING_X-GameConfig.PADDING_Y - padding.y*2));

        // Создаем и настраиваем канвас для фона и рамки
        renderer = CanvasRenderer.createCanvasObject("TimerCanvas", transform.position, 1);
        renderer.setColor(GameConfig.DARK_WHITE);
        renderer.drawFilledRect(Vector2.zero(), transform.size);
        renderer.setColor(GameConfig.DARK_WHITE_2);
        renderer.setLineWidth(2);
        renderer.drawRect(Vector2.zero(), transform.size);
    }

    /**
     * Устанавливает текст для отображения в компоненте.
     *
     * @param text строка текста для отображения
     */
    public void setText(String text) {
        textComponent.text = text;
    }
}