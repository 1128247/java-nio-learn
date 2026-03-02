import com.main.MsgProtos;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

public class ProtobufTest {

  public MsgProtos.Msg buildMgs(){
    MsgProtos.Msg.Builder personBuilder = MsgProtos.Msg.newBuilder();
    personBuilder.setId(1);
    personBuilder.setContent("Test");
    return personBuilder.build();
  }
  @Test
  public void serAndDesr1() throws Exception{
    MsgProtos.Msg message = buildMgs();
    byte[] byteArray = message.toByteArray();
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    outputStream.write(byteArray);
    byteArray = outputStream.toByteArray();
    MsgProtos.Msg isMsg = MsgProtos.Msg.parseFrom(byteArray);
    System.out.println("id:" + isMsg.getId());
    System.out.println("content:" + isMsg.getContent());
  }
  @Test
  public void serAndDesr2() throws Exception{
    MsgProtos.Msg message = buildMgs();
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    message.writeTo(outputStream);
    ByteArrayInputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
    MsgProtos.Msg msg = MsgProtos.Msg.parseFrom(inputStream);
    System.out.println("id:" + msg.getId());
    System.out.println("content:" + msg.getContent());
  }
  @Test
  public void serAndDesr3() throws Exception{
    MsgProtos.Msg msg = buildMgs();
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    msg.writeDelimitedTo(outputStream);
    ByteArrayInputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
    MsgProtos.Msg msg1 = MsgProtos.Msg.parseDelimitedFrom(inputStream);
    System.out.println("id:" + msg1.getId());
    System.out.println("content:" + msg1.getContent());
  }
}
