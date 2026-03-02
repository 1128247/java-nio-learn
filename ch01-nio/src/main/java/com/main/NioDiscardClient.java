package com.main;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class NioDiscardClient {
  public static void main(String[] args) throws Exception {
    SocketChannel socketChannel = SocketChannel.open(new InetSocketAddress("127.0.0.1", 8080));
    socketChannel.configureBlocking(false);
    while (!socketChannel.finishConnect()){
      System.out.println("尝试连接中.....");
    }
    System.out.println("连接成功.....");
    ByteBuffer byteBuffer = ByteBuffer.allocate(1024);
    byteBuffer.put("HelloWorld".getBytes(StandardCharsets.UTF_8));
    byteBuffer.flip();

    socketChannel.write(byteBuffer);
    Thread.sleep(1000000000);
//    socketChannel.shutdownOutput();
//    socketChannel.close();
  }
}
