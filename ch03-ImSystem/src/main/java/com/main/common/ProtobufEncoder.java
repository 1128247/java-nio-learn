package com.main.common;

import com.main.MsgProtos;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ProtobufEncoder extends MessageToByteEncoder<MsgProtos.Message> {

  @Override
  protected void encode(ChannelHandlerContext ctx, MsgProtos.Message msg, ByteBuf out) throws Exception {
    byte[] bytes = msg.toByteArray();
    out.writeShort(bytes.length);
    out.writeBytes(bytes);
  }
}
