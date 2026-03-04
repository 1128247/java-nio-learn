package com.main;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;

public class ProxyFrontendHandler extends ChannelInboundHandlerAdapter {
  private final String remoteHost;
  private final int remotePort;
  private Channel outboundChannel;
  public ProxyFrontendHandler(String remoteHost, int remotePort) {
    this.remoteHost = remoteHost;
    this.remotePort = remotePort;
  }
  @Override
  public void channelActive(ChannelHandlerContext ctx) throws Exception {
    final Channel inboundChannel = ctx.channel();

    Bootstrap bootstrap = new Bootstrap();
    bootstrap
        .group(inboundChannel.eventLoop())
        .channel(ctx.channel().getClass())
        .handler(new ProxyBackendHandler(inboundChannel))
        .option(ChannelOption.AUTO_READ, false);
    ChannelFuture future = bootstrap.connect(remoteHost, remotePort);
    outboundChannel =  future.channel();
    future.addListener(f->{
      if(f.isSuccess()){
        inboundChannel.read();
      }else {
        inboundChannel.close();
      }
    });
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
    if(outboundChannel.isActive()){
      outboundChannel.writeAndFlush(msg).addListener(future -> {
        if(future.isSuccess()){
          ctx.read();
        }else {
          ctx.close();
        }
      });
    }
  }

  @Override
  public void channelInactive(ChannelHandlerContext ctx) throws Exception {
    if(outboundChannel !=null){
      closeAndFlush(outboundChannel);
    }
  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
    cause.printStackTrace();
    closeAndFlush(ctx.channel());
  }

  static void closeAndFlush(Channel ch){
    if(ch.isActive()){
      ch.writeAndFlush(Unpooled.EMPTY_BUFFER).addListener(ChannelFutureListener.CLOSE);
    }
  }
}
