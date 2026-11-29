package controllers;

import entities.Carport;
import exceptions.CarportException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import services.CarportCalculator;

public class CarportController {

    private final ConnectionPool connectionPool;

    public CarportController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }


    public void addRoutes(Javalin app) {
        app.get("/carport", ctx -> showForm(ctx));
        app.post("/carport", ctx -> chooseMeasurements(ctx));
    }

    private void showForm(Context ctx) {
        ctx.attribute("widths", CarportCalculator.getWidthOptions());
        ctx.attribute("lengths", CarportCalculator.getLengthOptions());

        ctx.render("carport-form.html");

    }

    private void chooseMeasurements(Context ctx) {
        try {
            int width = Integer.parseInt(ctx.formParam("width"));
            int length = Integer.parseInt(ctx.formParam("length"));

            CarportCalculator.validate(width, length);

            Carport carport = new Carport(width, length);
            ctx.sessionAttribute("carport", carport);
            ctx.redirect("/");

        } catch (CarportException e) {
            ctx.attribute("errorMessage", e.getMessage());
            showForm(ctx);
        }
    }

}