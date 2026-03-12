package org.quen.qnlevel.network;

import org.bukkit.plugin.Plugin;
import org.quen.qnlevel.network.accept.VerifyAccept;
import org.quen.qnlevel.network.packet.VerifyPacket;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * 授权验证客户端类
 * 用于与授权服务器建立连接并进行验证
 */
public class Client {

    private static Socket socket;            // 客户端Socket对象
    private static BufferedReader bufferedReader; // 用于读取服务器响应的输入流
    private static PrintWriter printWriter;      // 用于向服务器发送数据的输出流

    public static boolean authorization(Plugin plugin, String ip, int port, String user, String authorization) {
        try {
            socket = new Socket(ip, port);
            printWriter = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            printWriter.println("authorization " + Json.toJson(new VerifyPacket(user, plugin.getName(), authorization, MachineCodeGenerator.generateCode())));

            // 接受
            bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            String reception = bufferedReader.readLine();

            // 连接失败
            if (reception == null) {
                return false;
            }

            // 抛出
            if (reception.equals("neuQyM")) {
                return false;
            }

            // 授权通过，执行回调函数
            if (Json.fromJson(reception, VerifyAccept.class).getVerify()) {
                closeConnection();
                return Json.fromJson(reception, VerifyAccept.class).getVerify();
            }
        } catch (IOException e) {
            // 处理连接或通信过程中出现的异常
            System.err.println("连接服务器时出错: " + e.getMessage());
        } finally {
            // 无论成功与否，最终都关闭连接
            closeConnection();
        }
        return false;
    }

    /**
     * 关闭网络连接和相关资源
     */
    public static void closeConnection() {
        try {
            // 关闭输入流
            if (bufferedReader != null) {
                bufferedReader.close();
            }
            // 关闭输出流
            if (printWriter != null) {
                printWriter.close();
            }
            // 关闭Socket连接
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            // 处理关闭连接时出现的异常
            System.err.println("关闭连接时出错: " + e.getMessage());
        }
    }
}