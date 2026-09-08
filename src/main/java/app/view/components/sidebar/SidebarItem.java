package app.view.components.sidebar;

import java.io.InputStream;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

public class SidebarItem extends HBox {

    private final Label label;
    private final ImageView icon;

    public SidebarItem(String imageName, String text) {
        getStyleClass().add("sidebar-item");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(16, 16, 16, 16));
        setSpacing(10);

        icon = setIcon(imageName, 24);
        icon.getStyleClass().add("sidebar-icon");

        label = new Label(text);
        label.getStyleClass().add("sidebar-label");
        label.setVisible(false);
        label.setManaged(false);

        getChildren().addAll(icon, label);
    }

    public void setExpanded(boolean expanded) {
        label.setVisible(expanded);
        label.setManaged(expanded);
    }

    public void setSelected(boolean selected) {
        if(selected) {
            if(!getStyleClass().contains("sidebar-item-selected")) {
                getStyleClass().add("sidebar-item-selected");
            }
        }   else    {
            getStyleClass().remove("sidebar-item-selected");
        }
    }

    private ImageView setIcon(String imageName, double size) {
        String path = "/images/" + imageName;
        InputStream file = getClass().getResourceAsStream(path);
        if(file == null) {
            System.err.println("No se pudo encontrar la imagen en: " + path);
            return new ImageView();
        }

        Image image = new Image(file);
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(size);
        imageView.setFitHeight(size);
        imageView.setPreserveRatio(true);

        return imageView;
    }
}
