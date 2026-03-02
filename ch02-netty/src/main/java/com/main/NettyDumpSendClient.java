package com.main;

import com.main.handler.NettyEchoClientHandler;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;

import java.nio.charset.StandardCharsets;

public class NettyDumpSendClient {
  private int port;
  private String host;
  Bootstrap b = new Bootstrap();
  public NettyDumpSendClient(String host, int port){
    this.port = port;
    this.host = host;
  }

  public void runClient() throws InterruptedException {
    EventLoopGroup eventExecutors = new NioEventLoopGroup();
    b.group(eventExecutors)
        .channel(NioSocketChannel.class)
        .remoteAddress(host, port)
        .option(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT)
        .handler(new ChannelInitializer<SocketChannel>() {
          @Override
          protected void initChannel(SocketChannel ch) throws Exception {
            ch.pipeline().addLast(NettyEchoClientHandler.INSTANCE);
          }
        });
    ChannelFuture future = b.connect();
    future.sync();
    Channel channel = future.channel();
    String content = "疯狂创客圈：高性能学习者社群!";
    byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
    for (int i = 0; i < 1000; i++) {
      ByteBuf buffer = channel.alloc().buffer();
      buffer.writeBytes(bytes);
      channel.writeAndFlush(buffer);
    }
    eventExecutors.shutdownGracefully();
    b.clone();
  }

  public static void main(String[] args) throws InterruptedException {
    new  NettyDumpSendClient( "localhost", 8080).runClient();
  }
}
