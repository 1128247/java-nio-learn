package com.main;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;

public class ProxyMain {
  final static int LOCAL_PORT = 8443;
  final static String REMOTE_HOST = "google.com";
  final static int REMOTE_PORT = 443;
  public static void main(String[] args) {
    EventLoopGroup eventExecutors = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
    ServerBootstrap bootstrap = new ServerBootstrap();
    try {
      bootstrap
          .group(eventExecutors)
          .channel(NioServerSocketChannel.class)
          .handler(new LoggingHandler(LogLevel.INFO))
          .childHandler(new ProxyFrontendHandler(REMOTE_HOST, REMOTE_PORT))
          .childOption(ChannelOption.AUTO_READ, false)
          .bind(LOCAL_PORT).sync().channel().closeFuture().sync();
    }catch (InterruptedException e){
      e.printStackTrace();
    } finally {
      eventExecutors.shutdownGracefully();
    }

  }
}
