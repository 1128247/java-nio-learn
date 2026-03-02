package com.main;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.Scanner;

public class UDPClient {
  public static void main(String[] args) throws Exception {
    DatagramChannel datagramChannel = DatagramChannel.open();
    datagramChannel.configureBlocking(false);
    datagramChannel.connect(new InetSocketAddress("127.0.0.1", 8080));

    ByteBuffer buffer = ByteBuffer.allocate(1024);
    Scanner scanner = new Scanner(System.in);
    while (scanner.hasNext()){
      String next = scanner.next();
      buffer.put(next.getBytes());
      buffer.flip();
      datagramChannel.write(buffer);
      buffer.clear();
    }
    datagramChannel.close();
  }
}
