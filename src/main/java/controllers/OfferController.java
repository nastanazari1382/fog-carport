package controllers;

import entities.Order;
import exceptions.DatabaseException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import persistence.OrderMapper;

// The customer's side of US-7: find an offer with order number and email
public class OfferController {

    private static final String NOT_FOUND = "Vi kan ikke finde et tilbud med det ordrenummer og den email.";

    private final ConnectionPool connectionPool;

    public OfferController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    public void addRoutes(Javalin app) {
        app.get("/offer/find", ctx -> showFindOffer(ctx));
        app.post("/offer/find", ctx -> findOffer(ctx));
    }

    // Shows the form where the customer types order number and email
    private void showFindOffer(Context ctx) {
        ctx.render("find-offer.html");
    }

    // Finds the order and shows the offer, if the order number and email match.
    // The same message is shown whether the order does not exist, the email is wrong
    // or the offer is not sent yet, so a stranger cannot guess which order numbers exist.
    private void findOffer(Context ctx) {
        String orderIdText = ctx.formParam("orderId");
        String email = ctx.formParam("email");


        // Guard clause: both fields must be filled in
        if (orderIdText == null || orderIdText.isBlank() || email == null || email.isBlank()) {
            showError(ctx, "Skriv både ordrenummer og email.", orderIdText, email);
            return;
        }

        try {
            int orderId = Integer.parseInt(orderIdText.trim());
            Order order = OrderMapper.getOrderByIdAndEmail(orderId, email.trim(), connectionPool);

            if (order == null || order.getStatus().equals("forespoergsel")) {
                showError(ctx, NOT_FOUND, orderIdText, email);
                return;
            }

            ctx.attribute("order", order);
            ctx.sessionAttribute("offerOrderId", order.getId());
            ctx.render("offer.html");

        } catch (NumberFormatException e) {
            showError(ctx, NOT_FOUND, orderIdText, email);
        } catch (DatabaseException e) {
            showError(ctx, "Noget gik galt. Prøv igen senere.", orderIdText, email);
        }
    }

    // Shows the form again with an error message and what the customer typed
    private void showError(Context ctx, String message, String orderId, String email) {
        ctx.attribute("errorMessage", message);
        ctx.attribute("orderId", orderId);
        ctx.attribute("email", email);
        ctx.render("find-offer.html");
    }
}
