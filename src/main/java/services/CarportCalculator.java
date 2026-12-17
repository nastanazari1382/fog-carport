package services;

import exceptions.CarportException;

import java.util.ArrayList;
import java.util.List;

public class CarportCalculator {
    public static final int MIN_WIDTH = 240;
    public static final int MAX_WIDTH = 600;
    public static final int MIN_LENGTH = 240;
    public static final int MAX_LENGTH = 780;
    public static final int STEP = 30;

    // Checks that width and length are within Fog's limits.
    // Throws CarportException with a Danish message if a measurement is not valid.
    public static void validate(int width, int length) throws CarportException {
        if (width < MIN_WIDTH || width > MAX_WIDTH) {
            throw new CarportException("Bredden skal være mellem " + MIN_WIDTH + " og " + MAX_WIDTH + " cm.");
        }
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            throw new CarportException("Længden skal være mellem " + MIN_LENGTH + " og " + MAX_LENGTH + " cm.");
        }
    }

    // Returns all widths the customer can choose, from 240 to 600 in steps of 30 cm
    public static List<Integer> getWidthOptions() {
        List<Integer> widths = new ArrayList<>();
        for (int width = MIN_WIDTH; width <= MAX_WIDTH; width += STEP) {
            widths.add(width);
        }
        return widths;
    }

    // Returns all lengths the customer can choose, from 240 to 780 in steps of 30 cm
    public static List<Integer> getLengthOptions() {
        List<Integer> lengths = new ArrayList<>();
        for (int length = MIN_LENGTH; length <= MAX_LENGTH; length += STEP) {
            lengths.add(length);
        }
        return lengths;
    }

    // Number of posts: 2 rows, max 310 cm between posts
    public static int calculatePosts(int length) {
        int spaces = (int) Math.ceil(length / 310.0);
        int postsPerSide = spaces + 1;
        return postsPerSide * 2;
    }

    // Number of beams (600 cm): 2 sides, more than one if longer than 600 cm
    public static int calculateBeams(int length) {
        int beamsPerSide = (int) Math.ceil(length / 600.0);
        return beamsPerSide * 2;
    }

    // Number of rafters (600 cm): max 60 cm between them
    public static int calculateRafters(int length) {
        int spaces = (int) Math.ceil(length / 60.0);
        int raftersTotal = spaces + 1;
        return raftersTotal;
    }

    // Number of fascia boards (540 cm): front, back and both sides
    public static int calculateFascia(int width, int length) {
        int boardsFrontAndBack = (int) Math.ceil(width / 540.0) * 2;
        int boardsSides = (int) Math.ceil(length / 540.0) * 2;
        return boardsFrontAndBack + boardsSides;
    }

    // Number of roof panels (600 cm): about 100 cm wide, 5 cm overhang at the back
    public static int calculateRoofPanels(int width, int length) {
        int panelsAcross = (int) Math.ceil(width / 100.0);
        int panelsAlong = (int) Math.ceil((length + 5) / 600.0);
        return panelsAcross * panelsAlong;
    }

    // Number of screw packs (200 per pack): 12 screws per m² roof
    public static int calculateScrewPacks(int width, int length) {
        double roofArea = (width / 100.0) * (length / 100.0);
        int screws = (int) Math.ceil(roofArea * 12);
        return (int) Math.ceil(screws / 200.0);
    }
}
