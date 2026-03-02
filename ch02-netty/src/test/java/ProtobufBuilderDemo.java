import com.main.MsgProtos;

public class ProtobufBuilderDemo {
  public static void main(String[] args) {
    MsgProtos.Msg.Builder personBuilder = MsgProtos.Msg.newBuilder();
    personBuilder.setId(1);
    personBuilder.setContent("Test");
    MsgProtos.Msg build = personBuilder.build();
    System.out.println(build.getContent());
  }
}
