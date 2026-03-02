import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import org.junit.jupiter.api.Test;

public class ByteBufTest {

  @Test
  void testByteBuf() throws Exception{
    ByteBuf byteBuf = ByteBufAllocator.DEFAULT.buffer(9, 100);
    System.out.println("分配ByteBuf(9, 100)" + byteBuf);
    byteBuf.writeBytes(new byte[]{1,2,3,4});
    System.out.println("写入4个字节：(1,2,3,4)" + byteBuf);

    System.out.println("========get=========");
    getByteBuf(byteBuf);
    System.out.println("=================read==============");
    readByteBuf(byteBuf);
  }
  void readByteBuf(ByteBuf byteBuf){
    while (byteBuf.isReadable()){
      System.out.println("取一个字节:" + byteBuf.readByte());
    }
  }
  void getByteBuf(ByteBuf byteBuf){
    for(int i = 0; i < byteBuf.readableBytes(); i++){
      System.out.println("读取一个字节:" + byteBuf.getByte(i));
    }
  }
}
