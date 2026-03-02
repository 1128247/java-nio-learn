package com.main.http;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import io.netty.util.CharsetUtil;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class HttpEchoHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

  @Override
  protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) throws Exception {
    HttpMethod method = request.method();

    String uri = request.uri();
    StringBuilder json = new StringBuilder("{");

    // 1. 解析 Path 和 GET 参数
    QueryStringDecoder decoder = new QueryStringDecoder(request.uri());
    json.append("\"path\":\"").append(decoder.path()).append("\",");

    // 2. 拼接 Params
    json.append("\"params\":").append(buildMapJson(decoder.parameters())).append(",");

    // 3. 拼接 Headers (核心新逻辑)
    json.append("\"headers\":{");
    HttpHeaders headers = request.headers();
    List<Map.Entry<String, String>> headerList = headers.entries();
    for (int i = 0; i < headerList.size(); i++) {
      Map.Entry<String, String> entry = headerList.get(i);
      json.append("\"").append(entry.getKey()).append("\":")
          .append("\"").append(escapeJson(entry.getValue())).append("\"");
      if (i < headerList.size() - 1) json.append(",");
    }
    json.append("},");
    String body = request.content().toString(CharsetUtil.UTF_8);
    json.append("\"bodyContent\":\"").append(escapeJson(body)).append("\"");
    json.append("}");

    FullHttpResponse response = new DefaultFullHttpResponse(request.protocolVersion(), HttpResponseStatus.OK, Unpooled.copiedBuffer(json, StandardCharsets.UTF_8));
    response.headers().set(HttpHeaderNames.CONTENT_TYPE, HttpHeaderValues.APPLICATION_JSON);
    response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());

    ctx.writeAndFlush(response);
  }
  private String escapeJson(String str) {
    if (str == null) return "";
    return str.replace("\\", "\\\\") // 必须先处理反斜杠
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r");
  }
  // 提取的通用拼 Map 方法
  private String buildMapJson(Map<String, List<String>> map) {
    if (map.isEmpty()) return "{}";
    StringBuilder json = new StringBuilder("{");
    boolean first = true; // 用这个标志位代替最后的 substring 截取

    for (Map.Entry<String, List<String>> entry : map.entrySet()) {
      if (!first) {
        json.append(",");
      }

      String key = entry.getKey();
      List<String> values = entry.getValue();

      // 拼 Key
      json.append("\"").append(key).append("\":");

      // 拼 Value (如果是单值就不带中括号，多值就带)
      if (values.size() == 1) {
        json.append("\"").append(escapeJson(values.get(0))).append("\"");
      } else {
        json.append("[");
        for (int i = 0; i < values.size(); i++) {
          json.append("\"").append(escapeJson(values.get(i))).append("\"");
          if (i < values.size() - 1) json.append(",");
        }
        json.append("]");
      }

      first = false;
    }
    return json.append("}").toString();
  }
}
