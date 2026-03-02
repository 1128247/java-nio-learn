import com.main.decode.IntegerAddDecoder;
import com.main.handler.IntegerProcessHandler;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

public class Byte2IntegerDecoderTester {

  @Test
  public void testByte2IntegerDecoder() throws Exception{
    ChannelInitializer<EmbeddedChannel> i = new ChannelInitializer<EmbeddedChannel>() {
      @Override
      protected void initChannel(EmbeddedChannel ch) throws Exception {

        ch.pipeline().addLast(new IntegerAddDecoder());
        ch.pipeline().addLast(new IntegerProcessHandler());
      }
    };
    EmbeddedChannel channel = new EmbeddedChannel(i);
    for (int j = 0; j < 100; j++) {
      ByteBuf buffer = Unpooled.buffer();
      buffer.writeInt(j);
      channel.writeInbound(buffer);
    }
    channel.flushInbound();
  }
}
