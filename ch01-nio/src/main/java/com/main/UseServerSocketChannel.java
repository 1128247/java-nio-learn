package com.main;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class UseServerSocketChannel {
  public static void main(String[] args) throws Exception {
    ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
    serverSocketChannel.bind(new InetSocketAddress(8080));
    SocketChannel socketChannel = serverSocketChannel.accept();

    socketChannel.configureBlocking(false);

    ByteBuffer buffer = ByteBuffer.allocate(1024);
    while (true){
      int len = socketChannel.read(buffer);
      if(len > 0){
        buffer.flip();
        System.out.println("收到长度:" + len);
        System.out.println("内容：" + StandardCharsets.UTF_8.decode(buffer));
        buffer.clear();
      }else if(len == -1){
        System.out.println("服务器断开连接");
        break;
      }
    }


//    socketChannel.shutdownOutput();

//    socketChannel.close();
//    serverSocketChannel.close();
  }
}
