package com.main.http.websocket.benchmark;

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
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class WebSocketServer {
  public static void main(String[] args) throws InterruptedException {
    EventLoopGroup eventExecutors = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
    try {
      ServerBootstrap bootstrap = new ServerBootstrap();
      bootstrap.group(eventExecutors)
          .channel(NioServerSocketChannel.class)
          .childHandler(new ChannelInitializer<SocketChannel>() {
            @Override
            protected void initChannel(SocketChannel ch) throws Exception {
              ch.pipeline().addLast(new HttpServerCodec())
                  .addLast(new HttpObjectAggregator(65536))
                  .addLast(new WebSocketServerHandler());
            }
          });
      Channel channel = bootstrap.bind(8080).sync().channel();
      log.info("Open your web browser and navigate to" + "http://127.0.0.1:"+8080+"/");
      channel.closeFuture().sync();
    }finally {
      eventExecutors.shutdownGracefully();
    }
  }
}
