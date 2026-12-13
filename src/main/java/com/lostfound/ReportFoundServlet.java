package com.lostfound;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.util.List;

@WebServlet("/reportFound")
public class ReportFoundServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        try {
            Item f = new Item();
            f.type         = "FOUND";
            f.name         = req.getParameter("name").trim();
            f.category     = req.getParameter("category");
            f.description  = req.getParameter("description");
            f.location     = req.getParameter("location");
            f.itemDate     = Date.valueOf(req.getParameter("date"));
            f.contactName  = req.getParameter("finderName");
            f.contactEmail = req.getParameter("email");
            f.contactPhone = req.getParameter("phone");
            f.status       = "Found";

            ItemDAO dao = new ItemDAO();
            dao.save(f);

            List<Item> matches = dao.findMatchingLost(f);
            int notified = 0;

            for (Item lost : matches) {
                String body =
                    "Hello " + lost.contactName + ",\n\n"
                  + "Good news! An item matching your lost complaint \"" + lost.name + "\" has been found.\n\n"
                  + "Finder details\n"
                  + "--------------\n"
                  + "Name     : " + f.contactName + "\n"
                  + "Phone    : " + f.contactPhone + "\n"
                  + "Email    : " + f.contactEmail + "\n"
                  + "Item     : " + f.name + " (" + f.category + ")\n"
                  + "Found at : " + f.location + " on " + f.itemDate + "\n"
                  + "Notes    : " + f.description + "\n\n"
                  + "Please contact the finder to collect your item and carry an ID or proof of ownership.\n\n"
                  + "Lost and Found Team";
                try {
                    EmailService.send(lost.contactEmail,
                        "Your lost item may have been found: " + lost.name, body);
                    dao.updateStatus(lost.id, "Found");
                    notified++;
                } catch (Exception mailEx) {
                    mailEx.printStackTrace();
                }
            }

            String msg = notified > 0
            ? "We emailed <b>" + notified + "</b> owner(s) your contact details. Thank you for being awesome!"
            : "We saved your report. If an owner reports a matching item, we'll help them find you. Thank you!";
            resp.getWriter().println(Page.wrap("🎉", "Thank you, hero!", msg, "index.html", "Back to home"));
        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().println(Page.wrap("😵", "Something went wrong",
            "Please try again in a moment.", "found.html", "← Try again"));
        }
    }
}
