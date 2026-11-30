package controllers;

import entities.Carport;
import entities.Order;
import exceptions.DatabaseException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import persistence.OrderMapper;

public class OrderController {

    private final ConnectionPool connectionPool;

    public OrderController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    public void addRoutes(Javalin app) {
        app.get("/request-form", ctx -> showRequestForm(ctx));
        app.post("/request-form", ctx -> sendRequest(ctx));
        app.get("/receipt", ctx -> showReceipt(ctx));
    }

    // Shows the form for name, email and phone.
    // If the customer has not chosen measurements yet, they are sent back to the carport form.
    private void showRequestForm(Context ctx) {
        Carport carport = ctx.sessionAttribute("carport");
        if (carport == null) {
            ctx.redirect("/carport");
            return;
        }
        ctx.render("request-form.html");
    }

    // Reads the contact details, checks that they are filled in and saves the request.
    // If something is missing, the form is shown again with an error message.
    private void sendRequest(Context ctx) {
        Carport carport = ctx.sessionAttribute("carport");
        if (carport == null) {
            ctx.redirect("/carport");
            return;
        }

        String name = ctx.formParam("name");
        String email = ctx.formParam("email");
        String phone = ctx.formParam("phone");

        ctx.attribute("name", name);
        ctx.attribute("email", email);
        ctx.attribute("phone", phone);

        if (isEmpty(name) || isEmpty(email) || isEmpty(phone)) {
            ctx.attribute("errorMessage", "Udfyld venligst navn, email og telefon.");
            ctx.render("request-form.html");
            return;
        }

        // Checkes if the phone nummer is valid. And removes spaces, so "12 34 56 78" is also accepted
        phone = phone.replace(" ", "");

        if (!phone.matches("[0-9]{8}")) {
            ctx.attribute("errorMessage", "Telefonnummeret skal være 8 cifre.");
            ctx.render("request-form.html");
            return;
        }


        try {
            Order order = new Order(carport.getWidth(), carport.getLength(), name, email, phone);
            int orderId = OrderMapper.createOrder(order, connectionPool);
            ctx.sessionAttribute("orderId", orderId);
            ctx.redirect("/receipt");

        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", "Noget gik galt. Prøv igen senere.");
            ctx.render("request-form.html");
        }
    }
    // Shows the receipt with the order number
    private void showReceipt(Context ctx) {
        Integer orderId = ctx.sessionAttribute("orderId");
        if (orderId == null) {
            ctx.redirect("/");
            return;
        }
        ctx.attribute("orderId", orderId);
        ctx.render("receipt.html");
    }

    private boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }
}