package com.lostfound;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.util.regex.Pattern;

@WebServlet("/reportLost")
public class ReportLostServlet extends HttpServlet {
    private static final Pattern EMAIL =
        Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html");
        String email = req.getParameter("email");

        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
            resp.getWriter().println("<p>Please enter a valid email address. <a href='lost.html'>Back</a></p>");
            return;
        }

        try {
            Item i = new Item();
            i.type         = "LOST";
            i.name         = req.getParameter("name").trim();
            i.category     = req.getParameter("category");
            i.description  = req.getParameter("description");
            i.location     = req.getParameter("location");
            i.itemDate     = Date.valueOf(req.getParameter("date"));
            i.contactName  = req.getParameter("ownerName");
            i.contactEmail = email.trim();
            i.contactPhone = req.getParameter("phone");
            i.status       = "Lost";

            long id = new ItemDAO().save(i);

            try {
                EmailService.send(i.contactEmail, "Lost item complaint registered (#" + id + ")",
                    "Hello " + i.contactName + ",\n\nYour complaint for \"" + i.name
                    + "\" has been registered. We will email you as soon as a matching item is found.\n\n"
                    + "Complaint ID: " + id + "\n\nLost and Found Team");
            } catch (Exception mailEx) {
                mailEx.printStackTrace();   // complaint is saved even if the mail fails
            }

            resp.getWriter().println("<p>Complaint registered. ID: " + id
                + ". A confirmation was sent to " + i.contactEmail + ".</p>");
        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().println("<p>Something went wrong. Please try again.</p>");
        }
    }
}