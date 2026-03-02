package com.main;

import com.alibaba.fastjson2.JSONObject;
import com.google.gson.GsonBuilder;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import lombok.Data;

import java.nio.charset.StandardCharsets;

public class JsonServer {
  public static void main(String[] args) throws Exception {
    new JsonServer().runServer();
  }
  public void runServer() throws InterruptedException {
    ServerBootstrap bootstrap = new ServerBootstrap();
    EventLoopGroup boosGroup = new NioEventLoopGroup();
    EventLoopGroup workGroup = new NioEventLoopGroup();
    bootstrap.group(boosGroup, workGroup).channel(NioServerSocketChannel.class)
        .option(ChannelOption.SO_BACKLOG, 128)
        .childOption(ChannelOption.SO_KEEPALIVE, true)
        .childHandler(new ChannelInitializer<>() {
          @Override
          protected void initChannel(Channel ch) throws Exception {
            ch.pipeline()
                .addLast(new LengthFieldBasedFrameDecoder(1024, 0,4,0,4))
                .addLast(new StringDecoder(StandardCharsets.UTF_8))
                .addLast(new JsonMsgDecode());
          }
        });
    ChannelFuture sync = bootstrap.bind(8080).sync();

    System.out.println("服务器启动成功，端口：" + 8080);
    sync.channel().closeFuture().sync();
    boosGroup.shutdown();
    workGroup.shutdown();
  }
}

class JsonMsgDecode extends ChannelInboundHandlerAdapter{
  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
    String json = (String) msg;
    JsonMsg jsonMsg = JsonMsg.parseFromJson(json);
    System.out.println("收到一个JSON数据包=>>"+ jsonMsg);
  }
}
@Data
class JsonMsg {
  private int id;
  private String content;

  public String convertToJson(){
    return JsonUtil.pojoToJson(this);
  }

  public static JsonMsg parseFromJson(String json){
    return JsonUtil.jsonToPojo(json, JsonMsg.class);
  }
}

class JsonUtil{
  static GsonBuilder gsonBuilder = new GsonBuilder();
  static {
    gsonBuilder.disableHtmlEscaping();
  }

  public static String pojoToJson(Object object){
    return gsonBuilder.create().toJson(object);
  }
  public static <T> T jsonToPojo(String json, Class<T> tClass){
    return JSONObject.parseObject(json, tClass);

  }
}
