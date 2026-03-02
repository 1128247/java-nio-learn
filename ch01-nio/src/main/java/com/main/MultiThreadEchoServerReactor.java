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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class MultiThreadEchoServerReactor  {
  public static void main(String[] args)  throws Exception{
    new MultiThreadEchoServerReactor().startService();
  }

  public void startService(){
    new Thread(subReactors[0]).start();
    new Thread(subReactors[1]).start();
    new Thread(new AcceptorHandler()).start();
  }

  ServerSocketChannel serverSocketChannel;
  AtomicInteger next = new AtomicInteger(0);
  Selector[] selectors = new Selector[2];
  SubReactor[] subReactors;
  MultiThreadEchoServerReactor() throws Exception{
    selectors[0] = Selector.open();
    selectors[1] = Selector.open();
    serverSocketChannel = ServerSocketChannel.open();
    serverSocketChannel.bind(new InetSocketAddress(8080));
    serverSocketChannel.configureBlocking(false);
    SelectionKey selectionKey = serverSocketChannel.register(selectors[0], SelectionKey.OP_ACCEPT);
    selectionKey.attach(new AcceptorHandler());
    subReactors = new SubReactor[2];
    subReactors[0] = new SubReactor(selectors[0]);
    subReactors[1] = new SubReactor(selectors[1]);
  }
  class SubReactor implements Runnable {
    Selector selector;
    SubReactor(Selector selector) {
      this.selector = selector;
    }
    @Override
    public void run() {
      while (!Thread.interrupted()){
        try {
          selector.select();
          Set<SelectionKey> selectionKeys = selector.selectedKeys();
          for (SelectionKey selectionKey : selectionKeys) {
            dispatch(selectionKey);
          }
          selectionKeys.clear();
        } catch (IOException e) {
          throw new RuntimeException(e);
        }
      }
    }
    public void dispatch(SelectionKey selectionKey) throws IOException {
      Runnable runnable = (Runnable) selectionKey.attachment();
      if (runnable != null) {
        runnable.run();
      }
    }
  }
  class AcceptorHandler implements Runnable{
    @Override
    public void run() {
      try {
        SocketChannel socketChannel = serverSocketChannel.accept();
        if(socketChannel != null){
          new MultiThreadEchoHandler(selectors[1], socketChannel);
        }
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
  }


}
class MultiThreadEchoHandler implements Runnable{
  final SocketChannel channel;
  final SelectionKey sk;
  final ByteBuffer byteBuffer = ByteBuffer.allocate(1024);
  static final int READING = 0, SENDING = 1;
  int state = READING;
  static ExecutorService executorService = Executors.newFixedThreadPool(4);
  MultiThreadEchoHandler(Selector selector, SocketChannel channel) throws IOException {
    this.channel = channel;
    channel.configureBlocking(false);
    selector.wakeup();
    this.sk = channel.register(selector, SelectionKey.OP_READ);
    this.sk.attach(this);
    this.sk.interestOps(SelectionKey.OP_READ);
  }
  @Override
  public void run() {
    executorService.submit(this::asyncRun);
  }

  public synchronized void asyncRun(){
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
      sk.selector().wakeup();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
