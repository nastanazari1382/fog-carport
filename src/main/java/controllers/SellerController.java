package controllers;

import entities.Order;
import io.javalin.Javalin;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import entities.Seller;
import exceptions.DatabaseException;
import persistence.OrderMapper;
import persistence.SellerMapper;

import java.util.List;

public class SellerController {

    private final ConnectionPool connectionPool;

    public SellerController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    public void addRoutes(Javalin app) {
        app.get("/seller/login", ctx -> showLogin(ctx));
        app.post("/seller/login", ctx -> login(ctx));
        app.get("/seller/requests", ctx -> showRequests(ctx));
        app.before("/seller/*", ctx -> checkSeller(ctx));
        app.get("/seller/requests/{id}", ctx -> showRequest(ctx));
        app.get("/seller/logout", ctx -> logout(ctx));

    }

    // Shows the login page for sellers
    private void showLogin(Context ctx) {
        ctx.render("seller-login.html");
    }

    // Checks email and password. If they match, the seller is saved in the session.
    private void login(Context ctx) {
        String email = ctx.formParam("email");
        String password = ctx.formParam("password");

        try {
            Seller seller = SellerMapper.login(email, password, connectionPool);

            if (seller == null) {
                ctx.attribute("errorMessage", "Forkert email eller kodeord.");
                ctx.attribute("email", email);
                ctx.render("seller-login.html");
                return;
            }

            ctx.sessionAttribute("seller", seller);
            ctx.redirect("/seller/requests");

        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", "Noget gik galt. Prøv igen senere.");
            ctx.render("seller-login.html");
        }
    }

    private void showRequests(Context ctx)  {
        try {
            List<Order> orders = OrderMapper.getAllOrders(connectionPool);

                    ctx.attribute("orders", orders);

            ctx.render("seller-requests.html");

        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", "Forespørgslerne kunne ikke hentes. Prøv igen senere.");
            ctx.render("seller-requests.html");
        }
    }

    // Runs before every page under /seller. Only logged-in sellers can continue.
    private void checkSeller(Context ctx){
        // The login page must be open for everyone
        if (ctx.path().equals("/seller/login")) {
            return;
        }

        Seller seller = ctx.sessionAttribute("seller");

        if (seller == null) {
            ctx.redirect("/seller/login");
            ctx.skipRemainingHandlers();
        }
    }

    // Shows one request with the customer's details and the measurements
    private void showRequest(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Order order = OrderMapper.getOrderById(id, connectionPool);

                    ctx.attribute("order", order);
                    ctx.render("seller-request-detail.html");

        } catch (NumberFormatException | DatabaseException e) {
            ctx.redirect("/seller/requests");
        }
    }

    // Logs the seller out by removing the whole session
    private void logout(Context ctx) {
        ctx.req().getSession().invalidate();
        ctx.redirect("/");
    }
}