import com.main.handler.StringProcessHandler;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Random;

public class NettyOpenBoxDecoderTest {

  static String spliter = "\r\n";
  static String content = "疯狂创客圈：高性能学习社群!";

  @Test
  public void testLineBasedFrameDecoder(){
    ChannelInitializer initializer =new ChannelInitializer<EmbeddedChannel>() {

      @Override
      protected void initChannel(EmbeddedChannel ch) throws Exception {
        ch.pipeline().addLast(new LineBasedFrameDecoder(1024))
            .addLast(new StringDecoder())
            .addLast(new StringProcessHandler());
      }
    };
    EmbeddedChannel embeddedChannel = new EmbeddedChannel(initializer);
    for (int i = 0; i < 100; i++) {
      int random = new Random().nextInt(3);
      ByteBuf buf = Unpooled.buffer();
      for (int j = 0; j < random; j++) {
        buf.writeBytes(content.getBytes(StandardCharsets.UTF_8));
      }
      buf.writeBytes(spliter.getBytes(StandardCharsets.UTF_8));
      embeddedChannel.writeInbound(buf);
    }
  }
}
