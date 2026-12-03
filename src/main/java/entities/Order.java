package entities;

import java.time.LocalDateTime;

public class Order {
    private int id;
    private int width;
    private int length;
    private Customer customer;
    private String status;
    private LocalDateTime createdAt;
    private Double salesPrice;

    public Order(int width, int length, Customer customer) {
        this.width = width;
        this.length = length;
        this.customer = customer;
    }

    public Order(int id, int width, int length, Customer customer, String status) {
        this.id = id;
        this.width = width;
        this.length = length;
        this.customer = customer;
        this.status = status;
    }
    public Order(int id, int width, int length, Customer customer, String status, LocalDateTime createdAt) {
        this.id = id;
        this.width = width;
        this.length = length;
        this.customer = customer;
        this.status = status;
        this.createdAt = createdAt;
    }


    public int getId() {
        return id;
    }

    public int getWidth() {
        return width;
    }

    public int getLength() {
        return length;
    }

    public Customer getCustomer() {return customer;}

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Double getSalesPrice() {
        return salesPrice;
    }

    public void setSalesPrice(Double salesPrice) {
        this.salesPrice = salesPrice;
    }

    @Override
    public String toString() {
        return "Order{id=" + id + ", width=" + width + ", length=" + length
                + ", customer=" + customer + ", status='" + status + "'}";
    }
}