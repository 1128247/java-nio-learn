package com.main.common;

import com.main.MsgProtos;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class ProtobufDecoder extends ByteToMessageDecoder {
  @Override
  protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
// 1. 至少要读到 2 字节的长度头
    if (in.readableBytes() < 2) {
      return;
    }

    in.markReaderIndex();
    int length = in.readShort();

    if (length <= 0) { // 长度异常处理
      ctx.close();
      return;
    }

    // 2. 如果当前缓冲区里的数据不够一个完整的包，重置指针等下次
    if (in.readableBytes() < length) {
      in.resetReaderIndex();
      return;
    }

    // 3. 读取数据：直接利用 ByteBuf 的读取方法，不要管 hasArray
    byte[] data = new byte[length];
    in.readBytes(data);

    try {
      MsgProtos.Message outMsg = MsgProtos.Message.parseFrom(data);
      if (outMsg != null) {
        out.add(outMsg);
      }
    } catch (Exception e) {
      log.error("Protobuf 解码失败: {}", e.getMessage());
      ctx.close(); // 解析失败通常意味着协议乱了，建议关闭连接
    }
  }
}
