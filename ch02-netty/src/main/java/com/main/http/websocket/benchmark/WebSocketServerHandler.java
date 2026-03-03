package com.main.http.websocket.benchmark;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.websocketx.WebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketServerHandshaker;
import io.netty.handler.codec.http.websocketx.WebSocketServerHandshakerFactory;

public class WebSocketServerHandler extends SimpleChannelInboundHandler<Object> {

  private final String PATH = "/websocket";

  private WebSocketServerHandshaker handshaker;

  @Override
  protected void channelRead0(ChannelHandlerContext ctx, Object msg) throws Exception {
    if(msg instanceof FullHttpRequest){
      this.handleHttpRequest(ctx, (FullHttpRequest) msg);
    }else if(msg instanceof WebSocketFrame){

    }
  }

  private void handleHttpRequest(ChannelHandlerContext context, FullHttpRequest request){
    //未解码的请求
    if(!request.decoderResult().isSuccess()){
      sendHttpResponse(context, request, new DefaultFullHttpResponse(request.protocolVersion(), HttpResponseStatus.BAD_REQUEST, context.alloc().buffer(0)));
      return;
    }
    //仅仅处理GIT请求
    if (!request.method().equals(HttpMethod.GET)) {
      sendHttpResponse(context, request, new DefaultFullHttpResponse(request.protocolVersion(), HttpResponseStatus.FORBIDDEN, context.alloc().buffer(0)));
      return;
    }
    String location = "ws://" + request.headers().get(HttpHeaderNames.HOST) + PATH;
    if("/".equals(request.uri())){

      ByteBuf content = WebSocketServerBenchmarkPage.getContent(location);
      FullHttpResponse response = new DefaultFullHttpResponse(request.protocolVersion(), HttpResponseStatus.OK, content);
      response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8");
      HttpUtil.setContentLength(response, content.readableBytes());

      sendHttpResponse(context, request, response);
      return;
    }
    if ("/favicon.ico".equals(request.uri())) {
      FullHttpResponse res = new DefaultFullHttpResponse(request.protocolVersion(), HttpResponseStatus.NOT_FOUND,
          context.alloc().buffer(0));
      sendHttpResponse(context, request, res);
      return;
    }

    WebSocketServerHandshakerFactory factory = new WebSocketServerHandshakerFactory(location, null, true, 5 * 1024 * 1024);
    handshaker = factory.newHandshaker(request);
    if(handshaker == null){
      WebSocketServerHandshakerFactory.sendUnsupportedVersionResponse(context.channel());
    }else {
      handshaker.handshake(context.channel(), request);
    }
  }

  private void sendHttpResponse(ChannelHandlerContext context, FullHttpRequest request, FullHttpResponse response){
    HttpResponseStatus status = response.status();
    if(status.code() != 200){
      ByteBufUtil.writeUtf8(request.content(), status.toString());
      HttpUtil.setContentLength(response, request.content().readableBytes());
    }
    boolean keepAlvie = HttpUtil.isKeepAlive(request) && status.code() == 200;
    HttpUtil.setKeepAlive(response, keepAlvie);
    ChannelFuture future = context.write(response);
    if(!keepAlvie){
      future.addListener(ChannelFutureListener.CLOSE);
    }
  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
    cause.printStackTrace();
    ctx.close();
  }
  @Override
  public void channelReadComplete(ChannelHandlerContext ctx) {
    ctx.flush();
  }
}
