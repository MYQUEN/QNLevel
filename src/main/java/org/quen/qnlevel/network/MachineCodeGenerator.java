package org.quen.qnlevel.network;

import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

public final class MachineCodeGenerator {
    public static String generateCode() {
        StringBuilder sb = new StringBuilder();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.getHardwareAddress() != null) {
                    for (byte b : ni.getHardwareAddress()) {
                        sb.append(b);
                    }
                }
            }
        } catch (SocketException e) {
            System.out.println("生成机器代码错误: " + e.getMessage());
            return null;
        }
        return sb.toString();
    }
}
