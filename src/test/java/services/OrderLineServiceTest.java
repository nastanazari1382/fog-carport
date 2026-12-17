package services;

import entities.OrderLine;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.ConnectionPool;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderLineServiceTest {

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=test";
    private static final String DB = "carport";

    private static ConnectionPool connectionPool;

    @BeforeAll
    static void setUpClass() {
        connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
    }

    // Starts every test with all six materials in the test schema
    @BeforeEach
    void setUp() throws Exception {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM order_line");
            stmt.execute("DELETE FROM material_variant");
            stmt.execute("DELETE FROM material");

            stmt.execute("INSERT INTO material (name, unit, type) VALUES "
                    + "('97x97 mm trykimp. stolpe', 'stk', 'stolpe'), "
                    + "('45x195 mm spærtræ ubh.', 'stk', 'rem'), "
                    + "('45x195 mm spærtræ ubh.', 'stk', 'spaer'), "
                    + "('25x200 mm trykimp. brædt', 'stk', 'stern'), "
                    + "('Plastmo Ecolite blåtonet', 'stk', 'tagplade'), "
                    + "('Plastmo bundskruer 200 stk.', 'pakke', 'skrue')");

            stmt.execute("INSERT INTO material_variant (material_id, length, item_number, price) VALUES "
                    + "((SELECT id FROM material WHERE type = 'stolpe'), 300, '1001', 189.00), "
                    + "((SELECT id FROM material WHERE type = 'rem'), 600, '2001', 390.00), "
                    + "((SELECT id FROM material WHERE type = 'spaer'), 600, '3001', 390.00), "
                    + "((SELECT id FROM material WHERE type = 'stern'), 540, '4001', 149.00), "
                    + "((SELECT id FROM material WHERE type = 'tagplade'), 600, '5001', 399.00), "
                    + "((SELECT id FROM material WHERE type = 'skrue'), NULL, '6001', 429.00)");
        }
    }

    // A carport with width 600 and length 780 should give six lines with the right amounts
    @Test
    void createOrderLines() throws Exception {
        List<OrderLine> lines = OrderLineService.createOrderLines(600, 780, connectionPool);

        assertEquals(6, lines.size());
        assertEquals(8, lines.get(0).getQuantity());   // posts
        assertEquals(4, lines.get(1).getQuantity());   // beams
        assertEquals(14, lines.get(2).getQuantity());  // rafters
        assertEquals(8, lines.get(3).getQuantity());   // fascia
        assertEquals(12, lines.get(4).getQuantity());  // roof panels
        assertEquals(3, lines.get(5).getQuantity());   // screw packs
    }

    // The price on a line should be copied from the material, and the total is quantity × price
    @Test
    void lineHasPriceFromMaterial() throws Exception {
        List<OrderLine> lines = OrderLineService.createOrderLines(600, 780, connectionPool);
        OrderLine posts = lines.get(0);

        assertEquals(189.00, posts.getUnitPrice());
        assertEquals(8 * 189.00, posts.getTotalPrice());
    }
}