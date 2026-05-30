package com.baguawen.model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * 题目分类
 */
public class Category {

    private final SimpleIntegerProperty id = new SimpleIntegerProperty();
    private final SimpleStringProperty name = new SimpleStringProperty();
    private final SimpleStringProperty description = new SimpleStringProperty();
    private final SimpleStringProperty icon = new SimpleStringProperty();

    public Category() {
    }

    public Category(int id, String name, String description, String icon) {
        this.id.set(id);
        this.name.set(name);
        this.description.set(description);
        this.icon.set(icon);
    }

    // id
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public SimpleIntegerProperty idProperty() { return id; }

    // name
    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }
    public SimpleStringProperty nameProperty() { return name; }

    // description
    public String getDescription() { return description.get(); }
    public void setDescription(String description) { this.description.set(description); }
    public SimpleStringProperty descriptionProperty() { return description; }

    // icon
    public String getIcon() { return icon.get(); }
    public void setIcon(String icon) { this.icon.set(icon); }
    public SimpleStringProperty iconProperty() { return icon; }

    @Override
    public String toString() {
        return getName();
    }
}
