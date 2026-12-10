package controllers;

import entities.Carport;
import entities.Customer;
import entities.Order;
import entities.OrderLine;
import exceptions.DatabaseException;
import exceptions.OrderException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import persistence.CustomerMapper;
import persistence.OrderLineMapper;
import persistence.OrderMapper;
import services.OrderLineService;
import services.OrderService;

import java.util.List;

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
        ctx.attribute("carport", carport);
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
        ctx.attribute("carport", carport);

        // A logged in customer is taken from the session, so we do not trust the form
        Customer customer = ctx.sessionAttribute("customer");

        String name = ctx.formParam("name");
        String email = ctx.formParam("email");
        String phone = ctx.formParam("phone");

        ctx.attribute("name", name);
        ctx.attribute("email", email);
        ctx.attribute("phone", phone);
        try {
            // Not logged in: validate the form, then find the customer by email or create her the first time
            if (customer == null) {
                OrderService.validateContact(name, email, phone);
                phone = OrderService.validatePhone(phone);

                customer = CustomerMapper.getCustomerByEmail(email, connectionPool);
                if (customer == null) {
                    Customer newCustomer = new Customer(name, email, phone);
                    int customerId = CustomerMapper.createCustomer(newCustomer, connectionPool);
                    customer = new Customer(customerId, name, email, phone);
                }
            }

            Order order = new Order(carport.getWidth(), carport.getLength(), customer);
            int orderId = OrderMapper.createOrder(order, connectionPool);

            List<OrderLine> orderLines = OrderLineService.createOrderLines(carport.getWidth(), carport.getLength(), connectionPool);
            OrderLineMapper.createOrderLines(orderId, orderLines, connectionPool);
            ctx.sessionAttribute("orderId", orderId);
            ctx.redirect("/receipt");

        } catch (OrderException e) {
            ctx.attribute("errorMessage", e.getMessage());
            ctx.render("request-form.html");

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

}