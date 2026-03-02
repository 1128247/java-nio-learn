package com.main;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

public class UDPServer {
  public static void main(String[] args) throws Exception {
    DatagramChannel datagramChannel = DatagramChannel.open();
    datagramChannel.configureBlocking(false);
    datagramChannel.bind(new InetSocketAddress(8080));
    Selector selector = Selector.open();
    datagramChannel.register(selector, SelectionKey.OP_READ);

    while (selector.select() > 0) {
      Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
      ByteBuffer byteBuffer = ByteBuffer.allocate(1024);
      while (iterator.hasNext()){
        SelectionKey next = iterator.next();
        if(next.isReadable()){
          SocketAddress client = datagramChannel.receive(byteBuffer);
          byteBuffer.flip();
          System.out.println("收到消息:" + StandardCharsets.UTF_8.decode(byteBuffer));
          byteBuffer.clear();
        }
      }
      iterator.remove();
    }
    selector.close();
    datagramChannel.close();
  }
}
