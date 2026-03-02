package com.main.http;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.compression.CompressionOptions;
import io.netty.handler.codec.http.HttpContentCompressor;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.HttpServerExpectContinueHandler;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;

public class NettyHttpServer {

  public static void main(String[] args) throws InterruptedException {
    EventLoopGroup boosGroup = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
    EventLoopGroup workGroup = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
    ServerBootstrap bootstrap = new ServerBootstrap();
    bootstrap.group(boosGroup, workGroup)
        .channel(NioServerSocketChannel.class)
        .option(ChannelOption.SO_BACKLOG, 1024)
        .handler(new LoggingHandler(LogLevel.INFO))
        .childHandler(new ChannelInitializer<SocketChannel>() {
          @Override
          protected void initChannel(SocketChannel ch) throws Exception {
            ch.pipeline()
                .addLast(new HttpServerCodec())
                .addLast(new HttpContentCompressor((CompressionOptions[]) null))
                .addLast(new HttpServerExpectContinueHandler())
//                .addLast(new HttpRequestDecoder())
                .addLast(new HttpObjectAggregator(65535))
//                .addLast(new HttpResponseEncoder())
                .addLast(new HttpEchoHandler());
//                .addLast(new HelloWorldHttpServerHandler());
          }
        });
    Channel channel = bootstrap.bind(8080).sync().channel();
    channel.closeFuture().sync();
  }
}
