package app.view.components.goal;

import javafx.stage.Stage;
import javafx.stage.Window;

final class DialogUtil {

    private DialogUtil() {}

    static void centerOverOwner(Stage dialog, Window owner) {
        if(owner == null)
            return;

        dialog.setX(owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2);
        dialog.setY(owner.getY() + (owner.getHeight() - dialog.getHeight()) / 2);
    }
}