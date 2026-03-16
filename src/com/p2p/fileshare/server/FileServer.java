package com.p2p.fileshare.server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.p2p.fileshare.handlers.*;

import java.io.*;
import java.net.InetSocketAddress;

public class FileServer {
    private HttpServer server;
    private int port;
    private boolean running;

    public FileServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);

        // API endpoints
        server.createContext("/api/start", new ApiStartHandler(this));
        server.createContext("/api/stop", new ApiStopHandler(this));
        server.createContext("/api/files", new ApiFilesHandler());
        server.createContext("/api/upload", new ApiUploadHandler());
        server.createContext("/api/delete", new ApiDeleteHandler());

        // Web UI
        server.createContext("/admin", new AdminPageHandler());

        // File download
        server.createContext("/download", new DownloadHandler());

        // Client UI (mobile view)
        server.createContext("/", new ClientPageHandler());
        server.createContext("/client", new ClientPageHandler());

        server.setExecutor(null);
        server.start();
        running = true;

        System.out.println("Server started on port " + port);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            running = false;
            System.out.println("Server stopped");
        }
    }

    public boolean isRunning() {
        return running;
    }

    static class DownloadHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            String fileName = null;

            if (query != null && query.startsWith("file=")) {
                fileName = query.substring(5);
            }

            if (fileName == null || fileName.isEmpty()) {
                String response = "No file specified";
                exchange.sendResponseHeaders(400, response.length());
                exchange.getResponseBody().write(response.getBytes());
                exchange.getResponseBody().close();
                return;
            }

            // Security: prevent directory traversal
            fileName = new File(fileName).getName();
            File file = new File("shared/" + fileName);

            if (!file.exists() || file.isDirectory()) {
                String response = "File not found";
                exchange.sendResponseHeaders(404, response.length());
                exchange.getResponseBody().write(response.getBytes());
                exchange.getResponseBody().close();
                return;
            }

            // Set headers for download
            exchange.getResponseHeaders().set("Content-Type", "application/octet-stream");
            exchange.getResponseHeaders().set("Content-Disposition",
                    "attachment; filename=\"" + fileName + "\"");
            exchange.getResponseHeaders().set("Content-Length", String.valueOf(file.length()));

            exchange.sendResponseHeaders(200, file.length());

            // Stream file
            try (FileInputStream fis = new FileInputStream(file);
                    OutputStream os = exchange.getResponseBody()) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, count);
                }
            }
        }
    }

    static class RootRedirectHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Location", "/admin");
            exchange.sendResponseHeaders(302, -1);
        }
    }
}
