package com.main;

import java.io.File;
import java.io.FileInputStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.Charset;

public class NIOSendClient {
  private Charset charset = Charset.forName("UTF-8");

  public static void main(String[] args) {
    NIOSendClient nioSendClient = new NIOSendClient();
    try {
      nioSendClient.sendFile();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  public void sendFile() throws Exception{
    String sourcePath = "C:\\Users\\Mark42\\IdeaProjects\\ch-01\\src\\a\\A.java";
    File sourceFile = new File(sourcePath);
    if(!sourceFile.exists()) {
      System.out.println("文件不存在");
      return;
    }
    FileChannel fileChannel = new FileInputStream(sourceFile).getChannel();
    SocketChannel socketChannel = SocketChannel.open();
    socketChannel.connect(new InetSocketAddress("127.0.0.1", 8080));
    socketChannel.configureBlocking(false);
    while (!socketChannel.finishConnect()){
      System.out.println("正在努力连接中…");
    }
    System.out.println("服务器连接成功");
    ByteBuffer buffer = sendFileNameAndLength(sourcePath, sourceFile, socketChannel);
    int length = senContent(sourceFile, fileChannel, socketChannel, buffer);
    if(length == -1){
      System.out.println("文件传输完成");
    }
    Thread.sleep(10000000);

  }

  public int senContent(File file, FileChannel fileChannel, SocketChannel socketChannel, ByteBuffer buffer) throws Exception{
    int length = 0;
    long progress = 0;
    while ((length = fileChannel.read(buffer)) > 0 ) {
      buffer.flip();
      socketChannel.write(buffer);
      buffer.clear();
      progress += length;
      System.out.println("进度:" + progress + " / " + file.length());
    }
    return length;
  }

  public ByteBuffer sendFileNameAndLength(String descFile, File file, SocketChannel socketChannel) throws Exception{
    String shortName = file.getName(); // 修复：只传文件名，不传绝对路径
    byte[] nameBytes = shortName.getBytes(charset);

    // 构造一个足够大的 Buffer 一次性发出 Header，防止服务端解析断开
    ByteBuffer header = ByteBuffer.allocate(4 + nameBytes.length + 8);
    header.putInt(nameBytes.length);   // [4字节]
    header.put(nameBytes);             // [文件名字节]
    header.putLong(file.length());     // [8字节]

    header.flip();
    while(header.hasRemaining()) {
      socketChannel.write(header);
    }
    System.out.println("Header 发送完毕: " + shortName);
    return ByteBuffer.allocate(1024 * 8); // 返回给后续传内容用
  }
}
