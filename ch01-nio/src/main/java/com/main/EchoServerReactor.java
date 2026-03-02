package com.main;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public class EchoServerReactor implements Runnable{
  public static void main(String[] args) throws Exception {
    new Thread(new EchoServerReactor()).start();
  }
  Selector selector;
  ServerSocketChannel serverSocketChannel;

  EchoServerReactor() throws Exception {
    //初始化服务器
    serverSocketChannel = ServerSocketChannel.open();
    serverSocketChannel.bind(new InetSocketAddress(8080));
    serverSocketChannel.configureBlocking(false);
    //创建selector实例
    selector = Selector.open();
    //注册selector
    SelectionKey selectionKey = serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);
    //添加接收器
    selectionKey.attach(new AcceptorHandler());
  }

  @Override
  public void run() {
    try {
      while (!Thread.interrupted()) {
        //已经就绪的事件
        selector.select();
        Set<SelectionKey> selectionKeys = selector.selectedKeys();
        for (SelectionKey selectionKey : selectionKeys) {
          dispatch(selectionKey);
        }
        selectionKeys.clear();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
  void dispatch(SelectionKey selectionKey) throws IOException {
    //获取接收器
    Runnable runnable = (Runnable) selectionKey.attachment();
    if (runnable != null) {
      runnable.run();
    }
  }
  class AcceptorHandler implements Runnable {
    @Override
    public void run() {
      try {
        SocketChannel channel = serverSocketChannel.accept();
        //接受连接
        if(channel != null) {
          new EchoHandler(selector, channel);
        }
      } catch (IOException e) {
        e.printStackTrace();
      }
    }
  }
  class EchoHandler implements Runnable {
    final SocketChannel channel;
    final SelectionKey sk;
    final ByteBuffer byteBuffer = ByteBuffer.allocate(1024);
    static final int READING = 0, SENDING = 1;
    int state = READING;
    EchoHandler(Selector selector, SocketChannel channel) throws IOException {
      this.channel = channel;
      channel.configureBlocking(false);
      this.sk = channel.register(selector, SelectionKey.OP_READ);
      this.sk.attach(this);
      this.sk.interestOps(SelectionKey.OP_READ);
      selector.wakeup();
    }
    @Override
    public void run() {
      try {
        if (state == SENDING) {
          channel.write(byteBuffer);
          byteBuffer.clear();
          sk.interestOps(SelectionKey.OP_READ);
          //切换为读模式
          state = READING;
         }else if (state == READING) {
          int len = channel.read(byteBuffer);
          if (len > 0) {
            // 1. 准备读取 Buffer 里的数据，切换为读模式
            byteBuffer.flip();

            // 2. 这里的 decode 会移动 position 到 limit
            String msg = StandardCharsets.UTF_8.decode(byteBuffer).toString();
            System.out.println("收到消息：" + msg);

            // 3. 关键：因为 decode 把 position 弄到最后了，
            // 如果你想把刚才的数据原封不动写回给客户端，需要重置 position
            byteBuffer.rewind(); // 把 position 重新设回 0

            // 4. 准备切换到发送状态
            sk.interestOps(SelectionKey.OP_WRITE);
            state = SENDING;
          }
        }
    } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }
}
