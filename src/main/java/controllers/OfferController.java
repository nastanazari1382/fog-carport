package controllers;

import entities.Customer;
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
        app.post("/orders/{id}/reject", ctx -> rejectOffer(ctx));
        app.post("/orders/{id}/pay", ctx -> payOffer(ctx));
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

    // Rejects the offer, if the order number and email match and the offer is sent
    private void rejectOffer(Context ctx){
        String email = ctx.formParam("email");

        try {
            int orderId = Integer.parseInt(ctx.pathParam("id"));

            Order order = OrderMapper.getOrderByIdAndEmail(orderId, email, connectionPool);

            if (order == null || !order.getStatus().equals("tilbud_sendt")) {
                showError(ctx, NOT_FOUND, ctx.pathParam("id"), email);
                return;
            }

            OrderMapper.updateOrderStatus(orderId, "afvist", connectionPool);

            order = OrderMapper.getOrderByIdAndEmail(orderId, email, connectionPool);

            ctx.attribute("order", order);
            ctx.render("offer.html");

        } catch (NumberFormatException e) {
            showError(ctx, NOT_FOUND, ctx.pathParam("id"), email);
        } catch (DatabaseException e) {
            showError(ctx, "Noget gik galt. Prøv igen senere.", ctx.pathParam("id"), email);
        }
    }

    private void payOffer(Context ctx){
        String email = ctx.formParam("email");

        try {
            int orderId = Integer.parseInt(ctx.pathParam("id"));

            Order order = OrderMapper.getOrderByIdAndEmail(orderId, email, connectionPool);

            if (order == null || !order.getStatus().equals("tilbud_sendt")) {
                showError(ctx, NOT_FOUND, ctx.pathParam("id"), email);
                return;
            }

            Customer customer = ctx.sessionAttribute("customer");

            if (customer == null){
                ctx.redirect("/customer/register");
            } else {
                ctx.redirect("/orders/" + orderId + "/payment");
            }

        } catch (NumberFormatException e) {
            showError(ctx, NOT_FOUND, ctx.pathParam("id"), email);
        } catch (DatabaseException e) {
            showError(ctx, "Noget gik galt. Prøv igen senere.", ctx.pathParam("id"), email);
        }
    }
}
