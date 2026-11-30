package entities;

public class Order {
    private int id;
    private int width;
    private int length;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String status;

    public Order(int width, int length, String customerName, String customerEmail, String customerPhone) {
        this.width = width;
        this.length = length;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
    }

    public Order(int id, int width, int length, String customerName, String customerEmail, String customerPhone, String status) {
        this.id = id;
        this.width = width;
        this.length = length;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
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

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Order{id=" + id + ", width=" + width + ", length=" + length
                + ", customerName='" + customerName + "', status='" + status + "'}";
    }
}