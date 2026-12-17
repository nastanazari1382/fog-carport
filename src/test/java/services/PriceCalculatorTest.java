package services;

import entities.MaterialVariant;
import entities.OrderLine;
import exceptions.OrderException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PriceCalculatorTest {

    // The cost price is the sum of quantity × unit price for all lines
    @Test
    void costPriceIsSumOfLines() {
        MaterialVariant post = new MaterialVariant(1, "97x97 mm trykimp. stolpe", "stk", "stolpe", 300, "1001", 189.00);
        MaterialVariant beam = new MaterialVariant(2, "45x195 mm spærtræ ubh.", "stk", "rem", 600, "2001", 390.00);

        List<OrderLine> lines = new ArrayList<>();
        lines.add(new OrderLine(post, 8, "Stolper"));
        lines.add(new OrderLine(beam, 4, "Remme"));

        // 8 × 189 + 4 × 390 = 1512 + 1560 = 3072
        assertEquals(3072.00, PriceCalculator.calculateCostPrice(lines));
    }

    // A bill of materials without lines costs 0
    @Test
    void costPriceWithNoLinesIsZero() {
        assertEquals(0.0, PriceCalculator.calculateCostPrice(new ArrayList<>()));
    }

    // With a cost price of 7000 and a margin of 30 %, the suggested price is 10000
    @Test
    void suggestedSalesPrice() {
        assertEquals(10000.0, PriceCalculator.calculateSuggestedSalesPrice(7000.0));
    }

    // Cost price 7000 and sales price 10000 gives a margin of 30 %
    @Test
    void margin() {
        assertEquals(30.0, PriceCalculator.calculateMargin(7000.0, 10000.0));
    }

    // If the seller sells at cost price, the margin is 0 %
    @Test
    void marginAtCostPriceIsZero() {
        assertEquals(0.0, PriceCalculator.calculateMargin(7000.0, 7000.0));
    }

    // If the seller sells below cost price, the margin is negative
    @Test
    void marginBelowCostPriceIsNegative() {
        assertEquals(-40.0, PriceCalculator.calculateMargin(7000.0, 5000.0));
    }

    // A sales price of 0 is not allowed, because we cannot divide by 0
    @Test
    void salesPriceZeroThrows() {
        assertThrows(OrderException.class, () -> PriceCalculator.calculateMargin(7000.0, 0.0));
    }
}