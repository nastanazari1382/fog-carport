package services;

import entities.MaterialVariant;
import entities.OrderLine;
import exceptions.DatabaseException;
import persistence.ConnectionPool;
import persistence.MaterialMapper;

import java.util.ArrayList;
import java.util.List;

public class OrderLineService {
    //Todo: varenumre skal i databasen
    private static final String POST = "1001";
    private static final String BEAM = "2001";
    private static final String RAFTER = "3001";
    private static final String FASCIA = "4001";
    private static final String ROOF_PANEL = "5001";
    private static final String SCREWS = "6001";

    // Builds the bill of materials for a carport.
    // Gets the amount from CarportCalculator and the material from the database.
    public static List<OrderLine> createOrderLines(int width, int length, ConnectionPool connectionPool) throws DatabaseException {
        List<OrderLine> orderLines = new ArrayList<>();

        orderLines.add(createLine(POST, CarportCalculator.calculatePosts(length),
                "Stolper nedgraves 90 cm i jord", connectionPool));
        orderLines.add(createLine(BEAM, CarportCalculator.calculateBeams(length),
                "Remme i sider, sadles ned i stolper", connectionPool));
        orderLines.add(createLine(RAFTER, CarportCalculator.calculateRafters(length),
                "Spær, monteres på rem", connectionPool));
        orderLines.add(createLine(FASCIA, CarportCalculator.calculateFascia(width, length),
                "Sternbrædder til for, bag og sider", connectionPool));
        orderLines.add(createLine(ROOF_PANEL, CarportCalculator.calculateRoofPanels(width, length),
                "Tagplader monteres på spær", connectionPool));
        orderLines.add(createLine(SCREWS, CarportCalculator.calculateScrewPacks(width, length),
                "Skruer til tagplader", connectionPool));

        return orderLines;
    }

    // Finds the material by item number and makes one line in the bill of materials
    private static OrderLine createLine(String itemNumber, int quantity, String description,
                                        ConnectionPool connectionPool) throws DatabaseException {
        MaterialVariant variant = MaterialMapper.getVariantByItemNumber(itemNumber, connectionPool);
        return new OrderLine(variant, quantity, description);
    }
}