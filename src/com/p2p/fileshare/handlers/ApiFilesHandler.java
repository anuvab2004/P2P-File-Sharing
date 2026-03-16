package com.p2p.fileshare.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;

public class ApiFilesHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        File sharedDir = new File("shared");
        File[] files = sharedDir.listFiles();

        StringBuilder json = new StringBuilder();
        json.append("[");

        boolean first = true;
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    if (!first)
                        json.append(",");
                    json.append("{");
                    json.append("\"name\":\"").append(escapeJson(file.getName())).append("\",");
                    json.append("\"size\":").append(file.length()).append(",");
                    json.append("\"sizeFormatted\":\"").append(formatFileSize(file.length())).append("\"");
                    json.append("}");
                    first = false;
                }
            }
        }

        json.append("]");

        byte[] bytes = json.toString().getBytes();
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("/", "\\/")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024)
            return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.1f %sB", (double) bytes / Math.pow(1024, exp), pre);
    }
}