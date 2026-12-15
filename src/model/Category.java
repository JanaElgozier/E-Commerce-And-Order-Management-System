package model;

import java.io.Serializable;

public class Category implements Serializable {
    private String name;
    private String categoryId;
    private String description;

    public Category(String name, String categoryId, String description) {
        this.name = name;
        this.categoryId = categoryId;
        this.description = description;
    }

    // Getters & Setters
    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    public String getCategoryId(){
        return categoryId;
    }

    public void setCategoryId(String categoryId){
        this.categoryId = categoryId;
    }

    public String getDescription(){
        return description;
    }

    public void setDescription(String description){
        this.description = description;
    }

    @Override
    public String toString(){
        return "Name: " + name + " - CategoryId: " + categoryId + " - Description: " + description;
    }
}