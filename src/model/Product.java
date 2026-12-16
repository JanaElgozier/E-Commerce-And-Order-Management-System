package model;

import java.io.Serializable;

public class Product implements Serializable {
    private String name;
    private String productCode;
    private String description;
    private Category category;
    private double price;
    private int availableQuantity;

    public Product(String name, String productCode, String description, Category category, double price, int availableQuantity){
        this.name = name;
        this.productCode = productCode;
        this.description = description;
        this.category = category;
        this.price = price;
        this.availableQuantity = availableQuantity;
    }

    // Getters & Setters
    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    public String getProductCode(){
        return productCode;
    }

    public void setProductCode(String productCode){
        this.productCode = productCode;
    }

    public String getDescription(){
        return description;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public Category getCategory(){
        return category;
    }
    public void setCategory(Category category){
        this.category = category;
    }

    public double getPrice(){
        return price;
    }

    public void setPrice(double price){
        this.price = price;
    }

    public int getAvailableQuantity(){
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity){
        this.availableQuantity = availableQuantity;
    }

    @Override
    public String toString(){
        return "Name: " + name + " - ProductCode: " + productCode + " - Description: " + description + 
        " - Category: " + (category != null ? category.getName() : "None") + " - Price: " + price + " - AvailableQuantity: " + availableQuantity;
    }
}