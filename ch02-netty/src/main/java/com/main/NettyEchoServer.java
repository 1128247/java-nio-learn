package com.main;

import com.main.handler.NettyEchoServerHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;

public class NettyEchoServer {

  void runServer() {
    EventLoopGroup bossGroup = new NioEventLoopGroup(1);
    EventLoopGroup workerGroup = new NioEventLoopGroup();
    ServerBootstrap serverBootstrap = new ServerBootstrap();
    serverBootstrap.group(bossGroup, workerGroup).channel(NioServerSocketChannel.class) // 使用 TCP 对应的 Channel
        .option(ChannelOption.SO_BACKLOG, 128)
        .childOption(ChannelOption.SO_KEEPALIVE, true)
        .childHandler(new ChannelInitializer<>() {
      @Override
      protected void initChannel(Channel ch) throws Exception {
        ch.pipeline().addLast(NettyEchoServerHandler.INSTANCE);
      }
    });
    try {
      ChannelFuture f = serverBootstrap.bind(8080).sync();
      System.out.println("服务器启动成功，端口：" + 8080);
      f.channel().closeFuture().sync();
    } catch (InterruptedException e) {
      System.out.println("服务器启动失败：" + e.getMessage());
    }finally {
      bossGroup.shutdown();
      workerGroup.shutdown();
    }
  }

  public static void main(String[] args) {
    new NettyEchoServer().runServer();
  }
}
