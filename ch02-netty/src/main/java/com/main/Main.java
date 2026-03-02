package com.main;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;

public class Main {
  private final int serverPort = 8080;

  public void runServer() {
    // 1. 定义线程组
    EventLoopGroup bossGroup = new NioEventLoopGroup(1); // 负责接收连接
    EventLoopGroup workerGroup = new NioEventLoopGroup(); // 负责处理业务

    try {
      ServerBootstrap serverBootstrap = new ServerBootstrap();
      serverBootstrap.group(bossGroup, workerGroup)
          .channel(NioServerSocketChannel.class) // 使用 TCP 对应的 Channel
          .option(ChannelOption.SO_BACKLOG, 128)
          .childOption(ChannelOption.SO_KEEPALIVE, true) // 注意：childOption 用于已连接的通道
          .childHandler(new ChannelInitializer<SocketChannel>() {
            @Override
            protected void initChannel(SocketChannel socketChannel) {
              // 将业务处理器放入 Pipeline
              socketChannel.pipeline().addLast(new DiscardServerHandler());
            }
          });

      // 2. 最后绑定端口并同步等待成功
      ChannelFuture f = serverBootstrap.bind(serverPort).sync();
      System.out.println("服务器启动成功，端口：" + serverPort);

      // 3. 等待服务端监听端口关闭
      f.channel().closeFuture().sync();
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      // 4. 优雅关闭
      bossGroup.shutdownGracefully();
      workerGroup.shutdownGracefully();
    }
  }

  public static void main(String[] args) {
    new Main().runServer();
  }
}

// 补充：你的 Handler 虽然叫 Discard，但代码里写的是 Echo（回显）逻辑
class DiscardServerHandler extends ChannelInboundHandlerAdapter {
  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    System.out.println("Server received: " + msg);
    // 直接写回并刷新（Echo 模式）
    ctx.writeAndFlush(msg);
  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
    cause.printStackTrace();
    ctx.close();
  }
}