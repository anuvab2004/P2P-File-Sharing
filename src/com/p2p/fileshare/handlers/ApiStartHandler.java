package com.p2p.fileshare.handlers;

import com.p2p.fileshare.server.FileServer;
import com.p2p.fileshare.network.NetworkUtils;
import com.p2p.fileshare.qr.QRGenerator;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Base64;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

public class ApiStartHandler implements HttpHandler {
    private FileServer fileServer;

    public ApiStartHandler(FileServer fileServer) {
        this.fileServer = fileServer;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String ip = NetworkUtils.getLocalIpAddress();
            String url = "http://" + ip + ":8080";

            // Generate QR code as Base64
            BufferedImage qrImage = QRGenerator.generateQRCode(url, 300, 300);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(qrImage, "png", baos);
            String qrBase64 = Base64.getEncoder().encodeToString(baos.toByteArray());

            // Create JSON response
            String json = String.format(
                    "{\"success\":true,\"url\":\"%s\",\"qrDataUrl\":\"data:image/png;base64,%s\"}",
                    url, qrBase64);

            byte[] bytes = json.getBytes();
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        } catch (Exception e) {
            String response = "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}";
            byte[] bytes = response.getBytes();
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(500, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
        }
    }
}