package services;

import entities.Customer;
import entities.Order;
import exceptions.OrderException;


public class OrderService {

    // Checks that name, email and phone are filled in.
    // Throws OrderException with a message if something is missing.
    public static void validateContact(String name, String email, String phone) throws OrderException {
        if (name == null || name.isBlank()) {
            throw new OrderException("Skriv dit navn.");
        }

        if (email == null || email.isBlank()) {
            throw new OrderException("Skriv din email.");
        }

        if (phone == null || phone.isBlank()) {
            throw new OrderException("Skriv dit telefonnummer.");
        }
    }

    // Checks that the phone number is 8 digits. Spaces are allowed, so "12 34 56 78" is accepted.
    // Returns the number without spaces, or throws OrderException if it is not valid.
    public static String validatePhone(String phone) throws OrderException {
        String cleanPhone = phone.replace(" ", "");

        if (!cleanPhone.matches("[0-9]{8}")) {
            throw new OrderException("Telefonnummeret skal være 8 cifre.");
        }
        return cleanPhone;
    }

    // Turns the seller's text into a price. Allows spaces and a comma as decimal sign.
// Throws OrderException if the price is not a number or is 0 or below.
    public static double parseSalesPrice(String text) {
        if (text == null || text.isBlank()) {
            throw new OrderException("Skriv en salgspris.");
        }

        double salesPrice;
        try {
            salesPrice = Double.parseDouble(text.replace(" ", "").replace(",", "."));
        } catch (NumberFormatException e) {
            throw new OrderException("Salgsprisen skal være et tal.");
        }

        if (salesPrice <= 0) {
            throw new OrderException("Salgsprisen skal være over 0 kr.");
        }
        return salesPrice;
    }

    // The customer can only see the order lines when logged in as the owner and the order is paid
    public static boolean canSeeOrderLines(Order order, Customer customer) {
        if (customer == null) {
            return false;
        }
        boolean isOwner = order.getCustomer().getId() == customer.getId();
        boolean isPaid = order.getStatus().equals("betalt");
        return isOwner && isPaid;
    }
}