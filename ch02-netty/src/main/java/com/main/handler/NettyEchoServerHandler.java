package com.main.handler;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

import java.nio.charset.StandardCharsets;

@ChannelHandler.Sharable
public class NettyEchoServerHandler extends ChannelInboundHandlerAdapter {
  public static final NettyEchoServerHandler INSTANCE = new NettyEchoServerHandler();

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
    ByteBuf in = (ByteBuf) msg;
    System.out.println("Server received: " + in.toString());
    int len = in.readableBytes();
    byte[] bytes = new byte[len];
    in.getBytes(0, bytes);
    System.out.println("Server received: " + new String(bytes, StandardCharsets.UTF_8));
    ChannelFuture channelFuture = ctx.writeAndFlush(msg);
    channelFuture.addListener(future -> {
      if (future.isSuccess()) {
        System.out.println("Server sent: " + in.toString());
      }
    });
  }
}
