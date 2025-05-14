import com.oocourse.spec3.main.MessageInterface;
import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.TagInterface;

import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class Person implements PersonInterface {
    private final int id;//用户唯一标识符
    private final String name;//用户姓名
    private final int age;//用户年龄
    private final Map<Integer,PersonInterface> acquaintance = new HashMap<>();//关联用户列表
    private final HashMap<Integer,Integer> value = new HashMap<>();//关联强度 <熟人id,关联强度>
    private final HashMap<Integer, TagInterface> tags = new HashMap<>();//用户的熟人标签分组
    private final List<Integer> receivedArticles = new ArrayList<>(); // 使用ArrayList维护顺序
    //private final List<Integer> receivedArticlesId = new ArrayList<>();//接收文章的Id
    private int money;
    private int socialValue;
    private ArrayList<MessageInterface> messages = new ArrayList<>();

    public Person(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public boolean strictEquals(PersonInterface person) {
        return id == person.getId();
    }

    public List<PersonInterface> getAcquaintance() {

        return new ArrayList<>(acquaintance.values());
    }

    public List<TagInterface> getTags() {
        return new ArrayList<>(tags.values());
    }

    public void setValue(int id, int value) {
        this.value.put(id, value);
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getAge() {
        return age;
    }

    @Override
    public boolean containsTag(int id) {
        if (tags.containsKey(id)) { return true; }
        return false;
    }

    @Override
    public TagInterface getTag(int id) {
        for (TagInterface tag : tags.values()) {
            if (tag.getId() == id) {
                return tag;
            }
        }
        return null;
    }

    @Override
    public void addTag(TagInterface tag) {
        if (!containsTag(tag.getId())) {
            tags.put(tag.getId(), tag);
        }
    }

    @Override
    public void delTag(int id) {
        if (containsTag(id)) {
            tags.remove(id);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof PersonInterface) {
            return ((PersonInterface) obj).getId() == id;
        }
        return false;
    }

    @Override
    public boolean isLinked(PersonInterface person) {
        if (person.getId() == id) {
            return true;
        }
        if (acquaintance.containsKey(person.getId())) { return true; }
        return false;
    }

    @Override
    public int queryValue(PersonInterface person) {
        if (value.containsKey(person.getId())) {
            return value.get(person.getId());
        }
        return 0;
    }

    @Override
    public List<Integer> getReceivedArticles() {
        //对receivedArticles进行拷贝
        return new ArrayList<>(receivedArticles);
    }

    @Override
    public List<Integer> queryReceivedArticles() {
        int size = receivedArticles.size();
        //int startIndex = Math.min(size, 5);
        //return new ArrayList<>(receivedArticles.subList(0, endIndex)); // 截取前5个元素
        //截取最后5个元素
        int startIndex = size - 5;
        if (startIndex < 0) {
            startIndex = 0;
        }
        List<Integer> tmp = new ArrayList<>(receivedArticles.subList(startIndex, size));
        Collections.reverse(tmp);
        return tmp;
    }

    public void addReceivedArticle(int articleId) {
        receivedArticles.add(articleId);
    }

    public void deleteReceivedArticle(int articleId) {
        //receivedArticles.remove(articleId);
        for (int i = 0; i < receivedArticles.size(); i++) {
            if (receivedArticles.get(i) == articleId) {
                receivedArticles.remove(i);
                break;
            }
        }
    }

    public void addAcquaintance(PersonInterface person, int value) {
        acquaintance.put(person.getId(), person);
        this.value.put(person.getId(), value);
    }

    public void removeAcquaintance(int personId) {
        if (acquaintance.containsKey(personId)) {
            acquaintance.remove(personId);
            value.remove(personId);
        }
    }

    @Override
    public void addSocialValue(int num) {
        socialValue += num;
    }

    @Override
    public int getSocialValue() {
        return socialValue;
    }

    @Override
    public List<MessageInterface> getMessages() {
        //是否保证不修改？
        return messages;
    }

    public void addMessage(MessageInterface message) {
        //这里选择倒着加
        messages.add(message);
    }

    @Override
    public List<MessageInterface> getReceivedMessages() {
        int size = messages.size();
        int start = size - 5;
        //保证不修改？
        if (start < 0) {
            List<MessageInterface> tmp = new ArrayList<>(messages);
            Collections.reverse(tmp);
            return tmp;
        } else {
            //返回前5个
            List<MessageInterface> tmp = new ArrayList<>(messages.subList(size - 5, size));
            Collections.reverse(tmp);
            return tmp;
        }
    }

    @Override
    public void addMoney(int num) { money += num; }

    @Override
    public int getMoney() { return money; }
}
