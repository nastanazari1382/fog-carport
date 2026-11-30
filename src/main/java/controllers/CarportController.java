package controllers;

import entities.Carport;
import exceptions.CarportException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import services.CarportCalculator;

// Handles the pages where the customer chooses the carport measurements
public class CarportController {

    private final ConnectionPool connectionPool;

    public CarportController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    // Registers the routes for choosing measurements and seeing the overview
    public void addRoutes(Javalin app) {
        app.get("/carport", ctx -> showForm(ctx));
        app.post("/carport", ctx -> chooseMeasurements(ctx));
        app.get("/carport/overview", ctx -> showOverview(ctx));
    }

    // Shows the form with the widths and lengths the customer can choose from
    private void showForm(Context ctx) {
        ctx.attribute("widths", CarportCalculator.getWidthOptions());
        ctx.attribute("lengths", CarportCalculator.getLengthOptions());

        ctx.render("carport-form.html");
    }

    // Reads the chosen measurements, validates them and saves the carport in the session.
    // If the measurements are not valid, the form is shown again with an error message.
    private void chooseMeasurements(Context ctx) {
        try {
            int width = Integer.parseInt(ctx.formParam("width"));
            int length = Integer.parseInt(ctx.formParam("length"));

            CarportCalculator.validate(width, length);

            Carport carport = new Carport(width, length);
            // The session keeps the carport, so the next pages can use it
            ctx.sessionAttribute("carport", carport);
            // Redirect after POST, so refreshing the page does not send the form again
            ctx.redirect("/carport/overview");

        } catch (CarportException e) {
            ctx.attribute("errorMessage", e.getMessage());
            showForm(ctx);
        }
    }

    // Shows an overview of the measurements the customer has chosen
    private void showOverview(Context ctx) {
        Carport carport = ctx.sessionAttribute("carport");
        ctx.attribute("carport", carport);

        // If the customer has not chosen measurements yet, send them back to the form
        if (carport == null) {
            ctx.redirect("/carport");
            return;
        }

        ctx.render("carport-overview.html");
    }

}