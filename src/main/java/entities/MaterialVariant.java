package entities;

public class MaterialVariant {
    private int id;
    private String name;
    private String unit;
    private String type;
    private Integer length;
    private String itemNumber;
    private double price;

    public MaterialVariant(int id, String name, String unit, String type,
                           Integer length, String itemNumber, double price) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.type = type;
        this.length = length;
        this.itemNumber = itemNumber;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    public String getType() {
        return type;
    }

    public Integer getLength() {
        return length;
    }

    public String getItemNumber() {
        return itemNumber;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return "MaterialVariant{id=" + id + ", name='" + name + "', length=" + length
                + ", itemNumber='" + itemNumber + "', price=" + price + "}";
    }
}