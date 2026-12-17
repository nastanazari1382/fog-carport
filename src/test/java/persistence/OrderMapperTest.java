package persistence;

import entities.Customer;
import entities.Order;
import exceptions.DatabaseException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Integration test of OrderMapper against the test schema in the carport database
class OrderMapperTest {

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=test";
    private static final String DB = "carport";

    private static ConnectionPool connectionPool;

    // The customer that all orders in the tests belong to
    private Customer customer;

    // Runs once before all tests: creates a connection pool to the test schema
    @BeforeAll
    static void setUpClass() {
        connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
    }

    // Runs before each test: empties the tables and inserts one known customer,
    // so every test starts with the same data
    @BeforeEach
    void setUp() {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {

            // Orders are deleted first, because they point to a customer
            stmt.execute("DELETE FROM orders");
            stmt.execute("DELETE FROM customer");

            ResultSet rs = stmt.executeQuery("INSERT INTO customer (name, email, phone) "
                    + "VALUES ('Anna Jensen', 'anna@mail.dk', '12345678') "
                    + "RETURNING id");

            rs.next();
            customer = new Customer(rs.getInt("id"), "Anna Jensen", "anna@mail.dk", "12345678");

        } catch (SQLException e) {
            fail("Could not prepare the test database: " + e.getMessage());
        }
    }

    // Creates a new order and checks that it is saved with the customer and the status 'forespoergsel'
    @Test
    void createOrderSavesOrder() throws Exception {
        // Arrange
        Order order = new Order(390, 510, customer);

        // Act
        int id = OrderMapper.createOrder(order, connectionPool);

        // Assert: read the row directly from the database
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM orders WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            assertTrue(rs.next());
            assertEquals(390, rs.getInt("width"));
            assertEquals(510, rs.getInt("length"));
            assertEquals(customer.getId(), rs.getInt("customer_id"));
            assertEquals("forespoergsel", rs.getString("status"));
        }
    }

    // A customer that is not saved in the database should give a DatabaseException (foreign key)
    @Test
    void createOrderThrowsWhenCustomerDoesNotExist() {
        // Arrange
        Customer unknownCustomer = new Customer(-1, "Bo Hansen", "bo@mail.dk", "87654321");
        Order order = new Order(390, 510, unknownCustomer);

        // Act + Assert
        assertThrows(DatabaseException.class, () -> OrderMapper.createOrder(order, connectionPool));
    }

    // Creates an order, reads it again by id and checks that the order and its customer match
    @Test
    void getOrderByIdReturnsOrderWithCustomer() throws Exception {
        // Arrange
        int id = OrderMapper.createOrder(new Order(420, 600, customer), connectionPool);

        // Act
        Order order = OrderMapper.getOrderById(id, connectionPool);

        // Assert
        assertEquals(id, order.getId());
        assertEquals(420, order.getWidth());
        assertEquals(600, order.getLength());
        assertEquals("forespoergsel", order.getStatus());
        assertEquals(customer.getId(), order.getCustomer().getId());
        assertEquals("Anna Jensen", order.getCustomer().getName());
        assertEquals("anna@mail.dk", order.getCustomer().getEmail());
        assertEquals("12345678", order.getCustomer().getPhone());
    }

    // An id that does not exist should give a DatabaseException
    @Test
    void getOrderByIdThrowsWhenNotFound() {
        assertThrows(DatabaseException.class, () -> OrderMapper.getOrderById(-1, connectionPool));
    }

    // Changes the status of an order and checks that the new status is saved
    @Test
    void updateOrderStatusChangesStatus() throws Exception {
        // Arrange
        int id = OrderMapper.createOrder(new Order(300, 480, customer), connectionPool);

        // Act
        OrderMapper.updateOrderStatus(id, "tilbud_sendt", connectionPool);

        // Assert
        Order order = OrderMapper.getOrderById(id, connectionPool);
        assertEquals("tilbud_sendt", order.getStatus());
    }

    // Deletes an order and checks that it can no longer be found
    @Test
    void deleteOrderRemovesOrder() throws Exception {
        // Arrange
        int id = OrderMapper.createOrder(new Order(360, 540, customer), connectionPool);

        // Act
        OrderMapper.deleteOrder(id, connectionPool);

        // Assert
        assertThrows(DatabaseException.class, () -> OrderMapper.getOrderById(id, connectionPool));
    }

    // All orders should be returned with their customer, and the newest should be first
    @Test
    void getAllOrdersNewestFirst() throws Exception {
        // Arrange: two orders with a known date, so we know which one is newest
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {
            stmt.execute("INSERT INTO orders (width, length, customer_id, created_at) VALUES "
                    + "(300, 480, " + customer.getId() + ", '2026-11-20 10:00'), "
                    + "(600, 780, " + customer.getId() + ", '2026-11-25 10:00')");
        }

        // Act
        List<Order> orders = OrderMapper.getAllOrders(connectionPool);

        // Assert
        assertEquals(2, orders.size());
        assertEquals(600, orders.get(0).getWidth());
        assertEquals(300, orders.get(1).getWidth());
        assertEquals("Anna Jensen", orders.get(0).getCustomer().getName());
        assertNotNull(orders.get(0).getCreatedAt());
    }

    // With no orders in the database, the list should be empty, not null
    @Test
    void getAllOrdersEmpty() throws Exception {
        // Act
        List<Order> orders = OrderMapper.getAllOrders(connectionPool);

        // Assert
        assertTrue(orders.isEmpty());
    }

    // A new order has no sales price yet, so it should be null and not 0
    @Test
    void newOrderHasNoSalesPrice() throws Exception {
        int id = OrderMapper.createOrder(new Order(600, 780, customer), connectionPool);

        Order order = OrderMapper.getOrderById(id, connectionPool);

        assertNull(order.getSalesPrice());
    }

    // When the seller saves a sales price, it should be read back with the order
    @Test
    void updateSalesPriceSavesPrice() throws Exception {
        int id = OrderMapper.createOrder(new Order(600, 780, customer), connectionPool);

        OrderMapper.updateSalesPrice(id, 12500.00, connectionPool);

        Order order = OrderMapper.getOrderById(id, connectionPool);
        assertEquals(12500.00, order.getSalesPrice());
    }

    // Saving a price on an order that does not exist should give an error
    @Test
    void updateSalesPriceThrowsWhenNotFound() {
        assertThrows(DatabaseException.class,
                () -> OrderMapper.updateSalesPrice(-1, 12500.00, connectionPool));
    }

    // The right order number and email should give the order with its customer
    @Test
    void getOrderByIdAndEmailReturnsOrder() throws Exception {
        int id = OrderMapper.createOrder(new Order(600, 780, customer), connectionPool);

        Order order = OrderMapper.getOrderByIdAndEmail(id, "anna@mail.dk", connectionPool);

        assertNotNull(order);
        assertEquals(id, order.getId());
        assertEquals(600, order.getWidth());
        assertEquals(780, order.getLength());
        assertEquals("forespoergsel", order.getStatus());
        assertEquals("Anna Jensen", order.getCustomer().getName());
    }

    // The email should be found even if the customer types it with capital letters
    @Test
    void getOrderByIdAndEmailIgnoresCase() throws Exception {
        int id = OrderMapper.createOrder(new Order(600, 780, customer), connectionPool);

        Order order = OrderMapper.getOrderByIdAndEmail(id, "Anna@Mail.DK", connectionPool);

        assertNotNull(order);
    }

    // A wrong email should give null, so a stranger cannot see the order
    @Test
    void getOrderByIdAndEmailWrongEmail() throws Exception {
        int id = OrderMapper.createOrder(new Order(600, 780, customer), connectionPool);

        Order order = OrderMapper.getOrderByIdAndEmail(id, "fremmed@mail.dk", connectionPool);

        assertNull(order);
    }
}