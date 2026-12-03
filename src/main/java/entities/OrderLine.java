package entities;

public class OrderLine {
    private MaterialVariant variant;
    private int quantity;
    private String description;
    private double unitPrice;

    public OrderLine(MaterialVariant variant, int quantity, String description) {
        this.variant = variant;
        this.quantity = quantity;
        this.description = description;
        this.unitPrice = variant.getPrice();
    }

    public OrderLine(MaterialVariant variant, int quantity, String description, double unitPrice) {
        this.variant = variant;
        this.quantity = quantity;
        this.description = description;
        this.unitPrice = unitPrice;
    }

    // Total price for this line: quantity × unit price
    public double getTotalPrice() {
        return quantity * unitPrice;
    }

    public MaterialVariant getVariant() {
        return variant;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getDescription() {
        return description;
    }

    public double getUnitPrice() {
        return unitPrice;
    }
}