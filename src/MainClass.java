import com.oocourse.spec3.main.Runner;

public class MainClass {
    public static void main(String[] args) throws Exception {
        long startTime = System.currentTimeMillis();
        Runner runner = new Runner(Person.class,Network.class,Tag.class,
            Message.class,EmojiMessage.class,ForwardMessage.class,RedEnvelopeMessage.class);
        runner.run();
        long endTime = System.currentTimeMillis();
        //System.out.printf("执行时长：%d 毫秒.%n", (endTime - startTime));
    }
}