package com.lostfound;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class EmailService {
    private static final String API_KEY = System.getenv("BREVO_API_KEY");
    private static final String FROM    = System.getenv("MAIL_FROM");  // sender verified in Brevo

    public static void send(String to, String subject, String body) throws Exception {
        String json = "{\"sender\":{\"name\":\"Lost and Found\",\"email\":\"" + esc(FROM) + "\"},"
                    + "\"to\":[{\"email\":\"" + esc(to) + "\"}],"
                    + "\"subject\":\"" + esc(subject) + "\","
                    + "\"textContent\":\"" + esc(body) + "\"}";

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://api.brevo.com/v3/smtp/email"))
                .header("api-key", API_KEY)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> res = HttpClient.newHttpClient()
                .send(req, HttpResponse.BodyHandlers.ofString());

        if (res.statusCode() >= 300) {
            throw new RuntimeException("Email failed: " + res.statusCode() + " " + res.body());
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\r", "").replace("\n", "\\n").replace("\t", "\\t");
    }
}