package entities;

public class Order {
    private int id;
    private int width;
    private int length;
    private Customer customer;
    private String status;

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

    @Override
    public String toString() {
        return "Order{id=" + id + ", width=" + width + ", length=" + length
                + ", customer=" + customer + ", status='" + status + "'}";
    }
}