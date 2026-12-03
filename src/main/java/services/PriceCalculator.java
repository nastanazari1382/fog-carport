package services;

import entities.OrderLine;
import exceptions.OrderException;

import java.util.List;

public class PriceCalculator {
    // Fog's suggested margin: 30 % of the sales price is profit (our own assumption)
    public static final double SUGGESTED_MARGIN = 0.30;

    // Adds up quantity × unit price for every line in the bill of materials
    public static double calculateCostPrice(List<OrderLine> orderLines) {
        double costPrice = 0;
        for (OrderLine orderLine : orderLines) {
            costPrice += orderLine.getTotalPrice();
        }
        return costPrice;
    }

    // Finds the sales price that gives the suggested margin, rounded to whole kroner
    public static double calculateSuggestedSalesPrice(double costPrice) {
        return Math.round(costPrice / (1 - SUGGESTED_MARGIN));
    }

    // Margin in percent: how much of the sales price Fog keeps, rounded to one decimal
    public static double calculateMargin(double costPrice, double salesPrice) {
        if (salesPrice <= 0) {
            throw new OrderException("Salgsprisen skal være over 0 kr.");
        }
        double margin = (salesPrice - costPrice) * 100 / salesPrice;
        return Math.round(margin * 10) / 10.0;
    }
}