package com.main;

import java.io.File;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;

public class UseFileChannel {
  public static void main(String[] args) {
    File file = new File("./Main.txt");

    // 使用 try-with-resources 自动关闭流
    try (FileInputStream fis = new FileInputStream(file);
         FileChannel inChannel = fis.getChannel()) {

      // 1. 分配缓冲区 (此时处于写模式)
      ByteBuffer buffer = ByteBuffer.allocate(1024);

      // 2. 将通道中的数据读入缓冲区
      while (inChannel.read(buffer) != -1) {

        // 3. 翻转模式：从写模式切换到读模式
        buffer.flip();

        // 4. 处理数据（例如转换成字符串打印）
        // 这里使用 UTF-8 解码缓冲区的内容
        System.out.print(StandardCharsets.UTF_8.decode(buffer).toString());

        // 5. 清空缓冲区：切换回写模式，准备下一次读取
        buffer.clear();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
