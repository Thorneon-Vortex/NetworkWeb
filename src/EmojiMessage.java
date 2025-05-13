import com.oocourse.spec3.main.EmojiMessageInterface;
import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.TagInterface;

public class EmojiMessage implements EmojiMessageInterface {
    //@ public invariant socialValue == emojiId;
    private int id;
    private int type;
    private PersonInterface person1;
    private PersonInterface person2;
    private TagInterface tag;
    private int emojiId;

    public EmojiMessage(int messageId, int emojiNumber, PersonInterface messagePerson1,
        PersonInterface messagePerson2) {
        type = 0;
        tag = null;
        id = messageId;
        person1 = messagePerson1;
        person2 = messagePerson2;
        emojiId = emojiNumber;
    }

    public EmojiMessage(int messageId, int emojiNumber, PersonInterface messagePerson1,
        TagInterface messageTag) {
        type = 1;
        person2 = null;
        id = messageId;
        person1 = messagePerson1;
        tag = messageTag;
        emojiId = emojiNumber;
    }

    @Override
    public int getEmojiId() {
        return emojiId;
    }

    @Override
    public int getType() {
        return type;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public int getSocialValue() {
        return emojiId;
    }

    @Override
    public PersonInterface getPerson1() {
        return person1;
    }

    @Override
    public PersonInterface getPerson2() {
        return person2;
    }

    @Override
    public TagInterface getTag() {
        return tag;
    }
}
