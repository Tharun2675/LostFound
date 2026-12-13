package com.lostfound;

public class Page {

    public static String wrap(String emoji, String title, String message,
                              String backHref, String backText) {
        return "<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>"
             + "<meta name='viewport' content='width=device-width, initial-scale=1'>"
             + "<title>" + title + "</title>"
             + "<link rel='stylesheet' href='style.css'></head><body>"
             + "<div class='wrap'><div class='card result'>"
             + "<div class='big-emoji'>" + emoji + "</div>"
             + "<h1>" + title + "</h1><p>" + message + "</p>"
             + "<a class='btn' href='" + backHref + "'>" + backText + "</a>"
             + "</div></div></body></html>";
    }

    /** Escapes user-supplied text before putting it in HTML. */
    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
