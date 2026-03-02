package com.main;

import java.nio.IntBuffer;

public class UseBuffer {
  static IntBuffer intBuffer = null;
  public static void main(String[] args) {
    intBuffer = IntBuffer.allocate(20);

    System.out.println(intBuffer.position());
    System.out.println(intBuffer.limit());
    System.out.println(intBuffer.capacity());
    putTest();

    flipTest();


    getTest();
    rewindTest();

  }
  static void flipTest(){
    intBuffer.flip();
    System.out.println("flip-test");
    System.out.println(intBuffer.position());
    System.out.println(intBuffer.limit());
    System.out.println(intBuffer.capacity());
  }
  static void putTest(){
    for (int i = 0; i < 5; i++) {
      intBuffer.put(i);
    }
    System.out.println("put-test");
    System.out.println(intBuffer.position());
    System.out.println(intBuffer.limit());
    System.out.println(intBuffer.capacity());
  }
  static void clearTest(){
    intBuffer.clear();
    System.out.println(intBuffer.position());
    System.out.println(intBuffer.limit());
    System.out.println(intBuffer.capacity());
  }
  static void compactTest(){
    intBuffer.compact();
    System.out.println(intBuffer.position());
    System.out.println(intBuffer.limit());
    System.out.println(intBuffer.capacity());
  }
  static void getTest(){
    System.out.println("get-test");
    int val = intBuffer.get();
    System.out.println(val);
    System.out.println(intBuffer.position());
    System.out.println(intBuffer.limit());
    System.out.println(intBuffer.capacity());
  }
  static void rewindTest(){
    System.out.println("rewind-test");
    intBuffer.rewind();
    System.out.println(intBuffer.position());
    System.out.println(intBuffer.limit());
    System.out.println(intBuffer.capacity());
  }
}
