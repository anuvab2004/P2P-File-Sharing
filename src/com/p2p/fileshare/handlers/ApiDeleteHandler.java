package com.p2p.fileshare.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;

public class ApiDeleteHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if (!"DELETE".equalsIgnoreCase(method)) {
            sendResponse(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String fileName = path.substring(path.lastIndexOf('/') + 1);

        if (fileName.isEmpty()) {
            sendResponse(exchange, 400, "{\"success\":false,\"message\":\"File not specified\"}");
            return;
        }

        // Security: prevent directory traversal
        fileName = new File(fileName).getName();
        File file = new File("shared/" + fileName);

        if (!file.exists() || file.isDirectory()) {
            sendResponse(exchange, 404, "{\"success\":false,\"message\":\"File not found\"}");
            return;
        }

        if (file.delete()) {
            sendResponse(exchange, 200, "{\"success\":true,\"message\":\"File deleted successfully\"}");
        } else {
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"Failed to delete file\"}");
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes();
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
}
