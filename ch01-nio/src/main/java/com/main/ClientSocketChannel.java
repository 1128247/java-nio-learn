package com.main;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class ClientSocketChannel {
  public static void main(String[] args) throws Exception {
    SocketChannel socketChannel = SocketChannel.open();
    socketChannel.configureBlocking(false);
    socketChannel.connect(new InetSocketAddress("127.0.0.1", 8080));
    while (!socketChannel.finishConnect()){
      System.out.println("正在努力连接中...");
    }
    System.out.println("服务器连接成功");
    //默认是写操作
    ByteBuffer buffer = ByteBuffer.allocate(1024);
    buffer.put("Client Message".getBytes(StandardCharsets.UTF_8));
    //切换读操作向服务端写入的时候也要读
    buffer.flip();
    socketChannel.write(buffer);
    socketChannel.close();
  }
}
