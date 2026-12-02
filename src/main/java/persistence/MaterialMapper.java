package persistence;

import entities.MaterialVariant;
import exceptions.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MaterialMapper {

    // Finds one material variant by its item number, with the material's name, unit and type.
    // Throws DatabaseException if no variant has that item number.
    public static MaterialVariant getVariantByItemNumber(String itemNumber, ConnectionPool connectionPool)
            throws DatabaseException {
        String sql = "SELECT material_variant.id, material.name, material.unit, material.type, "
                + "material_variant.length, material_variant.item_number, material_variant.price "
                + "FROM material_variant "
                + "JOIN material ON material_variant.material_id = material.id "
                + "WHERE material_variant.item_number = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, itemNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new MaterialVariant(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("unit"),
                        rs.getString("type"),
                        rs.getObject("length", Integer.class),
                        rs.getString("item_number"),
                        rs.getDouble("price")
                );
            }

        } catch (SQLException e) {
            throw new DatabaseException("Materialet kunne ikke hentes", e);
        }

        throw new DatabaseException("Materialet med varenummer " + itemNumber + " findes ikke", null);
    }
}