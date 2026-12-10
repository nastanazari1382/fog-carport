package persistence;

import entities.Customer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

// Integration test of CustomerMapper against the test schema in the carport database
class CustomerMapperTest {

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=test";
    private static final String DB = "carport";

    private static ConnectionPool connectionPool;

    @BeforeAll
    static void setUpClass() {
        connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
    }

    // Empties the tables before each test. Orders first, because they point to customer
    @BeforeEach
    void setUp() throws Exception {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM orders");
            stmt.execute("DELETE FROM customer");
        }
    }

    // A new customer should be saved and found again by email
    @Test
    void createAndFindCustomer() throws Exception {
        Customer newCustomer = new Customer("Anna Jensen", "anna@mail.dk", "12345678");

        int id = CustomerMapper.createCustomer(newCustomer, connectionPool);
        Customer customer = CustomerMapper.getCustomerByEmail("anna@mail.dk", connectionPool);

        assertNotNull(customer);
        assertEquals(id, customer.getId());
        assertEquals("Anna Jensen", customer.getName());
        assertEquals("12345678", customer.getPhone());
    }

    // An email that does not exist should give null
    @Test
    void customerNotFound() throws Exception {
        Customer customer = CustomerMapper.getCustomerByEmail("ukendt@mail.dk", connectionPool);

        assertNull(customer);
    }

    // A customer without a password can get one, and can then log in with it
    @Test
    void setPasswordAndLogin() throws Exception {
        int id = CustomerMapper.createCustomer(new Customer("Anna Jensen", "anna@mail.dk", "12345678"), connectionPool);

        boolean saved = CustomerMapper.setPassword(id, "hemmelig123", connectionPool);
        Customer customer = CustomerMapper.login("anna@mail.dk", "hemmelig123", connectionPool);

        assertTrue(saved);
        assertNotNull(customer);
        assertEquals(id, customer.getId());
    }

    // A customer who already has a password cannot get a new one
    @Test
    void setPasswordOnlyOnce() throws Exception {
        int id = CustomerMapper.createCustomer(new Customer("Anna Jensen", "anna@mail.dk", "12345678"), connectionPool);
        CustomerMapper.setPassword(id, "hemmelig123", connectionPool);

        boolean savedAgain = CustomerMapper.setPassword(id, "andetkodeord", connectionPool);

        assertFalse(savedAgain);
        assertNotNull(CustomerMapper.login("anna@mail.dk", "hemmelig123", connectionPool));
    }
}