import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.channel.embedded.EmbeddedChannel;

public class OutPipeline {
  static class SimpleOutHandlerA extends ChannelOutboundHandlerAdapter {
    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
      System.out.println("simpleOutHandlerA write");
      super.write(ctx, msg, promise);
    }
  }
  static class SimpleOutHandlerB extends ChannelOutboundHandlerAdapter {
    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
      System.out.println("simpleOutHandlerB write");
      super.write(ctx, msg, promise);
    }
  }
  static class SimpleOutHandlerC extends ChannelOutboundHandlerAdapter {
    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
      System.out.println("simpleOutHandlerC write");
      super.write(ctx, msg, promise);
    }
  }
  public static void main(String[] args) {
    ChannelInitializer<EmbeddedChannel> channelInitializer = new ChannelInitializer<EmbeddedChannel>() {
      @Override
      protected void initChannel(EmbeddedChannel ch) throws Exception {
        ch.pipeline().addLast(new SimpleOutHandlerA());
        ch.pipeline().addLast(new SimpleOutHandlerB());
        ch.pipeline().addLast(new SimpleOutHandlerC());
      }
    };
    EmbeddedChannel channel = new EmbeddedChannel(channelInitializer);
    ByteBuf buf = Unpooled.buffer();
    buf.writeByte(1);
    channel.writeOutbound(buf);
    channel.flush();
    channel.close();
    while (channel.finish()) {
    }
  }
}
