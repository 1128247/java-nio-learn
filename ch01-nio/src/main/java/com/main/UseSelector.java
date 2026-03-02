package com.main;

import java.net.InetSocketAddress;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.util.Iterator;

public class UseSelector {
  public static void main(String[] args) throws Exception {
    Selector selector = Selector.open();
    ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
    serverSocketChannel.bind(new InetSocketAddress(8080));
    serverSocketChannel.configureBlocking(false);
    serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

    while (selector.select() > 0) {
      Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
      while (iterator.hasNext()){
        SelectionKey key = iterator.next();
        if(key.isAcceptable()){
          System.out.println("有客户端连接");
        }else if(key.isReadable()){
          System.out.println("有客户端消息");
        }else if(key.isWritable()){
          System.out.println("有客户端写入");
        }else if(key.isConnectable()){
          System.out.println("有客户端连接");
        }
        iterator.remove();
      }
    }

  }
}
