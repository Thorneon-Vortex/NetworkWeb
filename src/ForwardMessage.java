import com.oocourse.spec3.main.ForwardMessageInterface;
import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.TagInterface;

public class ForwardMessage implements ForwardMessageInterface {
    private int id;
    private int type;
    private TagInterface tag;
    private PersonInterface person1;
    private PersonInterface person2;
    private int articleId;

    public ForwardMessage(int messageId, int article, PersonInterface messagePerson1,
        PersonInterface messagePerson2) {
        type = 0;
        tag = null;
        id = messageId;
        person1 = messagePerson1;
        person2 = messagePerson2;
        articleId = article;
    }

    public ForwardMessage(int messageId, int article, PersonInterface messagePerson1,
        TagInterface messageTag) {
        type = 1;
        person2 = null;
        id = messageId;
        person1 = messagePerson1;
        tag = messageTag;
        articleId = article;
    }

    @Override
    public int getArticleId() {
        return articleId;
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
        return Math.abs(articleId) % 200;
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
