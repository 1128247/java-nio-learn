package com.main;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class NIOSendServer {
  public static void main(String[] args) throws Exception {
    ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
    serverSocketChannel.bind(new InetSocketAddress(8080));
    SocketChannel socketChannel = serverSocketChannel.accept();
    socketChannel.configureBlocking(false);

    ByteBuffer byteBuffer = ByteBuffer.allocate(1024 * 8);
    while (true){
      int len = socketChannel.read(byteBuffer);
      if(len > 0){
        byteBuffer.flip();
        System.out.println("内容：" + StandardCharsets.UTF_8.decode(byteBuffer));
        byteBuffer.clear();
      } else if (len == -1) {
        System.out.println("服务器断开连接");
        break;
      }
    }
  }
}
