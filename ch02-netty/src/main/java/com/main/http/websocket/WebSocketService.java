package com.main.http.websocket;

import io.netty.bootstrap.Bootstrap;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.codec.http.websocketx.extensions.compression.WebSocketServerCompressionHandler;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;

public class WebSocketService {
  private static final String WEBSOCKET_PATH = "/websocket";

  private static final int MAX_CONTENT_LENGTH = 65536;
  public static void main(String[] args) {
    EventLoopGroup eventExecutors = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
    try {
      ServerBootstrap bootstrap = new ServerBootstrap();
      bootstrap.group(eventExecutors)
          .channel(NioServerSocketChannel.class)
          .handler(new LoggingHandler(LogLevel.INFO))
          .childHandler(new ChannelInitializer<SocketChannel>() {
            @Override
            protected void initChannel(SocketChannel ch) throws Exception {
              ch.pipeline()
                  .addLast(new HttpServerCodec())
                  .addLast(new HttpObjectAggregator(MAX_CONTENT_LENGTH))
                  .addLast(new WebSocketIndexPageHandler("ws://127.0.0.1:8080"))
                  .addLast(new WebSocketServerCompressionHandler(MAX_CONTENT_LENGTH))
                  .addLast(new WebSocketServerProtocolHandler(WEBSOCKET_PATH, null, true))
                  .addLast(new WebSocketFrameHandler());

            }
          });
      Channel channel = bootstrap.bind(8080).sync().channel();
      channel.closeFuture().sync();
    }catch (Exception e){

    }finally {
      eventExecutors.shutdownGracefully();
    }
  }
}
