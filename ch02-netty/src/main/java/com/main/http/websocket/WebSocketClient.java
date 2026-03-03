package com.main.http.websocket;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.websocketx.*;
import io.netty.handler.codec.http.websocketx.extensions.compression.WebSocketClientCompressionHandler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.Locale;

public class WebSocketClient {
  public static void main(String[] args) {
    EventLoopGroup eventExecutors = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
    try {
      Bootstrap bootstrap = new Bootstrap();
      WebSocketClientHandler handler = new WebSocketClientHandler(WebSocketClientHandshakerFactory.newHandshaker(URI.create("ws://127.0.0.1:8080/websocket"), WebSocketVersion.V13, null,true, new DefaultHttpHeaders()));
      bootstrap.group(eventExecutors).channel(NioSocketChannel.class)
          .handler(new ChannelInitializer<SocketChannel>() {
            @Override
            protected void initChannel(SocketChannel ch) throws Exception {
              ch.pipeline().addLast(new HttpClientCodec())
                  .addLast(new HttpObjectAggregator(8192))
                  .addLast(new WebSocketClientCompressionHandler(8192))
                  .addLast(handler);
            }
          });
      Channel channel = bootstrap.connect("127.0.0.1", 8080).sync().channel();
      handler.handshakerFuture().sync();
      BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
      while (true){
        String msg = console.readLine();
        if(msg ==null) break;
        else if("bye".equals(msg.toLowerCase(Locale.ROOT))){
          channel.writeAndFlush(new CloseWebSocketFrame());
          channel.closeFuture().sync();
          break;
        }else if("ping".equals(msg.toLowerCase(Locale.ROOT))){
          WebSocketFrame frame = new PingWebSocketFrame(Unpooled.wrappedBuffer(new byte[]{8,1,8,1}));
          channel.writeAndFlush(frame);
        }else {
          WebSocketFrame frame = new TextWebSocketFrame(msg);
          channel.writeAndFlush(frame);
        }
      }
    } catch (InterruptedException | IOException e) {
      e.printStackTrace();
    } finally {
    eventExecutors.shutdownGracefully();
    }
  }
}
