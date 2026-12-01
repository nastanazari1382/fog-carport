package services;

import exceptions.OrderException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    // Name, email and phone are filled in, so it should work
    @Test
    void validContactDoesNotThrow() {
        assertDoesNotThrow(() -> OrderService.validateContact("Anna Jensen", "anna@mail.dk", "12345678"));
    }

    // An empty name should give an error + error message
    @Test
    void emptyNameThrows() {
        OrderException e = assertThrows(OrderException.class,
                () -> OrderService.validateContact("", "anna@mail.dk", "12345678"));

        assertEquals("Skriv dit navn.", e.getMessage());
    }

    // A name with only spaces counts as empty
    @Test
    void blankNameThrows() {
        assertThrows(OrderException.class,
                () -> OrderService.validateContact("   ", "anna@mail.dk", "12345678"));
    }

    // A missing email should give an error + error message
    @Test
    void emptyEmailThrows() {
        OrderException e = assertThrows(OrderException.class,
                () -> OrderService.validateContact("Anna Jensen", "", "12345678"));

        assertEquals("Skriv din email.", e.getMessage());
    }

    // A missing phone number should give an error + error message
    @Test
    void emptyPhoneThrows() {
        OrderException e = assertThrows(OrderException.class,
                () -> OrderService.validateContact("Anna Jensen", "anna@mail.dk", ""));

        assertEquals("Skriv dit telefonnummer.", e.getMessage());
    }

    // null means the field was not sent at all
    @Test
    void nullNameThrows() {
        assertThrows(OrderException.class,
                () -> OrderService.validateContact(null, "anna@mail.dk", "12345678"));
    }


    @Test
    void validPhone() {
        assertEquals("12345678", OrderService.validatePhone("12345678"));
    }

    @Test
    void validPhoneWithSpaces() {
        assertEquals("12345678", OrderService.validatePhone("12 34 56 78"));
    }

    @Test
    void phoneTooShortThrows() {
        OrderException e = assertThrows(OrderException.class,
                () -> OrderService.validatePhone("1234567"));

        assertEquals("Telefonnummeret skal være 8 cifre.", e.getMessage());
    }

    @Test
    void phoneTooLongThrows() {
        assertThrows(OrderException.class, () -> OrderService.validatePhone("123456789"));
    }

    @Test
    void phoneWithLettersThrows() {
        assertThrows(OrderException.class, () -> OrderService.validatePhone("1234abcd"));
    }
}