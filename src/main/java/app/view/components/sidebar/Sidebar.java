package app.view.components.sidebar;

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
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Menú lateral
 */
public class Sidebar extends VBox {

    private static final double COLLAPSED_WIDTH = 75;
    private static final double EXPANDED_WIDTH = 200;
    private static final Duration ANIMATION_DURATION = Duration.millis(200);

    private final Map<String, SidebarItem> items = new LinkedHashMap<>();
    private final List<SidebarItem> collapsibleItems = new ArrayList<>();

    private boolean expanded = false;
    private SidebarItem selected;
    private SidebarItem homeItem;
    private SidebarItem settingsItem;

    public Sidebar(Consumer<String> onSectionSelected) {
        getStyleClass().add("sidebar");
        setPrefWidth(COLLAPSED_WIDTH);
        setMinWidth(COLLAPSED_WIDTH);
        setMaxWidth(COLLAPSED_WIDTH);

        getChildren().add(createHome("home", onSectionSelected));
        
        addItem("calendar", "item-calendar.png", "Calendar", onSectionSelected, true);
        addItem("stat", "item-stats.png", "Stats", onSectionSelected, true);
        addItem("task", "item-tasks.png", "Tasks", onSectionSelected, true);
        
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

        if(collapsible)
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
        homeItem = new SidebarItem("item-home.png", "Home");
        homeItem.getStyleClass().add("sidebar-anchor");
        homeItem.setOnMouseClicked(e -> {
            toggleExpanded();
            selectItem(id);
            onSectionSelected.accept(id);
        });

        items.put(id, homeItem);

        VBox box = new VBox(homeItem);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(0, 0, 12, 0));
        return box;
    }

    private VBox createSettings(String id, Consumer<String> onSectionSelected) {
        settingsItem = new SidebarItem("item-settings.png", "Settings");
        settingsItem.getStyleClass().add("sidebar-anchor");
        settingsItem.setOnMouseClicked(e -> {
            selectItem(id);
            onSectionSelected.accept(id);
        });

        items.put(id, settingsItem);

        VBox box = new VBox(settingsItem);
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
        double width = expanded ? EXPANDED_WIDTH : COLLAPSED_WIDTH;

        if(expanded) {
            setItemsVisible(true);
            items.values().forEach(item -> item.setExpanded(true));
        }

        Timeline timeline = new Timeline(new KeyFrame(ANIMATION_DURATION,
            new KeyValue(prefWidthProperty(), width),
            new KeyValue(minWidthProperty(), width),
            new KeyValue(maxWidthProperty(), width)));

        if(!expanded) {
            timeline.setOnFinished(e -> {
                items.values().forEach(item -> item.setExpanded(false));
                setItemsVisible(false);
            });
        }

        timeline.play();
    }
}
