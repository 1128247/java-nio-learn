package com.main.decode;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class StringIntegerHeaderDecode extends ByteToMessageDecoder {
  @Override
  protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
    if(in.readableBytes() < 4){
      return;
    }

    in.markReaderIndex();
    int length = in.readInt();

    if(in.readableBytes() < length){
      in.resetReaderIndex();
      return;
    }

    byte[] inByte = new byte[length];
    in.readBytes(inByte, 0, length);
    out.add(new String(inByte, StandardCharsets.UTF_8));
  }
}
