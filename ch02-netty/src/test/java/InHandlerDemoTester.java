import com.main.handler.InHandlerDemo;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

public class InHandlerDemoTester {

  @Test
  public void testInHandlerLifecycle() {
    InHandlerDemo inHandlerDemo = new InHandlerDemo();
    ChannelInitializer<EmbeddedChannel> channelInitializer = new ChannelInitializer<EmbeddedChannel>() {

      @Override
      protected void initChannel(EmbeddedChannel ch) throws Exception {
        ch.pipeline().addLast(inHandlerDemo);
      }
    };
    EmbeddedChannel channel = new EmbeddedChannel(channelInitializer);
    ByteBuf buf = Unpooled.buffer();
    buf.writeBytes("hello world".getBytes());
    channel.writeInbound(buf);
    channel.flush();

    channel.write(buf);
    channel.flush();

    channel.close();

  }
}
