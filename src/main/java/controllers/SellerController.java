package controllers;

import entities.Order;
import entities.OrderLine;
import entities.Seller;
import exceptions.DatabaseException;
import exceptions.OrderException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import persistence.OrderLineMapper;
import persistence.OrderMapper;
import persistence.SellerMapper;
import services.OrderLineService;
import services.OrderService;
import services.PriceCalculator;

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
        app.post("/seller/requests/{id}/price", ctx -> updatePrice(ctx));
        app.get("/seller/logout", ctx -> logout(ctx));
        app.post("/seller/requests/{id}/offer", ctx -> sendOffer(ctx));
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

    // Shows the list of all requests
    private void showRequests(Context ctx) {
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
    private void checkSeller(Context ctx) {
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

    // Shows one request with the customer, the bill of materials and the prices
    private void showRequest(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            renderRequest(ctx, id);
        } catch (NumberFormatException | DatabaseException e) {
            ctx.redirect("/seller/requests");
        }
    }

    // Saves the seller's sales price and shows the page again
    private void updatePrice(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));

            try {
                double salesPrice = OrderService.parseSalesPrice(ctx.formParam("salesPrice"));
                OrderMapper.updateSalesPrice(id, salesPrice, connectionPool);
                ctx.redirect("/seller/requests/" + id);
            } catch (OrderException e) {
                ctx.attribute("errorMessage", e.getMessage());
                renderRequest(ctx, id);
            }

        } catch (NumberFormatException | DatabaseException e) {
            ctx.redirect("/seller/requests");
        }
    }

    // Gets the order and its bill of materials, calculates the prices and renders the page.
    // If the bill of materials is not saved yet, it is calculated and saved now.
    private void renderRequest(Context ctx, int id) throws DatabaseException {
        Order order = OrderMapper.getOrderById(id, connectionPool);

        List<OrderLine> orderLines = OrderLineMapper.getOrderLines(id, connectionPool);
        if (orderLines.isEmpty()) {
            orderLines = OrderLineService.createOrderLines(order.getWidth(), order.getLength(), connectionPool);
            OrderLineMapper.createOrderLines(id, orderLines, connectionPool);
        }

        double costPrice = PriceCalculator.calculateCostPrice(orderLines);
        double salesPrice;
        if (order.getSalesPrice() != null) {
            salesPrice = order.getSalesPrice();
        } else {
            salesPrice = PriceCalculator.calculateSuggestedSalesPrice(costPrice);
        }
        double margin = PriceCalculator.calculateMargin(costPrice, salesPrice);

        ctx.attribute("order", order);
        ctx.attribute("orderLines", orderLines);
        ctx.attribute("costPrice", costPrice);
        ctx.attribute("salesPrice", salesPrice);
        ctx.attribute("margin", margin);
        ctx.render("seller-request-detail.html");
    }

    // Logs the seller out by removing the whole session
    private void logout(Context ctx) {
        ctx.req().getSession().invalidate();
        ctx.redirect("/");
    }

    // Sends the offer to the customer: the status changes from forespoergsel to tilbud_sendt.
    // If the seller has not saved a sales price, the suggested price is saved first.
    // If the offer is already sent, the seller just goes back to the detail page.
    private void sendOffer(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Order order = OrderMapper.getOrderById(id, connectionPool);

            if (!order.getStatus().equals("forespoergsel")) {
                ctx.redirect("/seller/requests/" + id);
                return;
            }

            if (order.getSalesPrice() == null) {
                List<OrderLine> orderLines = OrderLineMapper.getOrderLines(id, connectionPool);
                double costPrice = PriceCalculator.calculateCostPrice(orderLines);
                double salesPrice = PriceCalculator.calculateSuggestedSalesPrice(costPrice);
                OrderMapper.updateSalesPrice(id, salesPrice, connectionPool);
            }

            OrderMapper.updateOrderStatus(id, "tilbud_sendt", connectionPool);
            ctx.redirect("/seller/requests/" + id);

        } catch (NumberFormatException | DatabaseException e) {
            ctx.redirect("/seller/requests");
        }
    }
}
