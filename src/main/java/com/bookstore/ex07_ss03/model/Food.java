package com.bookstore.ex07_ss03.model;

public class Food {
    private static long idCounter = 1;

    private Long id;
    private String name;
    private String category; // e.g., Khai vị, Món chính, Đồ uống
    private double price;
    private String imagePath; // server file path or relative path

    public Food() {
        this.id = idCounter++;
    }

    public Food(String name, String category, double price, String imagePath) {
        this.id = idCounter++;
        this.name = name;
        this.category = category;
        this.price = price;
        this.imagePath = imagePath;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public String toString() {
        return "Food{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", imagePath='" + imagePath + '\'' +
                '}';
    }
}
