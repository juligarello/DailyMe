package app.view.components.window;

import javafx.stage.Stage;
import javafx.stage.Window;

public final class DialogUtil {

    private DialogUtil() {}

    public static void centerOverOwner(Stage dialog, Window owner) {
        if(owner == null)
            return;

        dialog.setX(owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2);
        dialog.setY(owner.getY() + (owner.getHeight() - dialog.getHeight()) / 2);
    }
}
