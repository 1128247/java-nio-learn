package com.main;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

public class NioDiscardServer {
  public static void main(String[] args) throws Exception {
    Selector selector = Selector.open();
    ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
    serverSocketChannel.bind(new InetSocketAddress(8080));
    serverSocketChannel.configureBlocking(false);
    serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

    while (selector.select() > 0){
      Set<SelectionKey> selectionKeys = selector.selectedKeys();
      Iterator<SelectionKey> iterator = selectionKeys.iterator();
      while (iterator.hasNext()){
        SelectionKey key = iterator.next();
        //连接就绪
        if(key.isAcceptable()){
          //获取客户端连接
          SocketChannel socketChannel = serverSocketChannel.accept();
          socketChannel.configureBlocking(false);
          socketChannel.register(selector, SelectionKey.OP_READ);
          //读取消息
        }else if(key.isReadable()){
          SocketChannel channel = (SocketChannel) key.channel();
          ByteBuffer byteBuffer = ByteBuffer.allocate(1024);
          int length = 0;
          while ((length = channel.read(byteBuffer)) > 0){
            byteBuffer.flip();
            System.out.println(new String(byteBuffer.array(), 0, length));
            byteBuffer.clear();
          }
          channel.close();

        }
        iterator.remove();;
      }
    }
    serverSocketChannel.close();
  }
}
