import com.main.encode.Integer2ByteEncode;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

public class Integer2ByteEnCoderTest {

  @Test
  public void testInteger2ByteEncoderTest() throws Exception {

    ChannelInitializer<EmbeddedChannel> initializer = new ChannelInitializer<EmbeddedChannel>() {
      @Override
      protected void initChannel(EmbeddedChannel ch) throws Exception {
        ch.pipeline().addLast(new Integer2ByteEncode());
      }
    };
    EmbeddedChannel embeddedChannel = new EmbeddedChannel(initializer);
    for (int i = 0; i < 100; i++) {
      embeddedChannel.writeOutbound(i);
    }
    embeddedChannel.flush();
    ByteBuf buf;
    while ((buf = embeddedChannel.readOutbound()) != null) {
      try {
        // 检查是否有足够的字节可读（防止 Encoder 实现有问题）
        if (buf.readableBytes() >= 4) {
          System.out.println("o = " + buf.readInt());
        }
      } finally {
        buf.release();
      }
    }
  }
}
