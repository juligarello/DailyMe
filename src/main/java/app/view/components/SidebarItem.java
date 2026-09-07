package app.view.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class SidebarItem extends HBox {

    private final Label label;

    public SidebarItem(String icon, String text) {
        getStyleClass().add("sidebar-item");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(10, 16, 10, 16));
        setSpacing(10);

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("sidebar-icon");

        label = new Label(text);
        label.getStyleClass().add("sidebar-label");
        label.setVisible(false);
        label.setManaged(false);

        getChildren().addAll(iconLabel, label);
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
}