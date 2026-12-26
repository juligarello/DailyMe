package app.view;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

public final class MainWindow {

    private static final BooleanProperty maximized = new SimpleBooleanProperty(false);
    private static double baseX;
    private static double baseY;
    private static double baseWidth;
    private static double baseHeight;

    private MainWindow() {}

    public static boolean isMaximized() {
        return maximized.get();
    }

    public static ReadOnlyBooleanProperty maximizedProperty() {
        return maximized;
    }

    public static void toggleMaximize(Stage stage) {
        if(!isMaximized()) {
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

        maximized.set(!maximized.get());
    }
}
