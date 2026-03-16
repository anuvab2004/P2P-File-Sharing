package com.p2p.fileshare.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class ClientPageHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        // Serve static files for the client UI
        if (path.equals("/") || path.equals("/client") || path.equals("/client/") || path.equals("/client/index.html")) {
            serveFile(exchange, "web/client.html", "text/html");
        } else if (path.equals("/client/style.css")) {
            serveFile(exchange, "web/client.css", "text/css");
        } else if (path.equals("/client/script.js")) {
            serveFile(exchange, "web/client.js", "application/javascript");
        } else {
            String response = "404 Not Found";
            exchange.sendResponseHeaders(404, response.length());
            exchange.getResponseBody().write(response.getBytes());
            exchange.getResponseBody().close();
        }
    }

    private void serveFile(HttpExchange exchange, String filePath, String contentType)
            throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            String response = "File not found: " + filePath;
            exchange.sendResponseHeaders(404, response.length());
            exchange.getResponseBody().write(response.getBytes());
            exchange.getResponseBody().close();
            return;
        }

        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, file.length());

        Files.copy(file.toPath(), exchange.getResponseBody());
        exchange.getResponseBody().close();
    }
}
