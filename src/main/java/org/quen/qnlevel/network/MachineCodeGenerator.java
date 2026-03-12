package org.quen.qnlevel.network;

import java.net.NetworkInterface;
import java.util.*;
import java.security.MessageDigest;

public final class MachineCodeGenerator {

    // 缓存机器码，确保一次运行中多次调用返回相同值
    private static String cachedCode = null;

    public static String generateCode() {
        // 如果有缓存，直接返回
        if (cachedCode != null) {
            return cachedCode;
        }

        StringBuilder sb = new StringBuilder();
        try {
            // 获取所有网络接口
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

            // 用于存储有效的MAC地址
            List<String> validMacs = new ArrayList<>();

            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                byte[] macBytes = ni.getHardwareAddress();

                // 只选择物理网卡（排除虚拟、回环等）
                if (macBytes != null && macBytes.length == 6 && !ni.isVirtual() && !ni.isLoopback()) {
                    // 将MAC字节转换为十六进制字符串
                    StringBuilder macStr = new StringBuilder();
                    for (byte b : macBytes) {
                        macStr.append(String.format("%02X", b));
                    }
                    validMacs.add(macStr.toString());
                }
            }

            // 对MAC地址排序，确保顺序固定
            Collections.sort(validMacs);

            String result;
            if (!validMacs.isEmpty()) {
                // 使用所有物理网卡的MAC地址组合
                String combinedMacs = String.join("", validMacs);

                // 加上计算机名增加唯一性
                String computerName = System.getenv("COMPUTERNAME");
                if (computerName == null) {
                    computerName = System.getProperty("user.name");
                }

                // 组合最终字符串
                String finalString = combinedMacs + "|" + computerName;

                // 生成固定长度的哈希值（32位）
                MessageDigest md = MessageDigest.getInstance("MD5");
                byte[] hash = md.digest(finalString.getBytes("UTF-8"));

                // 转换为十六进制字符串
                for (byte b : hash) {
                    sb.append(String.format("%02X", b));
                }
                result = sb.toString();
            } else {
                // 如果没有找到物理网卡，使用系统属性组合
                String fallback = System.getProperty("os.name") +
                        System.getProperty("os.arch") +
                        System.getProperty("user.name") +
                        System.getenv("COMPUTERNAME");

                MessageDigest md = MessageDigest.getInstance("MD5");
                byte[] hash = md.digest(fallback.getBytes("UTF-8"));

                for (byte b : hash) {
                    sb.append(String.format("%02X", b));
                }
                result = sb.toString();
            }

            // 缓存结果
            cachedCode = result;
            return result;

        } catch (Exception e) {
            System.out.println("生成机器代码错误: " + e.getMessage());

            // 极简应急方案：返回UUID
            String emergencyId = UUID.randomUUID().toString().replace("-", "").toUpperCase();
            cachedCode = emergencyId;
            return emergencyId;
        }
    }
}