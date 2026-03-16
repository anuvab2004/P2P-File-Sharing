package com.p2p.fileshare.network;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;
import java.util.Enumeration;

public class NetworkUtils {
    
    public static String getLocalIpAddress() {
        try {
            Enumeration<NetworkInterface> nets = NetworkInterface.getNetworkInterfaces();
            for (NetworkInterface netInt : Collections.list(nets)) {
                if (netInt.isLoopback() || !netInt.isUp()) continue;
                
                Enumeration<InetAddress> addresses = netInt.getInetAddresses();
                for (InetAddress addr : Collections.list(addresses)) {
                    String ip = addr.getHostAddress();
                    // Get IPv4 addresses only
                    if (ip.contains(".") && !ip.startsWith("127.")) {
                        return ip;
                    }
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static boolean isWifiConnected() {
        return getLocalIpAddress() != null;
    }
}