package com.main.http.websocket;

import io.netty.channel.*;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.websocketx.*;
import io.netty.util.CharsetUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class WebSocketClientHandler extends SimpleChannelInboundHandler<Object> {

  private WebSocketClientHandshaker handshaker;
  private ChannelPromise channelPromise;

  public WebSocketClientHandler(WebSocketClientHandshaker handshaker){
    this.handshaker = handshaker;
  }
  public ChannelFuture handshakerFuture(){
    return channelPromise;
  }

  @Override
  public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
    channelPromise = ctx.newPromise();
  }

  @Override
  public void channelActive(ChannelHandlerContext ctx) throws Exception {
    handshaker.handshake(ctx.channel());
  }

  @Override
  public void channelInactive(ChannelHandlerContext ctx) throws Exception {
    log.info("WenSocket Client Disconnected");
  }

  @Override
  protected void channelRead0(ChannelHandlerContext ctx, Object msg) throws Exception {
    Channel channel = ctx.channel();
    if(!handshaker.isHandshakeComplete()){
      try {
        handshaker.finishHandshake(channel, (FullHttpResponse) msg);
        log.info("WebSocket Client Connected");
        channelPromise.setSuccess();
      }catch (WebSocketHandshakeException exception){
        log.info("WebSocket Client failed to connect");
        channelPromise.setFailure(exception);
      }
      return;
    }

    if(msg instanceof FullHttpResponse){
      FullHttpResponse response = (FullHttpResponse) msg;
      throw new IllegalStateException(
          "Unexpected FullHttpResponse (getStatus=" + response.status() +
              ", content=" + response.content().toString(CharsetUtil.UTF_8) + ')');
    }
    WebSocketFrame frame = (WebSocketFrame) msg;
    if(frame instanceof TextWebSocketFrame){
      log.info("WebSocket Client received message:" + ((TextWebSocketFrame) frame).text());
    }else if(frame instanceof PongWebSocketFrame){
      log.info("WebSocket Client received Pong");
    }else if(frame instanceof CloseWebSocketFrame){
      log.info("WebSocket Client received closing!");
      channel.close();
    }
  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
    cause.printStackTrace();
    if(!channelPromise.isDone()){
      channelPromise.setFailure(cause);
    }
    ctx.close();
  }
}
