package services;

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
}