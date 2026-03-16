package com.p2p.fileshare.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.net.URLDecoder;

public class ApiUploadHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String encodedFileName = exchange.getRequestHeaders().getFirst("X-File-Name");
        if (encodedFileName == null || encodedFileName.trim().isEmpty()) {
            sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Missing X-File-Name header\"}");
            return;
        }

        try {
            // Decode and sanitize filename
            String fileName = URLDecoder.decode(encodedFileName, "UTF-8");
            fileName = new File(fileName).getName(); // Prevent directory traversal

            File sharedDir = new File("shared");
            if (!sharedDir.exists())
                sharedDir.mkdirs();

            File targetFile = new File(sharedDir, fileName);

            InputStream is = exchange.getRequestBody();
            try (OutputStream os = new FileOutputStream(targetFile)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = is.read(buffer)) != -1) {
                    os.write(buffer, 0, count);
                }
            }

            sendResponse(exchange, 200,
                    "{\"success\":true,\"message\":\"File " + escapeJson(fileName) + " uploaded successfully\"}");
        } catch (Exception e) {
            sendResponse(exchange, 500, "{\"success\":false,\"message\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    private void sendResponse(HttpExchange exchange, int status, String response) throws IOException {
        byte[] bytes = response.getBytes("UTF-8");
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private String escapeJson(String s) {
        if (s == null)
            return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}