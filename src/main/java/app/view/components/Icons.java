package app.view.components;

import javafx.scene.layout.Region;

/**
 * Íconos compartidos. La forma de cada uno se define en app.css.
 */
public final class Icons {

    private Icons() {}

    public static Region of(String styleClass) {
        Region icon = new Region();
        icon.getStyleClass().addAll("app-icon", styleClass);
        return icon;
    }
}
