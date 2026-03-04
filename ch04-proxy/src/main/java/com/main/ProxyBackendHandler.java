package com.main;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public class ProxyBackendHandler extends ChannelInboundHandlerAdapter {
  private final Channel inboundChannel;

  public ProxyBackendHandler(Channel channel){
    this.inboundChannel = channel;
  }

  @Override
  public void channelActive(ChannelHandlerContext ctx) throws Exception {
    if(!inboundChannel.isActive()){
      ProxyFrontendHandler.closeAndFlush(ctx.channel());
    }else {
      ctx.read();
    }
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
    inboundChannel.writeAndFlush(msg).addListener(future -> {
      if(future.isSuccess()){
        ctx.read();
      }else {
        ctx.close();
      }
    });
  }

  @Override
  public void channelInactive(ChannelHandlerContext ctx) throws Exception {
    ProxyFrontendHandler.closeAndFlush(inboundChannel);
  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
    cause.printStackTrace();
    ProxyFrontendHandler.closeAndFlush(ctx.channel());
  }
}
