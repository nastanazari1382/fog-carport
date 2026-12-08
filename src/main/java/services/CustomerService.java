package services;


import exceptions.OrderException;

public class CustomerService {
    private static final int MIN_PASSWORD_LENGTH = 8;

    // Checks the password the customer chose. Throws OrderException with a Danish message if it is not valid
    public static void validatePassword(String password, String passwordRepeat) {
        if (password == null || password.isBlank()) {
            throw new OrderException("Skriv et kodeord.");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new OrderException("Kodeordet skal være mindst 8 tegn.");
        }
        if (!password.equals(passwordRepeat)) {
            throw new OrderException("De to kodeord er ikke ens.");
        }
    }
}
