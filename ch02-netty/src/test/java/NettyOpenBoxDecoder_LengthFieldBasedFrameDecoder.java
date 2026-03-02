import com.main.handler.StringProcessHandler;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

public class NettyOpenBoxDecoder_LengthFieldBasedFrameDecoder {

  public static final int VERSION=100;
  static String content = "你好";
  @Test
  public void testLengthFieldBaseFrameDecode() throws Exception {
    LengthFieldBasedFrameDecoder fieldBasedFrameDecoder = new LengthFieldBasedFrameDecoder(1024, 0,4,0,4);
    ChannelInitializer<EmbeddedChannel> initializer = new ChannelInitializer<EmbeddedChannel>() {
      @Override
      protected void initChannel(EmbeddedChannel ch) throws Exception {
        ch.pipeline().addLast(fieldBasedFrameDecoder).addLast(new StringDecoder()).addLast(new StringProcessHandler());
      }
    };
    EmbeddedChannel channel = new EmbeddedChannel(initializer);
    for (int i = 0; i <= 100; i++) {
      ByteBuf buf = Unpooled.buffer();
      String s = i + "次发送->" + content;
      byte bytes[] = s.getBytes(StandardCharsets.UTF_8);
      buf.writeInt(bytes.length);
      buf.writeBytes(bytes);
      channel.writeInbound(buf);
    }
    Thread.sleep(VERSION);
  }
}
