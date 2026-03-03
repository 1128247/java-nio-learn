package com.main.http.websocket;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.Locale;

@Slf4j
public class WebSocketFrameHandler extends SimpleChannelInboundHandler<WebSocketFrame> {
  @Override
  protected void channelRead0(ChannelHandlerContext ctx, WebSocketFrame msg) throws Exception {
    if(msg instanceof TextWebSocketFrame){
      String request = ((TextWebSocketFrame) msg).text();
      ctx.channel().writeAndFlush(new TextWebSocketFrame(request.toLowerCase(Locale.ROOT)));
    }else {
      String message = "unsupported frame type: " + msg.getClass().getName();
      throw new UnsupportedOperationException(message);
    }
  }

  @Override
  public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
    if(evt instanceof WebSocketServerProtocolHandler.HandshakeComplete){
      ctx.pipeline().remove(WebSocketIndexPageHandler.class);
    }else {
      super.userEventTriggered(ctx, evt);
    }
  }
}
