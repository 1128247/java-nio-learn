package com.main;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class EchoClient {
  public static void main(String[] args) {
    String host = "127.0.0.1";
    int port = 8080;

    try (Socket socket = new Socket(host, port);
         // 用于向服务器发送数据
         PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
         // 用于读取服务器返回的数据
         BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

      System.out.println("成功连接到 Echo Server！输入消息并回车（输入 'quit' 退出）：");
      Scanner scanner = new Scanner(System.in);

      while (true) {
        System.out.print("> ");
        String userInput = scanner.nextLine();

        if ("quit".equalsIgnoreCase(userInput)) {
          break;
        }

        // 1. 发送给服务器
        out.println(userInput);

        // 2. 读取服务器的响应
        String response = in.readLine();
        System.out.println("服务器返回: " + response);
      }

    } catch (Exception e) {
      System.err.println("客户端异常: " + e.getMessage());
      e.printStackTrace();
    }
  }
}
