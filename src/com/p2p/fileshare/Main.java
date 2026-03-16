package com.p2p.fileshare;

import com.p2p.fileshare.server.FileServer;
import java.io.File;

public class Main {
    private static FileServer fileServer;
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("📁 P2P File Share - Web UI Edition");
        System.out.println("========================================\n");
        
        // Create shared directory if it doesn't exist
        File sharedDir = new File("shared");
        if (!sharedDir.exists()) {
            sharedDir.mkdirs();
            System.out.println("📂 Created shared folder: " + sharedDir.getAbsolutePath());
        }
        
        // Start the server
        try {
            int port = 8080;
            fileServer = new FileServer(port);
            fileServer.start();
            
            System.out.println("\n✅ Server started successfully!");
            System.out.println("\n🌐 Open this URL in your browser:");
            System.out.println("   http://localhost:" + port + "/admin");
            System.out.println("\n📱 On your phone, use the IP address shown in the web UI");
            System.out.println("\n⚠️  Press Ctrl+C to stop the server\n");
            
            // Keep the application running
            Thread.currentThread().join();
            
        } catch (Exception e) {
            System.err.println("❌ Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}