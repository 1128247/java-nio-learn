package com.main;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.charset.Charset;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class NioReceiveServer {
  private static Charset charset = Charset.forName("UTF-8");

  static class Client{

    String fileName;

    long fileLength;

    long startTime;

    InetSocketAddress remoteAddress;

    FileChannel outChannel;
    long receiveLength;

    public boolean isFinished(){
      return receiveLength >= fileLength;

    }
  }
  private static ByteBuffer byteBuffer = ByteBuffer.allocate(1024 );
  private static Map<SelectableChannel, Client> channelClientMap = new HashMap<>();

  public static void main(String[] args) throws Exception{
    Selector selector = Selector.open();
    ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
    serverSocketChannel.configureBlocking(false);
    serverSocketChannel.bind(new InetSocketAddress(8080));
    serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);
    while (selector.select() > 0){
      Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
      while (iterator.hasNext()){
        SelectionKey next = iterator.next();
        if(next.isAcceptable()){
          ServerSocketChannel socketChannel  = (ServerSocketChannel) next.channel();
          SocketChannel channel = socketChannel.accept();
          if(channel == null) continue;
          channel.configureBlocking(false);
          channel.register(selector, SelectionKey.OP_READ);
          Client client = new Client();
          client.remoteAddress = (InetSocketAddress) socketChannel.getLocalAddress();
          channelClientMap.put(channel, client);
          System.out.println(channel.getRemoteAddress()  + "连接成功");
        }else if(next.isReadable()){
          processData(next);
        }
        iterator.remove();
      }
    }
  }
  static void processData(SelectionKey key) throws Exception {
    Client client = channelClientMap.get(key.channel());
    SocketChannel channel = (SocketChannel) key.channel();
    int num = 0;

    // 1. 清除旧数据，准备读入
    byteBuffer.clear();
    try {
      while ((num = channel.read(byteBuffer)) > 0) {
        byteBuffer.flip(); // 切换到读模式

        if (client.fileName == null) {
          // 解析 Header: [文件名长度:int] + [文件名:bytes] + [文件总长度:long]
          if (byteBuffer.remaining() < 4) return; // 数据不够，等下次
          int fileNameLen = byteBuffer.getInt();

          if (byteBuffer.remaining() < fileNameLen) return; // 文件名还没传完，等下次
          byte[] fileNameBytes = new byte[fileNameLen];
          byteBuffer.get(fileNameBytes);
          String rawName = new String(fileNameBytes, charset);
          // 修复：只提取纯文件名
          client.fileName = Paths.get(rawName).getFileName().toString();

          if (byteBuffer.remaining() < 8) return; // 长度还没传完，等下次
          client.fileLength = byteBuffer.getLong();

          // 准备输出流
          File file = new File("C:\\Users\\Mark42\\IdeaProjects\\ch-01\\B", client.fileName);
          client.outChannel = new FileOutputStream(file).getChannel(); // 修复：必须用FileOutputStream
          client.startTime = System.currentTimeMillis();
          System.out.println("开始接收文件: " + client.fileName + " 预期大小: " + client.fileLength);
        }

        // 写入文件
        if (byteBuffer.hasRemaining()) {
          int written = client.outChannel.write(byteBuffer);
          client.receiveLength += written; // 修复：增加实际写入的长度
        }

        if (client.isFinished()) {
          finished(key, client);
          return;
        }
        byteBuffer.clear();
      }
    } catch (IOException e) {
      key.cancel();
      channel.close();
    }
  }
  public static void finished(SelectionKey key, Client client) throws Exception{
    client.outChannel.close();
    System.out.println("上传完毕");
    key.channel();
    long endTime = System.currentTimeMillis();
    System.out.println("上传毫秒数：" + (endTime - client.startTime));
  }
}
