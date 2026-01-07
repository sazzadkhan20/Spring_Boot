package com.learn.spring_demo.entity;

public class Product {

    private int id;
    private String name;
    private int availableProduct;
    private double unitPrice;

    public Product() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAvailableProduct() {
        return availableProduct;
    }

    public void setAvailableProduct(int availableProduct) {
        this.availableProduct = availableProduct;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", availableProduct=" + availableProduct +
                ", unitPrice=" + unitPrice +
                '}';
    }
}
