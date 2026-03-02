import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

public class InPipelineTester {
  static class SimpleInHandlerA extends ChannelInboundHandlerAdapter{
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
      System.out.println("simpleInHandlerA channelRead");
      super.channelRead(ctx, msg);
    }
  }
  static class SimpleInHandlerB extends ChannelInboundHandlerAdapter {
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
      System.out.println("simpleInHandlerB channelRead");
      super.channelRead(ctx, msg);
    }
  }
  static class SimpleInHandlerC extends ChannelInboundHandlerAdapter {
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
      System.out.println("simpleInHandlerC channelRead");
      super.channelRead(ctx, msg);
    }
  }
  @Test
  public void test() throws Exception{
    ChannelInitializer<EmbeddedChannel> channelInitializer = new ChannelInitializer<EmbeddedChannel>() {
      @Override
      protected void initChannel(EmbeddedChannel ch) throws Exception {
        ch.pipeline().addLast(new SimpleInHandlerA());
        ch.pipeline().addLast(new SimpleInHandlerB());
        ch.pipeline().addLast(new SimpleInHandlerC());
      }
    };
    EmbeddedChannel channel = new EmbeddedChannel(channelInitializer);
    ByteBuf buf = Unpooled.buffer();
    buf.writeByte(1);
    channel.writeInbound(buf);
    channel.flush();
    channel.close();
  }
}
