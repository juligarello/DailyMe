package app.view;

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

public final class WindowManager {

    private static boolean maximized;
    private static double baseX;
    private static double baseY;
    private static double baseWidth;
    private static double baseHeight;

    private WindowManager() {}

    public static boolean isMaximized() {
        return maximized;
    }

    public static void toggleMaximize(Stage stage) {
        if(!maximized) {
            baseX = stage.getX();
            baseY = stage.getY();
            baseWidth = stage.getWidth();
            baseHeight = stage.getHeight();

            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
            stage.setX(bounds.getMinX());
            stage.setY(bounds.getMinY());
            stage.setWidth(bounds.getWidth());
            stage.setHeight(bounds.getHeight());
        }   else    {
            stage.setX(baseX);
            stage.setY(baseY);
            stage.setWidth(baseWidth);
            stage.setHeight(baseHeight);
        }

        maximized = !maximized;
    }
}
