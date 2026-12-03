package services;

import exceptions.CarportException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CarportCalculatorTest {

    // 300 x 480 is a normal size, so it should work
    @Test
    void validMeasurementsDoNotThrow() {
        int width = 300;
        int length = 480;

        assertDoesNotThrow(() -> CarportCalculator.validate(width, length));
    }

    // The smallest and biggest width and length should also be allowed
    @Test
    void boundaryValuesAreAllowed() {
        int minWidth = 240;
        int minLength = 240;
        int maxWidth = 600;
        int maxLength = 780;

        assertDoesNotThrow(() -> CarportCalculator.validate(minWidth, minLength));
        assertDoesNotThrow(() -> CarportCalculator.validate(maxWidth, maxLength));
    }

    // A width under 240 should give an error
    @Test
    void widthTooSmallThrows() {
        int width = 239;
        int length = 480;

        CarportException e = assertThrows(CarportException.class,
                () -> CarportCalculator.validate(width, length));

        assertEquals("Bredden skal være mellem 240 og 600 cm.", e.getMessage());
    }

    // A width over 600 should give an error
    @Test
    void widthTooBigThrows() {
        int width = 601;
        int length = 480;

        assertThrows(CarportException.class, () -> CarportCalculator.validate(width, length));
    }

    // A length under 240 should give an error
    @Test
    void lengthTooSmallThrows() {
        int width = 300;
        int length = 239;

        assertThrows(CarportException.class, () -> CarportCalculator.validate(width, length));
    }

    // A length over 780 should give an error + error message
    @Test
    void lengthTooBigThrows() {
        int width = 300;
        int length = 781;

        CarportException e = assertThrows(CarportException.class,
                () -> CarportCalculator.validate(width, length));

        assertEquals("Længden skal være mellem 240 og 780 cm.", e.getMessage());
    }

    // The width list should start at 240, end at 600 and have 13 options
    @Test
    void widthOptionsAreCorrect() {
        List<Integer> widths = CarportCalculator.getWidthOptions();

        assertEquals(240, widths.get(0));
        assertEquals(600, widths.get(widths.size() - 1));
        assertEquals(13, widths.size());
    }


    // The length list should start at 240, end at 780 and have 19 options
    @Test
    void lengthOptionsAreCorrect() {
        List<Integer> lengths = CarportCalculator.getLengthOptions();

        assertEquals(240, lengths.get(0));
        assertEquals(780, lengths.get(lengths.size() - 1));
        assertEquals(19, lengths.size());
    }

    // 310 cm is exactly on the limit, so 2 posts per side are enough
    @Test
    void postsOnTheLimit() {
        assertEquals(4, CarportCalculator.calculatePosts(310));
    }

    // 1 cm over the limit gives one more post per side
    @Test
    void postsOneCmOverTheLimit() {
        assertEquals(6, CarportCalculator.calculatePosts(311));
    }

    // The longest carport needs 4 posts per side
    @Test
    void postsLongestCarport() {
        assertEquals(8, CarportCalculator.calculatePosts(780));
    }

    // 600 cm fits one beam per side
    @Test
    void beamsOneBeamPerSide() {
        assertEquals(2, CarportCalculator.calculateBeams(600));
    }

    // Over 600 cm the beam is joined from two pieces per side
    @Test
    void beamsTwoBeamsPerSide() {
        assertEquals(4, CarportCalculator.calculateBeams(601));
    }

    // A normal length with max 60 cm between rafters
    @Test
    void raftersNormalLength() {
        assertEquals(9, CarportCalculator.calculateRafters(480));
    }

    @Test
    void raftersLongestCarport() {
        assertEquals(14, CarportCalculator.calculateRafters(780));
    }

    // 540 cm is exactly one fascia board, so one board on each of the four sides
    @Test
    void fasciaOnTheLimit() {
        assertEquals(4, CarportCalculator.calculateFascia(540, 540));
    }

    // 1 cm over in width gives two boards at the front and two at the back
    @Test
    void fasciaWidthOneCmOver() {
        assertEquals(6, CarportCalculator.calculateFascia(541, 540));
    }

    // The biggest carport needs two boards on every side, same as Fog's list
    @Test
    void fasciaBiggestCarport() {
        assertEquals(8, CarportCalculator.calculateFascia(600, 780));
    }

    // 595 + 5 cm overhang = 600, so one row of panels is enough
    @Test
    void roofPanelsOverhangOnTheLimit() {
        assertEquals(6, CarportCalculator.calculateRoofPanels(600, 595));
    }

    // 596 + 5 cm overhang = 601, so a second row of panels is needed
    @Test
    void roofPanelsOverhangOneCmOver() {
        assertEquals(12, CarportCalculator.calculateRoofPanels(600, 596));
    }

    // A small carport: 3 panels across and 1 in the length
    @Test
    void roofPanelsSmallCarport() {
        assertEquals(3, CarportCalculator.calculateRoofPanels(300, 480));
    }

    // 300 x 480 is 14.4 m² roof: 173 screws fit in one pack of 200
    @Test
    void screwPacksSmallCarport() {
        assertEquals(1, CarportCalculator.calculateScrewPacks(300, 480));
    }

    // 600 x 780 is 46.8 m² roof: 562 screws need three packs
    @Test
    void screwPacksBiggestCarport() {
        assertEquals(3, CarportCalculator.calculateScrewPacks(600, 780));
    }
}
