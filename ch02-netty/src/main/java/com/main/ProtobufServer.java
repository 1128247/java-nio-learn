package com.main;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.protobuf.ProtobufDecoder;
import io.netty.handler.codec.protobuf.ProtobufVarint32FrameDecoder;

public class ProtobufServer {

  public void runServer() throws InterruptedException {
    ServerBootstrap serverBootstrap = new ServerBootstrap();
    EventLoopGroup workerGroup = new NioEventLoopGroup();
    EventLoopGroup boosGroup = new NioEventLoopGroup();
    serverBootstrap.group(boosGroup, workerGroup).channel(NioServerSocketChannel.class)
        .option(ChannelOption.SO_BACKLOG, 128)
        .childOption(ChannelOption.SO_KEEPALIVE, true)
        .childHandler(new ChannelInitializer<>() {
          @Override
          protected void initChannel(Channel ch) throws Exception {
            ch.pipeline()
                .addLast(new ProtobufVarint32FrameDecoder())
                .addLast(new ProtobufDecoder(MsgProtos.Msg.getDefaultInstance()))
                .addLast(new ProtobufBussinessDecoder());
          }
        });
    ChannelFuture sync = serverBootstrap.bind(8080).sync();
    System.out.println("服务端启动成功，端口:" + 8080);
    sync.channel().closeFuture().sync();
    boosGroup.shutdownGracefully();
    workerGroup.shutdownGracefully();
  }

  public static void main(String[] args) throws InterruptedException {
    new ProtobufServer().runServer();
  }
}

class ProtobufBussinessDecoder extends ChannelInboundHandlerAdapter{
  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
    MsgProtos.Msg msg1 = (MsgProtos.Msg) msg;
    System.out.println("id: " + msg1.getId());
    System.out.println("content:" + msg1.getContent());
  }
}