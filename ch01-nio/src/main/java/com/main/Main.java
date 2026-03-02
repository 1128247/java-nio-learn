package com.main;

import java.io.FileInputStream;
import java.nio.channels.FileChannel;

public class Main {
  public static void main(String[] args) throws Exception {
    FileInputStream inputStream = new FileInputStream("./Main.java");
    FileChannel channel = inputStream.getChannel();

  }
}
