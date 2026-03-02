package com.main;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.protobuf.ProtobufEncoder;
import io.netty.handler.codec.protobuf.ProtobufVarint32LengthFieldPrepender;

public class ProtobufClient {
  static String content = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";

  public void runClient() throws InterruptedException {
    Bootstrap bootstrap = new Bootstrap();
    EventLoopGroup workerGroup = new NioEventLoopGroup();
    bootstrap.group(workerGroup)
        .channel(NioSocketChannel.class)
        .remoteAddress("localhost", 8080)
        .option(ChannelOption.ALLOCATOR, ByteBufAllocator.DEFAULT)
        .handler(new ChannelInitializer<SocketChannel>() {
          @Override
          protected void initChannel(SocketChannel ch) throws Exception {
           ch.pipeline().addLast(new ProtobufVarint32LengthFieldPrepender())
               .addLast(new ProtobufEncoder());
          }
        });
    ChannelFuture future = bootstrap.connect();
    future.sync();
    Channel channel = future.channel();
    for (int i = 0; i < 1000; i++) {
      MsgProtos.Msg msg = build(i, i+content);
      channel.writeAndFlush(msg);
      System.out.println("发送报文数:" + i);
    }
    channel.flush();
  }
  public MsgProtos.Msg build(int id, String content) {
    MsgProtos.Msg.Builder builder =
        MsgProtos.Msg.newBuilder();
    builder.setId(id);
    builder.setContent(content);
    return builder.build();
  }

  public static void main(String[] args) throws InterruptedException {
    new ProtobufClient().runClient();
  }
}
