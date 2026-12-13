package com.lostfound;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/publicLostItems")
public class PublicLostItemsServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>")
            .append("<meta name='viewport' content='width=device-width, initial-scale=1'>")
            .append("<title>Public Lost Items</title><link rel='stylesheet' href='style.css'></head><body>")
            .append("<span class='floaty f1'>🎒</span><span class='floaty f2'>🔑</span>")
            .append("<div class='wrap'><a class='back' href='index.html'>← Home</a>")
            .append("<div class='hero'><div class='bounce'>📋</div><h1>Public Lost Items</h1>")
            .append("<p>Items shared by people who chose to make their reports public.</p></div>");
        try {
            List<Item> items = new ItemDAO().findPublicLostItems();
            if (items.isEmpty()) {
                html.append("<div class='card empty-state'><div class='big-emoji'>🔎</div>")
                    .append("<h2>No public lost items yet</h2><p>When someone chooses to share a lost-item report, it will appear here.</p></div>");
            } else {
                html.append("<div class='public-items'>");
                for (Item i : items) {
                    html.append("<article class='public-item'><h2>").append(Page.esc(i.name)).append("</h2>");
                    if (i.contactName != null && !i.contactName.isBlank()) {
                        html.append("<p class='public-owner'>Posted by: ")
                            .append(Page.esc(i.contactName)).append("</p>");
                    }
                    html.append("<p class='public-meta'>").append(Page.esc(i.category))
                        .append(" · ").append(Page.esc(i.status));
                    if (i.itemDate != null) html.append(" · ").append(Page.esc(i.itemDate.toString()));
                    html.append("</p>");
                    if (i.description != null && !i.description.isBlank())
                        html.append("<p>").append(Page.esc(i.description)).append("</p>");
                    if (i.location != null && !i.location.isBlank())
                        html.append("<p>📍 ").append(Page.esc(i.location)).append("</p>");
                    html.append("</article>");
                }
                html.append("</div>");
            }
        } catch (Exception e) {
            e.printStackTrace();
            html.append("<div class='card empty-state'><h2>Unable to load items</h2>")
                .append("<p>Please try again in a moment.</p></div>");
        }
        html.append("<a class='btn' href='index.html'>Back to home</a></div></body></html>");
        resp.getWriter().println(html);
    }
}
