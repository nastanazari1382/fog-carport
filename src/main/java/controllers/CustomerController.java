package controllers;

import entities.Customer;
import entities.Order;
import exceptions.DatabaseException;
import exceptions.OrderException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import persistence.CustomerMapper;
import persistence.OrderMapper;
import services.CustomerService;

// The customer's login: choose a password when paying, log in and log out (US-3)
public class CustomerController {

    private final ConnectionPool connectionPool;

    public CustomerController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    public void addRoutes(Javalin app) {
        app.get("/customer/register", ctx -> showRegister(ctx));
        app.post("/customer/register", ctx -> register(ctx));
        app.get("/customer/login", ctx -> showLogin(ctx));
        app.post("/customer/login", ctx -> login(ctx));
        app.get("/customer/logout", ctx -> logout(ctx));
    }

    // Shows the page where the customer chooses a password, with the email from the order
    private void showRegister(Context ctx) {
        Integer orderId = ctx.sessionAttribute("offerOrderId");
        if (orderId == null) {
            ctx.redirect("/offer/find");
            return;
        }

        try {
            Order order = OrderMapper.getOrderById(orderId, connectionPool);
            ctx.attribute("orderId", orderId);
            ctx.attribute("email", order.getCustomer().getEmail());
            ctx.render("register.html");

        } catch (DatabaseException e) {
            ctx.redirect("/offer/find");
        }
    }

    // Saves the password and logs the customer in.
    // If the customer already has a password, the login page is shown instead.
    private void register(Context ctx) {
        Integer orderId = ctx.sessionAttribute("offerOrderId");
        if (orderId == null) {
            ctx.redirect("/offer/find");
            return;
        }

        String password = ctx.formParam("password");
        String passwordRepeat = ctx.formParam("passwordRepeat");

        try {
            Order order = OrderMapper.getOrderById(orderId, connectionPool);
            Customer customer = order.getCustomer();
            ctx.attribute("orderId", orderId);
            ctx.attribute("email", customer.getEmail());

            try {
                CustomerService.validatePassword(password, passwordRepeat);
            } catch (OrderException e) {
                ctx.attribute("errorMessage", e.getMessage());
                ctx.render("register.html");
                return;
            }

            boolean saved = CustomerMapper.setPassword(customer.getId(), password, connectionPool);
            if (!saved) {
                ctx.attribute("errorMessage", "Du har allerede et kodeord. Log ind i stedet.");
                ctx.render("login.html");
                return;
            }

            ctx.sessionAttribute("customer", customer);
            redirectAfterLogin(ctx);

        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", "Noget gik galt. Prøv igen senere.");
            ctx.render("register.html");
        }
    }

    // Shows the login page. The email is filled in if the customer came from an offer
    private void showLogin(Context ctx) {
        Integer orderId = ctx.sessionAttribute("offerOrderId");

        if (orderId != null) {
            try {
                Order order = OrderMapper.getOrderById(orderId, connectionPool);
                ctx.attribute("orderId", orderId);
                ctx.attribute("email", order.getCustomer().getEmail());
            } catch (DatabaseException e) {
                // The page still works without the email filled in
            }
        }
        ctx.render("login.html");
    }

    // Checks email and password. If they match, the customer is saved in the session
    private void login(Context ctx) {
        String email = ctx.formParam("email");
        String password = ctx.formParam("password");
        ctx.attribute("email", email);
        ctx.attribute("orderId", ctx.sessionAttribute("offerOrderId"));

        try {
            Customer customer = CustomerMapper.login(email, password, connectionPool);

            if (customer == null) {
                ctx.attribute("errorMessage", "Forkert email eller kodeord.");
                ctx.render("login.html");
                return;
            }

            ctx.sessionAttribute("customer", customer);
            redirectAfterLogin(ctx);

        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", "Noget gik galt. Prøv igen senere.");
            ctx.render("login.html");
        }
    }

    // Logs the customer out by removing the whole session
    private void logout(Context ctx) {
        ctx.req().getSession().invalidate();
        ctx.redirect("/");
    }

    //  if the customer came from an offer, go on to the payment. else go to the front page
    private void redirectAfterLogin(Context ctx) {
        Integer orderId = ctx.sessionAttribute("offerOrderId");

        if (orderId != null) {
            ctx.redirect("/orders/" + orderId + "/payment");
        } else {
            ctx.redirect("/");
        }
    }
}
