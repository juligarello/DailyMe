package app.view.components;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Menú lateral
 */
public class Sidebar extends VBox {

    private static final double COLLAPSED_WIDTH = 60;
    private static final double EXPANDED_WIDTH = 220;
    private static final Duration ANIMATION_DURATION = Duration.millis(180);

    private final Map<String, SidebarItem> items = new LinkedHashMap<>();
    private final List<SidebarItem> collapsibleItems = new ArrayList<>();

    private boolean expanded = false;
    private SidebarItem selected;
    private SidebarItem homeButton;
    private SidebarItem settingsButton;

    public Sidebar(Consumer<String> onSectionSelected) {
        getStyleClass().add("sidebar");
        setPrefWidth(COLLAPSED_WIDTH);
        setMinWidth(COLLAPSED_WIDTH);
        setMaxWidth(COLLAPSED_WIDTH);

        getChildren().add(createHome("home", onSectionSelected));
        
        addItem("calendar", "item-calendar.png", "Calendario", onSectionSelected, true);
        addItem("stats", "item-stats.png", "Estadísticas", onSectionSelected, true);
        
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        getChildren().add(spacer);
        
        getChildren().add(createSettings("settings", onSectionSelected));

        setItemsVisible(false);
    }

    
    private void addItem(String id, String icon, String text, Consumer<String> onSectionSelected, boolean collapsible) {
        SidebarItem item = new SidebarItem(icon, text);
        item.setOnMouseClicked(e -> {
            selectItem(id);
            onSectionSelected.accept(id);
        });
        
        items.put(id, item);
        collapsibleItems.add(item);
        getChildren().add(item);
    }
    
    private void selectItem(String id) {
        SidebarItem item = items.get(id);
        if(item == null)
            return;
        if(selected != null)
            selected.setSelected(false);

        item.setSelected(true);
        selected = item;
    }
    
    private VBox createHome(String id, Consumer<String> onSectionSelected) {
        homeButton = new SidebarItem("item-home.png", id);
        homeButton.getStyleClass().add("sidebar-toggle");
        homeButton.setOnMouseClicked(e -> {
            toggleExpanded();
            selectItem(id);
            onSectionSelected.accept(id);
        });


        VBox box = new VBox(homeButton);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(6, 0, 12, 0));
        return box;
    }

    private VBox createSettings(String id, Consumer<String> onSectionSelected) {
        settingsButton = new SidebarItem("item-settings.png", "Configuración");
        settingsButton.getStyleClass().add("sidebar-setting");
        settingsButton.setOnMouseClicked(e -> {
            selectItem(id);
            onSectionSelected.accept(id);
        });

        items.put(id, settingsButton);

        VBox box = new VBox(settingsButton);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(0, 0, 14, 0));
        return box;
    }

    private void setItemsVisible(boolean visible) {
        collapsibleItems.forEach(item -> {
            item.setVisible(visible);
            item.setManaged(visible);
        });
    }

    private void toggleExpanded() {
        expanded = !expanded;
        double targetWidth = expanded ? EXPANDED_WIDTH : COLLAPSED_WIDTH;

        if(expanded) {
            setItemsVisible(true);
            items.values().forEach(item -> item.setExpanded(true));
        }

        Timeline timeline = new Timeline(new KeyFrame(ANIMATION_DURATION, 
                                         new KeyValue(prefWidthProperty(), targetWidth),
                                         new KeyValue(minWidthProperty(), targetWidth),
                                         new KeyValue(maxWidthProperty(), targetWidth)));

        if(!expanded) {
            timeline.setOnFinished(e -> {
                items.values().forEach(item -> item.setExpanded(false));
                setItemsVisible(false);
            });
        }

        timeline.play();
    }
}
