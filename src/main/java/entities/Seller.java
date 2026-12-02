package entities;

public class Seller {
    private int id;
    private String email;

    public Seller(int id, String email) {
        this.id = id;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return "Seller{id=" + id + ", email='" + email + "'}";
    }
}