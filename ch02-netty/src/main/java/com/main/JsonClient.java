package com.main;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.codec.string.StringEncoder;

import java.nio.charset.StandardCharsets;

public class JsonClient {
  static String content = "疯狂创客圈：高性能学习社群!";

  public void runClient() throws InterruptedException {
    EventLoopGroup workerGroup = new NioEventLoopGroup();
    Bootstrap bootstrap = new Bootstrap();
    bootstrap.group(workerGroup)
        .channel(NioSocketChannel.class)
        .remoteAddress("localhost", 8080)
        .option(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT)
        .handler(new ChannelInitializer<SocketChannel>() {
          @Override
          protected void initChannel(SocketChannel ch) throws Exception {
            ch.pipeline()
                .addLast(new LengthFieldPrepender(4))
                .addLast(new StringEncoder(StandardCharsets.UTF_8));
          }
        });
    ChannelFuture future = bootstrap.connect();
    future.sync();
    Channel channel = future.channel();
    for (int i = 0; i < 1000; i++) {
      JsonMsg jsonMsg = new JsonMsg();
      jsonMsg.setId(i);
      jsonMsg.setContent(content);
      channel.writeAndFlush(jsonMsg.convertToJson());
      System.out.println("发送报文:" + jsonMsg.convertToJson());
    }
    channel.flush();
    ChannelFuture channelFuture = channel.closeFuture();
    channelFuture.sync();

    workerGroup.shutdownGracefully();
    bootstrap.clone();
  }

  public static void main(String[] args) throws InterruptedException {
    new JsonClient().runClient();
  }
}
