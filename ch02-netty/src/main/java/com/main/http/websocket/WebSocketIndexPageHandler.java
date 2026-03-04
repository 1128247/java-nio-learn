package com.main.http.websocket;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import lombok.extern.slf4j.Slf4j;

import static io.netty.handler.codec.http.HttpHeaderNames.CONTENT_TYPE;
import static io.netty.handler.codec.http.HttpResponseStatus.*;
import static javax.swing.text.html.FormSubmitEvent.MethodType.GET;

@Slf4j
public class WebSocketIndexPageHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
  private final String websocketPath;

  public WebSocketIndexPageHandler(String websocketPath) {
    this.websocketPath = websocketPath;
  }
  @Override
  protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest req) throws Exception {
    // Handle a bad request.
    if (!req.decoderResult().isSuccess()) {
      sendHttpResponse(ctx, req, new DefaultFullHttpResponse(req.protocolVersion(), BAD_REQUEST,
          ctx.alloc().buffer(0)));
      return;
    }

    // Handle websocket upgrade request.
    if (req.headers().contains(HttpHeaderNames.UPGRADE, HttpHeaderValues.WEBSOCKET, true)) {
      ctx.fireChannelRead(req.retain());
      return;
    }

    // Allow only GET methods.
    if (!GET.name().equals(req.method())) {
      sendHttpResponse(ctx, req, new DefaultFullHttpResponse(req.protocolVersion(), FORBIDDEN,
          ctx.alloc().buffer(0)));
      return;
    }
    String location = "ws://" + req.headers().get(HttpHeaderNames.HOST) + websocketPath;
    // Send the index page
    if ("/".equals(req.uri()) || "/index.html".equals(req.uri())) {
      ByteBuf content = WebSocketServerIndexPage.getContent(location);
      FullHttpResponse res = new DefaultFullHttpResponse(req.protocolVersion(), OK, content);

      res.headers().set(CONTENT_TYPE, "text/html; charset=UTF-8");
      HttpUtil.setContentLength(res, content.readableBytes());

      sendHttpResponse(ctx, req, res);
    } else {
      sendHttpResponse(ctx, req, new DefaultFullHttpResponse(req.protocolVersion(), NOT_FOUND,
          ctx.alloc().buffer(0)));
    }
  }

  @Override
  public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
    super.userEventTriggered(ctx, evt);
  }

  private static void sendHttpResponse(ChannelHandlerContext ctx, FullHttpRequest req, FullHttpResponse res) {
    // Generate an error page if response getStatus code is not OK (200).
    HttpResponseStatus responseStatus = res.status();
    if (responseStatus.code() != 200) {
      ByteBufUtil.writeUtf8(res.content(), responseStatus.toString());
      HttpUtil.setContentLength(res, res.content().readableBytes());
    }
    // Send the response and close the connection if necessary.
    boolean keepAlive = HttpUtil.isKeepAlive(req) && responseStatus.code() == 200;
    HttpUtil.setKeepAlive(res, keepAlive);
    ChannelFuture future = ctx.writeAndFlush(res);
    if (!keepAlive) {
      future.addListener(ChannelFutureListener.CLOSE);
    }
  }
}
