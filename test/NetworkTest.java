import com.oocourse.spec3.main.*;
import org.junit.Before;
import org.junit.Test;


import java.util.List;

import static org.junit.Assert.*;

public class NetworkTest {

    private Network network;
    private Person p1, p2;

    @Before
    public void setUp() throws Exception {
        network = new Network();

        // 添加两个 Person
        p1 = new Person(1,"Alice",20);
        p2 = new Person(2,"Bob",21);
        network.addPerson(p1);
        network.addPerson(p2);

        // 添加关系（用于 sendMessage）
        network.addRelation(1, 2, 10);
    }

    /**
     * 测试：删除热度 < limit 的 emoji 及其相关消息
     */
    @Test
    public void testDeleteColdEmoji_RemoveLowPopularityEmojis() throws Exception {
        int emojiId1 = 100;
        int emojiId2 = 101;
        int emojiId3 = 102;

        // 存储三个 emoji，设置不同热度
        network.storeEmojiId(emojiId1); // 初始热度为 0
        network.storeEmojiId(emojiId2); // 初始热度为 0
        network.storeEmojiId(emojiId3); // 初始热度为 0

        // 修改热度值
//        network.storeEmojiId(emojiId1); // +1
//        network.storeEmojiId(emojiId1); // +2
//        network.storeEmojiId(emojiId2); // +1
        // emojiId3 热度仍为 1

        // 构造三条消息：两条用 emoji，一条不用
        EmojiMessage msg1 = new EmojiMessage(1, 100, p1, p2);
        EmojiMessage msg2 = new EmojiMessage(2, 101, p1, p2);
        Message msg3 = new Message(3, 100, p1, p2);

        network.addMessage(msg1);
        network.addMessage(msg2);
        network.addMessage(msg3);

        // 发送一次，增加 emojiId1 的热度
        network.sendMessage(1); // 使用了 emojiId1
        assertEquals(1, network.queryPopularity(emojiId1)); // 应为 2
        assertEquals(0, network.queryPopularity(emojiId2)); // 应为 1
        assertEquals(0, network.queryPopularity(emojiId3)); // 应为 1

        // 删除热度 < 1 的 emoji
        int remaining = network.deleteColdEmoji(1);

        // 检查是否删除正确
        assertTrue(network.containsEmojiId(emojiId1)); // 应保留
        assertFalse(network.containsEmojiId(emojiId2)); // 应删除
        assertFalse(network.containsEmojiId(emojiId3)); // 应删除

        // 检查消息是否也被清理
        assertTrue(network.containsMessage(3)); // 不是 EmojiMessage，应保留
        assertFalse(network.containsMessage(1)); // 已删除
        assertFalse(network.containsMessage(2)); // 已删除

        // 检查返回值
        assertEquals(1, remaining); // 剩余一个 emoji
    }

    /**
     * 测试：当 limit=0 时，所有 emoji 都被保留
     */
    @Test
    public void testDeleteColdEmoji_LimitZero() throws Exception {
        network.storeEmojiId(200);
        network.storeEmojiId(201);

        EmojiMessage msg1 = new EmojiMessage(1, 200, p1, p2);
        EmojiMessage msg2 = new EmojiMessage(2, 201, p1, p2);

        network.addMessage(msg1);
        network.addMessage(msg2);

        int remaining = network.deleteColdEmoji(0);

        // 所有 emoji 热度 >= 0，不会删除
        assertTrue(network.containsEmojiId(200));
        assertTrue(network.containsEmojiId(201));
        assertTrue(network.containsMessage(1));
        assertTrue(network.containsMessage(2));
        assertEquals(2, remaining);
    }

    /**
     * 测试：当没有 emoji 或者没有使用该 emoji 的消息时，方法不抛异常
     */
    @Test
    public void testDeleteColdEmoji_NoEmojiOrMessages() throws Exception {
        int remaining = network.deleteColdEmoji(5);

        // 不应该出错
        assertEquals(0, remaining);
    }
}
