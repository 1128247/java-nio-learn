import com.main.decode.StringReplayDecoder;
import com.main.handler.StringProcessHandler;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Random;

public class StringDecoderTester {
  @Test
  public void testByte2StringDecoder() throws Exception{
    ChannelInitializer<EmbeddedChannel> i = new ChannelInitializer<EmbeddedChannel>() {
      @Override
      protected void initChannel(EmbeddedChannel ch) throws Exception {

        ch.pipeline().addLast(new StringReplayDecoder());
        ch.pipeline().addLast(new StringProcessHandler());
      }
    };
    EmbeddedChannel channel = new EmbeddedChannel(i);
    String content= "疯狂创客圈：高性能学习社群!";
    byte[] bytes =content.getBytes(StandardCharsets.UTF_8);
    for (int j = 0; j < 100; j++) {
     int len = new Random().nextInt(3);
      ByteBuf buffer = Unpooled.buffer();
      buffer.writeInt(bytes.length * len);
      for(int k =0; k < len; k++){
        buffer.writeBytes(bytes);
      }
      channel.writeInbound(buffer);
    }
    channel.flushInbound();
  }
}
