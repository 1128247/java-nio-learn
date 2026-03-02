package com.main;

import com.main.handler.NettyEchoClientHandler;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;

import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.Scanner;

public class NettyEchoClient {

  private int serverPort;
  private String serverHost;
  Bootstrap bootstrap = new Bootstrap();

  public NettyEchoClient(int serverPort, String serverHost) {
    this.serverPort = serverPort;
    this.serverHost = serverHost;
  }
  public void runClient(){
    EventLoopGroup eventExecutors = new NioEventLoopGroup();

    bootstrap.group(eventExecutors)
        .channel(NioSocketChannel.class)
        .remoteAddress(serverHost, serverPort)
        .option(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT)
        .handler(new ChannelInitializer<SocketChannel>() {
          @Override
          protected void initChannel(SocketChannel ch) throws Exception {
            ch.pipeline().addLast(NettyEchoClientHandler.INSTANCE);
          }
        });
    ChannelFuture future = bootstrap.connect();
    future.addListener((ChannelFuturefutureListener)->{
      if(ChannelFuturefutureListener.isSuccess()){
        System.out.println("echo client客户端连接成功");
      }else {
        System.out.println("echo client连接失败");
      }
    });
    try {
      future.sync();
      Channel channel = future.channel();
      Scanner scanner = new Scanner(System.in);
      System.out.println("请输入内容:");
      while (scanner.hasNext()){
        String next = scanner.next();
        byte[] bytes = (new Date().toString() + " >>"
            + next).getBytes("UTF-8");
        ByteBuf buffer = channel.alloc().buffer();
        buffer.writeBytes(bytes);
        channel.writeAndFlush(buffer);
        System.out.println("请输入发送内容：");
      }
    } catch (InterruptedException e) {
      e.printStackTrace();
    } catch (UnsupportedEncodingException e) {
      e.printStackTrace();
    }finally {
      eventExecutors.shutdownGracefully();
    }
  }

  public static void main(String[] args) {
    new NettyEchoClient(8080, "localhost").runClient();
  }
}
