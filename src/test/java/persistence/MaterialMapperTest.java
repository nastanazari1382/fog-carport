package persistence;

import entities.MaterialVariant;
import exceptions.DatabaseException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class MaterialMapperTest {

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=test";
    private static final String DB = "carport";

    private static ConnectionPool connectionPool;

    @BeforeAll
    static void setUpClass() {
        connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
    }

    // Starts every test with one post (with a length) and one screw pack (without a length)
    @BeforeEach
    void setUp() throws Exception {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {
            // Delete in this order, because order_line points to material_variant, which points to material
            stmt.execute("DELETE FROM order_line");
            stmt.execute("DELETE FROM material_variant");
            stmt.execute("DELETE FROM material");

            stmt.execute("INSERT INTO material (name, unit, type) VALUES "
                    + "('97x97 mm trykimp. stolpe', 'stk', 'stolpe'), "
                    + "('Plastmo bundskruer 200 stk.', 'pakke', 'skrue')");

            stmt.execute("INSERT INTO material_variant (material_id, length, item_number, price) VALUES "
                    + "((SELECT id FROM material WHERE type = 'stolpe'), 300, '1001', 189.00), "
                    + "((SELECT id FROM material WHERE type = 'skrue'), NULL, '6001', 149.00)");
        }
    }

    // A known item number should give the variant with the material's name, unit and type
    @Test
    void getVariantByItemNumber() throws Exception {
        MaterialVariant variant = MaterialMapper.getVariantByItemNumber("1001", connectionPool);

        assertEquals("97x97 mm trykimp. stolpe", variant.getName());
        assertEquals("stk", variant.getUnit());
        assertEquals("stolpe", variant.getType());
        assertEquals(300, variant.getLength());
        assertEquals(189.00, variant.getPrice());
    }

    // A material without a length (screws) should give null, not 0
    @Test
    void variantWithoutLength() throws Exception {
        MaterialVariant variant = MaterialMapper.getVariantByItemNumber("6001", connectionPool);

        assertNull(variant.getLength());
    }

    // An item number that does not exist should give an error
    @Test
    void unknownItemNumberThrows() {
        assertThrows(DatabaseException.class,
                () -> MaterialMapper.getVariantByItemNumber("9999", connectionPool));
    }
}