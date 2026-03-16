package com.p2p.fileshare.handlers;

import com.p2p.fileshare.server.FileServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;

public class ApiStopHandler implements HttpHandler {
    private FileServer fileServer;

    public ApiStopHandler(FileServer fileServer) {
        this.fileServer = fileServer;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String json = "{\"success\":true,\"message\":\"Server stopping...\"}";
        byte[] bytes = json.getBytes();
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();

        // Stop the server in a separate thread so the response can be sent first
        new Thread(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
            }
            fileServer.stop();
            System.exit(0);
        }).start();
    }
}