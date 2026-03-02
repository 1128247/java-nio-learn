package com.main;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

public class FileNIOCopyDemo {
  public static void main(String[] args) {
    nioCopyResourceFile();
  }
  public static void nioCopyResourceFile(){
    String sourceFilePath = "C:\\Users\\Mark42\\IdeaProjects\\ch-01\\src\\a";
    String targetFilePath = "./B";
    File srcFile = new File(sourceFilePath);
    File targetFile = new File(targetFilePath);


      ByteBuffer byteBuffer = ByteBuffer.allocate(1024 * 8);
      int len = -1;
      if(!targetFile.exists()){
        targetFile.mkdir();
      }
      File[] files = srcFile.listFiles();
      for(File file : files){
        try(FileInputStream inputStream = new FileInputStream(file);
            FileOutputStream outputStream = new FileOutputStream(targetFile.getAbsoluteFile() + "/" + file.getName());
            FileChannel inChannel = inputStream.getChannel(); FileChannel outChannel = outputStream.getChannel()){
          while ((len = inChannel.read(byteBuffer)) != -1){
            byteBuffer.flip();
            int outLen = 0;
            while (byteBuffer.hasRemaining()){
              outChannel.write(byteBuffer);
            }
            byteBuffer.clear();
          }
          outChannel.force(true);
        }catch (Exception e){
          e.printStackTrace();
        }

      }


  }
}
